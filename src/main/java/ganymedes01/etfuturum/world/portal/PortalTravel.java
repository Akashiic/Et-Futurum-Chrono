package ganymedes01.etfuturum.world.portal;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * An entity on its way through a portal, and where in the portal it was.
 */
public final class PortalTravel {

	static PortalTravel current;

	final Entity entity;
	/** 0 if it didn't come out of a portal */
	final int axis;
	/** From 0 to 1, how far along the portal and how high. */
	final double along;
	final double up;
	/** Distance to the middle of the portal. */
	final double forward;
	/** If the portal is from before the index. */
	final boolean isFromOld;

	final double sourceX;
	final double sourceY;
	final double sourceZ;
	private final World sourceWorld;
	private final float yaw;
	private final double motionX;
	private final double motionZ;

	/** Null until it is found or created. */
	PortalRect exit;
	/** Riders come out where their mount did. */
	private Entity mount;
	/** What the game replaced the entity with on the other side, players stay the same. */
	Entity arrived;

	PortalTravel(Entity entity, double x, double feetY, double z) {
		this.entity = entity;
		sourceWorld = entity.worldObj;
		sourceX = x;
		sourceY = feetY;
		sourceZ = z;
		yaw = entity.rotationYaw;
		motionX = entity.motionX;
		motionZ = entity.motionZ;

		int[] position = findPortal(x, feetY, z);
		if (position == null) {
			axis = 0;
			along = 0.5;
			up = 0;
			forward = 0;
			isFromOld = false;
			return;
		}
		// Something may have placed it without the index getting to know
		NetherPortals.onPortalAdded(sourceWorld, position[0], position[1], position[2]);
		isFromOld = NetherPortals.hasPortals(sourceWorld) && PortalIndex.get(sourceWorld).isOld(position[0], position[1], position[2]);

		PortalRect rect = PortalRect.findAround(sourceWorld, position[0], position[1], position[2]);
		axis = rect.axis;
		boolean alongX = axis == PortalRect.AXIS_X;
		double freeWidth = rect.width - entity.width;
		double freeHeight = rect.height - entity.height;
		along = freeWidth > 0 ? MathHelper.clamp_double(((alongX ? x - rect.x : z - rect.z) - entity.width / 2.0) / freeWidth, 0, 1) : 0.5;
		up = freeHeight > 0 ? MathHelper.clamp_double((feetY - rect.y) / freeHeight, 0, 1) : 0;
		forward = (alongX ? z - rect.z : x - rect.x) - 0.5;
	}

	/**
	 * @param mount Has arrived already
	 */
	static PortalTravel follow(Entity rider, Entity mount) {
		PortalTravel travel = new PortalTravel(rider, rider.posX, rider.boundingBox.minY, rider.posZ);
		travel.mount = mount;
		return travel;
	}

	private int[] findPortal(double x, double feetY, double z) {
		double radius = entity.width / 2.0;
		int[] closest = null;
		double closestDistance = Double.MAX_VALUE;
		for (int blockX = MathHelper.floor_double(x - radius); blockX <= MathHelper.floor_double(x + radius); blockX++) {
			for (int blockY = MathHelper.floor_double(feetY); blockY <= MathHelper.floor_double(feetY + entity.height); blockY++) {
				for (int blockZ = MathHelper.floor_double(z - radius); blockZ <= MathHelper.floor_double(z + radius); blockZ++) {
					double distance = (blockX + 0.5 - x) * (blockX + 0.5 - x) + (blockY + 0.5 - feetY) * (blockY + 0.5 - feetY) + (blockZ + 0.5 - z) * (blockZ + 0.5 - z);
					if (distance < closestDistance && PortalRect.isPortal(sourceWorld, blockX, blockY, blockZ)) {
						closest = new int[]{blockX, blockY, blockZ};
						closestDistance = distance;
					}
				}
			}
		}
		return closest;
	}

	boolean isRider() {
		return mount != null;
	}

	/**
	 * @return The position of the feet and the yaw, or null if there is no exit
	 */
	double[] getTarget(World world) {
		if (mount != null) {
			return new double[]{mount.posX, mount.boundingBox.minY, mount.posZ, yaw};
		}
		if (exit == null) {
			return null;
		}
		boolean alongX = exit.axis == PortalRect.AXIS_X;
		double offset = entity.width / 2.0 + (exit.width - entity.width) * along;
		double x = exit.x + (alongX ? offset : 0.5 + forward);
		double y = exit.y + (exit.height - entity.height) * up;
		double z = exit.z + (alongX ? 0.5 + forward : offset);
		double[] position = FreePosition.find(world, entity, x, y, z);
		return new double[]{position[0], position[1], position[2], isTurned() ? yaw + 90 : yaw};
	}

	private boolean isTurned() {
		return mount == null && (axis == 0 ? PortalRect.AXIS_X : axis) != exit.axis;
	}

	double getMotionX() {
		return isTurned() ? -motionZ : motionX;
	}

	double getMotionZ() {
		return isTurned() ? motionX : motionZ;
	}

	/**
	 * The game cuts the decimals off, which is a block too far for negative coordinates.
	 */
	int getOrigin(World world, double scaled, boolean isX) {
		double exact = (isX ? sourceX : sourceZ) * NetherPortals.getScale(sourceWorld, world);
		return MathHelper.floor_double(Math.abs(exact - scaled) <= 1 ? exact : scaled);
	}
}
