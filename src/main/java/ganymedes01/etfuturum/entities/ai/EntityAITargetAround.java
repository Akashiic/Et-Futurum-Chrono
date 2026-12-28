package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.MobVisibility;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;

import java.util.List;

/**
 * Finds targets at any height in its range. The one of 1.7.10 only looks four blocks up and down, which is not enough in water.
 */
public class EntityAITargetAround extends EntityAITarget {

	private final Class<? extends EntityLivingBase> type;
	private final int chance;
	private final IEntitySelector selector;
	private EntityLivingBase target;

	public EntityAITargetAround(EntityCreature creature, Class<? extends EntityLivingBase> type, int chance, boolean needsSight, IEntitySelector selector) {
		super(creature, needsSight);
		this.type = type;
		this.chance = chance;
		this.selector = selector;
		setMutexBits(1);
	}

	@Override
	public boolean shouldExecute() {
		if (chance > 0 && taskOwner.getRNG().nextInt(chance) != 0) {
			return false;
		}
		target = null;
		double range = getTargetDistance();
		double nearest = range * range;
		for (EntityLivingBase entity : (List<EntityLivingBase>) taskOwner.worldObj.selectEntitiesWithinAABB(type, taskOwner.boundingBox.expand(range, range, range), selector)) {
			double distance = taskOwner.getDistanceSqToEntity(entity);
			double visibleRange = MobVisibility.getRange(taskOwner, entity, range);
			if (distance < nearest && distance < visibleRange * visibleRange && isSuitableTarget(entity, false)) {
				nearest = distance;
				target = entity;
			}
		}
		return target != null;
	}

	@Override
	public void startExecuting() {
		taskOwner.setAttackTarget(target);
		super.startExecuting();
	}
}
