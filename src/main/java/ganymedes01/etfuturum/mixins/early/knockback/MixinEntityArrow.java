package ganymedes01.etfuturum.mixins.early.knockback;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.combat.ArmorRules;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.projectile.EntityArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Knockback resistance also works against the punch enchantment.
 */
@Mixin(EntityArrow.class)
public class MixinEntityArrow {

	@WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;addVelocity(DDD)V"))
	private void punch(Entity target, double x, double y, double z, Operation<Void> original) {
		double left = 1;
		if (target instanceof EntityLivingBase living) {
			left -= living.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue() + ArmorRules.getKnockbackResistance(living);
		}
		if (left > 0) {
			original.call(target, x * left, y, z * left);
		}
	}
}
