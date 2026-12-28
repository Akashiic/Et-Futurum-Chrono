package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.PanicCauses;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.Vec3;

/**
 * Swims to random places in the water around the mob.
 */
public class EntityAISwim extends EntityAIBase {

	protected final EntityCreature entity;
	private final double speed;
	private final int range;
	private final int height;
	private Vec3 target;
	/** Null for those that swim until they are there */
	private WalkLimit limit;

	public EntityAISwim(EntityCreature entity, double speed) {
		this(entity, speed, 10, 7);
	}

	protected EntityAISwim(EntityCreature entity, double speed, int range, int height) {
		this.entity = entity;
		this.speed = speed;
		this.range = range;
		this.height = height;
		setMutexBits(1);
	}

	public EntityAISwim limit() {
		limit = new WalkLimit();
		return this;
	}

	@Override
	public boolean shouldExecute() {
		if (!entity.isInWater()) {
			return false;
		}
		target = findTarget();
		return target != null;
	}

	protected final Vec3 findTarget() {
		return AquaticMovement.findTarget(entity, range, height, null, 0, position -> AquaticMovement.isWater(entity.worldObj, position));
	}

	@Override
	public void startExecuting() {
		if (limit != null) {
			limit.start(entity);
		}
		entity.getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, speed);
	}

	@Override
	public boolean continueExecuting() {
		return limit == null ? !entity.getNavigator().noPath() : limit.isWalking(entity);
	}

	@Override
	public void resetTask() {
		if (limit != null) {
			limit.stop(entity);
		}
	}

	/**
	 * Only swims after the mob was hurt.
	 */
	public static class Panic extends EntityAISwim {

		public Panic(EntityCreature entity, double speed) {
			super(entity, speed, 5, 4);
		}

		@Override
		public boolean shouldExecute() {
			return (entity.getAITarget() != null || PanicCauses.isAlarmed(entity)) && super.shouldExecute();
		}
	}
}
