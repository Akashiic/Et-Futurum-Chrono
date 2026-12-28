package ganymedes01.etfuturum.mixins.early.modernarmor;

import ganymedes01.etfuturum.combat.ModernArmor;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public class MixinEnchantmentHelper {

	@Inject(method = "getEnchantmentModifierDamage", at = @At("HEAD"), cancellable = true)
	private static void useModernProtection(ItemStack[] equipment, DamageSource source, CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(ModernArmor.getProtection(equipment, source));
	}
}
