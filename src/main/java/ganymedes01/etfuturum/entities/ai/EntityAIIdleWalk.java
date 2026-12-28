package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.ai.walking.RandomPlaces;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.Vec3;

import java.util.List;

/**
 * Newer mobs hardly ever rest: they walk somewhere, go to somebody nearby, or stand still for a moment, and then choose again.
 */
public class EntityAIIdleWalk extends EntityAIBase {

	private static final int MAX_IDLE_AGE = 100;
	private static final int MIN_REST = 30;
	private static final int MAX_REST = 60;
	private static final int RANGE = 10;
	private static final int HEIGHT = 7;
	private static final double VISIT_DISTANCE = 3;

	private final EntityCreature entity;
	private final double speed;
	private final int walkWeight;
	private final int visitWeight;
	private final int restWeight;
	private final Class<? extends EntityLivingBase> visitedType;
	private final double visitRange;
	private final WalkLimit limit;
	private int restTime;
	private EntityLivingBase visited;

	/**
	 * Visits everybody nearby.
	 */
	public EntityAIIdleWalk(EntityCreature entity, double speed) {
		this(entity, speed, 2, 2, 1, EntityLivingBase.class, 8);
	}

	/**
	 * @param visitedType Whom it goes to, those that it also looks at
	 */
	public EntityAIIdleWalk(EntityCreature entity, double speed, int walkWeight, int visitWeight, int restWeight, Class<? extends EntityLivingBase> visitedType, double visitRange) {
		this(entity, speed, walkWeight, visitWeight, restWeight, visitedType, visitRange, new WalkLimit());
	}

	/**
	 * @param limit How long it walks at most
	 */
	public EntityAIIdleWalk(EntityCreature entity, double speed, int walkWeight, int visitWeight, int restWeight, Class<? extends EntityLivingBase> visitedType, double visitRange,
			WalkLimit limit) {
		this.entity = entity;
		this.speed = speed;
		this.walkWeight = walkWeight;
		this.visitWeight = visitWeight;
		this.restWeight = restWeight;
		this.visitedType = visitedType;
		this.visitRange = visitRange;
		this.limit = limit;
		setMutexBits(1);
	}

	@Override
	public boolean shouldExecute() {
		if (entity.getAge() >= MAX_IDLE_AGE || !entity.getNavigator().noPath()) {
			return false;
		}
		restTime = 0;
		visited = null;
		limit.start(entity);
		int choice = entity.getRNG().nextInt(walkWeight + visitWeight + restWeight);
		if (choice < walkWeight) {
			Vec3 target = RandomPlaces.onLand(entity, RANGE, HEIGHT);
			return target != null && entity.getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, speed);
		}
		if (choice < walkWeight + visitWeight) {
			visited = findVisited();
			return visited != null && entity.getNavigator().tryMoveToEntityLiving(visited, speed);
		}
		return rest();
	}

	/**
	 * Does nothing for a moment.
	 */
	protected boolean rest() {
		visited = null;
		restTime = MIN_REST + entity.getRNG().nextInt(MAX_REST - MIN_REST + 1);
		return true;
	}

	@SuppressWarnings("unchecked")
	private EntityLivingBase findVisited() {
		List<? extends EntityLivingBase> others = entity.worldObj.selectEntitiesWithinAABB(visitedType, entity.boundingBox.expand(visitRange, visitRange, visitRange), other -> other != entity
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
		return limit.isWalking(entity) && (visited == null || entity.getDistanceSqToEntity(visited) > VISIT_DISTANCE * VISIT_DISTANCE);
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
		limit.stop(entity);
	}
}
