package ganymedes01.etfuturum.client.sound;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockDryGrass;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.Facing;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Sounds that blocks make on their own, depending on what is around them.
 */
public class AmbientBlockSounds {

	private static final int SAND_CHANCE = 2100;
	private static final int DEAD_BUSH_CHANCE = 130;
	private static final int DEAD_BUSH_BADLANDS_CHANCE = 3;
	private static final int ICE_CHANCE = 10000;
	private static final int LEAVES_CHANCE = 300;

	private static final int DISTANCE = 8;
	private static final int SAND_HEIGHT_DIFFERENCE = 5;
	private static final int SAND_COLUMNS_NEEDED = 3;

	/**
	 * For the vanilla blocks.
	 */
	public static void randomDisplayTick(Block block, World world, int x, int y, int z, Random random) {
		if (block == Blocks.sand) {
			if (random.nextInt(SAND_CHANCE) == 0 && world.isAirBlock(x, y + 1, z) && isInDesert(world, x, y, z)) {
				play(world, x, y, z, "sand.idle");
			}
		} else if (block == Blocks.deadbush) {
			if (random.nextInt(DEAD_BUSH_CHANCE) == 0 && BlockDryGrass.isOnDryGround(world, x, y, z)
					&& (!isBadlandsGround(world, x, y - 1, z) || random.nextInt(DEAD_BUSH_BADLANDS_CHANCE) == 0)) {
				play(world, x, y, z, "deadbush.idle");
			}
		} else if (block == Blocks.ice) {
			if (random.nextInt(ICE_CHANCE) == 0 && isFrozenLake(world, x, y, z)) {
				play(world, x, y, z, "ice.ambient");
			}
		}
	}

	/**
	 * Leaves that have a log on one side, and the same leaves on the others.
	 */
	public static void playPoplarLeaves(Block block, World world, int x, int y, int z, Random random) {
		if (!ConfigSounds.blockAmbience || random.nextInt(LEAVES_CHANCE) != 0) {
			return;
		}
		int logs = 0;
		int leaves = 0;
		int type = world.getBlockMetadata(x, y, z) & 3;
		for (int side = 2; side < 6; side++) {
			int sideX = x + Facing.offsetsXForSide[side];
			int sideZ = z + Facing.offsetsZForSide[side];
			Block other = world.getBlock(sideX, y, sideZ);
			if (other == block && (world.getBlockMetadata(sideX, y, sideZ) & 3) == type) {
				leaves++;
			} else if (other == ModBlocks.POPLAR_LOG.get()) {
				logs++;
			}
		}
		if (logs == 1 && leaves == 3) {
			play(world, x, y, z, "poplar_leaves.ambient");
		}
	}

	private static void play(World world, int x, int y, int z, String sound) {
		world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block." + sound, 1.0F, 1.0F, false);
	}

	private static boolean isBadlandsGround(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block == Blocks.sand && world.getBlockMetadata(x, y, z) == 1 || block == Blocks.hardened_clay || block == Blocks.stained_hardened_clay;
	}

	private static boolean isInDesert(World world, int x, int y, int z) {
		int columns = 0;
		for (int side = 2; side < 6; side++) {
			if (hasSandSurface(world, x + Facing.offsetsXForSide[side] * DISTANCE, y, z + Facing.offsetsZForSide[side] * DISTANCE) && ++columns >= SAND_COLUMNS_NEEDED) {
				return true;
			}
		}
		return false;
	}

	private static boolean hasSandSurface(World world, int x, int y, int z) {
		boolean airAbove = world.isAirBlock(x, y + SAND_HEIGHT_DIFFERENCE + 1, z);
		for (int i = y + SAND_HEIGHT_DIFFERENCE; i >= y - SAND_HEIGHT_DIFFERENCE; i--) {
			if (airAbove && world.getBlock(x, i, z) == Blocks.sand) {
				return true;
			}
			airAbove = world.isAirBlock(x, i, z);
		}
		return false;
	}

	private static boolean isFrozenLake(World world, int x, int y, int z) {
		if (world.getBlock(x, y - 1, z).getMaterial() != Material.water || !world.isAirBlock(x, y + 1, z)) {
			return false;
		}
		for (int side = 2; side < 6; side++) {
			for (int i = 1; i <= DISTANCE; i++) {
				if (world.getBlock(x + Facing.offsetsXForSide[side] * i, y, z + Facing.offsetsZForSide[side] * i) != Blocks.ice) {
					return false;
				}
			}
		}
		return true;
	}
}
