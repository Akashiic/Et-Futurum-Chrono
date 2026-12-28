package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import ganymedes01.etfuturum.client.gui.options.GuiOptionsList;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.client.options.ModernOptionButtons;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenOptionsSounds;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiScreenOptionsSounds.class)
public class MixinGuiScreenOptionsSounds extends GuiScreen {

	@Shadow
	@Final
	private GuiScreen field_146505_f;

	@Inject(method = "initGui", at = @At("TAIL"))
	private void arrangeButtons(CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		int top = GuiOptionsList.HEADER_HEIGHT + 4;
		int index = 2;
		ModernOption[] options = {ModernOption.SHOW_SUBTITLES, ModernOption.MUSIC_FREQUENCY, ModernOption.MUSIC_TOAST};
		for (Object object : buttonList) {
			GuiButton button = (GuiButton) object;
			if (button.id == 200) {
				button.yPosition = height - 26;
			} else if (button.id == SoundCategory.MASTER.getCategoryId()) {
				button.yPosition = top;
			} else {
				button.xPosition = width / 2 - 155 + index % 2 * 160;
				button.yPosition = top + index / 2 * 25;
				index++;
			}
		}
		//The next row, where only the subtitles are
		index += index % 2;
		for (ModernOption option : options) {
			GuiButton button = ModernOptionButtons.create(option);
			button.xPosition = width / 2 - 155 + index % 2 * 160;
			button.yPosition = top + index / 2 * 25;
			buttonList.add(button);
			index += option == ModernOption.SHOW_SUBTITLES ? 2 : 1;
		}
	}

	@Inject(method = "drawScreen", at = @At("TAIL"))
	private void drawTooltip(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		for (Object object : buttonList) {
			GuiButton button = (GuiButton) object;
			String tooltip = button.func_146115_a/*isMouseOver*/() ? ModernOptionButtons.getTooltip(button) : null;
			if (tooltip != null) {
				WidgetTooltip.draw(this, tooltip, button.yPosition, button.height, mouseX, mouseY);
			}
		}
	}

	@Inject(method = "drawScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreenOptionsSounds;drawDefaultBackground()V", shift = At.Shift.AFTER))
	private void drawList(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (ModernGuis.isMenu(this)) {
			int bottom = height - GuiOptionsList.HEADER_HEIGHT;
			MenuBackground.drawList(0, GuiOptionsList.HEADER_HEIGHT, width, bottom - GuiOptionsList.HEADER_HEIGHT, 0);
			MenuBackground.drawListSeparators(0, GuiOptionsList.HEADER_HEIGHT, width, bottom);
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
			mc.displayGuiScreen(field_146505_f);
		} else {
			super.keyTyped(typedChar, keyCode);
		}
	}
}
