package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.compat.CompatWater;
import net.minecraft.block.Block;
import net.minecraft.world.World;

/**
 * What all blocks made of coral have in common.
 */
public final class CoralTypes {

	/** In the order of the metadata. */
	private static final String[] NAMES = {"tube", "brain", "bubble", "fire", "horn"};
	public static final int COUNT = NAMES.length;

	private static final int MIN_TICKS_TO_DIE = 60;
	private static final int RANDOM_TICKS_TO_DIE = 40;

	private CoralTypes() {
	}

	public static String getName(int type, String shape, boolean dead) {
		return (dead ? "dead_" : "") + NAMES[type] + "_" + shape;
	}

	public static String[] getNames(String shape, boolean dead) {
		String[] names = new String[COUNT];
		for (int type = 0; type < COUNT; type++) {
			names[type] = getName(type, shape, dead);
		}
		return names;
	}

	public static Block getFan(int type, boolean dead) {
		return (dead ? ModBlocks.DEAD_CORAL_FANS : ModBlocks.CORAL_FANS)[type].get();
	}

	/**
	 * Living coral has to call this when something next to it has changed.
	 */
	static void dieLaterWithoutWater(World world, int x, int y, int z, Block coral) {
		if (!world.isRemote && !CompatWater.touchesWater(world, x, y, z)) {
			world.scheduleBlockUpdate(x, y, z, coral, MIN_TICKS_TO_DIE + world.rand.nextInt(RANDOM_TICKS_TO_DIE));
		}
	}

	/**
	 * @param dead What it turns into, it keeps the metadata
	 */
	static void dieWithoutWater(World world, int x, int y, int z, Block dead) {
		if (!world.isRemote && !CompatWater.touchesWater(world, x, y, z)) {
			world.setBlock(x, y, z, dead, world.getBlockMetadata(x, y, z), 2);
		}
	}
}
