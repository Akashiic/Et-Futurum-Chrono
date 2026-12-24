package ganymedes01.etfuturum.entities.villager;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/**
 * The blocks that villagers can work at and who does. Only who works where is saved.
 * Looking for blocks is spread over time: parts of chunks are searched once, a few per tick, and from then on the world tells about changes.
 */
public class WorkSites extends WorldSavedData {

	private static final String NAME = Reference.MOD_ID + "_work_sites";
	private static final int RANGE = 48;
	private static final int SECTION_SIZE = 16;
	private static final int SEARCHES_PER_TICK = 4;
	private static final int MAX_KNOWN_SECTIONS = 4096;
	/** After this, a section is searched again in case the world didn't tell about a change. */
	private static final int SECTION_AGE = 6000;
	/** Nobody can say if a villager that isn't loaded still exists, so its claim ends after three days without a sign of it. */
	private static final int CLAIM_AGE = 72000;

	private static final Map<World, WorkSites> LOADED = new WeakHashMap<>();

	private final Map<ChunkCoordinates, Claim> claims = new HashMap<>();
	private final Map<ChunkCoordinates, Section> sections = new HashMap<>();
	private long searchTick;
	private int searches;

	/**
	 * The game creates it like this.
	 */
	public WorkSites(String name) {
		super(name);
	}

	public static WorkSites get(World world) {
		return LOADED.computeIfAbsent(world, key -> {
			WorkSites sites = (WorkSites) world.perWorldStorage.loadData(WorkSites.class, NAME);
			if (sites == null) {
				sites = new WorkSites(NAME);
				world.perWorldStorage.setData(NAME, sites);
			}
			return sites;
		});
	}

	/**
	 * Whenever a block of the world changes.
	 */
	public static void onBlockChanged(World world, int x, int y, int z) {
		WorkSites sites = LOADED.get(world);
		if (sites == null || sites.sections.isEmpty()) {
			return;
		}
		Section section = sites.sections.get(new ChunkCoordinates(x >> 4, y >> 4, z >> 4));
		if (section != null && world.blockExists(x, y, z)) {
			ChunkCoordinates pos = new ChunkCoordinates(x, y, z);
			if (VillagerJob.byBlock(world.getBlock(x, y, z)) == null) {
				section.blocks.remove(pos);
			} else if (!section.blocks.contains(pos)) {
				section.blocks.add(pos);
			}
		}
	}

	/**
	 * @return The closest place that nobody works at, or null if none is known so far
	 */
	public ChunkCoordinates findFree(EntityVillager villager, Predicate<VillagerJob> filter) {
		World world = villager.worldObj;
		int x = MathHelper.floor_double(villager.posX);
		int y = MathHelper.floor_double(villager.posY);
		int z = MathHelper.floor_double(villager.posZ);
		ChunkCoordinates nearest = null;
		float nearestDistance = RANGE * RANGE;
		int sectionRange = RANGE / SECTION_SIZE;
		for (int ring = 0; ring <= sectionRange; ring++) {
			for (int i = -ring; i <= ring; i++) {
				for (int k = -ring; k <= ring; k += Math.abs(i) == ring ? 1 : 2 * ring) {
					for (int j = -1; j <= 1; j++) {
						Section section = getSection(world, (x >> 4) + i, (y >> 4) + j, (z >> 4) + k);
						if (section == null) {
							continue;
						}
						for (ChunkCoordinates pos : section.blocks) {
							float distance = pos.getDistanceSquared(x, y, z);
							if (distance < nearestDistance && isFree(world, pos, villager)) {
								VillagerJob job = VillagerJob.byBlock(world.getBlock(pos.posX, pos.posY, pos.posZ));
								if (job != null && filter.test(job)) {
									nearest = pos;
									nearestDistance = distance;
								}
							}
						}
					}
				}
			}
		}
		return nearest;
	}

