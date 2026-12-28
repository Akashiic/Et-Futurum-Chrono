package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ConfirmLayout;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GuiDisconnected.class)
public class MixinGuiDisconnected extends GuiScreen {

	/** Title */
	@Shadow
	private String field_146306_a;
	/** Lines of the reason */
	@Shadow
	private List<String> field_146305_g;
	/** The screen to go back to */
	@Shadow
	@Final
	private GuiScreen field_146307_h;

	@Inject(method = "initGui", at = @At("TAIL"))
	private void renameButton(CallbackInfo ci) {
		if (ModernGuis.areActive() && !buttonList.isEmpty()) {
			((GuiButton) buttonList.get(0)).displayString = I18n.format(field_146307_h instanceof GuiMultiplayer ? "gui.toServerList" : "gui.toTitle");
		}
	}

	@Inject(method = "drawScreen", at = @At("HEAD"), cancellable = true)
	private void drawModern(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			drawDefaultBackground();
			ConfirmLayout.drawDisconnected(this, field_146306_a, field_146305_g, buttonList);
			super.drawScreen(mouseX, mouseY, partialTicks);
			ci.cancel();
		}
	}
}
