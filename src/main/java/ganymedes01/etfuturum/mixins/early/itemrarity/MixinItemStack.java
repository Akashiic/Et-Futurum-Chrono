package ganymedes01.etfuturum.mixins.early.itemrarity;

import ganymedes01.etfuturum.items.ModernItemProperties;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class MixinItemStack {

	@Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
	private void useModernRarity(CallbackInfoReturnable<EnumRarity> cir) {
		EnumRarity rarity = ModernItemProperties.getRarity((ItemStack) (Object) this);
		if (rarity != null) {
			cir.setReturnValue(rarity);
		}
	}
}
