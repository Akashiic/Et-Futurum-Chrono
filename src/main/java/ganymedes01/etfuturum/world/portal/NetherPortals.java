package ganymedes01.etfuturum.world.portal;

import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.List;

/**
 * How Nether portals find each other in newer versions.
 */
public final class NetherPortals {

	private static final int NETHER = -1;
	private static final int OVERWORLD = 0;
	private static final int NETHER_RADIUS = 16;
	/** What 1.7.10 uses in both dimensions. */
	private static final int RADIUS = 128;
	/** The one of CraftBukkit servers. */
	private static final String TRAVEL_AGENT = "org.bukkit.craftbukkit.v1_7_R4.CraftTravelAgent";

	private NetherPortals() {
	}

	static boolean hasPortals(World world) {
		return world.provider.dimensionId == NETHER || world.provider.dimensionId == OVERWORLD;
	}

	static int getOtherDimension(World world) {
		return world.provider.dimensionId == NETHER ? OVERWORLD : NETHER;
	}

	static double getScale(World from, World to) {
		return from.provider.getMovementFactor() / to.provider.getMovementFactor();
	}

	/**
	 * Teleporters of other mods stay as they are.
	 */
	public static boolean isModern(Teleporter teleporter, WorldServer world) {
		return hasPortals(world) && (teleporter.getClass() == Teleporter.class || teleporter.getClass().getName().equals(TRAVEL_AGENT));
	}

	public static void onPortalAdded(World world, int x, int y, int z) {
		if (!world.isRemote && hasPortals(world)) {
			PortalIndex.get(world).add(x, y, z, false);
		}
	}

	/* Travels */

	/**
	 * @param original Lets the game do it
	 */
	public static void travel(Entity entity, int dimension, Runnable original) {
		if (entity.worldObj.isRemote || entity.isDead || dimension != NETHER && dimension != OVERWORLD || PortalTravel.current != null) {
			original.run();
			return;
		}
		List<Entity> riders = PortalRide.dismountAll(entity);
		PortalTravel travel = new PortalTravel(entity, entity.posX, entity.boundingBox.minY, entity.posZ);
		travel(travel, original);
		if (!riders.isEmpty()) {
			PortalRide.add(new PortalRide(entity, travel.arrived, dimension, riders));
		}
	}

	/**
	 * Lets a rider come out where its mount did.
	 *
	 * @return The rider on the other side, or null if it isn't there
	 */
	static Entity follow(Entity rider, Entity mount, int dimension) {
		List<Entity> riders = PortalRide.dismountAll(rider);
		PortalTravel travel = PortalTravel.follow(rider, mount);
		rider.timeUntilPortal = rider.getPortalCooldown();
		travel(travel, () -> rider.travelToDimension(dimension));
		if (!riders.isEmpty()) {
			PortalRide.add(new PortalRide(rider, travel.arrived, dimension, riders));
		}
		return travel.arrived;
	}

	private static void travel(PortalTravel travel, Runnable original) {
		World world = travel.entity.worldObj;
		PortalTravel.current = travel;
		try {
			original.run();
		} finally {
			PortalTravel.current = null;
		}
		if (travel.entity instanceof EntityPlayerMP player && player.worldObj != world) {
			travel.arrived = player;
			player.playerNetServerHandler.sendPacket(new S29PacketSoundEffect("portal.travel", player.posX, player.posY, player.posZ, 0.25F, player.getRNG().nextFloat() * 0.4F + 0.8F));
		}
	}

	/* The other side */

	/**
	 * Used instead of {@link Teleporter#placeInPortal}.
	 *
	 * @param x Where it was in the other dimension
	 */
	public static void place(WorldServer world, Entity entity, double x, double y, double z) {
		PortalTravel previous = PortalTravel.current;
		if (previous == null || previous.entity != entity) {
			// Another mod uses the teleporter
			PortalTravel.current = new PortalTravel(entity, x, y - entity.yOffset, z);
		}
		try {
			PortalTravel travel = PortalTravel.current;
			if (find(world, entity.posX, entity.posY, entity.posZ, RADIUS) == null) {
				create(world, entity.posX, entity.posY, entity.posZ, PortalBuilder.RADIUS);
			}
			double[] target = travel.getTarget(world);
			entity.setLocationAndAngles(target[0], target[1], target[2], (float) target[3], entity.rotationPitch);
			entity.motionX = travel.getMotionX();
			entity.motionZ = travel.getMotionZ();
		} finally {
			PortalTravel.current = previous;
		}
	}

