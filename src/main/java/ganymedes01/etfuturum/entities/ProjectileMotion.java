package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.ducks.IMovingPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

/**
 * Things that are thrown or shot start in the middle of the one who does it, and move with players.
 */
public final class ProjectileMotion {

	/** The numbers for the spread are between -1 and 1 now, and end at this distance from the middle once 1.7.10 has multiplied them by 0.0075. */
	public static final double SPREAD = 0.0172275 / 0.0075;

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
}
