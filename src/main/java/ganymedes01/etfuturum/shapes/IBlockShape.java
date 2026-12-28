package ganymedes01.etfuturum.shapes;

import net.minecraft.world.IBlockAccess;

/**
 * The boxes a block is made of, in pixels: minX, minY, minZ, maxX, maxY and maxZ.
 */
@FunctionalInterface
public interface IBlockShape {

	/**
	 * @return null if the block has the shape of 1.7.10 there
	 */
	float[][] getBoxes(IBlockAccess world, int x, int y, int z);
}
