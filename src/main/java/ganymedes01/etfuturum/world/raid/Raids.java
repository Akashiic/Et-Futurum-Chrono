package ganymedes01.etfuturum.world.raid;

import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import ganymedes01.etfuturum.gamerule.DoRaids;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.WeakHashMap;

/**
 * The raids of a world.
 */
public class Raids extends WorldSavedData {

	private static final String NAME = Reference.MOD_ID + "_raids";
	private static final int RAID_RANGE = 96;
	private static final int CENTER_RANGE = 64;
	/** How close to a place where a villager works still is in the village. */
	private static final int WORK_RANGE = 24;
	private static final int SAVE_INTERVAL = 200;

	private static final Map<World, Raids> LOADED = new WeakHashMap<>();

	private final Map<Integer, Raid> raids = new TreeMap<>();
	private int lastId;
	private int ticks;

	/**
	 * The game creates it like this.
	 */
	public Raids(String name) {
		super(name);
	}

	public static Raids get(World world) {
		Raids data = LOADED.get(world);
		if (data == null) {
			data = (Raids) world.perWorldStorage.loadData(Raids.class, NAME);
			if (data == null) {
				data = new Raids(NAME);
				world.perWorldStorage.setData(NAME, data);
			}
			LOADED.put(world, data);
		}
		return data;
	}

	public void tick(World world) {
		if (raids.isEmpty()) {
			return;
		}
		boolean isAllowed = DoRaids.isEnabled(world);
		for (Iterator<Raid> iterator = raids.values().iterator(); iterator.hasNext(); ) {
			Raid raid = iterator.next();
			if (isAllowed) {
				raid.tick(world);
			} else {
				raid.stop();
			}
			if (raid.isStopped()) {
				iterator.remove();
				markDirty();
			}
		}
		if (++ticks % SAVE_INTERVAL == 0) {
			markDirty();
		}
	}

	/**
	 * @return The closest one, or null
	 */
	public Raid getRaidAt(double x, double y, double z) {
		Raid closest = null;
		double closestDistance = RAID_RANGE * RAID_RANGE;
		for (Raid raid : raids.values()) {
			double distance = raid.getDistanceSq(x, y, z);
			if (raid.isActive() && distance < closestDistance) {
				closest = raid;
				closestDistance = distance;
			}
		}
		return closest;
	}

	/**
	 * @return The one where that entity is, or null
	 */
	public static Raid getRaidOf(Entity entity) {
		return ConfigMechanics.enableRaids && !entity.worldObj.isRemote ? get(entity.worldObj).getRaidAt(entity.posX, entity.posY, entity.posZ) : null;
	}

	Raid byId(int id) {
		return raids.get(id);
	}

	/**
	 * Starts a raid, or makes the one that is there worse.
	 *
	 * @param omenLevel From 1 on
	 * @return null if there can't be one
	 */
	public Raid start(World world, int x, int y, int z, int omenLevel) {
		if (!canStart(world)) {
			return null;
		}
		ChunkCoordinates center = findCenter(world, x, y, z);
		Raid raid = getRaidAt(center.posX, center.posY, center.posZ);
		if (raid == null) {
			raid = new Raid(++lastId, center, Raid.getWaves(world.difficultySetting));
			raids.put(raid.getId(), raid);
		}
		raid.addOmen(omenLevel);
		markDirty();
		return raid;
	}

	static boolean canStart(World world) {
		return !world.provider.isHellWorld && DoRaids.isEnabled(world) && Raid.getWaves(world.difficultySetting) > 0 && RaiderType.isAnyEnabled();
	}

	private static ChunkCoordinates findCenter(World world, int x, int y, int z) {
		long totalX = 0;
		long totalY = 0;
		long totalZ = 0;
		List<ChunkCoordinates> sites = VillagePlaces.get(world).getUsed(x, y, z, CENTER_RANGE);
		for (ChunkCoordinates site : sites) {
			totalX += site.posX;
			totalY += site.posY;
			totalZ += site.posZ;
		}
		int count = sites.size();
		if (count > 0) {
			return new ChunkCoordinates(MathHelper.floor_double((double) totalX / count), MathHelper.floor_double((double) totalY / count), MathHelper.floor_double((double) totalZ / count));
		}
		Village village = findVillage(world, x, y, z, 0);
		return village == null ? new ChunkCoordinates(x, y, z) : new ChunkCoordinates(village.getCenter());
	}

	/**
	 * @return If someone lives or works there, or if it is what this version thinks is a village
	 */
	public static boolean isVillage(World world, int x, int y, int z) {
		VillagePlaces places = VillagePlaces.get(world);
		return (ConfigMechanics.enableVillagerRoutine ? places.isVillage(x, y, z) : !places.getUsed(x, y, z, WORK_RANGE).isEmpty()) || findVillage(world, x, y, z, 0) != null;
	}

	private static Village findVillage(World world, int x, int y, int z, int range) {
		Village village = world.villageCollectionObj.findNearestVillage(x, y, z, range);
		return village == null || village.getNumVillagers() <= 0 ? null : village;
	}

	/**
	 * @return Where the rest of the village is, or null
	 */
	static ChunkCoordinates findNearbyVillage(World world, ChunkCoordinates center, int range) {
		ChunkCoordinates closest = null;
		for (ChunkCoordinates site : VillagePlaces.get(world).getUsed(center.posX, center.posY, center.posZ, range)) {
			if (closest == null || site.getDistanceSquaredToChunkCoordinates(center) < closest.getDistanceSquaredToChunkCoordinates(center)) {
				closest = site;
			}
		}
		if (closest != null) {
			return new ChunkCoordinates(closest);
		}
		Village village = findVillage(world, center.posX, center.posY, center.posZ, range);
		return village == null ? null : new ChunkCoordinates(village.getCenter());
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		raids.clear();
		lastId = nbt.getInteger("LastId");
		NBTTagList list = nbt.getTagList("Raids", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			Raid raid = new Raid(list.getCompoundTagAt(i));
			raids.put(raid.getId(), raid);
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		nbt.setInteger("LastId", lastId);
		NBTTagList list = new NBTTagList();
		for (Raid raid : raids.values()) {
			list.appendTag(raid.save());
		}
		nbt.setTag("Raids", list);
	}
}
