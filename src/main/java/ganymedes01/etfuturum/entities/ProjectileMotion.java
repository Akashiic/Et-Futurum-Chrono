package ganymedes01.etfuturum.entities;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.ducks.IMovingPlayer;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Things that are thrown or shot start in the middle of the one who does it, and move with players.
 */
public final class ProjectileMotion {

	/** The numbers for the spread are between -1 and 1 now, and end at this distance from the middle once 1.7.10 has multiplied them by 0.0075. */
	public static final double SPREAD = 0.0172275 / 0.0075;

	private static final float HIT_MARGIN = 0.3F;

	private ProjectileMotion() {
	}

	/**
	 * The ones of other mods stay as they are.
	 */
	public static boolean isModern(Entity projectile) {
		String name = projectile.getClass().getName();
		return name.startsWith("net.minecraft.") || name.startsWith("ganymedes01.");
	}

	/**
	 * In 1.7.10 they come from the right side.
	 */
	public static void startInMiddle(Entity projectile, EntityLivingBase shooter) {
		projectile.setPosition(shooter.posX, projectile.posY, shooter.posZ);
	}

	/**
	 * Has to be called after the projectile got its own motion.
	 */
	public static void addMotionOf(EntityLivingBase shooter, Entity projectile) {
		if (!ConfigFunctions.enableModernEntityPhysics || !(shooter instanceof IMovingPlayer)) {
			return;
		}
		Entity vehicle = shooter.ridingEntity;
		if (vehicle != null) {
			projectile.motionX += vehicle.motionX;
			projectile.motionY += shooter.onGround ? 0 : vehicle.motionY;
			projectile.motionZ += vehicle.motionZ;
			return;
		}
		IMovingPlayer player = (IMovingPlayer) shooter;
		projectile.motionX += player.etfuturum$getMovementX();
		projectile.motionY += shooter.onGround ? 0 : player.etfuturum$getMovementY();
		projectile.motionZ += player.etfuturum$getMovementZ();
	}

	/**
	 * @return If it is so far away from who shot it, and from what they ride, that it can hit them too. It may not have been before.
	 */
	public static boolean hasLeft(Entity projectile, Entity shooter) {
		if (shooter == null) {
			return true;
		}
		AxisAlignedBB path = projectile.boundingBox.addCoord(projectile.motionX, projectile.motionY, projectile.motionZ).expand(1, 1, 1);
		for (Entity entity = getVehicle(shooter); entity != null; entity = entity.riddenByEntity) {
			if (entity.boundingBox.intersectsWith(path)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * @return If one of them rides the other, or both ride the same
	 */
	public static boolean isConnected(Entity entity, Entity other) {
		return other != null && getVehicle(entity) == getVehicle(other);
	}

	private static Entity getVehicle(Entity entity) {
		Entity vehicle = entity;
		while (vehicle.ridingEntity != null) {
			vehicle = vehicle.ridingEntity;
		}
		return vehicle;
	}

	/**
	 * @return What it could hit while it is still close to who shot it
	 */
	public static List<Entity> withoutShooter(List<Entity> targets, Entity shooter) {
		List<Entity> others = new ArrayList<>(targets.size());
		for (Entity target : targets) {
			if (!isConnected(target, shooter)) {
				others.add(target);
			}
		}
		return others;
	}

	/**
	 * The game only checks that before something moves, so it would find out one tick later. Something new still flies like in air for a tick.
	 */
	public static boolean isInWater(Entity projectile) {
		if (projectile.ticksExisted <= 1) {
			return false;
		}
		return FluidPhysics.ownsWater() ? FluidPhysics.getDepth(projectile, Material.water) > 0 : projectile.isInWater();
	}

	/**
	 * @return How far from an entity they hit it, first they have to be more exact
	 */
	public static float getMargin(Entity projectile, float margin) {
		return isModern(projectile) ? MathHelper.clamp_float((projectile.ticksExisted - 2) / 20F, 0, margin) : margin;
	}

	/**
	 * What something starts inside of doesn't stop it. Arrows also need a free way from the margin to the middle of what they hit.
	 */
	public static MovingObjectPosition findEntity(Entity projectile, AxisAlignedBB box, Vec3 start, Vec3 end, Operation<MovingObjectPosition> original) {
		if (!isModern(projectile)) {
			return original.call(box, start, end);
		}
		if (!(projectile instanceof EntityArrow)) {
			return box.isVecInside(start) ? null : original.call(box, start, end);
		}
		float margin = getMargin(projectile, HIT_MARGIN);
		AxisAlignedBB exactBox = box.contract(margin, margin, margin);
		MovingObjectPosition hit = exactBox.isVecInside(start) ? null : original.call(exactBox, start, end);
		if (hit != null || margin == 0 || box.isVecInside(start)) {
			return hit;
		}
		hit = original.call(box, start, end);
		if (hit == null) {
			return null;
		}
		Vec3 middle = Vec3.createVectorHelper((box.minX + box.maxX) / 2, (box.minY + box.maxY) / 2, (box.minZ + box.maxZ) / 2);
		Vec3 from = Vec3.createVectorHelper(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord);
		return projectile.worldObj.func_147447_a/*rayTraceBlocks*/(from, middle, false, true, false) == null ? hit : null;
	}

	/**
	 * They fly through plants and other things that nothing stops at, except for portals.
	 */
	public static MovingObjectPosition findBlock(Entity projectile, World world, Vec3 start, Vec3 end, Operation<MovingObjectPosition> original) {
		Vec3 firstStart = Vec3.createVectorHelper(start.xCoord, start.yCoord, start.zCoord);
		Vec3 firstEnd = Vec3.createVectorHelper(end.xCoord, end.yCoord, end.zCoord);
		MovingObjectPosition hit = original.call(world, start, end);
		if (!isModern(projectile) || hit != null && world.getBlock(hit.blockX, hit.blockY, hit.blockZ) instanceof BlockPortal) {
			return hit;
		}
		return hit == null ? ProjectileHits.findStart(projectile, world, firstStart, firstEnd) : ProjectileHits.findBlock(projectile, world, firstStart, firstEnd);
	}

	/**
	 * It hits where it touches something, and not where it was before. Pearls and eggs need the free place that is before it.
	 */
	public static void hit(Entity projectile, MovingObjectPosition hit, Runnable impact) {
		if (hit.entityHit == null) {
			ProjectileHits.hitBlock(projectile, hit);
		}
		if (!isModern(projectile) || projectile instanceof EntityEnderPearl || projectile instanceof EntityEgg || projectile instanceof EntityLlamaSpit) {
			impact.run();
			return;
		}
		double x = projectile.posX;
		double y = projectile.posY;
		double z = projectile.posZ;
		Vec3 place = hit.hitVec;
		if (hit.entityHit != null) {
			float margin = getMargin(projectile, HIT_MARGIN);
			MovingObjectPosition touched = hit.entityHit.boundingBox.expand(margin, margin, margin).calculateIntercept(Vec3.createVectorHelper(x, y, z),
					Vec3.createVectorHelper(x + projectile.motionX, y + projectile.motionY, z + projectile.motionZ));
			place = touched == null ? null : touched.hitVec;
		}
		if (place == null) {
			impact.run();
			return;
		}
		projectile.setPosition(place.xCoord, place.yCoord, place.zCoord);
		impact.run();
		if (projectile.isDead) {
			//It still gets moved after that
			projectile.setPosition(place.xCoord - projectile.motionX, place.yCoord - projectile.motionY, place.zCoord - projectile.motionZ);
		} else {
			projectile.setPosition(x, y, z);
		}
	}
}
