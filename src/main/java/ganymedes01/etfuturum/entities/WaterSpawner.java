package ganymedes01.etfuturum.entities;

import com.github.bsideup.jabel.Desugar;
import cpw.mods.fml.common.eventhandler.Event.Result;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Spawns mobs that live in water and have a limit of their own, like in newer versions. The spawner of 1.7.10 needs water that is two blocks deep,
 * counts everything that swims together, and never looks below y = 0, where Below Core can have caves.
 */
public final class WaterSpawner {

	private static final int INTERVAL = 20;
	private static final int CHUNK_RADIUS = 7;
	private static final int CHUNKS_PER_LIMIT = 256;
	private static final int SPREAD = 6;
	private static final int GROUP_TRIES = 4;
	private static final int MAX_DROP = 16;
	private static final double MIN_DISTANCE = 24;

	private static final List<Entry> ENTRIES = new ArrayList<>();

	private WaterSpawner() {
	}

	/**
	 * @param limit    How many of them there can be around one player
	 * @param lowest   The lowest height, from the bottom of the world if it is lower than 0
	 * @param highest  The highest one
	 * @param onGround If they only spawn at the bottom of the water
	 */
	public static void register(Class<? extends EntityLiving> type, Function<WorldServer, EntityLiving> factory, int limit, int minGroup, int maxGroup, int lowest, int highest,
			boolean onGround, Predicate<BiomeGenBase> biomes) {
		register(type, factory, limit, minGroup, maxGroup, lowest, highest, onGround, biomes, (world, x, y, z) -> true);
	}

	/**
	 * @param condition For what only counts when they spawn on their own and not from a mob spawner, which also asks getCanSpawnHere
	 */
	public static void register(Class<? extends EntityLiving> type, Function<WorldServer, EntityLiving> factory, int limit, int minGroup, int maxGroup, int lowest, int highest,
			boolean onGround, Predicate<BiomeGenBase> biomes, Condition condition) {
		ENTRIES.add(new Entry(type, factory, limit, minGroup, maxGroup, lowest, highest, onGround, biomes, condition));
	}

	/**
	 * Has to be called once in each tick of the world.
	 */
	public static void tick(WorldServer world) {
		if (ENTRIES.isEmpty() || !world.provider.isSurfaceWorld() || world.playerEntities.isEmpty() || world.getTotalWorldTime() % INTERVAL != 0
				|| !world.getGameRules().getGameRuleBooleanValue("doMobSpawning")) {
			return;
		}
		spawn(world);
	}

	/**
	 * @return How many mobs have spawned
	 */
	public static int spawn(WorldServer world) {
		Set<ChunkCoordIntPair> chunks = getChunks(world);
		int[] free = new int[ENTRIES.size()];
		for (int i = 0; i < free.length; i++) {
			free[i] = isAllowed(world, ENTRIES.get(i).type) ? Math.max(1, ENTRIES.get(i).limit * chunks.size() / CHUNKS_PER_LIMIT) : 0;
		}
		for (Entity entity : (List<Entity>) world.loadedEntityList) {
			for (int i = 0; i < free.length; i++) {
				if (ENTRIES.get(i).type.isInstance(entity) && !((EntityLiving) entity).isNoDespawnRequired()) {
					free[i]--;
				}
			}
		}
		int spawned = 0;
		for (int i = 0; i < free.length; i++) {
			if (free[i] > 0) {
				spawned += spawn(world, chunks, ENTRIES.get(i), free[i]);
			}
		}
		return spawned;
	}

	private static boolean isAllowed(WorldServer world, Class<? extends EntityLiving> type) {
		if (IMob.class.isAssignableFrom(type)) {
			return world.spawnHostileMobs && world.difficultySetting != EnumDifficulty.PEACEFUL;
		}
		return world.func_73046_m().getCanSpawnAnimals();
	}

	private static Set<ChunkCoordIntPair> getChunks(WorldServer world) {
		Set<ChunkCoordIntPair> chunks = new LinkedHashSet<>();
		for (EntityPlayer player : (List<EntityPlayer>) world.playerEntities) {
			int chunkX = MathHelper.floor_double(player.posX) >> 4;
			int chunkZ = MathHelper.floor_double(player.posZ) >> 4;
			for (int x = -CHUNK_RADIUS; x <= CHUNK_RADIUS; x++) {
				for (int z = -CHUNK_RADIUS; z <= CHUNK_RADIUS; z++) {
					chunks.add(new ChunkCoordIntPair(chunkX + x, chunkZ + z));
				}
			}
		}
		return chunks;
	}

