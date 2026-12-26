package ganymedes01.etfuturum.world.portal;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps those who leave a portal out of the blocks around it.
 */
final class FreePosition {

	private static final double MAX_SIZE = 4;
	private static final double MAX_RISE = 1;
	private static final double EPSILON = 1.0E-6;

	private FreePosition() {
	}

	/**
	 * @param y Of the feet
	 * @return The closest position without blocks in the way, at most half the width to the side and a block up, or the same one if there is none
	 */
	static double[] find(World world, Entity entity, double x, double y, double z) {
		double[] target = {x, y, z};
		if (entity.width > MAX_SIZE || entity.height > MAX_SIZE) {
			return target;
		}
		double radius = entity.width / 2.0;
		// Where its feet can't be
		List<AxisAlignedBB> blocked = new ArrayList<>();
		for (AxisAlignedBB box : getBlocks(world, entity, AxisAlignedBB.getBoundingBox(x - 2 * radius, y, z - 2 * radius, x + 2 * radius, y + MAX_RISE + entity.height, z + 2 * radius))) {
			blocked.add(AxisAlignedBB.getBoundingBox(box.minX - radius, box.minY - entity.height, box.minZ - radius, box.maxX + radius, box.maxY, box.maxZ + radius));
		}
		if (isFree(blocked, x, y, z)) {
			return target;
		}

		// The closest one touches a block with every coordinate that has changed
		List<Double> allX = new ArrayList<>();
		List<Double> allY = new ArrayList<>();
		List<Double> allZ = new ArrayList<>();
		allX.add(x);
		allY.add(y);
		allZ.add(z);
		for (AxisAlignedBB box : blocked) {
			addInRange(allX, box.minX, x - radius, x + radius);
			addInRange(allX, box.maxX, x - radius, x + radius);
			addInRange(allY, box.minY, y, y + MAX_RISE);
			addInRange(allY, box.maxY, y, y + MAX_RISE);
			addInRange(allZ, box.minZ, z - radius, z + radius);
			addInRange(allZ, box.maxZ, z - radius, z + radius);
		}
		double closestDistance = Double.MAX_VALUE;
		for (double freeX : allX) {
			for (double freeY : allY) {
				for (double freeZ : allZ) {
					double distance = (freeX - x) * (freeX - x) + (freeY - y) * (freeY - y) + (freeZ - z) * (freeZ - z);
					if (distance < closestDistance && isFree(blocked, freeX, freeY, freeZ)) {
						closestDistance = distance;
						target = new double[]{freeX, freeY, freeZ};
					}
				}
			}
		}
		return target;
	}

	private static List<AxisAlignedBB> getBlocks(World world, Entity entity, AxisAlignedBB area) {
		List<AxisAlignedBB> boxes = new ArrayList<>();
		for (int x = MathHelper.floor_double(area.minX); x <= MathHelper.floor_double(area.maxX); x++) {
			for (int z = MathHelper.floor_double(area.minZ); z <= MathHelper.floor_double(area.maxZ); z++) {
				// Fences are higher than their block
				for (int y = MathHelper.floor_double(area.minY) - 1; y <= MathHelper.floor_double(area.maxY); y++) {
					Block block = world.getBlock(x, y, z);
					block.addCollisionBoxesToList(world, x, y, z, area, boxes, entity);
				}
			}
		}
		return boxes;
	}

	private static void addInRange(List<Double> values, double value, double min, double max) {
		if (value >= min - EPSILON && value <= max + EPSILON && !values.contains(value)) {
			values.add(value);
		}
	}

	private static boolean isFree(List<AxisAlignedBB> blocked, double x, double y, double z) {
		for (AxisAlignedBB box : blocked) {
			if (x > box.minX + EPSILON && x < box.maxX - EPSILON && y > box.minY + EPSILON && y < box.maxY - EPSILON && z > box.minZ + EPSILON && z < box.maxZ - EPSILON) {
				return false;
			}
		}
		return true;
	}
}
