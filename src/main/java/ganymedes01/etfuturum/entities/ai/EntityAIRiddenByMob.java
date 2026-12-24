package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.init.Items;
import net.minecraft.util.Vec3;

/**
 * Carries a mob to its target. The tasks of the rider find the target and shoot at it, but they can't walk, nor hit from up there.
 */
public class EntityAIRiddenByMob extends EntityAIBase {

	private static final int ATTACK_INTERVAL = 20;
	private static final int PATH_INTERVAL = 10;
	private static final int WANDER_CHANCE = 120;
	private static final double REACH = 1.2D;
	private static final double HEIGHT_REACH = 1.5D;
	private static final double SHOT_RANGE = 12;

	private final EntityCreature mount;
	private final double attackSpeed;
	private final double wanderSpeed;
	private EntityLiving rider;
	private int pathDelay;
	private int attackDelay;
	private SpearCharge spearCharge;

	public EntityAIRiddenByMob(EntityCreature mount, double attackSpeed, double wanderSpeed) {
		this.mount = mount;
		this.attackSpeed = attackSpeed;
		this.wanderSpeed = wanderSpeed;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		return mount.riddenByEntity instanceof EntityLiving && mount.riddenByEntity.isEntityAlive();
	}

	@Override
	public void startExecuting() {
		pathDelay = 0;
		attackDelay = 0;
		// It has to find a way to whatever the rider can see
		IAttributeInstance range = mount.getEntityAttribute(SharedMonsterAttributes.followRange);
		range.setBaseValue(Math.max(range.getBaseValue(), ((EntityLiving) mount.riddenByEntity).getEntityAttribute(SharedMonsterAttributes.followRange).getBaseValue()));
	}

	@Override
	public void resetTask() {
		stopSpearCharge();
		rider = null;
		mount.getNavigator().clearPathEntity();
	}

	@Override
	public void updateTask() {
		rider = (EntityLiving) mount.riddenByEntity;
		attackDelay = Math.max(0, attackDelay - 1);
		pathDelay = Math.max(0, pathDelay - 1);
		EntityLivingBase target = rider.getAttackTarget();
		if (target == null || !target.isEntityAlive() || target == mount) {
			stopSpearCharge();
			wander();
			return;
		}
		if (SpearCharge.canCharge(rider)) {
			if (spearCharge == null) {
				spearCharge = new SpearCharge(rider, mount, attackSpeed);
			}
			spearCharge.update();
			return;
		}
		stopSpearCharge();
		mount.getLookHelper().setLookPositionWithEntity(target, 30, 30);
		boolean visible = rider.getEntitySenses().canSee(target);
		if (visible && isShooting() && mount.getDistanceSqToEntity(target) < SHOT_RANGE * SHOT_RANGE) {
			mount.getNavigator().clearPathEntity();
			return;
		}
		if (pathDelay == 0) {
			pathDelay = PATH_INTERVAL + mount.getRNG().nextInt(PATH_INTERVAL);
			mount.getNavigator().tryMoveToEntityLiving(target, attackSpeed);
		}
		if (visible && attackDelay == 0 && !isShooting() && isInReach(target)) {
			attackDelay = ATTACK_INTERVAL;
			rider.swingItem();
			rider.attackEntityAsMob(target);
		}
	}

	private void stopSpearCharge() {
		if (spearCharge != null) {
			spearCharge.stop();
			spearCharge = null;
		}
	}

	private boolean isShooting() {
		return rider instanceof IRangedAttackMob && rider.getHeldItem() != null && rider.getHeldItem().getItem() == Items.bow;
	}

	private boolean isInReach(EntityLivingBase target) {
		double x = target.posX - mount.posX;
		double z = target.posZ - mount.posZ;
		double reach = REACH + (mount.width + target.width) / 2;
		return x * x + z * z < reach * reach && target.boundingBox.maxY > mount.boundingBox.minY - HEIGHT_REACH && target.boundingBox.minY < rider.boundingBox.maxY + HEIGHT_REACH;
	}

	private void wander() {
		if (!mount.getNavigator().noPath() || mount.getRNG().nextInt(WANDER_CHANCE) != 0) {
			return;
		}
		Vec3 target = RandomPositionGenerator.findRandomTarget(mount, 10, 7);
		if (target != null) {
			mount.getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, wanderSpeed);
		}
	}
}
