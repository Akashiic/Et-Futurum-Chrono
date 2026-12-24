package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;

/**
 * For mobs on foot, see {@link EntityAIRiddenByMob} for the others.
 */
public class EntityAISpearAttack extends EntityAIBase {

	private final EntityCreature mob;
	private final SpearCharge charge;

	public EntityAISpearAttack(EntityCreature mob, double speed) {
		this.mob = mob;
		charge = new SpearCharge(mob, mob, speed);
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		return !mob.isRiding() && SpearCharge.canCharge(mob);
	}

	@Override
	public void updateTask() {
		charge.update();
	}

	@Override
	public void resetTask() {
		charge.stop();
	}
}
