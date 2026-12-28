package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.Vec3;

/**
 * Wanders through the air, mostly not far above the ground.
 */
public class EntityAIFlyAround extends EntityAIBase {

	private static final int CHANCE = 40;
	private static final int MAX_IDLE_TICKS = 100;
	private static final int RANGE = 8;

	protected final EntityCreature mob;
	private Vec3 target;

	public EntityAIFlyAround(EntityCreature mob) {
		this.mob = mob;
		setMutexBits(1);
	}

	@Override
	public boolean shouldExecute() {
		if (mob.riddenByEntity != null || mob.getAge() >= MAX_IDLE_TICKS || mob.getRNG().nextInt(CHANCE) != 0) {
			return false;
		}
		target = findTarget();
		return target != null;
	}

	protected Vec3 findTarget() {
		Vec3 look = mob.getLook(1);
		Vec3 position = AirPositions.findAboveGround(mob, RANGE, 7, 1, 3, look.xCoord, look.zCoord, Math.PI / 2, false);
		return position != null ? position : AirPositions.findAnywhere(mob, RANGE, 4, -2, look.xCoord, look.zCoord, Math.PI / 2, true);
	}

	@Override
	public void startExecuting() {
		mob.getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, 1);
	}

	@Override
	public boolean continueExecuting() {
		return !mob.getNavigator().noPath() && mob.riddenByEntity == null;
	}

	@Override
	public void resetTask() {
		mob.getNavigator().clearPathEntity();
	}
}
