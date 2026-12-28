package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.ai.walking.FlyingPathFinder;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Follows the paths of {@link AquaticPathFinder}.
 */
public class AquaticPathNavigator extends ExtendedPathNavigator {

	private static final int STUCK_CHECK_TICKS = 100;
	private static final int SHORTCUT_RANGE = 2;
	/** With a speed of 1. */
	private static final int MAX_TICKS_PER_BLOCK = 60;

	private final PathFinder pathFinder;
	private final Movement movement;
	private Vec3 lastPosition;
	private int lastCheck;
	private PathPoint timedPoint;
	private int timedSince;
	private double timeLimit;

	public AquaticPathNavigator(EntityLiving entity, World world, Movement movement) {
		super(entity, world);
		this.movement = movement;
		pathFinder = movement == Movement.FLY ? new FlyingPathFinder(world, entity) : new AquaticPathFinder(world, movement);
	}

	/**
	 * @param points How many blocks it looks at until it takes the best path so far, if it flies
	 */
	public void setMaxPathPoints(int points) {
		if (pathFinder instanceof FlyingPathFinder finder) {
			finder.setMaxVisitedPoints(points);
		}
	}

	@Override
	protected PathFinder getPathFinder() {
		return pathFinder;
	}

	@Override
	public PathEntity getEntityPathToXYZ(double x, double y, double z, float range, boolean canBreakDoors, boolean canEnterDoors, boolean avoidsWater, boolean canSwim,
			double xOffset, double yOffset, double zOffset) {
		worldObj.theProfiler.startSection("pathfind");
		PathEntity path = pathFinder.createEntityPathTo(theEntity, x, y, z, range);
		worldObj.theProfiler.endSection();
		return path;
	}

	@Override
	protected boolean canNavigate() {
		return !theEntity.isRiding();
	}

	@Override
	public boolean setPath(PathEntity path, double speedIn) {
		lastPosition = null;
		return super.setPath(path, speedIn);
	}

	@Override
	public void onUpdateNavigation() {
		totalTicks++;
		if (noPath()) {
			return;
		}
		pathFollow();
		if (!noPath()) {
			Vec3 point = currentPath.getPosition(theEntity);
			theEntity.getMoveHelper().setMoveTo(point.xCoord, point.yCoord, point.zCoord, speed);
		}
	}

	@Override
	protected void pathFollow() {
		PathPoint point = currentPath.getPathPointFromIndex(currentPath.getCurrentPathIndex());
		Vec3 position = getOwnPosition();
		double reach = theEntity.width > 0.75F ? theEntity.width / 2 : 0.75D - theEntity.width / 2;
		double reachUp = movement == Movement.SWIM ? 0.5D : 1;
		if (Math.abs(point.xCoord + 0.5D - theEntity.posX) < reach && Math.abs(point.zCoord + 0.5D - theEntity.posZ) < reach && Math.abs(point.yCoord - theEntity.boundingBox.minY) < reachUp
				|| canGoToNext(position, point)) {
			goOn(position);
		}
		checkForStuck(position);
	}

	private Vec3 getOwnPosition() {
		return Vec3.createVectorHelper(theEntity.posX, theEntity.boundingBox.minY + (movement == Movement.FLY ? 0 : theEntity.height / 2), theEntity.posZ);
	}

	private void goOn(Vec3 position) {
		currentPath.incrementPathIndex();
		lastPosition = position;
		lastCheck = totalTicks;
	}

	/**
	 * It takes a shortcut if the point is close and nothing is in the way, or if it is already behind.
	 */
	private boolean canGoToNext(Vec3 position, PathPoint point) {
		int next = currentPath.getCurrentPathIndex() + 1;
		if (next >= currentPath.getCurrentPathLength()) {
			return false;
		}
		Vec3 toPoint = position.subtract(getCenter(point));
		if (toPoint.lengthVector() >= SHORTCUT_RANGE) {
			return false;
		}
		if ((movement != Movement.WALK || theEntity.isInWater() || theEntity.handleLavaMovement()) && canGoStraightTo(position, currentPath.getPosition(theEntity))) {
			return true;
		}
		Vec3 toNext = position.subtract(getCenter(currentPath.getPathPointFromIndex(next)));
		double distance = toPoint.dotProduct(toPoint);
		return (toNext.dotProduct(toNext) < distance || distance < 0.5D) && toNext.normalize().dotProduct(toPoint.normalize()) < 0;
	}

	private static Vec3 getCenter(PathPoint point) {
		return Vec3.createVectorHelper(point.xCoord + 0.5D, point.yCoord, point.zCoord + 0.5D);
	}

	private boolean canGoStraightTo(Vec3 position, Vec3 target) {
		Vec3 start = Vec3.createVectorHelper(position.xCoord, position.yCoord, position.zCoord);
		Vec3 end = Vec3.createVectorHelper(target.xCoord, target.yCoord + theEntity.height / 2, target.zCoord);
		return worldObj.func_147447_a(start, end, movement == Movement.FLY, true, false) == null;
	}

	/**
	 * It gives up if it needs much longer than it should.
	 */
	private void checkForStuck(Vec3 position) {
		double speed = theEntity.getAIMoveSpeed();
		if (lastPosition == null) {
			lastPosition = position;
			lastCheck = totalTicks;
		} else if (totalTicks - lastCheck > STUCK_CHECK_TICKS) {
			double minDistance = (speed >= 1 ? speed : speed * speed) * STUCK_CHECK_TICKS / 4;
			if (position.squareDistanceTo(lastPosition) < minDistance * minDistance) {
				clearPathEntity();
			}
			lastPosition = position;
			lastCheck = totalTicks;
		}
		if (noPath()) {
			return;
		}
		PathPoint point = currentPath.getPathPointFromIndex(currentPath.getCurrentPathIndex());
		if (!point.equals(timedPoint)) {
			timedPoint = point;
			timedSince = totalTicks;
			timeLimit = speed > 0 ? position.distanceTo(getCenter(point)) / speed * MAX_TICKS_PER_BLOCK : 0;
		} else if (timeLimit > 0 && totalTicks - timedSince > timeLimit) {
			timedPoint = null;
			clearPathEntity();
		}
	}

	/**
	 * How a mob moves outside of water.
	 */
	public enum Movement {
		SWIM,
		WALK,
		FLY
	}
}
