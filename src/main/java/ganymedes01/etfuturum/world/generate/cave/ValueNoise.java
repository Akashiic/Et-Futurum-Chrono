package ganymedes01.etfuturum.world.generate.cave;

import net.minecraft.util.MathHelper;

/**
 * Smooth noise that only depends on the seed and the position, so it is the same no matter in which order the chunks are generated.
 */
final class ValueNoise {

	private final long seed;
	private final double scale;

	/**
	 * @param scale The approximate size of the shapes in blocks
	 */
	ValueNoise(long seed, double scale) {
		this.seed = seed;
		this.scale = scale;
	}

	/**
	 * @return A value from -1 to 1
	 */
	double get(double x, double y, double z) {
		x /= scale;
		y /= scale;
		z /= scale;
		int cellX = MathHelper.floor_double(x);
		int cellY = MathHelper.floor_double(y);
		int cellZ = MathHelper.floor_double(z);
		double partX = smooth(x - cellX);
		double partY = smooth(y - cellY);
		double partZ = smooth(z - cellZ);
		double bottom = lerp(partZ, lerp(partX, corner(cellX, cellY, cellZ), corner(cellX + 1, cellY, cellZ)), lerp(partX, corner(cellX, cellY, cellZ + 1), corner(cellX + 1, cellY, cellZ + 1)));
		double top = lerp(partZ, lerp(partX, corner(cellX, cellY + 1, cellZ), corner(cellX + 1, cellY + 1, cellZ)), lerp(partX, corner(cellX, cellY + 1, cellZ + 1), corner(cellX + 1, cellY + 1, cellZ + 1)));
		return lerp(partY, bottom, top);
	}

	private static double smooth(double part) {
		return part * part * (3 - 2 * part);
	}

	private static double lerp(double part, double from, double to) {
		return from + (to - from) * part;
	}

	private double corner(int x, int y, int z) {
		long hash = seed + x * 0x9E3779B97F4A7C15L + y * 0xC2B2AE3D27D4EB4FL + z * 0x165667B19E3779F9L;
		hash = (hash ^ hash >>> 30) * 0xBF58476D1CE4E5B9L;
		hash = (hash ^ hash >>> 27) * 0x94D049BB133111EBL;
		hash ^= hash >>> 31;
		return (hash & 0xFFFFFF) / (double) 0x7FFFFF - 1;
	}
}
