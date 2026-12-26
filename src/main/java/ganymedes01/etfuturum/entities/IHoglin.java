package ganymedes01.etfuturum.entities;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;

/**
 * What hoglins and zoglins have in common, which is mostly how they attack.
 */
public interface IHoglin {

	byte ATTACK_EVENT = 4;
	int ATTACK_ANIMATION_DURATION = 10;
	float BABY_CHANCE = 0.2F;
	float WIDTH = 1.3964844F;
	float HEIGHT = 1.4F;
	float BABY_WIDTH = 0.75F;
	float BABY_HEIGHT = 0.85F;
	/** How long they are after someone who has hurt them. */
	int RETALIATION_TIME = 200;
	double ATTACK_DAMAGE = 6;
	double BABY_ATTACK_DAMAGE = 0.5D;

	/**
	 * @return How long the animation of the attack still takes
	 */
	int getAttackAnimationTicks();

	static void applyAttributes(EntityLivingBase entity) {
		entity.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(40);
		entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
		entity.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(0.6D);
		entity.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(ATTACK_DAMAGE);
	}

	static boolean hurtAndThrow(EntityLiving attacker, Entity target) {
		float damage = (float) attacker.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
		if (!attacker.isChild() && (int) damage > 0) {
			damage = damage / 2 + attacker.getRNG().nextInt((int) damage);
		}
		if (!target.attackEntityFrom(DamageSource.causeMobDamage(attacker), damage)) {
			return false;
		}
		if (target instanceof EntityLivingBase living) {
			EnchantmentHelper.func_151384_a(living, attacker);
			if (!attacker.isChild()) {
				throwTarget(attacker, living);
			}
		}
		EnchantmentHelper.func_151385_b(attacker, target);
		return true;
	}

	static void throwTarget(EntityLiving attacker, EntityLivingBase target) {
		double power = 1 - target.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue();
		double x = target.posX - attacker.posX;
		double z = target.posZ - attacker.posZ;
		double distance = Math.sqrt(x * x + z * z);
		if (power <= 0 || distance < 1.0E-4D) {
			return;
		}
		float angle = attacker.getRNG().nextInt(21) - 10;
		double scale = power * (attacker.getRNG().nextFloat() * 0.5F + 0.2F) / distance;
		double cos = MathHelper.cos(angle);
		double sin = MathHelper.sin(angle);
		target.addVelocity((x * cos + z * sin) * scale, power * attacker.getRNG().nextFloat() * 0.5D, (z * cos - x * sin) * scale);
		target.velocityChanged = true;
	}

	static boolean isAttackable(EntityLivingBase target) {
		return target.isEntityAlive() && !target.isEntityInvulnerable() && !(target instanceof EntityArmourStand) && !(target instanceof EntityPlayer player && player.capabilities.disableDamage);
	}

	/**
	 * @return If the target that it already has is so much closer that it should not switch to the new one
	 */
	static boolean isMuchFurtherThanTarget(EntityLiving attacker, EntityLivingBase target) {
		EntityLivingBase current = attacker.getAttackTarget();
		return current != null && attacker.getDistanceSqToEntity(target) > attacker.getDistanceSqToEntity(current) + 16;
	}
}
