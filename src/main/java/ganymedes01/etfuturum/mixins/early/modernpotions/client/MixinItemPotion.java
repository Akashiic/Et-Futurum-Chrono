package ganymedes01.etfuturum.mixins.early.modernpotions.client;

import ganymedes01.etfuturum.potion.ModernBrewing;
import ganymedes01.etfuturum.potion.ModernPotion;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ItemPotion.class)
public class MixinItemPotion {

	@Inject(method = "getSubItems", at = @At("TAIL"))
	private void addModernPotions(Item item, CreativeTabs tab, List<ItemStack> list, CallbackInfo ci) {
		ModernPotion.addItems(list, item, true);
		if (item == Items.potionitem) {
			ModernBrewing.addItems(list, item, true, true);
		}
	}
}
