package ganymedes01.etfuturum.world.portal;

import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.EntityCamel;
import ganymedes01.etfuturum.entities.EntityHappyGhast;
import ganymedes01.etfuturum.entities.EntityMobSeat;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.entities.EntityNewBoatSeat;
import ganymedes01.etfuturum.entities.SeatedMount;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.List;

/**
 * Riders that follow their mount through a portal. The game only can move one entity at a time, so they get off and on again.
 */
final class PortalRide {

	private static final double SEAT_RANGE = 8;
	/** In ticks, clients should know the mount long before. */
	private static final int MAX_WAIT = 100;

	private static final List<PortalRide> RIDES = new ArrayList<>();

	private final Entity oldMount;
	/** Null if it could not go. */
	private final Entity mount;
	private final World source;
	private final int dimension;
	private List<Entity> riders;
	private boolean hasFollowed;
	private int ticks;

	PortalRide(Entity oldMount, Entity mount, int dimension, List<Entity> riders) {
		this.oldMount = oldMount;
		this.mount = mount;
		this.dimension = dimension;
		this.riders = riders;
		source = riders.get(0).worldObj;
	}

	/**
	 * For riders that are already where their mount is.
	 */
	static void addArrived(Entity mount, List<Entity> riders) {
		PortalRide ride = new PortalRide(mount, mount, mount.dimension, riders);
		ride.hasFollowed = true;
		add(ride);
	}

	static void add(PortalRide ride) {
		RIDES.add(ride);
	}

	static void clear() {
		RIDES.clear();
	}

	/**
	 * @return The riders, the one in front is the first
	 */
	static List<Entity> dismountAll(Entity mount) {
		return ConfigMechanics.portalsTakeRiders ? dismount(mount) : new ArrayList<>();
	}

	static List<Entity> dismount(Entity mount) {
		List<Entity> riders = new ArrayList<>();
		if (mount.riddenByEntity != null) {
			riders.add(mount.riddenByEntity);
		}
		if (mount instanceof SeatedMount || mount instanceof EntityNewBoat) {
			for (Entity entity : (List<Entity>) mount.worldObj.getEntitiesWithinAABBExcludingEntity(mount, mount.boundingBox.expand(SEAT_RANGE, SEAT_RANGE, SEAT_RANGE))) {
				if (entity.ridingEntity instanceof EntityMobSeat seat && seat.getMount() == mount || entity.ridingEntity instanceof EntityNewBoatSeat boatSeat && boatSeat.getBoat() == mount) {
					riders.add(entity);
				}
			}
		}
		for (Entity rider : riders) {
			rider.mountEntity(null);
		}
		// Plugins can forbid it
		riders.removeIf(rider -> rider.ridingEntity != null);
		return riders;
	}

	/**
	 * Not while the world updates its entities, as this takes players out of it.
	 */
	static void tickAll() {
		// There can be new ones meanwhile, for the riders of riders
		for (PortalRide ride : new ArrayList<>(RIDES)) {
			if (ride.tick()) {
				RIDES.remove(ride);
			}
		}
	}

	private boolean tick() {
		if (mount == null) {
			if (oldMount.isEntityAlive() && oldMount.worldObj == source) {
				for (Entity rider : riders) {
					if (isAvailable(rider, source)) {
						seat(rider, oldMount);
					}
				}
			}
			return true;
		}
		if (mount.isDead) {
			// Whoever had to follow stays where it is
			return true;
		}
		if (!hasFollowed) {
			hasFollowed = true;
			List<Entity> arrived = new ArrayList<>();
			for (Entity rider : riders) {
				Entity onOtherSide = isAvailable(rider, source) ? NetherPortals.follow(rider, mount, dimension) : null;
				if (onOtherSide != null) {
					arrived.add(onOtherSide);
				}
			}
			riders = arrived;
		}
		ticks++;
		while (!riders.isEmpty()) {
			Entity rider = riders.get(0);
			if (isAvailable(rider, mount.worldObj)) {
				if (rider instanceof EntityPlayerMP player && ticks < MAX_WAIT && !isKnownTo(player)) {
					return false;
				}
				seat(rider, mount);
				if (rider instanceof EntityPlayer) {
					mount.timeUntilPortal = rider.getPortalCooldown();
				}
			}
			riders.remove(0);
		}
		return true;
	}

	private static boolean isAvailable(Entity rider, World world) {
		return rider.isEntityAlive() && rider.worldObj == world && rider.ridingEntity == null;
	}

	/**
	 * The client ignores that it rides something it doesn't know yet.
	 */
	private boolean isKnownTo(EntityPlayerMP player) {
		return ((WorldServer) mount.worldObj).getEntityTracker().getTrackingPlayers(mount).contains(player);
	}

	private static void seat(Entity rider, Entity mount) {
		if (mount.riddenByEntity == null) {
			rider.mountEntity(mount);
		} else if (mount instanceof EntityNewBoat boat) {
			boat.addToBoat(rider);
		} else if (mount instanceof EntityCamel camel && rider instanceof EntityLivingBase living) {
			camel.addRider(living);
		} else if (mount instanceof EntityHappyGhast ghast && rider instanceof EntityPlayer player) {
			ghast.addRider(player);
		}
	}
}
