package ganymedes01.etfuturum.client.options;

/**
 * How far the mouse wheel goes.
 */
public final class ScrollWheel {

	/** What a mouse says for one step of its wheel */
	private static final double STEP = 120;

	/** What was not enough for the next slot */
	private static double remaining;

	private ScrollWheel() {
	}

	/**
	 * @return In steps, which don't have to be whole ones
	 */
	public static double scale(int wheel) {
		return (ModernOption.DISCRETE_SCROLLING.isOn() ? Integer.signum(wheel) : wheel / STEP) * ModernOption.WHEEL_SENSITIVITY.getFactor();
	}

	/**
	 * For the hotbar, that needs whole steps.
	 *
	 * @return The same if the options were not changed
	 */
	public static int getSlots(int wheel) {
		if (wheel == 0 || !ModernOption.DISCRETE_SCROLLING.isOn() && ModernOption.WHEEL_SENSITIVITY.isDefault()) {
			return wheel;
		}
		double steps = scale(wheel);
		if (steps * remaining < 0) {
			remaining = 0;
		}
		remaining += steps;
		int slots = (int) remaining;
		remaining -= slots;
		return slots;
	}
}
