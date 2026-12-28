package ganymedes01.etfuturum.entities.ai.walking;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Where the mobs of newer versions go when they don't care where: only to places where they can stand. The one they like most out of ten is chosen, and if none of the
 * ten can be used, they stay.
 */
public final class RandomPlaces {

	private static final int TRIES = 10;

	private RandomPlaces() {
	}

	public static boolean isUsedBy(Entity mob) {
		return mob instanceof EntityCreature && WalkingPathFinder.isUsedBy(mob);
	}

	/**
	 * On the ground. Places inside of blocks are moved on top of them, so that it nearly always finds one.
	 *
	 * @return null if there is none
	 */
	public static Vec3 onLand(EntityCreature mob, int range, int height) {
		return find(mob, 0, range, height, null, 0, true);
	}

	/**
	 * @param minRange How far it is at least
	 */
	public static Vec3 onLandAwayFrom(EntityCreature mob, double minRange, double range, int height, Vec3 threat) {
		double x = mob.posX - threat.xCoord;
		double z = mob.posZ - threat.zCoord;
		if (x == 0 && z == 0) {
			x = mob.getRNG().nextDouble() - 0.5D;
			z = mob.getRNG().nextDouble() - 0.5D;
		}
		return find(mob, minRange, range, height, Vec3.createVectorHelper(x, 0, z), Math.PI / 2, true);
	}

	/**
	 * Only places that already are right on the ground, or in water for those that like it.
	 */
	public static Vec3 anywhere(EntityCreature mob, int range, int height) {
		return find(mob, 0, range, height, null, 0, false);
	}

	/**
	 * @param angle How far it may be off, in radians
	 */
	public static Vec3 inDirection(EntityCreature mob, int range, int height, double x, double z, double angle) {
		return find(mob, 0, range, height, Vec3.createVectorHelper(x, 0, z), angle, false);
	}

	private static Vec3 find(EntityCreature mob, double minRange, double range, int height, Vec3 direction, double angle, boolean isOnLand) {
		Random rand = mob.getRNG();
		World world = mob.worldObj;
		ChunkCoordinates home = mob.hasHome() ? mob.getHomePosition() : null;
		boolean staysHome = home != null && home.getDistanceSquared(MathHelper.floor_double(mob.posX), MathHelper.floor_double(mob.posY), MathHelper.floor_double(mob.posZ))
				< (mob.func_110174_bM() + range + 1) * (mob.func_110174_bM() + range + 1);
		int minY = CompatBelowCore.getMinY(world);
		int bestX = 0;
		int bestY = 0;
		int bestZ = 0;
		float bestWeight = Float.NEGATIVE_INFINITY;
		for (int i = 0; i < TRIES; i++) {
			double x;
			double z;
			if (direction == null) {
				x = rand.nextInt(2 * (int) range + 1) - (int) range;
				z = rand.nextInt(2 * (int) range + 1) - (int) range;
			} else {
				double yaw = Math.atan2(direction.zCoord, direction.xCoord) + (2 * rand.nextFloat() - 1) * angle;
				double distance = (minRange + (range - minRange) * Math.sqrt(rand.nextDouble())) * Math.sqrt(2);
				x = distance * Math.cos(yaw);
				z = distance * Math.sin(yaw);
				if (Math.abs(x) > range || Math.abs(z) > range) {
					continue;
				}
				x = Math.floor(x);
				z = Math.floor(z);
			}
			if (home != null) {
				x += (mob.posX > home.posX ? -rand.nextDouble() : rand.nextDouble()) * range / 2;
				z += (mob.posZ > home.posZ ? -rand.nextDouble() : rand.nextDouble()) * range / 2;
			}
			int blockX = MathHelper.floor_double(mob.posX + x);
			int blockY = MathHelper.floor_double(mob.boundingBox.minY) + rand.nextInt(2 * height + 1) - height;
			int blockZ = MathHelper.floor_double(mob.posZ + z);
			if (blockY < minY || blockY >= world.getHeight() || !world.blockExists(blockX, 0, blockZ) || staysHome && !mob.isWithinHomeDistance(blockX, blockY, blockZ)
					|| !canStayOn(mob, blockX, blockY, blockZ)) {
				continue;
			}
			if (isOnLand) {
				while (blockY < world.getHeight() && world.getBlock(blockX, blockY, blockZ).getMaterial().isSolid()) {
					blockY++;
				}
				if (world.getBlock(blockX, blockY, blockZ).getMaterial() == Material.water) {
					continue;
				}
			}
			if (!WalkingPathFinder.isPleasant(mob, blockX, blockY, blockZ)) {
				continue;
			}
			float weight = mob.getBlockPathWeight(blockX, blockY, blockZ);
			if (weight > bestWeight) {
				bestWeight = weight;
				bestX = blockX;
				bestY = blockY;
				bestZ = blockZ;
			}
		}
		return bestWeight == Float.NEGATIVE_INFINITY ? null : Vec3.createVectorHelper(bestX + 0.5D, bestY, bestZ + 0.5D);
	}

	private static boolean canStayOn(EntityCreature mob, int x, int y, int z) {
		if (mob instanceof EntityStrider && mob.worldObj.getBlock(x, y, z).getMaterial() == Material.lava) {
			return true;
		}
		Block ground = mob.worldObj.getBlock(x, y - 1, z);
		return mob.getNavigator() instanceof AquaticPathNavigator ? ground.getMaterial() != Material.air : ground.isOpaqueCube();
	}
}
