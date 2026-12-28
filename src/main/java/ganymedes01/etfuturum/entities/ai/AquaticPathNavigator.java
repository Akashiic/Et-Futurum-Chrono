package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Follows the paths of {@link AquaticPathFinder}.
 */
public class AquaticPathNavigator extends ExtendedPathNavigator {

	private static final int STUCK_CHECK_TICKS = 100;
	private static final double STUCK_DISTANCE = 1.5D;
	private static final int MAX_SKIPPED_POINTS = 5;

	private final AquaticPathFinder pathFinder;
	private final boolean canFly;
	private Vec3 lastPosition;
	private int lastCheck;

	public AquaticPathNavigator(EntityLiving entity, World world, Movement movement) {
		super(entity, world);
		pathFinder = new AquaticPathFinder(world, movement);
		canFly = movement == Movement.FLY || movement == Movement.FLY_DRY;
	}

	/**
	 * @param points How many blocks it looks at until it takes the best path so far
	 */
	public void setMaxPathPoints(int points) {
		pathFinder.setMaxVisitedPoints(points);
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
		int index = currentPath.getCurrentPathIndex();
		Vec3 point = currentPath.getVectorFromIndex(theEntity, index);
		double reach = theEntity.width > 0.75F ? theEntity.width / 2 : 0.75D - theEntity.width / 2;
		if (Math.abs(point.xCoord - theEntity.posX) < reach && Math.abs(point.zCoord - theEntity.posZ) < reach && Math.abs(point.yCoord - theEntity.boundingBox.minY) < 1) {
			currentPath.incrementPathIndex();
		} else if (canFly || theEntity.isInWater()) {
			for (int next = Math.min(index + MAX_SKIPPED_POINTS, currentPath.getCurrentPathLength() - 1); next > index; next--) {
				if (canGoStraightTo(currentPath.getVectorFromIndex(theEntity, next))) {
					currentPath.setCurrentPathIndex(next);
					break;
				}
			}
		}
		checkForStuck();
	}

	private boolean canGoStraightTo(Vec3 point) {
		if (canFly) {
			double size = theEntity.width / 2;
			return isClear(point, -size, -size) && isClear(point, -size, size) && isClear(point, size, -size) && isClear(point, size, size);
		}
		Vec3 start = Vec3.createVectorHelper(theEntity.posX, theEntity.boundingBox.minY + theEntity.height / 2, theEntity.posZ);
		Vec3 end = Vec3.createVectorHelper(point.xCoord, point.yCoord + theEntity.height / 2, point.zCoord);
		return worldObj.getBlock((int) Math.floor(end.xCoord), (int) Math.floor(end.yCoord), (int) Math.floor(end.zCoord)).getMaterial().isLiquid()
				&& worldObj.rayTraceBlocks(start, end) == null;
	}

	private boolean isClear(Vec3 point, double xOffset, double zOffset) {
		double y = theEntity.height / 2;
		return worldObj.rayTraceBlocks(Vec3.createVectorHelper(theEntity.posX + xOffset, theEntity.boundingBox.minY + y, theEntity.posZ + zOffset),
				Vec3.createVectorHelper(point.xCoord + xOffset, point.yCoord + y, point.zCoord + zOffset)) == null;
	}

	private void checkForStuck() {
		if (lastPosition == null || totalTicks - lastCheck > STUCK_CHECK_TICKS) {
			if (lastPosition != null && lastPosition.distanceTo(Vec3.createVectorHelper(theEntity.posX, theEntity.posY, theEntity.posZ)) < getStuckDistance()) {
				clearPathEntity();
			}
			lastPosition = Vec3.createVectorHelper(theEntity.posX, theEntity.posY, theEntity.posZ);
			lastCheck = totalTicks;
		}
	}

	/**
	 * @return How far the mob has to get in five seconds, or it gives up
	 */
	protected double getStuckDistance() {
		return STUCK_DISTANCE;
	}

	/**
	 * How a mob moves outside of water. All of them can swim, except for the last one.
	 */
	public enum Movement {
		SWIM,
		WALK,
		FLY,
		FLY_DRY
	}
}
