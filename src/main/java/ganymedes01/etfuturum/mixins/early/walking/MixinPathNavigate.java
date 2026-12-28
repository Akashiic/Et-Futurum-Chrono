package ganymedes01.etfuturum.mixins.early.walking;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ai.walking.WalkingPathFinder;
import ganymedes01.etfuturum.entities.ai.walking.WalkingPoint;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PathNavigate.class)
public abstract class MixinPathNavigate {

	@Unique
	private static final int ETFU$STUCK_CHECK_INTERVAL = 100;
	@Unique
	private static final int ETFU$BLOCKED_CHECK_INTERVAL = 5;
	@Unique
	private static final int ETFU$REROUTE_INTERVAL = 20;

	@Shadow
	protected EntityLiving theEntity;
	@Shadow
	protected World worldObj;
	@Shadow
	protected PathEntity currentPath;
	@Shadow
	protected int totalTicks;
	@Shadow
	private int ticksAtLastPos;
	@Shadow
	private Vec3 lastPosCheck;
	@Shadow
	private boolean canPassClosedWoodenDoors;

	@Unique
	private PathPoint etfu$timedPoint;
	@Unique
	private int etfu$timedSince;
	@Unique
	private double etfu$timeLimit;
	@Unique
	private int etfu$reroutedAt;

	@Shadow
	public abstract Vec3 getEntityPosition();

	@Shadow
	public abstract void clearPathEntity();

	@Shadow
	protected abstract boolean canNavigate();

	@Shadow
	public abstract PathEntity getPathToXYZ(double x, double y, double z);

	@Shadow
	protected abstract boolean isInLiquid();

	/**
	 * What can't swim walks on the ground below the water. Something that rides leads what it sits on.
	 */
	@ModifyReturnValue(method = "canNavigate", at = @At("RETURN"))
	private boolean walkBelowWater(boolean canNavigate) {
		return canNavigate || WalkingPathFinder.isUsedBy(theEntity) && (isInLiquid() || theEntity.isRiding());
	}

	@ModifyReturnValue(method = "getPathSearchRange", at = @At("RETURN"))
	private float seeAtLeastAsFarAsNewerVersions(float range) {
		return WalkingPathFinder.isUsedBy(theEntity) ? Math.max(range, WalkingPathFinder.getMinRange(theEntity)) : range;
	}

	@Unique
	private WalkingPoint etfu$getNextPoint() {
		if (currentPath == null || currentPath.isFinished()) {
			return null;
		}
		PathPoint point = currentPath.getPathPointFromIndex(currentPath.getCurrentPathIndex());
		return point instanceof WalkingPoint ? (WalkingPoint) point : null;
	}

	@Unique
	private void etfu$goOn() {
		currentPath.incrementPathIndex();
		etfu$startStuckCheck(getEntityPosition());
	}

	@Unique
	private void etfu$startStuckCheck(Vec3 position) {
		ticksAtLastPos = totalTicks;
		lastPosCheck.xCoord = position.xCoord;
		lastPosCheck.yCoord = position.yCoord;
		lastPosCheck.zCoord = position.zCoord;
	}

	/**
	 * Vanilla goes straight to the furthest point it can walk to, also through fire, and stays at its points longer.
	 */
	@WrapMethod(method = "pathFollow")
	private void followModernPath(Operation<Void> original) {
		WalkingPoint point = etfu$getNextPoint();
		if (point == null) {
			original.call();
			return;
		}
		if (totalTicks % ETFU$BLOCKED_CHECK_INTERVAL == 0 && totalTicks - etfu$reroutedAt >= ETFU$REROUTE_INTERVAL
				&& WalkingPathFinder.isBlocked(currentPath, theEntity, canPassClosedWoodenDoors)) {
			etfu$reroute();
			point = etfu$getNextPoint();
			if (point == null) {
				return;
			}
		}
		float width = theEntity.width;
		float reach = width > 0.75F ? width / 2 : 0.75F - width / 2;
		if (Math.abs(theEntity.posX - point.xCoord - 0.5D) < reach && Math.abs(theEntity.posZ - point.zCoord - 0.5D) < reach
				&& Math.abs(theEntity.boundingBox.minY - point.yCoord) < 1 || point.canCutCorner() && etfu$isPast(point)) {
			etfu$goOn();
		}
		etfu$checkIfStuck();
	}

