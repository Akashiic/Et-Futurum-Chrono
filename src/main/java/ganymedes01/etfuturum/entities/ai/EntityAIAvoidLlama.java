package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.EntityLlama;
import net.minecraft.entity.passive.EntityWolf;

/**
 * Wild wolves run from llamas, more likely from the strong ones.
 */
public class EntityAIAvoidLlama extends EntityAICustomAvoidEntity {

	private final EntityWolf wolf;

	public EntityAIAvoidLlama(EntityWolf wolf) {
		super(wolf, EntityLlama.class, 24, 1.5D, 1.5D, llama -> true);
		this.wolf = wolf;
	}

	@Override
	public boolean shouldExecute() {
		return !wolf.isTamed() && super.shouldExecute() && ((EntityLlama) targetEntity).getStrength() >= wolf.getRNG().nextInt(5);
	}

	@Override
	public void startExecuting() {
		wolf.setAttackTarget(null);
		super.startExecuting();
	}

	@Override
	public void updateTask() {
		wolf.setAttackTarget(null);
		super.updateTask();
	}
}
