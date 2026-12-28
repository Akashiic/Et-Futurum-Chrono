package ganymedes01.etfuturum.shapes;

import net.minecraft.world.IBlockAccess;

/**
 * What the block at a position can hold.
 */
@FunctionalInterface
public interface IBlockSupport {

	/**
	 * @return The flags of {@link BlockSupport}, or {@link BlockSupport#UNKNOWN}
	 */
	int get(IBlockAccess world, int x, int y, int z);
}
