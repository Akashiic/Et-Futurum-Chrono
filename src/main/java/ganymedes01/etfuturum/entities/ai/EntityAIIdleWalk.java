package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;

import java.util.List;

/**
 * Hoglins and zoglins hardly ever rest: they walk somewhere, go to another mob nearby, or stand still for a moment, and then choose again.
 */
public class EntityAIIdleWalk extends EntityAIBase {

	private static final int MAX_IDLE_AGE = 100;
	private static final int WALK_WEIGHT = 2;
	private static final int VISIT_WEIGHT = 2;
	private static final int REST_WEIGHT = 1;
	private static final int MIN_REST = 30;
	private static final int MAX_REST = 60;
	private static final int RANGE = 10;
	private static final int HEIGHT = 7;
	private static final double VISIT_RANGE = 8;
	private static final double VISIT_DISTANCE = 3;

	private final EntityCreature entity;
	private final double speed;
	private int restTime;
	private EntityLivingBase visited;

	public EntityAIIdleWalk(EntityCreature entity, double speed) {
		this.entity = entity;
		this.speed = speed;
		setMutexBits(1);
	}

	@Override
	public boolean shouldExecute() {
		if (entity.getAge() >= MAX_IDLE_AGE || !entity.getNavigator().noPath()) {
			return false;
		}
		restTime = 0;
		visited = null;
		int choice = entity.getRNG().nextInt(WALK_WEIGHT + VISIT_WEIGHT + REST_WEIGHT);
		if (choice < WALK_WEIGHT) {
			Vec3 target = RandomPositionGenerator.findRandomTarget(entity, RANGE, HEIGHT);
			return target != null && entity.getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, speed);
		}
		if (choice < WALK_WEIGHT + VISIT_WEIGHT) {
			visited = findVisited();
			return visited != null && entity.getNavigator().tryMoveToEntityLiving(visited, speed);
		}
		restTime = MIN_REST + entity.getRNG().nextInt(MAX_REST - MIN_REST + 1);
		return true;
	}

	@SuppressWarnings("unchecked")
	private EntityLivingBase findVisited() {
		List<EntityLivingBase> others = entity.worldObj.selectEntitiesWithinAABB(EntityLivingBase.class, entity.boundingBox.expand(VISIT_RANGE, VISIT_RANGE, VISIT_RANGE), other -> other != entity
				&& entity.getDistanceSqToEntity(other) > VISIT_DISTANCE * VISIT_DISTANCE);
		if (others.isEmpty()) {
			return null;
		}
		EntityLivingBase other = others.get(entity.getRNG().nextInt(others.size()));
		return entity.getEntitySenses().canSee(other) ? other : null;
	}

	@Override
	public boolean continueExecuting() {
		if (restTime > 0) {
			return --restTime > 0;
		}
		return !entity.getNavigator().noPath() && (visited == null || entity.getDistanceSqToEntity(visited) > VISIT_DISTANCE * VISIT_DISTANCE);
	}

	@Override
	public void updateTask() {
		if (visited != null) {
			entity.getLookHelper().setLookPositionWithEntity(visited, 10, entity.getVerticalFaceSpeed());
		}
	}

	@Override
	public void resetTask() {
		visited = null;
		entity.getNavigator().clearPathEntity();
	}
}
