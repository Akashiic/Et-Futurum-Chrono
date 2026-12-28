package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.blocks.BlockCopperGrate;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Looks through glass, bars and powder snow, unlike the ray traces for collisions.
 */
public final class LineOfSight {

	private static final double STEP = 0.01D;
	private static final int MAX_HITS = 64;

	private LineOfSight() {
	}

	/**
	 * @return The first thing in the way that nobody can look through, or null
	 */
	public static MovingObjectPosition findObstacle(World world, Vec3 from, Vec3 to) {
		Vec3 path = Vec3.createVectorHelper(to.xCoord - from.xCoord, to.yCoord - from.yCoord, to.zCoord - from.zCoord);
		double length = path.lengthVector();
		Vec3 direction = path.normalize();
		Vec3 start = from;
		for (int i = 0; i < MAX_HITS; i++) {
			MovingObjectPosition hit = world.func_147447_a/*rayTraceBlocks*/(Vec3.createVectorHelper(start.xCoord, start.yCoord, start.zCoord), Vec3.createVectorHelper(to.xCoord, to.yCoord, to.zCoord), false, true, false);
			if (hit == null || !isSeeThrough(world.getBlock(hit.blockX, hit.blockY, hit.blockZ))) {
				return hit;
			}
			double next = from.distanceTo(hit.hitVec) + STEP;
			if (next >= length) {
				return null;
			}
			start = from.addVector(direction.xCoord * next, direction.yCoord * next, direction.zCoord * next);
		}
		return null;
	}

	private static boolean isSeeThrough(Block block) {
		return block instanceof BlockGlass || block instanceof BlockStainedGlass || block instanceof BlockPane || block instanceof BlockCopperGrate || block instanceof BlockPowderSnow;
	}
}
