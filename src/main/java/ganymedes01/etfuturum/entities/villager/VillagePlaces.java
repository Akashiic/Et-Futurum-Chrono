package ganymedes01.etfuturum.entities.villager;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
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
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/**
 * The blocks that villagers work at, sleep in and meet at, and who uses which. Only who uses them is saved.
 * Looking for blocks is spread over time: parts of chunks are searched once, a few per tick, and from then on the world tells about changes.
 * A village is where such blocks are in use.
 */
public class VillagePlaces extends WorldSavedData {

	public enum Kind {

		WORK(1, 1),
		/** The head of a bed. */
		HOME(1, 1),
		/** A bell, which often hangs where nobody can get to. */
		MEETING(32, 6);

		private static final Kind[] VALUES = values();

		private final int capacity;
		/** How close villagers have to get to it, in blocks along the axes. */
		public final int reach;

		Kind(int capacity, int reach) {
			this.capacity = capacity;
			this.reach = reach;
		}
	}

	/** In sections of 16 blocks, everything beyond is as far away as this. */
	public static final int MAX_DISTANCE = 7;

	/** From when only places to work were known. */
	private static final String NAME = Reference.MOD_ID + "_work_sites";
	private static final int RANGE = 48;
	private static final int SECTION_SIZE = 16;
	private static final int SEARCHES_PER_TICK = 4;
	private static final int MAX_KNOWN_COLUMNS = 2048;
	/** After this, a section is searched again in case the world didn't tell about a change. */
	private static final int SECTION_AGE = 6000;
	/** Nobody can say if a villager that isn't loaded still exists, so its claim ends after three days without a sign of it. */
	private static final int CLAIM_AGE = 72000;

	private static final Map<World, VillagePlaces> LOADED = new WeakHashMap<>();

	private final Map<ChunkCoordinates, Place> used = new HashMap<>();
	/** How many places of a section are in use. */
	private final Map<ChunkCoordinates, Integer> usedSections = new HashMap<>();
	private final Map<ChunkCoordinates, Integer> distances = new HashMap<>();
	private final Map<Long, Section[]> columns = new HashMap<>();
	private long searchTick;
	private int searches;

	/**
	 * The game creates it like this.
	 */
	public VillagePlaces(String name) {
		super(name);
	}

	public static VillagePlaces get(World world) {
		return LOADED.computeIfAbsent(world, key -> {
			VillagePlaces places = (VillagePlaces) world.perWorldStorage.loadData(VillagePlaces.class, NAME);
			if (places == null) {
				places = new VillagePlaces(NAME);
				world.perWorldStorage.setData(NAME, places);
			}
			return places;
		});
	}

	private static Kind getKind(Block block, int meta) {
		if (VillagerJob.byBlock(block) != null) {
			return Kind.WORK;
		} else if (block instanceof BlockBed) {
			return BlockBed.isBlockHeadOfBed(meta) ? Kind.HOME : null;
		}
		return ModBlocks.BELL.isEnabled() && block == ModBlocks.BELL.get() ? Kind.MEETING : null;
	}

	/**
	 * @return What villagers can use the block for, or null
	 */
	public static Kind getKind(World world, ChunkCoordinates pos) {
		return getKind(world.getBlock(pos.posX, pos.posY, pos.posZ), world.getBlockMetadata(pos.posX, pos.posY, pos.posZ));
	}

	private static long getColumnKey(int x, int z) {
		return x & 0xFFFFFFFFL | (long) z << 32;
	}

	/**
	 * @return The lowest section, which is below 0 if there are blocks below y = 0
	 */
	private static int getMinSection(World world) {
		return CompatBelowCore.getMinY(world) >> 4;
	}

