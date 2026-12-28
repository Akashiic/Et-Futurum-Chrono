package ganymedes01.etfuturum.mixins.early.knockback;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import ganymedes01.etfuturum.combat.ArmorRules;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Resistance makes knockback weaker instead of sometimes stopping it, and who is in the air is not thrown higher.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

	private MixinEntityLivingBase(World world) {
		super(world);
	}

	@Inject(method = "knockBack", at = @At("HEAD"))
	private void rememberHeight(Entity attacker, float damage, double x, double z, CallbackInfo ci, @Share("motionY") LocalDoubleRef oldMotionY) {
		oldMotionY.set(motionY);
	}

	@ModifyExpressionValue(method = "knockBack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/attributes/IAttributeInstance;getAttributeValue()D"))
	private double weakenKnockback(double resistance, @Share("strength") LocalFloatRef strength) {
		double left = 1 - resistance - ArmorRules.getKnockbackResistance((EntityLivingBase) (Object) this);
		strength.set((float) Math.max(left, 0));
		return left > 0 ? 0 : 1;
	}

	@ModifyConstant(method = "knockBack", constant = @Constant(floatValue = 0.4F))
	private float useStrength(float power, @Share("strength") LocalFloatRef strength) {
		return power * strength.get();
	}

	@Inject(method = "knockBack", at = @At("TAIL"))
	private void keepHeight(Entity attacker, float damage, double x, double z, CallbackInfo ci, @Share("motionY") LocalDoubleRef oldMotionY) {
		if (!onGround) {
			motionY = oldMotionY.get();
		}
	}
}
