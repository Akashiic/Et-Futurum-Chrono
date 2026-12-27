package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.options.GuiOptionsList;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiKeyBindingList;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiControls.class)
public class MixinGuiControls extends GuiScreen {

	/** Title of the screen */
	@Shadow
	protected String field_146495_a;
	@Shadow
	private GuiScreen parentScreen;
	@Shadow
	private GuiKeyBindingList keyBindingList;

	/**
	 * The options of the mouse have their own screen, so there is more space for the keys.
	 */
	@Inject(method = "initGui", at = @At("TAIL"))
	@SuppressWarnings("unchecked")
	private void arrangeButtons(CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		field_146495_a = I18n.format("controls.keybinds.title");
		buttonList.removeIf(button -> ((GuiButton) button).id < 100);
		for (Object object : buttonList) {
			GuiButton button = (GuiButton) object;
			if (button.id == 200 || button.id == 201) {
				button.xPosition = button.id == 201 ? width / 2 - 154 : width / 2 + 4;
				button.yPosition = height - 27;
			}
		}
		keyBindingList.func_148122_a(width, height, GuiOptionsList.HEADER_HEIGHT, height - GuiOptionsList.HEADER_HEIGHT);
	}

	@ModifyConstant(method = "drawScreen", constant = @Constant(intValue = 8))
	private int moveTitle(int y) {
		return ModernGuis.areActive() ? 12 : y;
	}

	@Inject(method = "keyTyped", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;keyTyped(CI)V"), cancellable = true)
	private void goBack(char typedChar, int keyCode, CallbackInfo ci) {
		if (keyCode == Keyboard.KEY_ESCAPE && ModernGuis.areActive()) {
			mc.displayGuiScreen(parentScreen);
			ci.cancel();
		}
	}
}
