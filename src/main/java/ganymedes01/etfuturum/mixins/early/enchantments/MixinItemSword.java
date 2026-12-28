package ganymedes01.etfuturum.mixins.early.enchantments;

import ganymedes01.etfuturum.enchantment.EnchantmentRules;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemSword.class)
public class MixinItemSword {

	@Shadow
	@Final
	private Item.ToolMaterial field_150933_b;

	@Inject(method = "getIsRepairable", at = @At("HEAD"), cancellable = true)
	private void etfuturum$repairWithMore(ItemStack stack, ItemStack repair, CallbackInfoReturnable<Boolean> cir) {
		if (EnchantmentRules.isRepairable(field_150933_b, repair)) {
			cir.setReturnValue(true);
		}
	}
}
