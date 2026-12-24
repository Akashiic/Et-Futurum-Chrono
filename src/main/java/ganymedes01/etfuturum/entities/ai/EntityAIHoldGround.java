package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.EntityRaider;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;

import java.util.List;

/**
 * Members of a patrol stop and look at their target, and only attack when it comes near or attacks them.
 */
public class EntityAIHoldGround extends EntityAIBase {

	private static final int SHOUT_RANGE = 8;

	private final EntityRaider mob;
	private final double rangeSq;

	public EntityAIHoldGround(EntityRaider mob, double range) {
		this.mob = mob;
		rangeSq = range * range;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		return mob.isPatrolling() && !mob.isRaiding() && !mob.isAggressive() && mob.getAttackTarget() != null && !(mob.getAITarget() instanceof EntityPlayer);
	}

	@Override
	public void startExecuting() {
		mob.getNavigator().clearPathEntity();
		for (EntityRaider other : getOthers()) {
			other.setAttackTarget(mob.getAttackTarget());
		}
	}

	@Override
	public void resetTask() {
		EntityLivingBase target = mob.getAttackTarget();
		if (target != null) {
			for (EntityRaider other : getOthers()) {
				other.setAttackTarget(target);
				other.setAggressive(true);
			}
			mob.setAggressive(true);
		}
	}

	@Override
	public void updateTask() {
		EntityLivingBase target = mob.getAttackTarget();
		if (target == null) {
			return;
		}
		if (mob.getDistanceSqToEntity(target) > rangeSq) {
			mob.getLookHelper().setLookPositionWithEntity(target, 30, 30);
			if (mob.getRNG().nextInt(50) == 0) {
				mob.playLivingSound();
			}
		} else {
			mob.setAggressive(true);
		}
	}

	@SuppressWarnings("unchecked")
	private List<EntityRaider> getOthers() {
		return mob.worldObj.selectEntitiesWithinAABB(EntityRaider.class, mob.boundingBox.expand(SHOUT_RANGE, SHOUT_RANGE, SHOUT_RANGE), other -> other != mob && other.isEntityAlive());
	}
}
