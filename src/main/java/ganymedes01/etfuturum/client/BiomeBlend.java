package ganymedes01.etfuturum.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Mixes the colors of the biomes around a block, over the 5x5 blocks that are the default in newer versions.
 */
@SideOnly(Side.CLIENT)
public final class BiomeBlend {

	private static final int RADIUS = 2;
	private static final int AREA = (RADIUS * 2 + 1) * (RADIUS * 2 + 1);

	private BiomeBlend() {
	}

	public static int getColor(IBlockAccess world, int x, int y, int z, ColorSource source) {
		int red = 0;
		int green = 0;
		int blue = 0;
		for (int blockX = x - RADIUS; blockX <= x + RADIUS; blockX++) {
			for (int blockZ = z - RADIUS; blockZ <= z + RADIUS; blockZ++) {
				int color = source.getColor(world.getBiomeGenForCoords(blockX, blockZ), blockX, y, blockZ);
				red += color >> 16 & 255;
				green += color >> 8 & 255;
				blue += color & 255;
			}
		}
		return red / AREA << 16 | green / AREA << 8 | blue / AREA;
	}

	@FunctionalInterface
	public interface ColorSource {
		int getColor(BiomeGenBase biome, int x, int y, int z);
	}
}
