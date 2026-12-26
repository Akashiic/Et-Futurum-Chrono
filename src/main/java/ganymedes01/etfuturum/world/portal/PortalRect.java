package ganymedes01.etfuturum.world.portal;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/**
 * The inside of a Nether portal.
 */
final class PortalRect {

	/** The metadata of portal blocks. */
	static final int AXIS_X = 1;
	static final int AXIS_Z = 2;

	private static final int MAX_SIZE = 21;

	final int x;
	final int y;
	final int z;
	final int axis;
	final int width;
	final int height;

	/**
	 * @param x The lowest corner
	 */
	PortalRect(int x, int y, int z, int axis, int width, int height) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.axis = axis;
		this.width = width;
		this.height = height;
	}

	/**
	 * @return The axis of the portal there. Portals from before 1.7 don't store it.
	 */
	static int getAxis(World world, int x, int y, int z) {
		int axis = world.getBlockMetadata(x, y, z) & 3;
		if (axis == AXIS_X || axis == AXIS_Z) {
			return axis;
		}
		return isPortal(world, x - 1, y, z) || isPortal(world, x + 1, y, z) ? AXIS_X : AXIS_Z;
	}

	static boolean isPortal(World world, int x, int y, int z) {
		return world.getBlock(x, y, z) == Blocks.portal;
	}

	/**
	 * @param x Has to be a portal block
	 */
	static PortalRect findAround(World world, int x, int y, int z) {
		int axis = getAxis(world, x, y, z);
		int before = countAlong(world, x, y, z, axis, -1);
		int after = countAlong(world, x, y, z, axis, 1);
		int columns = before + 1 + after;
		int[] down = new int[columns];
		int[] up = new int[columns];
		down[before] = countVertical(world, x, y, z, axis, -1, MAX_SIZE);
		up[before] = countVertical(world, x, y, z, axis, 1, MAX_SIZE);
		for (int i = before - 1; i >= 0; i--) {
			down[i] = countColumn(world, x, y, z, axis, i - before, -1, down[i + 1]);
			up[i] = countColumn(world, x, y, z, axis, i - before, 1, up[i + 1]);
		}
		for (int i = before + 1; i < columns; i++) {
			down[i] = countColumn(world, x, y, z, axis, i - before, -1, down[i - 1]);
			up[i] = countColumn(world, x, y, z, axis, i - before, 1, up[i - 1]);
		}

		// The largest rectangle, its bottom can only be the one of a column
		int bestStart = before;
		int bestDown = 0;
		int bestWidth = 0;
		int bestHeight = 0;
		for (int bottom = down[before]; bottom >= 0; bottom--) {
			for (int start = 0; start < columns; start++) {
				int height = Integer.MAX_VALUE;
				for (int end = start; end < columns && down[end] >= bottom; end++) {
					height = Math.min(height, bottom + up[end] + 1);
					int width = end - start + 1;
					if (width * height > bestWidth * bestHeight) {
						bestStart = start;
						bestDown = bottom;
						bestWidth = width;
						bestHeight = height;
					}
				}
			}
		}
		int offset = bestStart - before;
		return new PortalRect(axis == AXIS_X ? x + offset : x, y - bestDown, axis == AXIS_X ? z : z + offset, axis, bestWidth, bestHeight);
	}

	private static int countAlong(World world, int x, int y, int z, int axis, int step) {
		int count = 0;
		while (count < MAX_SIZE && matches(world, axis == AXIS_X ? x + (count + 1) * step : x, y, axis == AXIS_X ? z : z + (count + 1) * step, axis)) {
			count++;
		}
		return count;
	}

	private static int countColumn(World world, int x, int y, int z, int axis, int offset, int step, int limit) {
		return countVertical(world, axis == AXIS_X ? x + offset : x, y, axis == AXIS_X ? z : z + offset, axis, step, limit);
	}

	private static int countVertical(World world, int x, int y, int z, int axis, int step, int limit) {
		int count = 0;
		while (count < limit && matches(world, x, y + (count + 1) * step, z, axis)) {
			count++;
		}
		return count;
	}

	private static boolean matches(World world, int x, int y, int z, int axis) {
		Block block = world.getBlock(x, y, z);
		return block == Blocks.portal && getAxis(world, x, y, z) == axis;
	}
}
