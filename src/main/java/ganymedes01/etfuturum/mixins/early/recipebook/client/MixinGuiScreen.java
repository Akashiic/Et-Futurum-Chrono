package ganymedes01.etfuturum.mixins.early.recipebook.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The recipe book gets the events before the screen and before NEI, which has its own keys and takes clicks out of the window as throwing items.
 */
@Mixin(GuiScreen.class)
public class MixinGuiScreen {

	@WrapOperation(method = "handleInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;handleMouseInput()V"))
	private void clickRecipeBook(GuiScreen screen, Operation<Void> original) {
		RecipeBookGui book = RecipeBookGui.get(screen);
		if (book == null || !book.handleMouse()) {
			original.call(screen);
		}
	}

	@WrapOperation(method = "handleInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;handleKeyboardInput()V"))
	private void typeInRecipeBook(GuiScreen screen, Operation<Void> original) {
		RecipeBookGui book = RecipeBookGui.get(screen);
		if (book == null || !book.handleKeyboard()) {
			original.call(screen);
		}
	}
}
