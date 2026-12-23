package ganymedes01.etfuturum.world.generate;

/**
 * The 16x16 columns that can be changed while a chunk is decorated. They are in the middle of four loaded chunks, so there are always 8 blocks on each side that can be read as well.
 */
public final class GenerationWindow {

	private static final int SIZE = 16;

	public final int minX;
	public final int minZ;
	public final int maxX;
	public final int maxZ;

	public GenerationWindow(int chunkX, int chunkZ) {
		minX = (chunkX << 4) + 8;
		minZ = (chunkZ << 4) + 8;
		maxX = minX + SIZE - 1;
		maxZ = minZ + SIZE - 1;
	}

	public boolean contains(int x, int z) {
		return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
	}

	/**
	 * @return true if anything in the square around the position is inside
	 */
	public boolean intersects(int x, int z, int radius) {
		return x + radius >= minX && x - radius <= maxX && z + radius >= minZ && z - radius <= maxZ;
	}
}
