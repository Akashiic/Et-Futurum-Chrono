package ganymedes01.etfuturum.combat;

import ganymedes01.etfuturum.blocks.BaseSpeleothem;
import ganymedes01.etfuturum.ducks.IKnockbackTarget;
import ganymedes01.etfuturum.entities.EntityAbstractWindCharge;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;

/**
 * What an attack pushes its target on top of the normal hit, because of an enchantment, a sprint or the strength of a mob.
 */
public final class ExtraKnockback {

	private ExtraKnockback() {
	}

	/**
	 * Pushes the target to where the attacker looks. Newer versions do that like another hit, which first takes half of the speed.
	 */
	public static void push(Entity attacker, Entity target, float power) {
		float yaw = attacker.rotationYaw * (float) Math.PI / 180;
		push(attacker, target, -MathHelper.sin(yaw) * power, 0.1D, MathHelper.cos(yaw) * power);
	}

	public static void push(Entity attacker, Entity target, double x, double y, double z) {
		if (target instanceof IKnockbackTarget living) {
			living.etfuturum$knockBack(attacker, MathHelper.sqrt_double(x * x + z * z), -x, -z);
		} else {
			double left = target instanceof EntityLivingBase old ? 1 - old.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue() : 1;
			if (left > 0) {
				target.addVelocity(x * left, y, z * left);
			}
		}
	}

	/**
	 * @return Where a hit comes from, seen from the target: flying things push along their way, potions, fireworks, wind charges and
	 * everything else push away from themselves, and what stopped or is in the target pushes to any side. Null if nothing flew or fell between
	 * the attacker and the target.
	 */
	public static double[] getSource(EntityLivingBase target, DamageSource source) {
		Entity direct = source.getSourceOfDamage();
		if (direct == null || direct == source.getEntity()) {
			return null;
		}
		boolean isThrown = direct instanceof IProjectile || direct instanceof EntityFireball;
		boolean pushesAlongPath = isThrown && !(direct instanceof EntityPotion) && !(direct instanceof EntityFireworkRocket)
				&& !(direct instanceof EntityAbstractWindCharge);
		double x = pushesAlongPath ? -direct.motionX : direct.posX - target.posX;
		double z = pushesAlongPath ? -direct.motionZ : direct.posZ - target.posZ;
		return x * x + z * z < 1.0E-5D ? getRandomSide(target) : new double[] { x, z };
	}

	/**
	 * Hits that nobody caused push as well, those of falling blocks to any side.
	 */
	public static void pushWithoutAttacker(EntityLivingBase target, DamageSource source, float damage) {
		boolean isFallingBlock = isFallingBlock(source);
		if (source.isExplosion() || !isFallingBlock && source.getSourceOfDamage() == null) {
			return;
		}
		double[] from = isFallingBlock ? null : getSource(target, source);
		if (from == null) {
			from = getRandomSide(target);
		}
		Entity pusher = source.getSourceOfDamage();
		target.knockBack(pusher == null ? target : pusher, damage, from[0], from[1]);
	}

	private static double[] getRandomSide(EntityLivingBase target) {
		double angle = target.getRNG().nextDouble() * Math.PI * 2;
		return new double[] { Math.cos(angle), Math.sin(angle) };
	}

	private static boolean isFallingBlock(DamageSource source) {
		return source == DamageSource.anvil || source == DamageSource.fallingBlock || source == BaseSpeleothem.STALACTITE_DAMAGE;
	}
}
