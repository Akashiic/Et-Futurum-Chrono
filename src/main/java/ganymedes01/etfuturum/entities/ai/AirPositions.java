package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Picks where mobs that fly go to.
 */
public final class AirPositions {

	private static final int TRIES = 10;

	private AirPositions() {
	}

	/**
	 * @param x        The direction it should be in, together with z
	 * @param maxAngle How far it can be from that direction, in radians
	 * @param isLow    If it can also be right above something, like bees
	 * @return A position a few blocks above something, or null
	 */
	public static Vec3 findAboveGround(EntityCreature mob, int range, int height, int minHover, int maxHover, double x, double z, double maxAngle, boolean isLow) {
		return find(mob, range, height, 0, x, z, maxAngle, minHover, maxHover, isLow, false);
	}

	/**
	 * @param offset How much higher than the mob it should be
	 * @return A position in the air, or null
	 */
	public static Vec3 findAnywhere(EntityCreature mob, int range, int height, int offset, double x, double z, double maxAngle, boolean allowWater) {
		return find(mob, range, height, offset, x, z, maxAngle, 0, 0, false, allowWater);
	}

	private static Vec3 find(EntityCreature mob, int range, int height, int offset, double x, double z, double maxAngle, int minHover, int maxHover, boolean isLow, boolean allowWater) {
		World world = mob.worldObj;
		Random random = mob.getRNG();
		Vec3 best = null;
		float bestWeight = Float.NEGATIVE_INFINITY;
		for (int i = 0; i < TRIES; i++) {
			double angle = Math.atan2(z, x) + (random.nextDouble() * 2 - 1) * maxAngle;
			double distance = Math.sqrt(random.nextDouble() * 2) * range;
			double offsetX = Math.cos(angle) * distance;
			double offsetZ = Math.sin(angle) * distance;
			if (Math.abs(offsetX) > range || Math.abs(offsetZ) > range) {
				continue;
			}
			int blockX = MathHelper.floor_double(mob.posX + offsetX);
			int blockY = MathHelper.floor_double(mob.boundingBox.minY) + random.nextInt(2 * height + 1) - height + offset;
			int blockZ = MathHelper.floor_double(mob.posZ + offsetZ);
			if (blockY <= CompatBelowCore.getMinY(world) || blockY >= world.getHeight() || !world.blockExists(blockX, blockY, blockZ) || !mob.isWithinHomeDistance(blockX, blockY, blockZ)) {
				continue;
			}
			if (maxHover > 0 && (isLow ? world.isAirBlock(blockX, blockY - 1, blockZ) : !World.doesBlockHaveSolidTopSurface(world, blockX, blockY, blockZ))) {
				continue;
			}
			if (isSolid(world, blockX, blockY, blockZ)) {
				do {
					blockY++;
				} while (blockY < world.getHeight() && isSolid(world, blockX, blockY, blockZ));
				for (int hover = minHover + random.nextInt(maxHover - minHover + 1); hover > 0 && !isSolid(world, blockX, blockY + 1, blockZ); hover--) {
					blockY++;
				}
			}
			Material material = world.getBlock(blockX, blockY, blockZ).getMaterial();
			if (material == Material.lava || material == Material.fire || material == Material.water && !allowWater) {
				continue;
			}
			float weight = mob.getBlockPathWeight(blockX, blockY, blockZ);
			if (weight > bestWeight) {
				best = Vec3.createVectorHelper(blockX + 0.5D, blockY, blockZ + 0.5D);
				bestWeight = weight;
			}
		}
		return best;
	}

	private static boolean isSolid(World world, int x, int y, int z) {
		return world.getBlock(x, y, z).getMaterial().isSolid();
	}
}