	/**
	 * Whenever a block of the world changes.
	 */
	public static void onBlockChanged(World world, int x, int y, int z) {
		VillagePlaces places = LOADED.get(world);
		if (places == null || y < CompatBelowCore.getMinY(world) || y >= SECTION_SIZE * SECTION_SIZE) {
			return;
		}
		Section[] column = places.columns.get(getColumnKey(x >> 4, z >> 4));
		Section section = column == null ? null : column[(y >> 4) - getMinSection(world)];
		if (section != null && world.blockExists(x, y, z)) {
			ChunkCoordinates pos = new ChunkCoordinates(x, y, z);
			section.remove(pos);
			Kind kind = getKind(world, pos);
			if (kind != null) {
				section.add(kind, pos);
			}
		}
	}

	/* Finding places */

	/**
	 * @return All that are known so far, in no order. Those that are not loaded are left out.
	 */
	public List<ChunkCoordinates> find(World world, Kind kind, int x, int y, int z, int radius) {
		List<ChunkCoordinates> found = new ArrayList<>();
		int minY = Math.max(y - radius >> 4, getMinSection(world));
		int maxY = Math.min(y + radius >> 4, SECTION_SIZE - 1);
		//From the inside out, so that what is close is known first
		int columnRadius = (radius + SECTION_SIZE - 1) / SECTION_SIZE;
		for (int ring = 0; ring <= columnRadius; ring++) {
			for (int i = -ring; i <= ring; i++) {
				for (int k = -ring; k <= ring; k += Math.abs(i) == ring ? 1 : 2 * ring) {
					addFromColumn(world, kind, (x >> 4) + i, (z >> 4) + k, minY, maxY, x, y, z, radius, found);
				}
			}
		}
		return found;
	}

	private void addFromColumn(World world, Kind kind, int columnX, int columnZ, int minY, int maxY, int x, int y, int z, int radius, List<ChunkCoordinates> found) {
		if (!world.blockExists(columnX << 4, 0, columnZ << 4)) {
			return;
		}
		Section[] column = columns.get(getColumnKey(columnX, columnZ));
		if (column == null) {
			if (columns.size() >= MAX_KNOWN_COLUMNS) {
				columns.clear();
			}
			column = new Section[SECTION_SIZE - getMinSection(world)];
			columns.put(getColumnKey(columnX, columnZ), column);
		}
		for (int j = minY; j <= maxY; j++) {
			Section section = getSection(world, column, columnX, j, columnZ);
			List<ChunkCoordinates> blocks = section == null ? null : section.blocks[kind.ordinal()];
			if (blocks != null) {
				for (ChunkCoordinates pos : blocks) {
					if (pos.getDistanceSquared(x, y, z) <= radius * radius) {
						found.add(pos);
					}
				}
			}
		}
	}

	private Section getSection(World world, Section[] column, int x, int y, int z) {
		int index = y - getMinSection(world);
		Section section = column[index];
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
		Chunk chunk = world.getChunkFromChunkCoords(x, z);
		ExtendedBlockStorage storage = y < 0 ? CompatBelowCore.getDeepSection(chunk, y) : chunk.getBlockStorageArray()[y];
		section = new Section(time);
		if (storage != null && !storage.isEmpty()) {
			searches++;
			for (int i = 0; i < SECTION_SIZE * SECTION_SIZE * SECTION_SIZE; i++) {
				Kind kind = getKind(storage.getBlockByExtId(i & 15, i >> 8, i >> 4 & 15), storage.getExtBlockMetadata(i & 15, i >> 8, i >> 4 & 15));
				if (kind != null) {
					section.add(kind, new ChunkCoordinates((x << 4) + (i & 15), (y << 4) + (i >> 8), (z << 4) + (i >> 4 & 15)));
				}
			}
		}
		column[index] = section;
		return section;
	}

	/**
	 * @return The closest place that nobody works at, or null if none is known so far
	 */
	public ChunkCoordinates findFreeWork(EntityVillager villager, Predicate<VillagerJob> filter) {
		World world = villager.worldObj;
		int x = MathHelper.floor_double(villager.posX);
		int y = MathHelper.floor_double(villager.posY);
		int z = MathHelper.floor_double(villager.posZ);
		ChunkCoordinates nearest = null;
		for (ChunkCoordinates pos : find(world, Kind.WORK, x, y, z, RANGE)) {
			if ((nearest == null || pos.getDistanceSquared(x, y, z) < nearest.getDistanceSquared(x, y, z)) && hasSpace(Kind.WORK, pos, villager)) {
				VillagerJob job = VillagerJob.byBlock(world.getBlock(pos.posX, pos.posY, pos.posZ));
				if (job != null && filter.test(job)) {
					nearest = pos;
				}
			}
		}
		return nearest;
	}

