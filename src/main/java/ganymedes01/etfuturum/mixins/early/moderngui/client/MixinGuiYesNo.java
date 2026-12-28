package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ConfirmLayout;
import ganymedes01.etfuturum.client.gui.modern.DeathScreens;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiConfirmOpenLink;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiYesNo.class)
public class MixinGuiYesNo extends GuiScreen {

	@Shadow
	protected GuiYesNoCallback parentScreen;
	/** Title */
	@Shadow
	protected String field_146351_f;
	/** Message below the title */
	@Shadow
	private String field_146354_r;
	@Shadow
	protected int field_146357_i;
	/** How long the buttons still can't be pressed */
	@Shadow
	private int field_146353_s;

	@Inject(method = "drawScreen", at = @At("HEAD"), cancellable = true)
	private void drawModern(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		Class<?> type = getClass();
		//The screens of other mods can have more things
		if (ModernGuis.areActive() && (type == GuiYesNo.class || type == GuiConfirmOpenLink.class)) {
			if (parentScreen instanceof GuiGameOver) {
				drawGradientRect(0, 0, width, height, DeathScreens.TOP_COLOR, DeathScreens.BOTTOM_COLOR);
			} else {
				drawDefaultBackground();
			}
			ConfirmLayout.draw(this, field_146351_f, field_146354_r, buttonList, type == GuiYesNo.class ? 150 : 100);
			super.drawScreen(mouseX, mouseY, partialTicks);
			ci.cancel();
		}
	}

	/**
	 * Escape is the same as saying no. After a death that would respawn the player, so it goes back.
	 */
	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (keyCode != Keyboard.KEY_ESCAPE || !ModernGuis.areActive()) {
			super.keyTyped(typedChar, keyCode);
		} else if (parentScreen instanceof GuiGameOver) {
			mc.displayGuiScreen((GuiScreen) parentScreen);
		} else if (field_146353_s <= 0) {
			parentScreen.confirmClicked(false, field_146357_i);
		}
	}
}
