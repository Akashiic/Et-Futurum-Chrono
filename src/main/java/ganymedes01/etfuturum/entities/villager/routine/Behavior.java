package ganymedes01.etfuturum.entities.villager.routine;

/**
 * Something that a villager does for a while. Many of them can run at the same time, they talk to each other through what the mind remembers.
 */
abstract class Behavior {

	private static final int DEFAULT_DURATION = 60;

	private final int minDuration;
	private final int maxDuration;
	private boolean isRunning;
	private long endTime;

	Behavior(int minDuration, int maxDuration) {
		this.minDuration = minDuration;
		this.maxDuration = maxDuration;
	}

	Behavior() {
		this(DEFAULT_DURATION, DEFAULT_DURATION);
	}

	/**
	 * Something that is done at once.
	 */
	@FunctionalInterface
	interface Action {

		/**
		 * @return false if there was no reason to do it, so that something else can be done
		 */
		boolean run(VillagerMind mind, long time);
	}

	static Behavior once(Action action) {
		return new Behavior() {

			@Override
			boolean tryStart(VillagerMind mind, long time) {
				return action.run(mind, time);
			}

			@Override
			boolean canStart(VillagerMind mind, long time) {
				return false;
			}
		};
	}

	/**
	 * Does nothing, which keeps others from being started for that time.
	 */
	static Behavior doNothing(int minDuration, int maxDuration) {
		return new Behavior(minDuration, maxDuration) {

			@Override
			boolean canStart(VillagerMind mind, long time) {
				return true;
			}

			@Override
			boolean canContinue(VillagerMind mind, long time) {
				return true;
			}
		};
	}

	final boolean isRunning() {
		return isRunning;
	}

	/**
	 * @return If it was started, or has already done what it does
	 */
	boolean tryStart(VillagerMind mind, long time) {
		if (!canStart(mind, time)) {
			return false;
		}
		isRunning = true;
		endTime = time + minDuration + (maxDuration > minDuration ? mind.random.nextInt(maxDuration + 1 - minDuration) : 0);
		start(mind, time);
		return true;
	}

	final void tickOrStop(VillagerMind mind, long time) {
		if ((!hasTimeLimit() || time <= endTime) && canContinue(mind, time)) {
			tick(mind, time);
		} else {
			doStop(mind, time);
		}
	}

	final void doStop(VillagerMind mind, long time) {
		if (isRunning) {
			isRunning = false;
			stop(mind, time);
		}
	}

	abstract boolean canStart(VillagerMind mind, long time);

	boolean canContinue(VillagerMind mind, long time) {
		return false;
	}

	boolean hasTimeLimit() {
		return true;
	}

	void start(VillagerMind mind, long time) {
	}

	void tick(VillagerMind mind, long time) {
	}

	void stop(VillagerMind mind, long time) {
	}
}
