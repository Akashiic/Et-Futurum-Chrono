package ganymedes01.etfuturum.shapes;

import ganymedes01.etfuturum.blocks.BaseFlower;
import ganymedes01.etfuturum.blocks.BlockBambooShoot;
import ganymedes01.etfuturum.blocks.BlockModernSapling;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

/**
 * How far plants are moved away from the center of their block, which depends on their position. Unlike in 1.7.10 the height doesn't matter, so all
 * parts of a plant are moved the same way.
 */
public enum PlantOffset {

	NONE(0, 0),
	HORIZONTAL(0.25D, 0),
	/** For grass and other plants whose height is different from block to block */
	GRASS(0.25D, 0.2D),
	SMALL_DRIPLEAF(0.25D, 0.1D),
	SPELEOTHEM(0.125D, 0);

	private final double maxHorizontal;
	private final double maxVertical;

	PlantOffset(double maxHorizontal, double maxVertical) {
		this.maxHorizontal = maxHorizontal;
		this.maxVertical = maxVertical;
	}

	/**
	 * Only for blocks that are rendered as a simple cross.
	 */
	public static PlantOffset getForCross(Block block, int meta) {
		if (block == Blocks.tallgrass) {
			return GRASS;
		}
		if (block == Blocks.red_flower || block == Blocks.yellow_flower || block instanceof BaseFlower || block instanceof BlockBambooShoot
				|| block instanceof BlockModernSapling && (meta & 7) == 0) {
			return HORIZONTAL;
		}
		return NONE;
	}

	private static long getSeed(int x, int z) {
		//The first product has to overflow like an int
		long seed = (long) (x * 3129871) ^ z * 116129781L;
		return seed * seed * 42317861L + seed * 11L;
	}

	private double getHorizontal(int x, int z, int shift) {
		double offset = ((getSeed(x, z) >> shift & 15L) / 15.0F - 0.5D) * 0.5D;
		return Math.max(-maxHorizontal, Math.min(maxHorizontal, offset));
	}

	public double getX(int x, int z) {
		return getHorizontal(x, z, 16);
	}

	public double getZ(int x, int z) {
		return getHorizontal(x, z, 24);
	}

	public double getY(int x, int z) {
		return ((getSeed(x, z) >> 20 & 15L) / 15.0F - 1.0D) * maxVertical;
	}
}
