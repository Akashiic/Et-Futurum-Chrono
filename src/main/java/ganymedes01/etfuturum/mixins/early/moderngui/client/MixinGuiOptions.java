package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.options.OptionsScreens;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiOptions.class)
public class MixinGuiOptions extends GuiScreen {

	@Shadow
	@Final
	private GuiScreen field_146441_g;

	/** The settings of the game */
	@Shadow
	@Final
	private GameSettings field_146443_h;

	@Inject(method = "initGui", at = @At("TAIL"))
	@SuppressWarnings("unchecked")
	private void arrangeButtons(CallbackInfo ci) {
		if (ModernGuis.areActive()) {
			OptionsScreens.arrangeMenu(this, buttonList, field_146443_h);
		}
	}

	@ModifyConstant(method = "drawScreen", constant = @Constant(intValue = 15))
	private int moveTitle(int y) {
		return ModernGuis.areActive() ? 12 : y;
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (keyCode == Keyboard.KEY_ESCAPE && ModernGuis.areActive()) {
			mc.gameSettings.saveOptions();
			mc.displayGuiScreen(field_146441_g);
		} else {
			super.keyTyped(typedChar, keyCode);
		}
	}
}
