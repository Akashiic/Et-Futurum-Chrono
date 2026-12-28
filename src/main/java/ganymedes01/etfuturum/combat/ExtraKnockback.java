package ganymedes01.etfuturum.combat;

import ganymedes01.etfuturum.ducks.IKnockbackTarget;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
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
}
