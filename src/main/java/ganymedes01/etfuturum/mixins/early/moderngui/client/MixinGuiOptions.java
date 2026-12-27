package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GuiOptions.class)
public class MixinGuiOptions extends GuiScreen {

	@Shadow
	@Final
	private GuiScreen field_146441_g;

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