	private Section getSection(World world, int x, int y, int z) {
		if (y < 0 || y >= SECTION_SIZE || !world.blockExists(x << 4, 0, z << 4)) {
			return null;
		}
		ChunkCoordinates key = new ChunkCoordinates(x, y, z);
		Section section = sections.get(key);
		long time = world.getTotalWorldTime();
		if (section != null && Math.abs(time - section.time) < SECTION_AGE) {
			return section;
		}
		if (time != searchTick) {
			searchTick = time;
			searches = 0;
		}
		if (searches >= SEARCHES_PER_TICK) {
			return section;
		}
		if (sections.size() >= MAX_KNOWN_SECTIONS) {
			sections.clear();
		}
		Chunk chunk = world.getChunkFromChunkCoords(x, z);
		ExtendedBlockStorage storage = chunk.getBlockStorageArray()[y];
		section = new Section(time);
		if (storage != null && !storage.isEmpty()) {
			searches++;
			for (int i = 0; i < SECTION_SIZE * SECTION_SIZE * SECTION_SIZE; i++) {
				if (VillagerJob.byBlock(storage.getBlockByExtId(i & 15, i >> 8, i >> 4 & 15)) != null) {
					section.blocks.add(new ChunkCoordinates((x << 4) + (i & 15), (y << 4) + (i >> 8), (z << 4) + (i >> 4 & 15)));
				}
			}
		}
		sections.put(key, section);
		return section;
	}

	private boolean isFree(World world, ChunkCoordinates pos, EntityVillager villager) {
		Claim claim = claims.get(pos);
		return claim == null || claim.villager.equals(villager.getUniqueID()) || Math.abs(world.getTotalWorldTime() - claim.time) > CLAIM_AGE;
	}

	/**
	 * @return false if it belongs to somebody else
	 */
	public boolean claim(ChunkCoordinates pos, EntityVillager villager) {
		if (!isFree(villager.worldObj, pos, villager)) {
			return false;
		}
		claims.put(pos, new Claim(villager.getUniqueID(), villager.worldObj.getTotalWorldTime()));
		markDirty();
		return true;
	}

	public void release(ChunkCoordinates pos, EntityVillager villager) {
		Claim claim = claims.get(pos);
		if (claim != null && claim.villager.equals(villager.getUniqueID())) {
			claims.remove(pos);
			markDirty();
		}
	}

	/**
	 * @return Where somebody works
	 */
	public List<ChunkCoordinates> getUsed(int x, int y, int z, int range) {
		List<ChunkCoordinates> used = new ArrayList<>();
		for (ChunkCoordinates pos : claims.keySet()) {
			if (pos.getDistanceSquared(x, y, z) <= (float) range * range) {
				used.add(pos);
			}
		}
		return used;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		claims.clear();
		NBTTagList list = nbt.getTagList("Claims", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound claim = list.getCompoundTagAt(i);
			claims.put(new ChunkCoordinates(claim.getInteger("X"), claim.getInteger("Y"), claim.getInteger("Z")),
					new Claim(new UUID(claim.getLong("UUIDMost"), claim.getLong("UUIDLeast")), claim.getLong("Time")));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		long newest = 0;
		for (Claim claim : claims.values()) {
			newest = Math.max(newest, claim.time);
		}
		NBTTagList list = new NBTTagList();
		for (Iterator<Map.Entry<ChunkCoordinates, Claim>> iterator = claims.entrySet().iterator(); iterator.hasNext(); ) {
			Map.Entry<ChunkCoordinates, Claim> entry = iterator.next();
			if (newest - entry.getValue().time > CLAIM_AGE) {
				iterator.remove();
				continue;
			}
			NBTTagCompound claim = new NBTTagCompound();
			claim.setInteger("X", entry.getKey().posX);
			claim.setInteger("Y", entry.getKey().posY);
			claim.setInteger("Z", entry.getKey().posZ);
			claim.setLong("UUIDMost", entry.getValue().villager.getMostSignificantBits());
			claim.setLong("UUIDLeast", entry.getValue().villager.getLeastSignificantBits());
			claim.setLong("Time", entry.getValue().time);
			list.appendTag(claim);
		}
		nbt.setTag("Claims", list);
	}

	private static final class Section {

		private final List<ChunkCoordinates> blocks = new ArrayList<>();
		private final long time;

		private Section(long time) {
			this.time = time;
		}
	}

	private static final class Claim {

		private final UUID villager;
		private final long time;

		private Claim(UUID villager, long time) {
			this.villager = villager;
			this.time = time;
		}
	}
}
