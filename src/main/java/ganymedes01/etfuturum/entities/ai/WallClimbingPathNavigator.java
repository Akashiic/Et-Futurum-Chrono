package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Where the path ends, spiders go straight on to where they wanted to go, which makes them climb what is in their way.
 */
public class WallClimbingPathNavigator extends PathNavigate {

	private final EntityLiving climber;
	private Vec3 destination;
	private double climbSpeed = 1;

	public WallClimbingPathNavigator(EntityLiving climber, World world) {
		super(climber, world);
		this.climber = climber;
	}

	private void setDestination(double x, double y, double z) {
		destination = Vec3.createVectorHelper(MathHelper.floor_double(x) + 0.5D, MathHelper.floor_double(y), MathHelper.floor_double(z) + 0.5D);
	}

	@Override
	public PathEntity getPathToXYZ(double x, double y, double z) {
		setDestination(x, y, z);
		return super.getPathToXYZ(x, y, z);
	}

	@Override
	public PathEntity getPathToEntityLiving(Entity target) {
		setDestination(target.posX, target.boundingBox.minY, target.posZ);
		return super.getPathToEntityLiving(target);
	}

	@Override
	public boolean tryMoveToEntityLiving(Entity target, double speed) {
		climbSpeed = speed;
		super.tryMoveToEntityLiving(target, speed);
		return true;
	}

	@Override
	public boolean setPath(PathEntity path, double speed) {
		climbSpeed = speed;
		return super.setPath(path, speed);
	}

	@Override
	public void setSpeed(double speed) {
		climbSpeed = speed;
		super.setSpeed(speed);
	}

	@Override
	public void onUpdateNavigation() {
		super.onUpdateNavigation();
		if (destination == null || !noPath()) {
			return;
		}
		if (hasArrived()) {
			destination = null;
		} else {
			climber.getMoveHelper().setMoveTo(destination.xCoord, destination.yCoord, destination.zCoord, climbSpeed);
		}
	}

	private boolean hasArrived() {
		double x = destination.xCoord - climber.posX;
		double y = Math.min(0, climber.boundingBox.minY - destination.yCoord - 0.5D);
		double z = destination.zCoord - climber.posZ;
		return x * x + y * y + z * z < climber.width * climber.width;
	}
}