	/**
	 * Somebody put a block in the way or closed a door.
	 */
	@Unique
	private void etfu$reroute() {
		etfu$reroutedAt = totalTicks;
		PathPoint end = currentPath.getFinalPathPoint();
		currentPath = getPathToXYZ(end.xCoord + 0.5D, end.yCoord, end.zCoord + 0.5D);
		etfu$startStuckCheck(getEntityPosition());
	}

	/**
	 * If the next point is ahead and this one behind.
	 */
	@Unique
	private boolean etfu$isPast(WalkingPoint point) {
		int next = currentPath.getCurrentPathIndex() + 1;
		if (next >= currentPath.getCurrentPathLength()) {
			return false;
		}
		Vec3 position = getEntityPosition();
		Vec3 toPoint = position.subtract(Vec3.createVectorHelper(point.xCoord + 0.5D, point.yCoord, point.zCoord + 0.5D));
		if (toPoint.lengthVector() >= 2) {
			return false;
		}
		PathPoint nextPoint = currentPath.getPathPointFromIndex(next);
		Vec3 toNext = position.subtract(Vec3.createVectorHelper(nextPoint.xCoord + 0.5D, nextPoint.yCoord, nextPoint.zCoord + 0.5D));
		double distance = toPoint.dotProduct(toPoint);
		return (toNext.dotProduct(toNext) < distance || distance < 0.5D) && toNext.normalize().dotProduct(toPoint.normalize()) < 0;
	}

	@Unique
	private void etfu$checkIfStuck() {
		Vec3 position = getEntityPosition();
		double speed = theEntity.getAIMoveSpeed();
		if (totalTicks - ticksAtLastPos > ETFU$STUCK_CHECK_INTERVAL) {
			double minDistance = (speed >= 1 ? speed : speed * speed) * ETFU$STUCK_CHECK_INTERVAL / 4;
			if (position.squareDistanceTo(lastPosCheck) < minDistance * minDistance) {
				clearPathEntity();
			}
			etfu$startStuckCheck(position);
		}
		WalkingPoint point = etfu$getNextPoint();
		if (point == null) {
			return;
		}
		if (!point.equals(etfu$timedPoint)) {
			etfu$timedPoint = point;
			etfu$timedSince = totalTicks;
			double distance = position.distanceTo(Vec3.createVectorHelper(point.xCoord + 0.5D, point.yCoord, point.zCoord + 0.5D));
			etfu$timeLimit = speed > 0 ? distance / speed * 20 * 3 : 0;
		} else if (etfu$timeLimit > 0 && totalTicks - etfu$timedSince > etfu$timeLimit) {
			etfu$timedPoint = null;
			clearPathEntity();
		}
	}

	/**
	 * Goes on while it falls down to the next point.
	 */
	@Inject(method = "onUpdateNavigation", at = @At("HEAD"))
	private void followModernPathInAir(CallbackInfo ci) {
		WalkingPoint point = etfu$getNextPoint();
		if (point != null && !theEntity.onGround && theEntity.boundingBox.minY > point.yCoord && !canNavigate()) {
			Vec3 position = currentPath.getPosition(theEntity);
			if (MathHelper.floor_double(theEntity.posX) == MathHelper.floor_double(position.xCoord)
					&& MathHelper.floor_double(theEntity.posZ) == MathHelper.floor_double(position.zCoord)) {
				etfu$goOn();
			}
		}
	}

	/**
	 * It has to know how high slabs and the like are, to only jump if it needs to.
	 */
	@WrapOperation(method = "onUpdateNavigation", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityMoveHelper;setMoveTo(DDDD)V"))
	private void moveToGround(EntityMoveHelper helper, double x, double y, double z, double speed, Operation<Void> original) {
		if (etfu$getNextPoint() != null) {
			int blockX = MathHelper.floor_double(x);
			int blockY = MathHelper.floor_double(y);
			int blockZ = MathHelper.floor_double(z);
			Block ground = worldObj.getBlock(blockX, blockY - 1, blockZ);
			if (ground.getMaterial() != Material.air) {
				y = blockY - 1 + WalkingPathFinder.getTop(worldObj, ground, blockX, blockY - 1, blockZ);
			}
		}
		original.call(helper, x, y, z, speed);
	}
}
