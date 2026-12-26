package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Attacks the nearest player it sees, at any height. The range does not depend on the follow range, which is also how far mobs look for paths.
 */
public class EntityAITargetPlayer extends EntityAITarget {

	private static final int CHANCE = 3;

	private final double range;
	private EntityPlayer target;

	public EntityAITargetPlayer(EntityCreature creature, double range) {
		super(creature, true);
		this.range = range;
		setMutexBits(1);
	}

	@Override
	protected double getTargetDistance() {
		return range;
	}

	@Override
	public boolean shouldExecute() {
		if (taskOwner.getRNG().nextInt(CHANCE) != 0) {
			return false;
		}
		target = PlayerSearch.findNearest(taskOwner, range, player -> isSuitableTarget(player, false));
		return target != null;
	}

	@Override
	public void startExecuting() {
		taskOwner.setAttackTarget(target);
		super.startExecuting();
	}
}
