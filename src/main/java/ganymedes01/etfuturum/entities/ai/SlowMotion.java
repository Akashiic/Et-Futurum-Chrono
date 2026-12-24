package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.Entity;

/**
 * Mobs stop as soon as they are slower than 0.005 blocks per tick, so the ones that swim or crawl never get going. Newer versions only stop them
 * below 0.003, this does the same for the mob that uses it.
 */
public class SlowMotion {

	private static final double MIN_SPEED = 0.003D;

	private double x, y, z;

	/**
	 * Gives the mob back the motion that was taken from it. Call it in updateAITick.
	 */
	public void restore(Entity entity) {
		entity.motionX = restore(entity.motionX, x);
		entity.motionY = restore(entity.motionY, y);
		entity.motionZ = restore(entity.motionZ, z);
	}

	private static double restore(double motion, double last) {
		return motion == 0 && Math.abs(last) >= MIN_SPEED ? last : motion;
	}

	/**
	 * Call it after the mob has moved.
	 */
	public void remember(Entity entity) {
		x = entity.motionX;
		y = entity.motionY;
		z = entity.motionZ;
	}
}
