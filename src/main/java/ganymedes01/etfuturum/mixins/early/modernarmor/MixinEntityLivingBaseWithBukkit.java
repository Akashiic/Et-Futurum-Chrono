package ganymedes01.etfuturum.mixins.early.modernarmor;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import ganymedes01.etfuturum.combat.ModernArmor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * There, falling things damage the helmet in another method, which first takes the armor off the damage.
 */
@Mixin(EntityLivingBase.class)
public class MixinEntityLivingBaseWithBukkit {

	@Dynamic
	@Inject(method = "damageEntity_CB", at = @At("HEAD"), remap = false, require = 0, expect = 0)
	private void rememberDamage(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir, @Share("damage") LocalFloatRef original) {
		original.set(damage);
	}

	@Dynamic
	@ModifyArg(method = "damageEntity_CB", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;damageItem(ILnet/minecraft/entity/EntityLivingBase;)V", remap = true), index = 0, remap = false, require = 0, expect = 0)
	private int damageHelmetLess(int loss, @Share("damage") LocalFloatRef original) {
		EntityLivingBase entity = (EntityLivingBase) (Object) this;
		return ModernArmor.appliesTo(entity) ? ModernArmor.getHelmetLoss(entity, original.get()) : loss;
	}
}
