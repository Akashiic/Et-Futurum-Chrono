package ganymedes01.etfuturum.mixins.early.tooltips.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.tooltip.ModernTooltip;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.nbt.NBTTagList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemEnchantedBook.class)
public class MixinItemEnchantedBook {

	@ModifyExpressionValue(method = "addInformation", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemEnchantedBook;func_92110_g(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/nbt/NBTTagList;"))
	private NBTTagList sortEnchantments(NBTTagList enchantments) {
		return ModernTooltip.sort(enchantments);
	}
}
