package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.GuiConnecting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiConnecting.class)
public class MixinGuiConnecting extends GuiScreen {

	@Inject(method = "initGui", at = @At("TAIL"))
	private void moveButton(CallbackInfo ci) {
		if (ModernGuis.areActive() && !buttonList.isEmpty()) {
			((GuiButton) buttonList.get(0)).yPosition = height / 4 + 132;
		}
	}
}
