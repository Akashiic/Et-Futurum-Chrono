package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.EffectsPanel;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The effects are drawn before the window, so that they don't cover the tooltips of the items.
 */
@Mixin(GuiContainer.class)
public abstract class MixinGuiContainer_Effects extends GuiScreen {

	@Shadow
	protected int guiLeft;
	@Shadow
	protected int guiTop;
	@Shadow
	protected int xSize;

	@Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerBackgroundLayer(FII)V"))
	private void drawEffects(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if ((Object) this instanceof InventoryEffectRenderer && ModernGuis.areActive()) {
			EffectsPanel.draw(mc, guiLeft + xSize, guiTop, width, mouseX, mouseY);
		}
	}
}
