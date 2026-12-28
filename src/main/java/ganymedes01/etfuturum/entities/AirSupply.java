package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.entity.Entity;

/**
 * How someone who can breathe again gets the air back.
 */
public final class AirSupply {

	public static final int FULL = 300;
	private static final int REFILL = 4;
	/** The game takes this away from everyone who is under water, whether something else lets them breathe or not. */
	private static final int LOST = 1;

	private AirSupply() {
	}

	public static int getRefilled(int air) {
		return Math.min(air + REFILL, FULL);
	}

	/**
	 * For each tick in which something that the game doesn't know lets someone under water breathe.
	 */
	public static void refillUnderWater(Entity entity) {
		entity.setAir(ConfigFunctions.enableModernAirSupply ? getRefilled(entity.getAir() + LOST) : FULL);
	}
}