	/* Who uses them */

	/**
	 * @return If the villager uses it, or could
	 */
	public boolean hasSpace(Kind kind, ChunkCoordinates pos, EntityVillager villager) {
		Place place = used.get(pos);
		if (place == null || place.kind != kind || place.users.containsKey(villager.getUniqueID())) {
			return true;
		}
		int count = place.users.size();
		if (count < kind.capacity) {
			return true;
		}
		long time = villager.worldObj.getTotalWorldTime();
		for (long lastSign : place.users.values()) {
			if (Math.abs(time - lastSign) > CLAIM_AGE) {
				count--;
			}
		}
		return count < kind.capacity;
	}

	/**
	 * Has to be called once in a while as long as the place is used.
	 *
	 * @return false if it belongs to others
	 */
	public boolean claim(Kind kind, ChunkCoordinates pos, EntityVillager villager) {
		if (!hasSpace(kind, pos, villager)) {
			return false;
		}
		long time = villager.worldObj.getTotalWorldTime();
		Place place = used.get(pos);
		if (place == null || place.kind != kind) {
			if (place != null) {
				remove(pos);
			}
			place = new Place(kind);
			put(new ChunkCoordinates(pos), place);
		} else if (place.users.size() >= kind.capacity) {
			place.users.values().removeIf(lastSign -> Math.abs(time - lastSign) > CLAIM_AGE);
		}
		place.users.put(villager.getUniqueID(), time);
		markDirty();
		return true;
	}

	public void release(ChunkCoordinates pos, EntityVillager villager) {
		Place place = used.get(pos);
		if (place != null && place.users.remove(villager.getUniqueID()) != null) {
			if (place.users.isEmpty()) {
				remove(pos);
			}
			markDirty();
		}
	}

	private static ChunkCoordinates getSectionOf(ChunkCoordinates pos) {
		return new ChunkCoordinates(pos.posX >> 4, pos.posY >> 4, pos.posZ >> 4);
	}

	private void put(ChunkCoordinates pos, Place place) {
		used.put(pos, place);
		usedSections.merge(getSectionOf(pos), 1, Integer::sum);
		distances.clear();
	}

	private void remove(ChunkCoordinates pos) {
		used.remove(pos);
		usedSections.computeIfPresent(getSectionOf(pos), (section, count) -> count > 1 ? count - 1 : null);
		distances.clear();
	}

	/**
	 * @return Where somebody works, sleeps or meets others
	 */
	public List<ChunkCoordinates> getUsed(int x, int y, int z, int range) {
		return getUsed(null, x, y, z, range);
	}

	/**
	 * @param kind null for all
	 */
	public List<ChunkCoordinates> getUsed(Kind kind, int x, int y, int z, int range) {
		if (used.isEmpty()) {
			return new ArrayList<>();
		}
		List<ChunkCoordinates> found = new ArrayList<>();
		for (Map.Entry<ChunkCoordinates, Place> entry : used.entrySet()) {
			if ((kind == null || entry.getValue().kind == kind) && entry.getKey().getDistanceSquared(x, y, z) <= (float) range * range) {
				found.add(entry.getKey());
			}
		}
		return found;
	}

	/* Villages */

	/**
	 * All in sections of 16 blocks.
	 *
	 * @return How far away the next section with a used place is, 0 if it is this one
	 */
	public int getDistanceToVillage(int x, int y, int z) {
		if (usedSections.isEmpty()) {
			return MAX_DISTANCE;
		}
		return distances.computeIfAbsent(new ChunkCoordinates(x, y, z), section -> {
			int distance = MAX_DISTANCE;
			for (ChunkCoordinates other : usedSections.keySet()) {
				distance = Math.min(distance, Math.max(Math.max(Math.abs(other.posX - x), Math.abs(other.posZ - z)), Math.abs(other.posY - y)));
			}
			return distance;
		});
	}

