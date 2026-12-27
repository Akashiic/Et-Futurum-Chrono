package ganymedes01.etfuturum.client;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.function.ToIntFunction;

/**
 * Mixes a color of the biomes around a position, in the same way as newer versions.
 */
final class BiomeColorSampler {

	/**
	 * Biomes are sampled every four blocks, with these weights.
	 */
	private static final double[] KERNEL = {0, 1, 4, 6, 4, 1, 0};
	private static final int SAMPLES = 6;

	private BiomeColorSampler() {
	}

	/**
	 * @param color Gets red, green and blue, from 0 to 1
	 */
	static void sample(World world, double posX, double posZ, ToIntFunction<BiomeGenBase> getColor, float[] color) {
		double x = posX / 4 - 0.5D;
		double z = posZ / 4 - 0.5D;
		int firstX = MathHelper.floor_double(x);
		int firstZ = MathHelper.floor_double(z);
		double offsetX = x - firstX;
		double offsetZ = z - firstZ;
		double red = 0, green = 0, blue = 0, total = 0;
		for (int i = 0; i < SAMPLES; i++) {
			double weightX = getWeight(i, offsetX);
			for (int j = 0; j < SAMPLES; j++) {
				double weight = weightX * getWeight(j, offsetZ);
				int sample = getColor.applyAsInt(world.getBiomeGenForCoords((firstX - 2 + i) * 4 + 2, (firstZ - 2 + j) * 4 + 2));
				red += (sample >> 16 & 255) * weight;
				green += (sample >> 8 & 255) * weight;
				blue += (sample & 255) * weight;
				total += weight;
			}
		}
		color[0] = (float) (red / total / 255);
		color[1] = (float) (green / total / 255);
		color[2] = (float) (blue / total / 255);
	}

	private static double getWeight(int sample, double offset) {
		return KERNEL[sample + 1] + (KERNEL[sample] - KERNEL[sample + 1]) * offset;
	}
}
