package ganymedes01.etfuturum.world.generate.cave;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * An area below the ground that is made of other blocks and has a few connected chambers. Everything about it is known before any of its chunks exist.
 */
final class CaveZone {

	static final int RADIUS = 44;
	static final int HALF_HEIGHT = 20;

	private static final double EDGE_ROUGHNESS = 0.35D;
	private static final double WALL_ROUGHNESS = 0.3D;

	final int centerX;
	final int centerY;
	final int centerZ;
	final long seed;
	/** The first one is in the center. */
	final List<Chamber> chambers = new ArrayList<>();
	private final List<Chamber> tunnels = new ArrayList<>();
	private final List<Feature> features = new ArrayList<>();
	/** Decides which block the stone turns into. */
	final ValueNoise stoneNoise;
	private final ValueNoise edgeNoise;
	private final ValueNoise wallNoise;

	CaveZone(Random random, int centerX, int centerZ) {
		this.centerX = centerX;
		this.centerZ = centerZ;
		this.centerY = 26 + random.nextInt(9);
		this.seed = random.nextLong();
		this.stoneNoise = new ValueNoise(seed + 2, 12);
		this.edgeNoise = new ValueNoise(seed, 14);
		this.wallNoise = new ValueNoise(seed + 1, 5);

		Chamber center = new Chamber(centerX, centerY, centerZ, centerX, centerY, centerZ, 11 + random.nextInt(3), 7 + random.nextInt(2));
		chambers.add(center);
		int count = 3 + random.nextInt(2);
		double firstAngle = random.nextDouble() * Math.PI * 2;
		for (int i = 0; i < count; i++) {
			double angle = firstAngle + (i + random.nextDouble() * 0.5D) * Math.PI * 2 / count;
			int distance = 20 + random.nextInt(8);
			int x = centerX + (int) (Math.cos(angle) * distance);
			int y = centerY + random.nextInt(9) - 4;
			int z = centerZ + (int) (Math.sin(angle) * distance);
			chambers.add(new Chamber(x, y, z, x, y, z, 6 + random.nextInt(4), 5 + random.nextInt(2)));
			tunnels.add(new Chamber(centerX, centerY - 2, centerZ, x, y - 1, z, 3.5D, 3));
		}
	}

	void addFeature(Feature feature) {
		features.add(feature);
	}

	List<Feature> getFeatures() {
		return features;
	}

	/**
	 * @return true if the stone at this position is part of the area
	 */
	boolean contains(int x, int y, int z) {
		double normX = (x - centerX) / (double) RADIUS;
		double normY = (y - centerY) / (double) HALF_HEIGHT;
		double normZ = (z - centerZ) / (double) RADIUS;
		double distance = normX * normX + normY * normY + normZ * normZ;
		return distance < 1 && distance + (edgeNoise.get(x, y, z) + 1) * EDGE_ROUGHNESS / 2 < 1;
	}

	/**
	 * @return true if the position is inside a chamber or a tunnel
	 */
	boolean isHollow(int x, int y, int z) {
		double distance = Double.MAX_VALUE;
		for (Chamber chamber : chambers) {
			distance = Math.min(distance, chamber.getDistance(x, y, z));
		}
		for (Chamber tunnel : tunnels) {
			distance = Math.min(distance, tunnel.getDistance(x, y, z));
		}
		return distance < 1 && distance + (wallNoise.get(x, y, z) + 1) * WALL_ROUGHNESS / 2 < 1;
	}

	/**
	 * @param y Has to be inside a chamber
	 * @return The Y coordinate of the block that is below the open space, if no caves of the normal terrain are there
	 */
	int getFloor(int x, int y, int z) {
		while (y > 1 && isHollow(x, y, z)) {
			y--;
		}
		return y;
	}

	/**
	 * A round space between two points.
	 */
	static final class Chamber {

		final int x;
		final int y;
		final int z;
		private final double lengthX;
		private final double lengthY;
		private final double lengthZ;
		final double radius;
		private final double stretch;

		private Chamber(int x, int y, int z, int endX, int endY, int endZ, double radius, double halfHeight) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.lengthX = endX - x;
			this.lengthY = endY - y;
			this.lengthZ = endZ - z;
			this.radius = radius;
			this.stretch = radius / halfHeight;
		}

		/**
		 * @return 0 in the center and 1 at the edge
		 */
		private double getDistance(int posX, int posY, int posZ) {
			double distanceX = posX - x;
			double distanceY = posY - y;
			double distanceZ = posZ - z;
			double lengthSquared = lengthX * lengthX + lengthY * lengthY + lengthZ * lengthZ;
			if (lengthSquared > 0) {
				double part = Math.max(0, Math.min(1, (distanceX * lengthX + distanceY * lengthY + distanceZ * lengthZ) / lengthSquared));
				distanceX -= part * lengthX;
				distanceY -= part * lengthY;
				distanceZ -= part * lengthZ;
			}
			distanceY *= stretch;
			return Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ) / radius;
		}
	}
}
