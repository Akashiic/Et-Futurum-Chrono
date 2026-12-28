package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.DeathScreens;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGameOver.class)
public class MixinGuiGameOver extends GuiScreen {

	@Inject(method = "drawScreen", at = @At("TAIL"))
	private void drawCause(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			drawCenteredString(fontRendererObj, DeathScreens.getCause(), width / 2, 85, 0xFFFFFF);
		}
	}
}
