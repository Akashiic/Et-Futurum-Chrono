package ganymedes01.etfuturum.mixins.early.wither;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Only those that were hurt wither, so a shield helps.
 */
@Mixin(EntityWitherSkull.class)
public class MixinEntityWitherSkull {

	@ModifyExpressionValue(method = "onImpact", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"))
	private boolean rememberHurt(boolean wasHurt, @Share("wasHurt") LocalBooleanRef hurt) {
		hurt.set(wasHurt);
		return wasHurt;
	}

	@WrapWithCondition(method = "onImpact", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;addPotionEffect(Lnet/minecraft/potion/PotionEffect;)V"))
	private boolean witherIfHurt(EntityLivingBase target, PotionEffect effect, @Share("wasHurt") LocalBooleanRef hurt) {
		return hurt.get();
	}
}
