package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

/**
 * Like the vanilla task to avoid players, but it works in water.
 */
public class EntityAISwimAwayFromPlayer extends EntityAIBase {

	private static final double CLOSE = 7;
	/** How often it is checked again if there was no way to escape, in runs of the tasks. */
	private static final int COOLDOWN = 7;

	private final EntityCreature entity;
	private final double range;
	private final double farSpeed;
	private final double closeSpeed;
	private EntityPlayer player;
	private int cooldown;

	public EntityAISwimAwayFromPlayer(EntityCreature entity, double range, double farSpeed, double closeSpeed) {
		this.entity = entity;
		this.range = range;
		this.farSpeed = farSpeed;
		this.closeSpeed = closeSpeed;
		setMutexBits(1);
	}

	@Override
	public boolean shouldExecute() {
		if (cooldown > 0) {
			cooldown--;
			return false;
		}
		if (!entity.isInWater()) {
			return false;
		}
		player = entity.worldObj.getClosestVulnerablePlayerToEntity(entity, range);
		if (player == null || !entity.getEntitySenses().canSee(player)) {
			return false;
		}
		Vec3 away = Vec3.createVectorHelper(2 * entity.posX - player.posX, entity.posY, 2 * entity.posZ - player.posZ);
		Vec3 target = AquaticMovement.findTarget(entity, 16, 7, away, Math.PI / 2, position -> AquaticMovement.isWater(entity.worldObj, position)
				&& player.getDistanceSq(position.xCoord, position.yCoord, position.zCoord) > player.getDistanceSqToEntity(entity));
		if (target != null && entity.getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, farSpeed)) {
			return true;
		}
		cooldown = COOLDOWN;
		return false;
	}

	@Override
	public boolean continueExecuting() {
		return !entity.getNavigator().noPath();
	}

	@Override
	public void resetTask() {
		player = null;
	}

	@Override
	public void updateTask() {
		entity.getNavigator().setSpeed(entity.getDistanceSqToEntity(player) < CLOSE * CLOSE ? closeSpeed : farSpeed);
	}
}
