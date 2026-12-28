package ganymedes01.etfuturum.mixins.early.modernpotions;

import ganymedes01.etfuturum.potion.SplashWater;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPotion.class)
public abstract class MixinEntityPotion {

	@Shadow
	public abstract int getPotionDamage();

	@Inject(method = "onImpact", at = @At("HEAD"))
	private void splashWater(MovingObjectPosition hit, CallbackInfo ci) {
		EntityPotion bottle = (EntityPotion) (Object) this;
		if (!bottle.worldObj.isRemote && SplashWater.isWater(getPotionDamage())) {
			SplashWater.splash(bottle, hit);
		}
	}
}
