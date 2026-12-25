package ganymedes01.etfuturum.mixins.early.modernpotions;

import ganymedes01.etfuturum.potion.ModernPotion;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemPotion.class)
public class MixinItemPotion {

	@Inject(method = "getItemStackDisplayName", at = @At("HEAD"), cancellable = true)
	private void getModernName(ItemStack stack, CallbackInfoReturnable<String> cir) {
		String name = ModernPotion.getOwnName(stack);
		if (name != null) {
			String prefix = ItemPotion.isSplash(stack.getItemDamage()) ? StatCollector.translateToLocal("potion.prefix.grenade").trim() + " " : "";
			cir.setReturnValue(prefix + StatCollector.translateToLocal(name + ".postfix").trim());
		}
	}
}
