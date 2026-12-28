package ganymedes01.etfuturum.mixins.early.bookcopies;

import ganymedes01.etfuturum.items.BookCopies;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.RecipeBookCloning;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeBookCloning.class)
public class MixinRecipeBookCloning {

	@Inject(method = "matches", at = @At("RETURN"), cancellable = true)
	private void refuseCopiesOfCopies(InventoryCrafting grid, World world, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue()) {
			ItemStack book = BookCopies.findBook(grid);
			cir.setReturnValue(book != null && BookCopies.canCopy(book));
		}
	}

	@Inject(method = "getCraftingResult", at = @At("RETURN"))
	private void raiseGeneration(InventoryCrafting grid, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack book = BookCopies.findBook(grid);
		if (cir.getReturnValue() != null && book != null) {
			BookCopies.prepareCopies(cir.getReturnValue(), book);
		}
	}
}
