package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.handlers.ParrotShoulderHandler;
import ganymedes01.etfuturum.entities.ai.walking.WalkingPathFinder;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

/**
 * How pets get back to an owner who is far away.
 */
public final class OwnerTeleport {

	private static final double DISTANCE = 12;
	private static final int TRIES = 10;
	private static final int RANGE = 3;
	private static final int MIN_RANGE = 2;

	private OwnerTeleport() {
	}

	/**
	 * @return If nothing holds the pet back
	 */
	public static boolean canMoveTo(EntityTameable pet, EntityLivingBase owner) {
		return !pet.isSitting() && !pet.isRiding() && !pet.getLeashed() && owner.worldObj == pet.worldObj
				&& !(owner instanceof EntityPlayer && ParrotShoulderHandler.isSpectating((EntityPlayer) owner));
	}

	public static boolean isFarAway(EntityTameable pet, EntityLivingBase owner) {
		return pet.getDistanceSqToEntity(owner) >= DISTANCE * DISTANCE;
	}

	/**
	 * Doesn't always find a place, so it has to be called again.
	 */
	public static void teleport(EntityTameable pet, EntityLivingBase owner) {
		Random rand = pet.getRNG();
		for (int i = 0; i < TRIES; i++) {
			int offsetX = rand.nextInt(2 * RANGE + 1) - RANGE;
			int offsetZ = rand.nextInt(2 * RANGE + 1) - RANGE;
			if (Math.abs(offsetX) < MIN_RANGE && Math.abs(offsetZ) < MIN_RANGE) {
				continue;
			}
			int x = MathHelper.floor_double(owner.posX) + offsetX;
			int y = MathHelper.floor_double(owner.boundingBox.minY) + rand.nextInt(3) - 1;
			int z = MathHelper.floor_double(owner.posZ) + offsetZ;
			if (canStandAt(pet, x, y, z)) {
				pet.setLocationAndAngles(x + 0.5D, y, z + 0.5D, pet.rotationYaw, pet.rotationPitch);
				pet.getNavigator().clearPathEntity();
				return;
			}
		}
	}

	private static boolean canStandAt(EntityTameable pet, int x, int y, int z) {
		World world = pet.worldObj;
		if (!WalkingPathFinder.isSafeGround(world, x, y, z) || !(pet instanceof EntityParrot) && world.getBlock(x, y - 1, z).isLeaves(world, x, y - 1, z)) {
			return false;
		}
		double size = pet.width / 2;
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x + 0.5D - size, y, z + 0.5D - size, x + 0.5D + size, y + pet.height, z + 0.5D + size);
		return world.getCollidingBoundingBoxes(pet, box).isEmpty();
	}
}
