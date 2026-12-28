package ganymedes01.etfuturum.mixins.early.books;

import net.minecraft.item.ItemWritableBook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The pages can be as long as in newer versions.
 */
@Mixin(ItemWritableBook.class)
public class MixinItemWritableBook {

	@ModifyConstant(method = "func_150930_a", constant = @Constant(intValue = 256))
	private static int allowLongPages(int length) {
		return 1024;
	}
}
