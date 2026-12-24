package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

/**
 * Like the vanilla task to avoid other entities, but it works in water.
 */
public class EntityAISwimAway extends EntityAIBase {

	private static final double CLOSE = 7;
	/** How often it is checked again if there was no way to escape, in runs of the tasks. */
	private static final int COOLDOWN = 7;

	private final EntityCreature entity;
	private final Class<? extends EntityLivingBase> type;
	private final double range;
	private final double farSpeed;
	private final double closeSpeed;
	private EntityLivingBase danger;
	private int cooldown;

	public EntityAISwimAway(EntityCreature entity, Class<? extends EntityLivingBase> type, double range, double farSpeed, double closeSpeed) {
		this.entity = entity;
		this.type = type;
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
		danger = findDanger();
		if (danger == null || !entity.getEntitySenses().canSee(danger)) {
			return false;
		}
		Vec3 away = Vec3.createVectorHelper(2 * entity.posX - danger.posX, entity.posY, 2 * entity.posZ - danger.posZ);
		Vec3 target = AquaticMovement.findTarget(entity, 16, 7, away, Math.PI / 2, position -> AquaticMovement.isWater(entity.worldObj, position)
				&& danger.getDistanceSq(position.xCoord, position.yCoord, position.zCoord) > danger.getDistanceSqToEntity(entity));
		if (target != null && entity.getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, farSpeed)) {
			return true;
		}
		cooldown = COOLDOWN;
		return false;
	}

	private EntityLivingBase findDanger() {
		if (type == EntityPlayer.class) {
			return entity.worldObj.getClosestVulnerablePlayerToEntity(entity, range);
		}
		Entity nearest = entity.worldObj.findNearestEntityWithinAABB(type, entity.boundingBox.expand(range, 3, range), entity);
		return nearest != null && nearest.getDistanceSqToEntity(entity) < range * range ? (EntityLivingBase) nearest : null;
	}

	@Override
	public boolean continueExecuting() {
		return !entity.getNavigator().noPath();
	}

	@Override
	public void resetTask() {
		danger = null;
	}

	@Override
	public void updateTask() {
		entity.getNavigator().setSpeed(entity.getDistanceSqToEntity(danger) < CLOSE * CLOSE ? closeSpeed : farSpeed);
	}
}
