package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Does one of several things at random when it has nothing to do, and takes a break now and then.
 */
public class EntityAIIdleChoice extends EntityAIBase {

	private static final int BREAK_WEIGHT = 1;
	private static final int MIN_BREAK = 30;
	private static final int MAX_BREAK = 60;

	private static final class Choice {

		private final int weight;
		private final BooleanSupplier start;

		private Choice(int weight, BooleanSupplier start) {
			this.weight = weight;
			this.start = start;
		}
	}

	private final EntityLiving mob;
	private final BooleanSupplier isIdle;
	private final BooleanSupplier isBusy;
	private final List<Choice> choices = new ArrayList<>();
	private int breakTicks;

	/**
	 * @param isBusy If it still does what it has chosen
	 */
	public EntityAIIdleChoice(EntityLiving mob, int mutexBits, BooleanSupplier isIdle, BooleanSupplier isBusy) {
		this.mob = mob;
		this.isIdle = isIdle;
		this.isBusy = isBusy;
		setMutexBits(mutexBits);
	}

	/**
	 * @param start Returns false if that is not possible now, then it tries something else
	 */
	public EntityAIIdleChoice add(int weight, BooleanSupplier start) {
		choices.add(new Choice(weight, start));
		return this;
	}

	@Override
	public boolean shouldExecute() {
		return isIdle.getAsBoolean();
	}

	@Override
	public void startExecuting() {
		breakTicks = 0;
	}

	@Override
	public void updateTask() {
		if (breakTicks > 0) {
			breakTicks--;
		} else if (isBusy.getAsBoolean() || !choose()) {
			breakTicks = MIN_BREAK + mob.getRNG().nextInt(MAX_BREAK - MIN_BREAK + 1);
		}
	}

	private boolean choose() {
		List<Choice> left = new ArrayList<>(choices);
		while (true) {
			int total = BREAK_WEIGHT;
			for (Choice choice : left) {
				total += choice.weight;
			}
			int random = mob.getRNG().nextInt(total) - BREAK_WEIGHT;
			if (random < 0) {
				return false;
			}
			int index = 0;
			while (random >= left.get(index).weight) {
				random -= left.get(index++).weight;
			}
			if (left.remove(index).start.getAsBoolean()) {
				return true;
			}
		}
	}
}
