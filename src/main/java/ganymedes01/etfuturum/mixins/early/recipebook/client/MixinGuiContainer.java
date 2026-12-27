package ganymedes01.etfuturum.mixins.early.recipebook.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiContainer.class)
public abstract class MixinGuiContainer extends GuiScreen {

	@Shadow
	protected int guiLeft;
	@Shadow
	protected int xSize;

	@Inject(method = "drawScreen", at = @At("HEAD"), cancellable = true)
	private void drawOnlyRecipeBook(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		RecipeBookGui book = RecipeBookGui.get(this);
		if (book != null && book.coversScreen()) {
			drawDefaultBackground();
			book.draw(mouseX, mouseY);
			book.drawTooltips(mouseX, mouseY);
			ci.cancel();
		}
	}

	/**
	 * Most screens calculate where their left side is again from the width, instead of using guiLeft.
	 */
	@WrapOperation(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerBackgroundLayer(FII)V"))
	private void drawRecipeBook(GuiContainer gui, float partialTicks, int mouseX, int mouseY, Operation<Void> original) {
		RecipeBookGui book = RecipeBookGui.get(this);
		if (book == null) {
			original.call(gui, partialTicks, mouseX, mouseY);
			return;
		}
		int realWidth = width;
		width = guiLeft * 2 + xSize;
		try {
			original.call(gui, partialTicks, mouseX, mouseY);
		} finally {
			width = realWidth;
		}
		book.draw(mouseX, mouseY);
	}

	@Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerForegroundLayer(II)V"))
	private void drawGhostRecipe(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		RecipeBookGui book = RecipeBookGui.get(this);
		if (book != null) {
			book.drawGhosts();
		}
	}

	@Inject(method = "drawScreen", at = @At("TAIL"))
	private void drawRecipeBookTooltips(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		RecipeBookGui book = RecipeBookGui.get(this);
		if (book != null) {
			book.drawTooltips(mouseX, mouseY);
		}
	}

	@Inject(method = "handleMouseClick", at = @At("HEAD"))
	private void clearGhostRecipe(Slot slot, int slotId, int button, int mode, CallbackInfo ci) {
		RecipeBookGui book = RecipeBookGui.get(this);
		if (book != null) {
			book.onSlotClicked(slot);
		}
	}
}
