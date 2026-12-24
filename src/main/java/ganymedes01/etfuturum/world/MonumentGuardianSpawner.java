package ganymedes01.etfuturum.world;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.EntityElderGuardian;
import ganymedes01.etfuturum.entities.EntityGuardian;
import ganymedes01.etfuturum.entities.WaterSpawner;
import ganymedes01.etfuturum.world.structure.OceanMonument;
import ganymedes01.etfuturum.world.structure.OceanMonumentData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.WorldServer;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Spawns guardians in the water of ocean monuments near players.
 */
public final class MonumentGuardianSpawner {

	private static final int INTERVAL = 20;
	private static final int TRIES = 4;
	private static final int MAX_GUARDIANS = 20;
	private static final int MIN_GROUP = 2;
	private static final int MAX_GROUP = 4;
	/** Farther away they would disappear at once. */
	private static final double MAX_DISTANCE = 128;
	/** Guardians that left the building a bit still count. */
	private static final double COUNT_MARGIN = 16;

	private MonumentGuardianSpawner() {
	}

	/**
	 * Has to be called once in each tick of the world.
	 */
	public static void tick(WorldServer world) {
		if (world.getTotalWorldTime() % INTERVAL != 0 || world.playerEntities.isEmpty() || !world.spawnHostileMobs || world.difficultySetting == EnumDifficulty.PEACEFUL
				|| !world.getGameRules().getGameRuleBooleanValue("doMobSpawning")) {
			return;
		}
		spawn(world);
	}

	/**
	 * @return How many guardians have spawned
	 */
	public static int spawn(WorldServer world) {
		if (!ConfigEntities.enableGuardians || !ModBlocks.PRISMARINE_BLOCK.isEnabled() || world.provider instanceof WorldProviderEnd || world.provider instanceof WorldProviderHell) {
			return 0;
		}
		int spawned = 0;
		OceanMonumentData data = OceanMonumentData.get(world);
		for (ChunkCoordIntPair cell : getCells(world)) {
			BlockPos origin = data.getOrigin(world, cell.chunkXPos, cell.chunkZPos);
			if (origin != null) {
				spawned += spawn(world, origin);
			}
		}
		return spawned;
	}

	private static Set<ChunkCoordIntPair> getCells(WorldServer world) {
		Set<ChunkCoordIntPair> cells = new LinkedHashSet<>();
		int range = (int) MAX_DISTANCE >> 4;
		for (EntityPlayer player : (List<EntityPlayer>) world.playerEntities) {
			int chunkX = MathHelper.floor_double(player.posX) >> 4;
			int chunkZ = MathHelper.floor_double(player.posZ) >> 4;
			// The chunk of a monument is the one with its lowest corner
			for (int cellX = OceanMonument.getCell(chunkX - range - OceanMonument.CHUNKS); cellX <= OceanMonument.getCell(chunkX + range); cellX++) {
				for (int cellZ = OceanMonument.getCell(chunkZ - range - OceanMonument.CHUNKS); cellZ <= OceanMonument.getCell(chunkZ + range); cellZ++) {
					cells.add(new ChunkCoordIntPair(cellX, cellZ));
				}
			}
		}
		return cells;
	}

	private static int spawn(WorldServer world, BlockPos origin) {
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(origin.getX(), origin.getY(), origin.getZ(), origin.getX() + OceanMonument.WIDTH, origin.getY() + OceanMonument.HEIGHT,
				origin.getZ() + OceanMonument.WIDTH);
		int free = MAX_GUARDIANS;
		for (EntityGuardian guardian : (List<EntityGuardian>) world.getEntitiesWithinAABB(EntityGuardian.class, box.expand(COUNT_MARGIN, COUNT_MARGIN, COUNT_MARGIN))) {
			if (!(guardian instanceof EntityElderGuardian)) {
				free--;
			}
		}
		int spawned = 0;
		for (int i = 0; i < TRIES && spawned < free; i++) {
			int x = origin.getX() + world.rand.nextInt(OceanMonument.WIDTH);
			int y = origin.getY() + world.rand.nextInt(OceanMonument.HEIGHT);
			int z = origin.getZ() + world.rand.nextInt(OceanMonument.WIDTH);
			spawned += WaterSpawner.spawnGroup(world, EntityGuardian::new, MIN_GROUP, Math.min(MAX_GROUP, Math.max(free - spawned, MIN_GROUP)), x, y, z,
					(w, groupX, groupY, groupZ) -> isInside(origin, groupX, groupZ) && isNearPlayer(w, groupX, groupY, groupZ));
		}
		return spawned;
	}

	private static boolean isInside(BlockPos origin, int x, int z) {
		return x >= origin.getX() && x < origin.getX() + OceanMonument.WIDTH && z >= origin.getZ() && z < origin.getZ() + OceanMonument.WIDTH;
	}

	private static boolean isNearPlayer(World world, int x, int y, int z) {
		return world.getClosestPlayer(x + 0.5D, y, z + 0.5D, MAX_DISTANCE) != null;
	}
}
