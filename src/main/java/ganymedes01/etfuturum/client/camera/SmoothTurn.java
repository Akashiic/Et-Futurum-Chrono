package ganymedes01.etfuturum.client.camera;

/**
 * Lets the cinematic camera follow the mouse slowly, the same on every frame rate.
 */
public final class SmoothTurn {

	private double target;
	private double done;
	private double last;

	/**
	 * @param share How much of the rest is turned now
	 */
	public double next(double movement, double share) {
		target += movement;
		double left = target - done;
		double eased = last + (left - last) / 2;
		double sign = Math.signum(left);
		if (sign * left > sign * last) {
			left = eased;
		}
		last = eased;
		done += left * share;
		return left * share;
	}

	public void reset() {
		target = 0;
		done = 0;
		last = 0;
	}
}
