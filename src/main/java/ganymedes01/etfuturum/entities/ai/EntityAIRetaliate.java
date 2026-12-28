package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;

import java.util.List;

/**
 * Attacks who has hurt it, and gives up when it has not seen them for 15 seconds.
 */
public class EntityAIRetaliate extends EntityAITarget {

	private static final int MEMORY = 300;
	private static final double CALL_HEIGHT = 10;

	private final double range;
	private final boolean callsForHelp;
	private int lastHurtTime = -1;
	private int unseenTime;

	public EntityAIRetaliate(EntityCreature creature, double range, boolean callsForHelp) {
		super(creature, false);
		this.range = range;
		this.callsForHelp = callsForHelp;
		setMutexBits(1);
	}

	@Override
	protected double getTargetDistance() {
		return range;
	}

	@Override
	public boolean shouldExecute() {
		return taskOwner.func_142015_aE/*getRevengeTimer*/() != lastHurtTime && isSuitableTarget(taskOwner.getAITarget(), false);
	}

	@Override
	public void startExecuting() {
		EntityLivingBase attacker = taskOwner.getAITarget();
		taskOwner.setAttackTarget(attacker);
		ignoreLastHit();
		unseenTime = 0;
		if (callsForHelpAgainst(attacker)) {
			callOthers(attacker);
		}
		super.startExecuting();
	}

	protected boolean callsForHelpAgainst(EntityLivingBase attacker) {
		return callsForHelp;
	}

	protected final void ignoreLastHit() {
		lastHurtTime = taskOwner.func_142015_aE/*getRevengeTimer*/();
	}

	@SuppressWarnings("unchecked")
	private void callOthers(EntityLivingBase attacker) {
		for (EntityCreature other : (List<EntityCreature>) taskOwner.worldObj.getEntitiesWithinAABB(taskOwner.getClass(), taskOwner.boundingBox.expand(range, CALL_HEIGHT, range))) {
			if (other != taskOwner && other.getAttackTarget() == null && !other.isOnSameTeam(attacker)) {
				other.setAttackTarget(attacker);
			}
		}
	}

	@Override
	public boolean continueExecuting() {
		if (!super.continueExecuting()) {
			return false;
		}
		unseenTime = taskOwner.getEntitySenses().canSee(taskOwner.getAttackTarget()) ? 0 : unseenTime + 1;
		return unseenTime <= MEMORY;
	}
}
