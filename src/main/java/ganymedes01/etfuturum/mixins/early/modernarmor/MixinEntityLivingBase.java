package ganymedes01.etfuturum.mixins.early.modernarmor;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.combat.ModernArmor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase {

	@Shadow
	protected abstract void damageArmor(float damage);

	/**
	 * Not used for players, Forge has its own way for them.
	 */
	@Inject(method = "applyArmorCalculations", at = @At("HEAD"), cancellable = true)
	private void useModernArmor(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
		EntityLivingBase entity = (EntityLivingBase) (Object) this;
		if (!source.isUnblockable() && ModernArmor.appliesTo(entity)) {
			damageArmor(damage);
			cir.setReturnValue(ModernArmor.absorb(entity, source, damage));
		}
	}

	@ModifyArg(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;damageItem(ILnet/minecraft/entity/EntityLivingBase;)V"), index = 0)
	private int damageHelmetLess(int loss, @Local(argsOnly = true) float damage) {
		EntityLivingBase entity = (EntityLivingBase) (Object) this;
		return ModernArmor.appliesTo(entity) ? ModernArmor.getHelmetLoss(entity, damage) : loss;
	}
}