	/**
	 * With the position of a block.
	 */
	public boolean isVillage(int x, int y, int z) {
		return getDistanceToVillage(x >> 4, y >> 4, z >> 4) <= 1;
	}

	/**
	 * @return The section around this one that is closest to a village, or null if there is none that is closer than this one
	 */
	public ChunkCoordinates findSectionCloserToVillage(int x, int y, int z, int radius) {
		int closest = getDistanceToVillage(x, y, z);
		ChunkCoordinates found = null;
		for (int j = -radius; j <= radius; j++) {
			for (int k = -radius; k <= radius; k++) {
				for (int i = -radius; i <= radius; i++) {
					int distance = getDistanceToVillage(x + i, y + j, z + k);
					if (distance < closest) {
						closest = distance;
						found = new ChunkCoordinates(x + i, y + j, z + k);
					}
				}
			}
		}
		return found;
	}

	/* Saving */

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		used.clear();
		usedSections.clear();
		distances.clear();
		NBTTagList list = nbt.getTagList("Claims", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound claim = list.getCompoundTagAt(i);
			ChunkCoordinates pos = new ChunkCoordinates(claim.getInteger("X"), claim.getInteger("Y"), claim.getInteger("Z"));
			Kind kind = Kind.VALUES[MathHelper.clamp_int(claim.getByte("Kind"), 0, Kind.VALUES.length - 1)];
			Place place = used.get(pos);
			if (place == null) {
				place = new Place(kind);
				put(pos, place);
			}
			place.users.put(new UUID(claim.getLong("UUIDMost"), claim.getLong("UUIDLeast")), claim.getLong("Time"));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		long newest = 0;
		for (Place place : used.values()) {
			newest = Math.max(newest, Collections.max(place.users.values()));
		}
		NBTTagList list = new NBTTagList();
		List<ChunkCoordinates> unused = new ArrayList<>();
		for (Map.Entry<ChunkCoordinates, Place> entry : used.entrySet()) {
			ChunkCoordinates pos = entry.getKey();
			Place place = entry.getValue();
			for (Iterator<Map.Entry<UUID, Long>> users = place.users.entrySet().iterator(); users.hasNext(); ) {
				Map.Entry<UUID, Long> user = users.next();
				if (newest - user.getValue() > CLAIM_AGE) {
					users.remove();
					continue;
				}
				NBTTagCompound claim = new NBTTagCompound();
				claim.setInteger("X", pos.posX);
				claim.setInteger("Y", pos.posY);
				claim.setInteger("Z", pos.posZ);
				claim.setByte("Kind", (byte) place.kind.ordinal());
				claim.setLong("UUIDMost", user.getKey().getMostSignificantBits());
				claim.setLong("UUIDLeast", user.getKey().getLeastSignificantBits());
				claim.setLong("Time", user.getValue());
				list.appendTag(claim);
			}
			if (place.users.isEmpty()) {
				unused.add(pos);
			}
		}
		unused.forEach(this::remove);
		nbt.setTag("Claims", list);
	}

	@SuppressWarnings("unchecked")
	private static final class Section {

		private final List<ChunkCoordinates>[] blocks = new List[Kind.VALUES.length];
		private final long time;

		private Section(long time) {
			this.time = time;
		}

		private void add(Kind kind, ChunkCoordinates pos) {
			if (blocks[kind.ordinal()] == null) {
				blocks[kind.ordinal()] = new ArrayList<>();
			}
			blocks[kind.ordinal()].add(pos);
		}

		private void remove(ChunkCoordinates pos) {
			for (List<ChunkCoordinates> list : blocks) {
				if (list != null) {
					list.remove(pos);
				}
			}
		}
	}

	private static final class Place {

		private final Kind kind;
		/** The last time that there was a sign of them. */
		private final Map<UUID, Long> users = new HashMap<>(2);

		private Place(Kind kind) {
			this.kind = kind;
		}
	}
}
