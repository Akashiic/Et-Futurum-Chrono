package ganymedes01.etfuturum.entities.villager.routine;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Tries its behaviors in a random order until one starts, and does nothing else as long as that runs.
 */
final class RunOne extends Behavior {

	private final Predicate<VillagerMind> condition;
	private final List<Behavior> behaviors = new ArrayList<>();
	private final List<Integer> weights = new ArrayList<>();
	private Behavior current;

	RunOne() {
		this(mind -> true);
	}

	/**
	 * @param condition What has to be true to start one
	 */
	RunOne(Predicate<VillagerMind> condition) {
		this.condition = condition;
	}

	/**
	 * @param weight How likely it is tried before the others
	 */
	RunOne add(int weight, Behavior behavior) {
		weights.add(weight);
		behaviors.add(behavior);
		return this;
	}

	@Override
	boolean tryStart(VillagerMind mind, long time) {
		if (!condition.test(mind)) {
			return false;
		}
		int total = 0;
		for (int weight : weights) {
			total += weight;
		}
		int tried = 0;
		for (int i = behaviors.size(); i > 0; i--) {
			int choice = mind.random.nextInt(total);
			int index = 0;
			while ((tried & 1 << index) != 0 || (choice -= weights.get(index)) >= 0) {
				index++;
			}
			tried |= 1 << index;
			total -= weights.get(index);
			Behavior behavior = behaviors.get(index);
			if (behavior.tryStart(mind, time)) {
				if (behavior.isRunning()) {
					current = behavior;
					return super.tryStart(mind, time);
				}
				return true;
			}
		}
		return false;
	}

	@Override
	boolean canStart(VillagerMind mind, long time) {
		return true;
	}

	@Override
	boolean hasTimeLimit() {
		return false;
	}

	@Override
	boolean canContinue(VillagerMind mind, long time) {
		return current.isRunning();
	}

	@Override
	void tick(VillagerMind mind, long time) {
		current.tickOrStop(mind, time);
	}

	@Override
	void stop(VillagerMind mind, long time) {
		current.doStop(mind, time);
		current = null;
	}
}
