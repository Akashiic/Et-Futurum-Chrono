package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks if something large can fly straight to a place. Looks at each block on the way only once, and not at entities.
 */
public final class FlightPath {

	/** Above it and below 0, other mods can add blocks that the chunk doesn't know. */
	private static final int CHUNK_HEIGHT = 256;

	private FlightPath() {
	}

	/**
	 * Blocks that the entity already touches don't count, so it can get out of them. Chunks that are not loaded are in the way.
	 */
	public static boolean isClear(Entity entity, double x, double y, double z) {
		World world = entity.worldObj;
		AxisAlignedBB start = entity.boundingBox;
		int steps = Math.max(1, MathHelper.ceiling_double_int(Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)))));
		int[] touched = getBlocks(start, 0, 0, 0);
		int[] from = touched;
		int[] checked = touched;
		List<AxisAlignedBB> boxes = new ArrayList<>();
		AxisAlignedBB all = start.addCoord(x, y, z);
		int[] whole = join(touched, getBlocks(start, x, y, z));
		if (!world.checkChunksExist(whole[0], 0, whole[2], whole[3], 0, whole[5])) {
			return false;
		}
		int minY = CompatBelowCore.getMinY(world);
		int maxY = world.getHeight() - 1;
		Chunk chunk = null;
		for (int step = 1; step <= steps; step++) {
			double part = (double) step / steps;
			int[] to = getBlocks(start, x * part, y * part, z * part);
			int[] now = join(from, to);
			for (int i = now[0]; i <= now[3]; i++) {
				for (int k = now[2]; k <= now[5]; k++) {
					if (chunk == null || !chunk.isAtLocation(i >> 4, k >> 4)) {
						chunk = world.getChunkFromChunkCoords(i >> 4, k >> 4);
					}
					// what is outside of the world is air
					for (int j = Math.max(now[1], minY); j <= Math.min(now[4], maxY); j++) {
						if (contains(checked, i, j, k)) {
							continue;
						}
						Block block = j < 0 || j >= CHUNK_HEIGHT ? world.getBlock(i, j, k) : chunk.getBlock(i & 15, j, k & 15);
						if (block == Blocks.air || contains(touched, i, j, k)) {
							continue;
						}
						block.addCollisionBoxesToList(world, i, j, k, all, boxes, entity);
						for (AxisAlignedBB box : boxes) {
							if (isHit(start, x, y, z, box)) {
								return false;
							}
						}
						boxes.clear();
					}
				}
			}
			from = to;
			checked = now;
		}
		return true;
	}

	private static int[] getBlocks(AxisAlignedBB box, double x, double y, double z) {
		return new int[]{
				MathHelper.floor_double(box.minX + x), MathHelper.floor_double(box.minY + y), MathHelper.floor_double(box.minZ + z),
				MathHelper.ceiling_double_int(box.maxX + x) - 1, MathHelper.ceiling_double_int(box.maxY + y) - 1, MathHelper.ceiling_double_int(box.maxZ + z) - 1
		};
	}

	private static int[] join(int[] a, int[] b) {
		return new int[]{Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.min(a[2], b[2]), Math.max(a[3], b[3]), Math.max(a[4], b[4]), Math.max(a[5], b[5])};
	}

	private static boolean contains(int[] range, int x, int y, int z) {
		return x >= range[0] && x <= range[3] && y >= range[1] && y <= range[4] && z >= range[2] && z <= range[5];
	}

	/**
	 * @return If the box hits the obstacle at any time while it moves
	 */
	private static boolean isHit(AxisAlignedBB box, double x, double y, double z, AxisAlignedBB obstacle) {
		double[] time = {0, 1};
		return limit(time, box.minX, box.maxX, obstacle.minX, obstacle.maxX, x) && limit(time, box.minY, box.maxY, obstacle.minY, obstacle.maxY, y)
				&& limit(time, box.minZ, box.maxZ, obstacle.minZ, obstacle.maxZ, z);
	}

	/**
	 * Narrows the time down to the one in which they overlap on one axis.
	 *
	 * @return False if nothing is left of it
	 */
	private static boolean limit(double[] time, double min, double max, double obstacleMin, double obstacleMax, double motion) {
		if (motion == 0) {
			return max > obstacleMin && min < obstacleMax;
		}
		double enter = ((motion > 0 ? obstacleMin - max : obstacleMax - min)) / motion;
		double leave = ((motion > 0 ? obstacleMax - min : obstacleMin - max)) / motion;
		time[0] = Math.max(time[0], enter);
		time[1] = Math.min(time[1], leave);
		return time[0] < time[1];
	}
}
