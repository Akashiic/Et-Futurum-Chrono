package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.GuiTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GuiTextField.class)
public class MixinGuiTextField {

	@Shadow
	private boolean isFocused;

	@ModifyConstant(method = "drawTextBox", constant = @Constant(intValue = -6250336), require = 0)
	private int highlightBorder(int color) {
		return ModernGuis.areActive() && isFocused ? 0xFFFFFFFF : color;
	}
}
