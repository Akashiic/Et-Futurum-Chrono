package ganymedes01.etfuturum.entities;

/**
 * Remembers in which tick of a mob an animation started.
 */
public class AnimationTimer {

	private static final int STOPPED = Integer.MIN_VALUE;

	private int startTick = STOPPED;

	public void start(int tick) {
		startTick = tick;
	}

	public void startIfStopped(int tick) {
		if (!isStarted()) {
			start(tick);
		}
	}

	public void stop() {
		startTick = STOPPED;
	}

	/**
	 * Keeps the animation going as long as the condition is true.
	 */
	public void animateWhen(boolean condition, int tick) {
		if (condition) {
			startIfStopped(tick);
		} else {
			stop();
		}
	}

	public boolean isStarted() {
		return startTick != STOPPED;
	}

	/**
	 * @param ticks The age of the mob, with the partial tick
	 */
	public float getSeconds(float ticks) {
		return Math.max(0, ticks - startTick) / 20F;
	}
}
