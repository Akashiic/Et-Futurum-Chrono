package ganymedes01.etfuturum.world;

import ganymedes01.etfuturum.entities.villager.VillagePlaces;
import net.minecraft.block.Block;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.util.FakePlayer;

import java.util.Random;

/**
 * Once in ten nights, zombies attack the village where a player is at midnight.
 */
public class ZombieSiege {

	private static final int DAY = 24000;
	private static final int MIDNIGHT = 18000;
	private static final int RARITY = 10;
	private static final int ZOMBIES = 20;
	private static final int SPAWN_INTERVAL = 2;
	private static final int DISTANCE = 32;
	private static final int ATTEMPTS = 10;
	private static final int SPREAD = 8;
	private static final int DARKNESS = 7;

	private boolean isTonight;
	private boolean hasStarted;
	private int zombiesLeft;
	private int timeToSpawn;
	private ChunkCoordinates place;

	public void tick(World world) {
		if (world.isDaytime() || world.difficultySetting == EnumDifficulty.PEACEFUL || !world.getGameRules().getGameRuleBooleanValue("doMobSpawning")) {
			isTonight = false;
			hasStarted = false;
			return;
		}
		if (world.getWorldTime() % DAY == MIDNIGHT) {
			isTonight = world.rand.nextInt(RARITY) == 0;
		}
		if (!isTonight) {
			return;
		}
		if (!hasStarted) {
			hasStarted = start(world);
		} else if (timeToSpawn > 0) {
			timeToSpawn--;
		} else {
			timeToSpawn = SPAWN_INTERVAL;
			if (zombiesLeft > 0) {
				zombiesLeft--;
				spawn(world);
			} else {
				isTonight = false;
			}
		}
	}

	private static boolean isVillage(World world, int x, int y, int z) {
		return VillagePlaces.get(world).isVillage(x, y, z);
	}

	private boolean start(World world) {
		zombiesLeft = 0;
		for (Object entity : world.playerEntities) {
			EntityPlayer player = (EntityPlayer) entity;
			int x = MathHelper.floor_double(player.posX);
			int y = MathHelper.floor_double(player.boundingBox.minY);
			int z = MathHelper.floor_double(player.posZ);
			if (player instanceof FakePlayer || !isVillage(world, x, y, z) || BiomeDictionary.isBiomeOfType(world.getBiomeGenForCoords(x, z), BiomeDictionary.Type.MUSHROOM)) {
				continue;
			}
			for (int i = 0; i < ATTEMPTS; i++) {
				float angle = world.rand.nextFloat() * (float) Math.PI * 2;
				place = new ChunkCoordinates(x + MathHelper.floor_float(MathHelper.cos(angle) * DISTANCE), y, z + MathHelper.floor_float(MathHelper.sin(angle) * DISTANCE));
				if (findPlace(world) != null) {
					timeToSpawn = 0;
					zombiesLeft = ZOMBIES;
					break;
				}
			}
			return true;
		}
		return false;
	}

	private ChunkCoordinates findPlace(World world) {
		Random random = world.rand;
		for (int i = 0; i < ATTEMPTS; i++) {
			int x = place.posX + random.nextInt(2 * SPREAD) - SPREAD;
			int z = place.posZ + random.nextInt(2 * SPREAD) - SPREAD;
			if (!world.blockExists(x, 0, z)) {
				continue;
			}
			int y = world.getTopSolidOrLiquidBlock(x, z);
			if (y > 0 && isVillage(world, x, y, z) && isDark(world, x, y, z) && canStandAt(world, x, y, z)) {
				return new ChunkCoordinates(x, y, z);
			}
		}
		return null;
	}

	private static boolean isDark(World world, int x, int y, int z) {
		return world.getSavedLightValue(EnumSkyBlock.Sky, x, y, z) <= world.rand.nextInt(32) && world.getBlockLightValue(x, y, z) <= world.rand.nextInt(DARKNESS + 1);
	}

	private static boolean canStandAt(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) && !block.isNormalCube() && !block.getMaterial().isLiquid() && !world.getBlock(x, y + 1, z).isNormalCube();
	}

	private void spawn(World world) {
		ChunkCoordinates pos = findPlace(world);
		if (pos != null) {
			EntityZombie zombie = new EntityZombie(world);
			zombie.setLocationAndAngles(pos.posX + 0.5D, pos.posY, pos.posZ + 0.5D, world.rand.nextFloat() * 360, 0);
			zombie.onSpawnWithEgg(null);
			world.spawnEntityInWorld(zombie);
		}
	}
}
