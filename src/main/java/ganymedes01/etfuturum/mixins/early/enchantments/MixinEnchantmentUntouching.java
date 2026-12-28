package ganymedes01.etfuturum.mixins.early.enchantments;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentUntouching;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentUntouching.class)
public class MixinEnchantmentUntouching {

	@Inject(method = "canApplyTogether", at = @At("HEAD"), cancellable = true)
	private void etfuturum$allowOtherLoot(Enchantment other, CallbackInfoReturnable<Boolean> cir) {
		if (other == Enchantment.looting || other == Enchantment.field_151370_z/*luckOfTheSea*/) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "canApply", at = @At("HEAD"), cancellable = true)
	private void etfuturum$refuseShears(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (stack.getItem() instanceof ItemShears) {
			cir.setReturnValue(false);
		}
	}
}
