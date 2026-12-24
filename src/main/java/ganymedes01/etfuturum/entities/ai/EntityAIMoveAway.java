package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;

/**
 * Walks to a place that is further away from something, as long as it is too close to it.
 */
public abstract class EntityAIMoveAway extends EntityAIBase {

	private static final int RANGE = 16;
	private static final int HEIGHT = 7;
	private static final int RETRY_DELAY = 3;

	private final EntityCreature mob;
	private final double speed;
	private final int distance;
	private int delay;

	protected EntityAIMoveAway(EntityCreature mob, double speed, int distance) {
		this.mob = mob;
		this.speed = speed;
		this.distance = distance;
		setMutexBits(1);
	}

	/**
	 * @return Where the thing to avoid is, or null if there is none
	 */
	protected abstract Vec3 getThreat();

	private boolean isTooClose(Vec3 threat) {
		return threat != null && mob.getDistanceSq(threat.xCoord, threat.yCoord, threat.zCoord) < distance * distance;
	}

	@Override
	public boolean shouldExecute() {
		if (--delay > 0) {
			return false;
		}
		Vec3 threat = getThreat();
		if (!isTooClose(threat)) {
			return false;
		}
		delay = RETRY_DELAY;
		Vec3 target = RandomPositionGenerator.findRandomTargetBlockAwayFrom(mob, RANGE, HEIGHT, threat);
		return target != null && threat.squareDistanceTo(target) > threat.squareDistanceTo(mob.posX, mob.posY, mob.posZ)
				&& mob.getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, speed);
	}

	@Override
	public boolean continueExecuting() {
		return !mob.getNavigator().noPath() && getThreat() != null;
	}

	@Override
	public void resetTask() {
		mob.getNavigator().clearPathEntity();
		delay = 0;
	}
}
