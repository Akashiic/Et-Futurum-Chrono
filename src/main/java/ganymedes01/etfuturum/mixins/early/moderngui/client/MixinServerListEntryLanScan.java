package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ServerListEntryLanScan;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerListEntryLanScan.class)
public class MixinServerListEntryLanScan {

	@WrapOperation(method = "drawEntry", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I", ordinal = 0))
	private int etfuturum$drawText(FontRenderer font, String text, int x, int textY, int color, Operation<Integer> original, @Local(argsOnly = true, ordinal = 2) int y) {
		return ModernGuis.areActive() ? font.drawStringWithShadow(text, x, y + 2, color) : original.call(font, text, x, textY, color);
	}

	@WrapOperation(method = "drawEntry", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I", ordinal = 1))
	private int etfuturum$drawDots(FontRenderer font, String text, int x, int textY, int color, Operation<Integer> original, @Local(argsOnly = true, ordinal = 2) int y) {
		return ModernGuis.areActive() ? font.drawStringWithShadow(text, x, y + 17, color) : original.call(font, text, x, textY, color);
	}
}
