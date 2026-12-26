package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.util.MathHelper;

import java.util.Random;

/**
 * Shoots three fireballs in a row, then rests. Goes after a target that it can't see only for a moment, and hits those that are right next to it.
 */
public class EntityAIBlazeAttack extends EntityAIBase {

	private static final double MELEE_RANGE = 2;
	private static final int MELEE_INTERVAL = 20;
	private static final int CHARGE_TIME = 60;
	private static final int SHOT_INTERVAL = 6;
	private static final int REST_TIME = 100;
	private static final int SHOTS = 3;
	private static final int MEMORY = 5;
	private static final int SHOOT_EFFECT = 1009;
	private static final double SPREAD = 2.297D * 0.5D;
	private static final double FIREBALL_ACCELERATION = 0.1D;

	private final EntityBlaze blaze;
	private final double range;
	private int step;
	private int attackTime;
	private int unseenTime;

	public EntityAIBlazeAttack(EntityBlaze blaze, double range) {
		this.blaze = blaze;
		this.range = range;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		return blaze.getAttackTarget() != null && blaze.getAttackTarget().isEntityAlive();
	}

	@Override
	public void startExecuting() {
		step = 0;
	}

	@Override
	public void resetTask() {
		blaze.func_70844_e/*setCharged*/(false);
		unseenTime = 0;
	}

	@Override
	public void updateTask() {
		attackTime--;
		EntityLivingBase target = blaze.getAttackTarget();
		if (target == null) {
			return;
		}
		boolean isSeen = blaze.getEntitySenses().canSee(target);
		unseenTime = isSeen ? 0 : unseenTime + 1;
		double distanceSq = blaze.getDistanceSqToEntity(target);
		if (distanceSq < MELEE_RANGE * MELEE_RANGE) {
			if (!isSeen) {
				return;
			}
			if (attackTime <= 0) {
				attackTime = MELEE_INTERVAL;
				blaze.attackEntityAsMob(target);
			}
			moveTo(target);
		} else if (distanceSq < range * range && isSeen) {
			if (attackTime <= 0) {
				nextStep(target, distanceSq);
			}
			blaze.getLookHelper().setLookPositionWithEntity(target, 10, 10);
		} else if (unseenTime < MEMORY) {
			moveTo(target);
		}
	}

	private void moveTo(EntityLivingBase target) {
		blaze.getMoveHelper().setMoveTo(target.posX, target.posY, target.posZ, 1);
	}

	private void nextStep(EntityLivingBase target, double distanceSq) {
		step++;
		if (step == 1) {
			attackTime = CHARGE_TIME;
			blaze.func_70844_e/*setCharged*/(true);
			return;
		}
		if (step <= SHOTS + 1) {
			attackTime = SHOT_INTERVAL;
			shoot(target, SPREAD * Math.sqrt(Math.sqrt(distanceSq)));
		} else {
			attackTime = REST_TIME;
			step = 0;
			blaze.func_70844_e/*setCharged*/(false);
		}
	}

	private void shoot(EntityLivingBase target, double spread) {
		Random rand = blaze.getRNG();
		double x = target.posX - blaze.posX + getTriangular(rand, spread);
		double y = target.boundingBox.minY + target.height / 2 - (blaze.boundingBox.minY + blaze.height / 2);
		double z = target.posZ - blaze.posZ + getTriangular(rand, spread);
		blaze.worldObj.playAuxSFXAtEntity((EntityPlayer) null, SHOOT_EFFECT, MathHelper.floor_double(blaze.posX), MathHelper.floor_double(blaze.posY), MathHelper.floor_double(blaze.posZ), 0);
		EntitySmallFireball fireball = new EntitySmallFireball(blaze.worldObj, blaze, x, y, z);
		// the constructor adds a spread of its own
		double scale = FIREBALL_ACCELERATION / Math.max(1.0E-4D, Math.sqrt(x * x + y * y + z * z));
		fireball.accelerationX = x * scale;
		fireball.accelerationY = y * scale;
		fireball.accelerationZ = z * scale;
		fireball.setPosition(blaze.posX, blaze.posY + blaze.height / 2 + 0.5D, blaze.posZ);
		blaze.worldObj.spawnEntityInWorld(fireball);
	}

	private static double getTriangular(Random rand, double spread) {
		return spread * (rand.nextDouble() - rand.nextDouble());
	}
}