	/**
	 * @return A block of the portal, or null
	 */
	public static ChunkCoordinates find(WorldServer world, double x, double y, double z, int radius) {
		PortalTravel travel = PortalTravel.current;
		if (travel != null && travel.isRider()) {
			return new ChunkCoordinates(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
		}
		if (travel != null && travel.exit != null) {
			return getCorner(travel.exit);
		}
		int blockX = travel == null ? MathHelper.floor_double(x) : travel.getOrigin(world, x, true);
		int blockY = MathHelper.floor_double(travel == null ? y : travel.sourceY);
		int blockZ = travel == null ? MathHelper.floor_double(z) : travel.getOrigin(world, z, false);
		ChunkCoordinates portal = find(world, blockX, blockY, blockZ, radius, travel != null && travel.isFromOld);
		if (portal == null) {
			return null;
		}
		PortalRect rect = PortalRect.findAround(world, portal.posX, portal.posY, portal.posZ);
		if (travel != null) {
			travel.exit = rect;
		}
		return getCorner(rect);
	}

	/**
	 * @param radius Only used in the Nether if a plugin has changed it
	 */
	static ChunkCoordinates find(WorldServer world, int x, int y, int z, int radius, boolean isFromOld) {
		PortalIndex index = PortalIndex.get(world);
		long deadline = System.nanoTime() + Long.MAX_VALUE / 2;
		boolean isNether = world.provider.dimensionId == NETHER;
		int modernRadius = isNether && radius == RADIUS ? NETHER_RADIUS : radius;
		index.scan(world, x, z, modernRadius, deadline);
		ChunkCoordinates portal = index.findClosest(world, x, y, z, modernRadius, false);
		if (portal == null && modernRadius < radius && isFromOld && ConfigMechanics.keepOldPortalPairs) {
			index.scan(world, x, z, radius, deadline);
			portal = index.findClosest(world, x, y, z, radius, true);
		}
		return portal;
	}

	/**
	 * Does a part of the work of {@link #find} before it is needed.
	 *
	 * @return If nothing is left to do
	 */
	static boolean prepare(WorldServer world, int x, int z, boolean isFromOld, long deadline) {
		boolean isSmall = world.provider.dimensionId == NETHER && !(isFromOld && ConfigMechanics.keepOldPortalPairs);
		return PortalIndex.get(world).scan(world, x, z, isSmall ? NETHER_RADIUS : RADIUS, deadline);
	}

	static ChunkCoordinates findPrepared(WorldServer world, int x, int y, int z, boolean isFromOld) {
		return find(world, x, y, z, RADIUS, isFromOld);
	}

	public static void create(WorldServer world, double x, double y, double z, int radius) {
		PortalTravel travel = PortalTravel.current;
		if (travel != null && (travel.isRider() || travel.exit != null)) {
			return;
		}
		if (travel == null) {
			PortalBuilder.create(world, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z), PortalRect.AXIS_X, radius);
		} else {
			travel.exit = PortalBuilder.create(world, travel.getOrigin(world, x, true), MathHelper.floor_double(travel.sourceY), travel.getOrigin(world, z, false),
					travel.axis == 0 ? PortalRect.AXIS_X : travel.axis, radius);
		}
	}

	private static ChunkCoordinates getCorner(PortalRect rect) {
		return new ChunkCoordinates(rect.x, rect.y, rect.z);
	}

	/**
	 * For CraftBukkit servers, which ask plugins before they move the entity.
	 *
	 * @return x, y, z, yaw, motion x and motion z, or null if the entity isn't in a portal of this mod
	 */
	public static double[] getTarget(WorldServer world, Entity entity) {
		PortalTravel travel = PortalTravel.current;
		double[] target = travel == null || travel.entity != entity ? null : travel.getTarget(world);
		return target == null ? null : new double[]{target[0], target[1], target[2], target[3], travel.getMotionX(), travel.getMotionZ()};
	}

	/**
	 * For travels that other mods start with the teleporter itself.
	 *
	 * @return If {@link #endTravel} has to be called
	 */
	public static boolean startTravel(Entity entity, double x, double y, double z) {
		if (PortalTravel.current != null) {
			return false;
		}
		PortalTravel.current = new PortalTravel(entity, x, y - entity.yOffset, z);
		return true;
	}

	public static void endTravel() {
		PortalTravel.current = null;
	}
}
