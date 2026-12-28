package ganymedes01.etfuturum.mixins.early.modernarmor;

import ganymedes01.etfuturum.combat.ModernArmor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.ISpecialArmor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ISpecialArmor.ArmorProperties.class, remap = false)
public class MixinArmorProperties {

	@Inject(method = "ApplyArmor(Lnet/minecraft/entity/EntityLivingBase;[Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/DamageSource;D)F", at = @At("HEAD"), cancellable = true)
	private static void useModernArmor(EntityLivingBase entity, ItemStack[] inventory, DamageSource source, double damage, CallbackInfoReturnable<Float> cir) {
		if (ModernArmor.appliesTo(entity)) {
			float left = ModernArmor.absorb(entity, source, (float) damage);
			ModernArmor.damageArmor(entity, inventory, source, (float) damage);
			cir.setReturnValue(left);
		}
	}
}
