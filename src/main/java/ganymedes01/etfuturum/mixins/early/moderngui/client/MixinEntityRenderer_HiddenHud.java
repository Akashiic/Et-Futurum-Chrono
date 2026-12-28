package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Opening a screen doesn't bring back the hotbar that was hidden with F1. The chat still does, as it is a part of the same overlay.
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_HiddenHud {

	@Shadow
	private Minecraft mc;

	@Shadow
	public abstract void setupOverlayRendering();

	@WrapOperation(method = "updateCameraAndRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiIngame;renderGameOverlay(FZII)V"))
	private void hideOverlay(GuiIngame overlay, float partialTicks, boolean hasScreen, int mouseX, int mouseY, Operation<Void> original) {
		if (ModernGuis.areActive() && mc.gameSettings.hideGUI && !(mc.currentScreen instanceof GuiChat)) {
			setupOverlayRendering();
		} else {
			original.call(overlay, partialTicks, hasScreen, mouseX, mouseY);
		}
	}
}
