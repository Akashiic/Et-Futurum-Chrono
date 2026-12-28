package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.ScrollingText;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GuiButton.class)
public class MixinGuiButton {

	private static final String DRAW = "Lnet/minecraft/client/gui/GuiButton;drawTexturedModalRect(IIIIII)V";

	/**
	 * Draws the whole button instead of its left half, so that buttons of any size have their borders.
	 */
	@WrapOperation(method = "drawButton", at = @At(value = "INVOKE", target = DRAW, ordinal = 0))
	private void drawWholeButton(GuiButton button, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
		if (ModernGuis.areActive() && button.width > 1 && button.height > 1) {
			GuiSprites.drawNineSlice(x, y, button.width, button.height, 0, v, 200, 20, 3, 256, 256);
		} else {
			original.call(button, x, y, u, v, width, height);
		}
	}

	@WrapOperation(method = "drawButton", at = @At(value = "INVOKE", target = DRAW, ordinal = 1))
	private void skipRightHalf(GuiButton button, int x, int y, int u, int v, int width, int height, Operation<Void> original) {
		if (!ModernGuis.areActive() || button.width <= 1 || button.height <= 1) {
			original.call(button, x, y, u, v, width, height);
		}
	}

	@ModifyConstant(method = "drawButton", constant = {@Constant(intValue = 14737632), @Constant(intValue = 16777120)}, require = 0)
	private int makeTextWhite(int color) {
		return ModernGuis.areActive() ? 0xFFFFFF : color;
	}

	@WrapOperation(method = "drawButton", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiButton;drawCenteredString(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V"), require = 0)
	private void scrollText(GuiButton button, FontRenderer font, String text, int x, int y, int color, Operation<Void> original) {
		if (!ScrollingText.draw(font, text, button.xPosition + 2, button.xPosition + button.width - 2, y, color)) {
			original.call(button, font, text, x, y, color);
		}
	}
}
