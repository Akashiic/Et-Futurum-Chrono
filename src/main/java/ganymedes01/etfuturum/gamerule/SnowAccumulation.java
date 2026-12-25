package ganymedes01.etfuturum.gamerule;

import net.minecraft.init.Blocks;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

/**
 * Lets falling snow pile up to more than one layer.
 */
public class SnowAccumulation {

	private static final int MAX_LAYERS = 8;
	private static final int MELTING_LIGHT = 10;
	private static final float SNOW_TEMPERATURE = 0.15F;

	private SnowAccumulation() {
	}

	/**
	 * Adds a layer to snow that is already there.
	 *
	 * @return If snow may fall on empty places
	 */
	public static boolean canPlace(World world, int x, int y, int z) {
		int height = Math.min(ModernGameRule.SNOW_HEIGHT.getNumber(world), MAX_LAYERS);
		if (height > 1 && world.getBlock(x, y, z) == Blocks.snow_layer) {
			int meta = world.getBlockMetadata(x, y, z) & 7;
			if (meta + 1 < height && world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) < MELTING_LIGHT
					&& world.getBiomeGenForCoords(x, z).getFloatTemperature(x, y, z) <= SNOW_TEMPERATURE) {
				world.setBlockMetadataWithNotify(x, y, z, meta + 1, 3);
			}
		}
		return height > 0;
	}
}
