package ganymedes01.etfuturum.world;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import net.minecraftforge.event.world.WorldEvent;

import java.util.List;

/**
 * Follows what the spawner of the game is doing, only by the events, because other mods like Hodgepodge replace it. It handles one place after the
 * other.
 */
public abstract class SpawnGroups {

	/** The spawner tries this many groups at a place. They have the same height, and are hardly ever further away from each other than this. */
	private static final int GROUPS = 3;
	private static final int MAX_GROUP_DISTANCE = 24;

	private World world;
	private int tick;
	private int startX, startY, startZ;
	private int groups;
	/** How many mobs the groups of this place have. */
	private int spawned;
	private boolean isPlaceFull;

	/* The current group. */
	protected EnumCreatureType type;
	protected List<SpawnListEntry> list;
	private int groupX, groupZ;
	/** Unknown until the first mob is there. */
	private int size;
	private int attempts;

	/**
	 * @param event The spawner calls it for each group, before it chooses a mob
	 */
	protected void startGroup(WorldEvent.PotentialSpawns event) {
		if (!isCurrent(event.world, event.y) || type != event.type || groups >= GROUPS || Math.abs(event.x - startX) > MAX_GROUP_DISTANCE || Math.abs(event.z - startZ) > MAX_GROUP_DISTANCE) {
			world = event.world;
			tick = getTick();
			startX = event.x;
			startY = event.y;
			startZ = event.z;
			groups = 0;
			spawned = 0;
			isPlaceFull = false;
		}
		groups++;
		groupX = event.x;
		groupZ = event.z;
		type = event.type;
		list = event.list;
		size = -1;
		attempts = 0;
	}

	/**
	 * Not the time of the world, because nothing guarantees that it goes on.
	 */
	public static int getTick() {
		return MinecraftServer.getServer().getTickCounter();
	}

	protected boolean isCurrent(World newWorld, int y) {
		return list != null && world == newWorld && tick == getTick() && startY == y;
	}

	/**
	 * In 1.7.10, groups ignore the size in the list, and the limit counts groups instead of mobs.
	 */
	protected boolean hasRoom(EntityLiving mob) {
		if (size < 0) {
			size = Integer.MAX_VALUE;
			for (SpawnListEntry entry : list) {
				if (entry.entityClass == mob.getClass()) {
					size = entry.minGroupCount + mob.worldObj.rand.nextInt(Math.max(0, entry.maxGroupCount - entry.minGroupCount) + 1);
					break;
				}
			}
		}
		return !isPlaceFull && ++attempts <= size;
	}

	/**
	 * In 1.7.10, only the place where a group starts matters. Its mobs can't leave the biomes or the structure where they are in the list. Those that
	 * another mod only added for this group can go anywhere.
	 */
	protected boolean belongsHere(EntityLiving mob, int x, int y, int z) {
		return isListed(mob, getList(x, y, z)) || !isListed(mob, getList(groupX, y, groupZ));
	}

	@SuppressWarnings("unchecked")
	protected List<SpawnListEntry> getList(int x, int y, int z) {
		return world.getChunkProvider().getPossibleCreatures(type, x, y, z);
	}

	private static boolean isListed(EntityLiving mob, List<SpawnListEntry> list) {
		if (list != null) {
			for (SpawnListEntry entry : list) {
				if (entry.entityClass == mob.getClass()) {
					return true;
				}
			}
		}
		return false;
	}

	protected void countSpawned(EntityLiving mob) {
		if (++spawned >= mob.getMaxSpawnedInChunk()) {
			isPlaceFull = true;
		}
	}

	/**
	 * @return If it was the world of the last group
	 */
	protected boolean forget(World oldWorld) {
		if (world != oldWorld) {
			return false;
		}
		world = null;
		list = null;
		return true;
	}
}
