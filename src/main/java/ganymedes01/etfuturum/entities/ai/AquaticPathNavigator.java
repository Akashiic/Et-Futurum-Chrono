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

	private final PathFinder pathFinder;
	private Vec3 lastPosition;
	private int lastCheck;

	/**
	 * @param canWalk False for mobs that can only move in water
	 */
	public AquaticPathNavigator(EntityLiving entity, World world, boolean canWalk) {
		super(entity, world);
		pathFinder = new AquaticPathFinder(world, canWalk);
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
		} else if (theEntity.isInWater()) {
			for (int next = Math.min(index + MAX_SKIPPED_POINTS, currentPath.getCurrentPathLength() - 1); next > index; next--) {
				if (canSwimTo(currentPath.getVectorFromIndex(theEntity, next))) {
					currentPath.setCurrentPathIndex(next);
					break;
				}
			}
		}
		checkForStuck();
	}

	private boolean canSwimTo(Vec3 point) {
		Vec3 start = Vec3.createVectorHelper(theEntity.posX, theEntity.boundingBox.minY + theEntity.height / 2, theEntity.posZ);
		Vec3 end = Vec3.createVectorHelper(point.xCoord, point.yCoord + theEntity.height / 2, point.zCoord);
		return worldObj.getBlock((int) Math.floor(end.xCoord), (int) Math.floor(end.yCoord), (int) Math.floor(end.zCoord)).getMaterial().isLiquid()
				&& worldObj.rayTraceBlocks(start, end) == null;
	}

	private void checkForStuck() {
		if (lastPosition == null || totalTicks - lastCheck > STUCK_CHECK_TICKS) {
			if (lastPosition != null && lastPosition.squareDistanceTo(theEntity.posX, theEntity.posY, theEntity.posZ) < STUCK_DISTANCE * STUCK_DISTANCE) {
				clearPathEntity();
			}
			lastPosition = Vec3.createVectorHelper(theEntity.posX, theEntity.posY, theEntity.posZ);
			lastCheck = totalTicks;
		}
	}
}
