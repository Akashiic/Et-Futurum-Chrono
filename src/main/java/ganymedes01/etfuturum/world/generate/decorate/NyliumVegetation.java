package ganymedes01.etfuturum.world.generate.decorate;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.core.utils.WoodVariant;
import net.minecraft.block.Block;
import net.minecraft.block.BlockNetherrack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

/**
 * What bone meal grows on nylium.
 */
public final class NyliumVegetation {

	private static final int TRIES = 9;
	private static final int VINES_SPREAD = 3;
	private static final int VINES_MAX_FALL = 32;

	private NyliumVegetation() {
	}

	/**
	 * @param y The height of the plants, one block above the nylium
	 */
	public static void grow(World world, Random rand, int x, int y, int z, boolean crimson) {
		for (int i = 0; i < TRIES; i++) {
			placeForestPlant(world, rand, x + getOffset(rand), y, z + getOffset(rand), crimson);
		}
		if (crimson) {
			return;
		}
		for (int i = 0; i < TRIES; i++) {
			place(world, x + getOffset(rand), y, z + getOffset(rand), ModBlocks.NETHER_SPROUTS, 0);
		}
		if (rand.nextInt(8) == 0) {
			placeTwistingVines(world, rand, x, y, z);
		}
	}

	private static int getOffset(Random rand) {
		return rand.nextInt(3) + rand.nextInt(3) - 2;
	}

	private static void placeForestPlant(World world, Random rand, int x, int y, int z, boolean crimson) {
		ModBlocks plant;
		boolean crimsonPlant;
		if (crimson) {
			int number = rand.nextInt(99);
			plant = number < 87 ? ModBlocks.NETHER_ROOTS : ModBlocks.NETHER_FUNGUS;
			crimsonPlant = number < 98 || !WoodVariant.WARPED.isEnabled();
		} else {
			int number = rand.nextInt(100);
			plant = number < 86 ? ModBlocks.NETHER_ROOTS : ModBlocks.NETHER_FUNGUS;
			crimsonPlant = (number == 85 || number == 99) && WoodVariant.CRIMSON.isEnabled();
		}
		place(world, x, y, z, plant, crimsonPlant ? 0 : 1);
	}

	private static void place(World world, int x, int y, int z, ModBlocks plant, int meta) {
		Block block = plant.get();
		if (plant.isEnabled() && world.isAirBlock(x, y, z) && block.canBlockStay(world, x, y, z)) {
			world.setBlock(x, y, z, block, meta, 3);
		}
	}

	private static void placeTwistingVines(World world, Random rand, int x, int y, int z) {
		if (!ModBlocks.TWISTING_VINES.isEnabled() || !canVinesGrowAt(world, x, y, z)) {
			return;
		}
		for (int i = 0; i < TRIES; i++) {
			int vineX = x + MathHelper.getRandomIntegerInRange(rand, -VINES_SPREAD, VINES_SPREAD);
			int vineY = y + MathHelper.getRandomIntegerInRange(rand, -1, 1);
			int vineZ = z + MathHelper.getRandomIntegerInRange(rand, -VINES_SPREAD, VINES_SPREAD);
			for (int fall = 0; fall < VINES_MAX_FALL && world.isAirBlock(vineX, vineY - 1, vineZ); fall++) {
				vineY--;
			}
			if (canVinesGrowAt(world, vineX, vineY, vineZ)) {
				WorldGenTwistingVines.placeTwistingVinesColumn(world, rand, vineX, vineY, vineZ, getVinesLength(rand), 17, 25);
			}
		}
	}

	/**
	 * @return How many blocks there are besides the tip
	 */
	private static int getVinesLength(Random rand) {
		int number = rand.nextInt(15);
		if (number < 10) {
			return rand.nextInt(2);
		}
		return number < 12 ? 1 + rand.nextInt(3) : 0;
	}

	private static boolean canVinesGrowAt(World world, int x, int y, int z) {
		if (!world.isAirBlock(x, y, z)) {
			return false;
		}
		Block ground = world.getBlock(x, y - 1, z);
		return ground instanceof BlockNetherrack
				|| (ground == ModBlocks.NYLIUM.get() || ground == ModBlocks.NETHER_WART.get()) && world.getBlockMetadata(x, y - 1, z) == 1;
	}
}
