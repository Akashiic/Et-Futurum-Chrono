package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/**
 * What the beam of a beacon can pass.
 */
public final class BeaconBeam {

	private static final int OPAQUE = 15;

	private BeaconBeam() {
	}

	/**
	 * Slabs, stairs and farmland only keep light out in this version, which is what the brightness of their neighbors is for.
	 */
	public static boolean canPass(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block.getLightOpacity(world, x, y, z) < OPAQUE || ConfigFunctions.enableModernBeacons && (block == Blocks.bedrock || block.getUseNeighborBrightness() && !block.isOpaqueCube());
	}

	/**
	 * @return If nothing stops a beam that starts here
	 */
	public static boolean isFree(World world, int x, int y, int z) {
		//Above it are only blocks that light passes
		int top = world.getHeightValue(x, z);
		for (int i = y; i < top; i++) {
			if (!canPass(world, x, i, z)) {
				return false;
			}
		}
		return true;
	}
}