	private static int spawn(WorldServer world, Set<ChunkCoordIntPair> chunks, Entry entry, int free) {
		int bottom = entry.lowest > 0 ? entry.lowest : CompatBelowCore.getMinY(world) + 1;
		int spawned = 0;
		// Not always the same chunks first, or all of them would be near one player
		int skipped = world.rand.nextInt(chunks.size());
		for (int pass = 0; pass < 2; pass++) {
			int index = 0;
			for (ChunkCoordIntPair chunk : chunks) {
				if (index++ < skipped == (pass == 0)) {
					continue;
				}
				if (spawned >= free) {
					return spawned;
				}
				if (!world.getChunkProvider().chunkExists(chunk.chunkXPos, chunk.chunkZPos)) {
					continue;
				}
				int x = (chunk.chunkXPos << 4) + world.rand.nextInt(16);
				int z = (chunk.chunkZPos << 4) + world.rand.nextInt(16);
				int y = findWater(world, x, MathHelper.getRandomIntegerInRange(world.rand, bottom, entry.highest), z, bottom);
				if (y >= bottom && entry.biomes.test(world.getBiomeGenForCoords(x, z))) {
					spawned += spawnGroup(world, entry, x, y, z);
				}
			}
		}
		return spawned;
	}

	/**
	 * Most positions are in stone or air. From the air it goes down to find the pools of caves more often.
	 */
	private static int findWater(WorldServer world, int x, int y, int z, int bottom) {
		for (int i = 0; i <= MAX_DROP && y >= bottom; i++, y--) {
			Material material = world.getBlock(x, y, z).getMaterial();
			if (material == Material.water) {
				return y;
			} else if (material != Material.air) {
				break;
			}
		}
		return bottom - 1;
	}

	private static int spawnGroup(WorldServer world, Entry entry, int startX, int startY, int startZ) {
		int size = MathHelper.getRandomIntegerInRange(world.rand, entry.minGroup, entry.maxGroup);
		int spawned = 0;
		int x = startX;
		int y = startY;
		int z = startZ;
		IEntityLivingData data = null;
		for (int i = 0; i < size * GROUP_TRIES && spawned < size; i++) {
			if (i > 0) {
				x = startX + world.rand.nextInt(SPREAD) - world.rand.nextInt(SPREAD);
				z = startZ + world.rand.nextInt(SPREAD) - world.rand.nextInt(SPREAD);
			}
			if (!world.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
				continue;
			}
			if (entry.onGround) {
				y = findGround(world, x, startY, z);
			}
			if (!isOpenWater(world, x, y, z) || isTooClose(world, x, y, z) || !entry.condition.test(world, x, y, z)) {
				continue;
			}
			EntityLiving entity = entry.factory.apply(world);
			entity.setLocationAndAngles(x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360, 0);
			Result result = ForgeEventFactory.canEntitySpawn(entity, world, x + 0.5F, y, z + 0.5F);
			if ((result == Result.ALLOW || result == Result.DEFAULT && entity.getCanSpawnHere()) && world.spawnEntityInWorld(entity)) {
				spawned++;
				if (!ForgeEventFactory.doSpecialSpawn(entity, world, x + 0.5F, y, z + 0.5F)) {
					data = entity.onSpawnWithEgg(data);
				}
			}
		}
		return spawned;
	}

	/**
	 * Spawns a group of mobs around that place, for others that have a limit of their own.
	 *
	 * @return How many mobs have spawned
	 */
	public static int spawnGroup(WorldServer world, Function<WorldServer, EntityLiving> factory, int minGroup, int maxGroup, int x, int y, int z, Condition condition) {
		return spawnGroup(world, new Entry(null, factory, maxGroup, minGroup, maxGroup, 0, 0, false, null, condition), x, y, z);
	}

	private static int findGround(WorldServer world, int x, int y, int z) {
		for (int i = 0; i < MAX_DROP && world.getBlock(x, y - 1, z).getMaterial() == Material.water; i++) {
			y--;
		}
		return y;
	}

	private static boolean isOpenWater(WorldServer world, int x, int y, int z) {
		Block above = world.getBlock(x, y + 1, z);
		return world.getBlock(x, y, z).getMaterial() == Material.water && !above.isNormalCube();
	}

	private static boolean isTooClose(WorldServer world, int x, int y, int z) {
		ChunkCoordinates spawn = world.getSpawnPoint();
		return spawn.getDistanceSquared(x, y, z) < MIN_DISTANCE * MIN_DISTANCE || world.getClosestPlayer(x + 0.5D, y, z + 0.5D, MIN_DISTANCE) != null;
	}

	@Desugar
	private record Entry(Class<? extends EntityLiving> type, Function<WorldServer, EntityLiving> factory, int limit, int minGroup, int maxGroup, int lowest, int highest,
			boolean onGround, Predicate<BiomeGenBase> biomes, Condition condition) {
	}

	@FunctionalInterface
	public interface Condition {
		boolean test(World world, int x, int y, int z);
	}
}
