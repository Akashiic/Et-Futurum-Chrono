package ganymedes01.etfuturum.mixins.early.curses;

import ganymedes01.etfuturum.enchantment.Curse;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.util.WeightedRandomChestContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/**
 * Books in chests get their enchantments the same way as in the enchanting table, which gives no curses.
 */
@Mixin(ItemEnchantedBook.class)
public class MixinItemEnchantedBook {

	@Inject(method = "func_92112_a", at = @At("RETURN"))
	private void addCurse(Random rand, int min, int max, int weight, CallbackInfoReturnable<WeightedRandomChestContent> cir) {
		WeightedRandomChestContent content = cir.getReturnValue();
		content.theItemId = Curse.replaceBook(rand, content.theItemId);
	}
}
