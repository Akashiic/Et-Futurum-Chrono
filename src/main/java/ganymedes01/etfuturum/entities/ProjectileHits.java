package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.blocks.IProjectileTarget;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTNT;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.List;

/**
 * What projectiles do to the blocks that they hit.
 */
public final class ProjectileHits {

	private static final double INSIDE_CHECK_DISTANCE = 0.001D;
	private static final double POINT_SIZE = 1.0E-7D;
	private static final double MIN_MOTION_SQUARED = 1.0E-7D;

	private ProjectileHits() {
	}

	/**
	 * @return If the block that it hits gets to know that, so it doesn't have to react to everything that only gets close to it
	 */
	public static boolean isHandled(Entity projectile) {
		return ConfigFunctions.enableModernEntityPhysics && ProjectileMotion.isModern(projectile);
	}

	/**
	 * For blocks that only know what collides with them.
	 */
	public static boolean isUnhandledProjectile(Entity entity) {
		return entity instanceof IProjectile && !isHandled(entity);
	}

	public static void hitBlock(Entity projectile, MovingObjectPosition hit) {
		World world = projectile.worldObj;
		if (world.isRemote || hit.entityHit != null || !isHandled(projectile)) {
			return;
		}
		Block block = world.getBlock(hit.blockX, hit.blockY, hit.blockZ);
		if (block instanceof IProjectileTarget target) {
			target.onProjectileHit(world, hit.blockX, hit.blockY, hit.blockZ, projectile, hit);
		} else if (block instanceof BlockTNT tnt && !(projectile instanceof EntityArrow) && isBurning(projectile) && canChangeBlocks(projectile)) { //The game does it for arrows
			tnt.func_150114_a/*ignite*/(world, hit.blockX, hit.blockY, hit.blockZ, 1, getShooter(projectile) instanceof EntityLivingBase living ? living : null);
			world.setBlockToAir(hit.blockX, hit.blockY, hit.blockZ);
		}
	}

	/**
	 * They only hit what has a collision box.
	 */
	public static MovingObjectPosition findBlock(Entity projectile, World world, Vec3 start, Vec3 end) {
		MovingObjectPosition inside = findStart(projectile, world, start, end);
		if (inside != null) {
			return inside;
		}
		double x = end.xCoord - start.xCoord;
		double y = end.yCoord - start.yCoord;
		double z = end.zCoord - start.zCoord;
		//The game changes the vectors
		MovingObjectPosition hit = world.func_147447_a/*rayTraceBlocks*/(start.addVector(0, 0, 0), end.addVector(0, 0, 0), false, true, false);
		if (hit == null || !isLeaving(hit.sideHit, x, y, z)) {
			return hit;
		}
		//It touches the side of a block and flies away from it
		hit = world.func_147447_a/*rayTraceBlocks*/(start.addVector(x * INSIDE_CHECK_DISTANCE, y * INSIDE_CHECK_DISTANCE, z * INSIDE_CHECK_DISTANCE), end.addVector(0, 0, 0), false, true, false);
		return hit == null || isLeaving(hit.sideHit, x, y, z) ? null : hit;
	}

	private static boolean isLeaving(int side, double x, double y, double z) {
		ForgeDirection direction = ForgeDirection.getOrientation(side);
		return x * direction.offsetX + y * direction.offsetY + z * direction.offsetZ > 0;
	}

	/**
	 * The game calculates where a line leaves the block it starts in. Projectiles hit that block at once, from the side they come from.
	 *
	 * @return What it hits if it starts in a block
	 */
	public static MovingObjectPosition findStart(Entity projectile, World world, Vec3 start, Vec3 end) {
		double x = end.xCoord - start.xCoord;
		double y = end.yCoord - start.yCoord;
		double z = end.zCoord - start.zCoord;
		if (x * x + y * y + z * z < MIN_MOTION_SQUARED) {
			return null;
		}
		Vec3 point = start.addVector(x * INSIDE_CHECK_DISTANCE, y * INSIDE_CHECK_DISTANCE, z * INSIDE_CHECK_DISTANCE);
		if (!isInsideBlock(projectile, world, point)) {
			return null;
		}
		int side;
		if (Math.abs(y) >= Math.abs(x) && Math.abs(y) >= Math.abs(z)) {
			side = y > 0 ? 0 : 1;
		} else if (Math.abs(z) >= Math.abs(x)) {
			side = z > 0 ? 2 : 3;
		} else {
			side = x > 0 ? 4 : 5;
		}
		return new MovingObjectPosition(MathHelper.floor_double(point.xCoord), MathHelper.floor_double(point.yCoord), MathHelper.floor_double(point.zCoord), side, point);
	}

	public static boolean isInsideBlock(Entity projectile, World world, Vec3 point) {
		int x = MathHelper.floor_double(point.xCoord);
		int y = MathHelper.floor_double(point.yCoord);
		int z = MathHelper.floor_double(point.zCoord);
		if (!world.blockExists(x, y, z)) {
			return false;
		}
		Block block = world.getBlock(x, y, z);
		if (block.isAir(world, x, y, z)) {
			return false;
		}
		List<AxisAlignedBB> boxes = new ArrayList<>();
		AxisAlignedBB size = AxisAlignedBB.getBoundingBox(point.xCoord - POINT_SIZE, point.yCoord - POINT_SIZE, point.zCoord - POINT_SIZE, point.xCoord + POINT_SIZE,
				point.yCoord + POINT_SIZE, point.zCoord + POINT_SIZE);
		block.addCollisionBoxesToList(world, x, y, z, size, boxes, projectile);
		for (AxisAlignedBB box : boxes) {
			if (point.xCoord >= box.minX && point.xCoord < box.maxX && point.yCoord >= box.minY && point.yCoord < box.maxY && point.zCoord >= box.minZ && point.zCoord < box.maxZ) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Wither skulls and the like are fireballs in 1.7.10, but don't burn.
	 */
	public static boolean isBurning(Entity projectile) {
		return projectile instanceof EntityLargeFireball || projectile instanceof EntitySmallFireball
				|| projectile.isBurning() && !(projectile instanceof EntityFireball);
	}

	/**
	 * @return If the projectile and who shot it can break a block. Potions, for example, are too soft for that.
	 */
	public static boolean canBreakBlocks(Entity projectile) {
		boolean isHard = !(projectile instanceof EntityPotion || projectile instanceof EntityExpBottle || projectile instanceof EntityEnderPearl
				|| projectile instanceof EntityLlamaSpit || projectile instanceof EntityLingeringPotion || projectile instanceof EntityShulkerBullet);
		return isHard && canChangeBlocks(projectile);
	}

	public static boolean canChangeBlocks(Entity projectile) {
		Entity shooter = getShooter(projectile);
		return shooter instanceof EntityPlayer player ? player.capabilities.allowEdit : shooter == null || projectile.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
	}

	public static Entity getShooter(Entity projectile) {
		if (projectile instanceof EntityArrow arrow) {
			return arrow.shootingEntity;
		}
		if (projectile instanceof EntityThrowable thrown) {
			return thrown.getThrower();
		}
		if (projectile instanceof EntityFireball fireball) {
			return fireball.shootingEntity;
		}
		return projectile instanceof EntityAbstractWindCharge charge ? charge.getThrower() : null;
	}
}
