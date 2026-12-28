package ganymedes01.etfuturum.entities.villager.routine;

import net.minecraft.entity.ai.EntityAIBase;

/**
 * Lets a villager do what it has on its mind, unless another task of this version is more important.
 */
public class EntityAIFollowRoutine extends EntityAIBase {

	private final VillagerMind mind;

	public EntityAIFollowRoutine(VillagerMind mind) {
		this.mind = mind;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		return true;
	}

	@Override
	public boolean isInterruptible() {
		return !mind.isSleeping();
	}

	@Override
	public void updateTask() {
		mind.tick();
	}

	@Override
	public void resetTask() {
		mind.stopAll();
		mind.villager.getNavigator().clearPathEntity();
	}
}
