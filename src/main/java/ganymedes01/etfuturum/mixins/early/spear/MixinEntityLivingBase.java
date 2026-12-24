package ganymedes01.etfuturum.mixins.early.spear;

import ganymedes01.etfuturum.items.ItemSpear;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase {

	@Shadow
	public abstract ItemStack getHeldItem();

	/**
	 * A jab takes as long as the time until the next one. The effects change it like that of other items.
	 */
	@Inject(method = "getArmSwingAnimationEnd", at = @At("HEAD"), cancellable = true)
	private void slowDownJab(CallbackInfoReturnable<Integer> cir) {
		ItemStack held = getHeldItem();
		if (!ItemSpear.isSpear(held)) {
			return;
		}
		int ticks = ((ItemSpear) held.getItem()).getType().attackTicks;
		EntityLivingBase entity = (EntityLivingBase) (Object) this;
		if (entity.isPotionActive(Potion.digSpeed)) {
			ticks -= 1 + entity.getActivePotionEffect(Potion.digSpeed).getAmplifier();
		} else if (entity.isPotionActive(Potion.digSlowdown)) {
			ticks += 2 * (1 + entity.getActivePotionEffect(Potion.digSlowdown).getAmplifier());
		}
		cir.setReturnValue(Math.max(1, ticks));
	}
}
