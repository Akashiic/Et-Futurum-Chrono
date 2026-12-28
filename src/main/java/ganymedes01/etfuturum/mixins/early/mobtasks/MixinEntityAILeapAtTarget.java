package ganymedes01.etfuturum.mixins.early.mobtasks;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityAILeapAtTarget.class)
public class MixinEntityAILeapAtTarget {

	/** The game multiplies the motion by 1.2 and adds the leap, while newer versions only keep a fifth of it. */
	@Unique
	private static final double etfuturum$KEPT_MOTION = 0.2D / 1.2D;
	@Unique
	private static final int etfuturum$LEAP_CHANCE = 2;

	@Shadow
	EntityLiving leaper;

	@Inject(method = "shouldExecute", at = @At("HEAD"), cancellable = true)
	private void stayWithRider(CallbackInfoReturnable<Boolean> cir) {
		if (leaper.riddenByEntity instanceof EntityLiving && ModernMobs.isKnown(leaper)) {
			cir.setReturnValue(false);
		}
	}

	@ModifyConstant(method = "shouldExecute", constant = @Constant(intValue = 5))
	private int leapMoreOften(int chance) {
		return ModernMobs.isKnown(leaper) ? etfuturum$LEAP_CHANCE : chance;
	}

	@Inject(method = "startExecuting", at = @At("HEAD"))
	private void slowDownFirst(CallbackInfo ci) {
		if (ModernMobs.isKnown(leaper)) {
			leaper.motionX *= etfuturum$KEPT_MOTION;
			leaper.motionZ *= etfuturum$KEPT_MOTION;
		}
	}
}
