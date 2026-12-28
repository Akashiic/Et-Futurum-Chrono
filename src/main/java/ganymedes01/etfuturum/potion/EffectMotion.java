package ganymedes01.etfuturum.potion;

import net.minecraft.entity.EntityLivingBase;

/**
 * How levitation and slow falling change the way something falls, with the numbers of 26.4.1.
 */
public final class EffectMotion {

	/** The strongest gravity that something falls with while it has slow falling. Everything else falls with 0.08. */
	private static final double SLOW_FALLING_GRAVITY = 0.01D;
	private static final double NORMAL_GRAVITY = 0.08D;
	private static final double LEVITATION_SPEED = 0.05D;
	private static final double LEVITATION_PULL = 0.2D;

	private EffectMotion() {
	}

	public static boolean isLevitating(EntityLivingBase entity) {
		return ModPotions.levitation != null && entity.isPotionActive(ModPotions.levitation);
	}

	/** Slow falling only counts on the way down. */
	public static boolean isFallingSlowly(EntityLivingBase entity, double motionY) {
		return motionY <= 0 && ModPotions.slowFalling != null && entity.isPotionActive(ModPotions.slowFalling);
	}

	/** What levitation makes out of a vertical speed, in place of gravity. */
	public static double levitate(EntityLivingBase entity, double motionY) {
		int level = entity.getActivePotionEffect(ModPotions.levitation).getAmplifier() + 1;
		return motionY + (LEVITATION_SPEED * level - motionY) * LEVITATION_PULL;
	}

	/** The gravity in the air while falling slowly. */
	public static double slowGravity(double gravity) {
		return Math.min(gravity, SLOW_FALLING_GRAVITY);
	}

	/** The pull that a liquid leaves over while falling slowly. */
	public static double slowSinking(double gravity) {
		return gravity * SLOW_FALLING_GRAVITY / NORMAL_GRAVITY;
	}
}
