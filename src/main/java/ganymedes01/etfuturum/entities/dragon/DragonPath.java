package ganymedes01.etfuturum.entities.dragon;

import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The points around the middle of the End that dragons fly along: an outer ring of 12, which they leave once all crystals are gone, one of 8 and one of 4.
 */
final class DragonPath {

	static final int OUTER_NODES = 12;
	private static final int MIDDLE_NODES = 8;
	private static final int NODES = 24;
	private static final int MIN_HEIGHT = 73;
	/** For each point the ones it is connected to, as bits. */
	private static final int[] CONNECTIONS = {6146, 8197, 8202, 16404, 32808, 32848, 65696, 131392, 131712, 263424, 526848, 525313, 1581057, 3166214, 2138120, 6373424, 4358208,
			12910976, 9044480, 9706496, 15216640, 13688832, 11763712, 8257536};

	private final Vec3[] nodes = new Vec3[NODES];

	DragonPath(World world, int originX, int originZ) {
		for (int i = 0; i < NODES; i++) {
			int radius = 60;
			int count = OUTER_NODES;
			int index = i;
			int height = 5;
			if (i >= OUTER_NODES + MIDDLE_NODES) {
				radius = 20;
				count = NODES - OUTER_NODES - MIDDLE_NODES;
				index = i - OUTER_NODES - MIDDLE_NODES;
			} else if (i >= OUTER_NODES) {
				radius = 40;
				count = MIDDLE_NODES;
				index = i - OUTER_NODES;
				height = 15;
			}
			double angle = 2 * Math.PI * index / count;
			int x = originX + MathHelper.floor_double(radius * Math.cos(angle));
			int z = originZ + MathHelper.floor_double(radius * Math.sin(angle));
			nodes[i] = Vec3.createVectorHelper(x, Math.max(MIN_HEIGHT, world.getPrecipitationHeight(x, z) + height), z);
		}
	}

	/**
	 * @param first The outer ring is skipped if this is where the next one starts
	 */
	int findClosest(double x, double y, double z, int first) {
		int closest = first;
		double closestDistance = Double.MAX_VALUE;
		for (int i = first; i < NODES; i++) {
			double distance = nodes[i].squareDistanceTo(x, y, z);
			if (distance < closestDistance) {
				closestDistance = distance;
				closest = i;
			}
		}
		return closest;
	}

	/**
	 * @param end Added at the end, or null
	 * @return The way without its start, as close to the target as possible. null if there is none.
	 */
	List<Vec3> find(int from, int to, Vec3 end, int first) {
		double[] distances = new double[NODES];
		Arrays.fill(distances, Double.MAX_VALUE);
		distances[from] = 0;
		int[] previous = new int[NODES];
		Arrays.fill(previous, -1);
		boolean[] isDone = new boolean[NODES];
		int closest = from;
		while (true) {
			int current = -1;
			for (int i = 0; i < NODES; i++) {
				if (!isDone[i] && distances[i] < Double.MAX_VALUE && (current < 0 || distances[i] < distances[current])) {
					current = i;
				}
			}
			if (current < 0) {
				break;
			}
			isDone[current] = true;
			if (nodes[current].squareDistanceTo(nodes[to]) < nodes[closest].squareDistanceTo(nodes[to])) {
				closest = current;
			}
			for (int i = first; i < NODES; i++) {
				double distance = distances[current] + nodes[current].distanceTo(nodes[i]);
				if ((CONNECTIONS[current] & 1 << i) != 0 && distance < distances[i]) {
					distances[i] = distance;
					previous[i] = current;
				}
			}
		}
		if (closest == from && from != to) {
			return null;
		}
		List<Vec3> path = new ArrayList<>();
		for (int node = closest; node != from; node = previous[node]) {
			path.add(0, nodes[node]);
		}
		if (end != null) {
			path.add(end);
		}
		return path;
	}
}
