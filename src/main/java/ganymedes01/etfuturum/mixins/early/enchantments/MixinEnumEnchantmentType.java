package ganymedes01.etfuturum.mixins.early.enchantments;

import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnumEnchantmentType.class)
public class MixinEnumEnchantmentType {

	@Inject(method = "canEnchantItem", at = @At("HEAD"), cancellable = true)
	private void etfuturum$enchantHoes(Item item, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this == EnumEnchantmentType.digger && item instanceof ItemHoe) {
			cir.setReturnValue(true);
		}
	}
}
