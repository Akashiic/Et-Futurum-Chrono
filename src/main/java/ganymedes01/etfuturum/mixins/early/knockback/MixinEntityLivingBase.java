package ganymedes01.etfuturum.mixins.early.knockback;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import ganymedes01.etfuturum.combat.ArmorRules;
import ganymedes01.etfuturum.combat.ExtraKnockback;
import ganymedes01.etfuturum.ducks.IKnockbackTarget;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Resistance makes knockback weaker instead of sometimes stopping it, and who is in the air is not thrown higher.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity implements IKnockbackTarget {

	@Unique
	private static final float etfuturum$NORMAL_POWER = 0.4F;

	@Unique
	private float etfuturum$knockbackPower = etfuturum$NORMAL_POWER;

	private MixinEntityLivingBase(World world) {
		super(world);
	}

	@Shadow
	public abstract void knockBack(Entity attacker, float damage, double x, double z);

	@Override
	public void etfuturum$knockBack(Entity attacker, float power, double x, double z) {
		etfuturum$knockbackPower = power;
		try {
			knockBack(attacker, 0, x, z);
		} finally {
			etfuturum$knockbackPower = etfuturum$NORMAL_POWER;
		}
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
		return etfuturum$knockbackPower * strength.get();
	}

	@Inject(method = "knockBack", at = @At("TAIL"))
	private void keepHeight(Entity attacker, float damage, double x, double z, CallbackInfo ci, @Share("motionY") LocalDoubleRef oldMotionY) {
		if (!onGround) {
			motionY = oldMotionY.get();
		}
	}

	@WrapOperation(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;knockBack(Lnet/minecraft/entity/Entity;FDD)V"))
	private void pushAwayFromProjectile(EntityLivingBase hurt, Entity attacker, float damage, double x, double z, Operation<Void> original, @Local(argsOnly = true) DamageSource source) {
		double[] from = ExtraKnockback.getSource(hurt, source);
		original.call(hurt, attacker, damage, from == null ? x : from[0], from == null ? z : from[1]);
	}

	@Inject(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Ljava/lang/Math;random()D"),
			slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;knockBack(Lnet/minecraft/entity/Entity;FDD)V")))
	private void pushWithoutAttacker(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
		ExtraKnockback.pushWithoutAttacker((EntityLivingBase) (Object) this, source, damage);
	}
}
