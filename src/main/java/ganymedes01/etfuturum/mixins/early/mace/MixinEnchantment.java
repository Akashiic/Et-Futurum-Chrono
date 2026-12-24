package ganymedes01.etfuturum.mixins.early.mace;

import ganymedes01.etfuturum.items.ItemMace;
import ganymedes01.etfuturum.items.ItemSpear;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDamage;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Maces take some of the enchantments of swords, and spears take all but sweeping edge.
 */
@Mixin(Enchantment.class)
public class MixinEnchantment {

	@Inject(method = "canApply", at = @At("HEAD"), cancellable = true)
	private void applyToNewWeapons(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		Enchantment enchantment = (Enchantment) (Object) this;
		if (stack != null && stack.getItem() instanceof ItemMace && (enchantment == Enchantment.smite || enchantment == Enchantment.baneOfArthropods || enchantment == Enchantment.fireAspect)) {
			cir.setReturnValue(true);
		} else if (ItemSpear.isSpear(stack) && (enchantment instanceof EnchantmentDamage || enchantment == Enchantment.knockback || enchantment == Enchantment.looting || enchantment == Enchantment.fireAspect)) {
			cir.setReturnValue(true);
		}
	}
}
