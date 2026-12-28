package ganymedes01.etfuturum.mixins.early.enchantments;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLootBonus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Silk touch only excludes fortune, not looting or luck of the sea.
 */
@Mixin(EnchantmentLootBonus.class)
public class MixinEnchantmentLootBonus {

	@Inject(method = "canApplyTogether", at = @At("HEAD"), cancellable = true)
	private void etfuturum$allowSilkTouch(Enchantment other, CallbackInfoReturnable<Boolean> cir) {
		if (other == Enchantment.silkTouch && (Object) this != Enchantment.fortune) {
			cir.setReturnValue(true);
		}
	}
}
