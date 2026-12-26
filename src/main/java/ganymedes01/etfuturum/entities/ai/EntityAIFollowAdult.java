package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.ai.EntityAIBase;

import java.util.List;

/**
 * Lets babies go to the nearest adult of their kind once it is more than five blocks away, also if it is much farther than the vanilla task looks.
 */
public class EntityAIFollowAdult extends EntityAIBase {

	private static final double MIN_DISTANCE = 5;
	private static final double MAX_DISTANCE = 16;
	private static final int SEARCH_CHANCE = 7;
	private static final int PATH_INTERVAL = 10;

	private final EntityAgeable baby;
	private final double speed;
	private EntityAgeable adult;
	private int pathDelay;

	public EntityAIFollowAdult(EntityAgeable baby, double speed) {
		this.baby = baby;
		this.speed = speed;
		setMutexBits(1);
	}

	@Override
	@SuppressWarnings("unchecked")
	public boolean shouldExecute() {
		if (!baby.isChild() || baby.getRNG().nextInt(SEARCH_CHANCE) != 0) {
			return false;
		}
		adult = null;
		double nearest = MAX_DISTANCE * MAX_DISTANCE;
		for (EntityAgeable other : (List<EntityAgeable>) baby.worldObj.getEntitiesWithinAABB(baby.getClass(), baby.boundingBox.expand(MAX_DISTANCE, MAX_DISTANCE, MAX_DISTANCE))) {
			double distance = baby.getDistanceSqToEntity(other);
			if (distance < nearest && !other.isChild() && other.isEntityAlive()) {
				nearest = distance;
				adult = other;
			}
		}
		return adult != null && nearest > MIN_DISTANCE * MIN_DISTANCE && baby.getEntitySenses().canSee(adult);
	}

	@Override
	public boolean continueExecuting() {
		if (!baby.isChild() || !adult.isEntityAlive()) {
			return false;
		}
		double distance = baby.getDistanceSqToEntity(adult);
		return distance > MIN_DISTANCE * MIN_DISTANCE && distance < MAX_DISTANCE * MAX_DISTANCE;
	}

	@Override
	public void startExecuting() {
		pathDelay = 0;
	}

	@Override
	public void updateTask() {
		if (--pathDelay <= 0) {
			pathDelay = PATH_INTERVAL;
			baby.getNavigator().tryMoveToEntityLiving(adult, speed);
		}
	}

	@Override
	public void resetTask() {
		adult = null;
		baby.getNavigator().clearPathEntity();
	}
}
