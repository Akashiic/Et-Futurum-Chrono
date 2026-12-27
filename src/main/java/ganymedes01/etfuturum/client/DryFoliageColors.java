package ganymedes01.etfuturum.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import java.io.IOException;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;

/**
 * The colors of dead leaves in different biomes.
 */
@SideOnly(Side.CLIENT)
public class DryFoliageColors implements IResourceManagerReloadListener {

	/** Used for all biomes if there is no texture with the colors. */
	private static final int DEFAULT = 0xA37046;

	private static final int DARK_FOREST = 0x7B5334;

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/colormaps/dry_foliage.png");
	private static final int SIZE = 256;

	private static int[] colors;

	@Override
	public void onResourceManagerReload(IResourceManager manager) {
		try {
			int[] newColors = TextureUtil.readImageData(manager, TEXTURE);
			colors = newColors.length == SIZE * SIZE ? newColors : null;
		} catch (IOException e) {
			colors = null; //The texture could not be downloaded
		}
	}

	/**
	 * @return The average color of the biomes around a position
	 */
	public static int getColor(IBlockAccess world, int x, int z) {
		int red = 0;
		int green = 0;
		int blue = 0;
		for (int offX = -1; offX <= 1; offX++) {
			for (int offZ = -1; offZ <= 1; offZ++) {
				int color = getBiomeColor(world.getBiomeGenForCoords(x + offX, z + offZ));
				red += color >> 16 & 255;
				green += color >> 8 & 255;
				blue += color & 255;
			}
		}
		return red / 9 << 16 | green / 9 << 8 | blue / 9;
	}

	private static int getBiomeColor(BiomeGenBase biome) {
		if (biome instanceof OverworldBiome own && own.hasDryFoliageColor()) {
			return own.getDryFoliageColor();
		}
		if (biome == BiomeGenBase.roofedForest || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SWAMP)) {
			return DARK_FOREST;
		}
		int[] currentColors = colors;
		if (currentColors == null) {
			return DEFAULT;
		}
		double temperature = MathHelper.clamp_double(biome.temperature, 0, 1);
		double rainfall = MathHelper.clamp_double(biome.rainfall, 0, 1) * temperature;
		int column = (int) ((1 - temperature) * (SIZE - 1));
		int row = (int) ((1 - rainfall) * (SIZE - 1));
		return currentColors[row << 8 | column] & 0xFFFFFF;
	}
}
