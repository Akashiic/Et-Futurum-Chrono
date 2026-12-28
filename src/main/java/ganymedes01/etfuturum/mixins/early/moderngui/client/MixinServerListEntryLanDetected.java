package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ServerListEntryLanDetected;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerListEntryLanDetected.class)
public class MixinServerListEntryLanDetected {

	@WrapOperation(method = "drawEntry", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"))
	private int etfuturum$drawText(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original) {
		return ModernGuis.areActive() ? font.drawStringWithShadow(text, x, y, color) : original.call(font, text, x, y, color);
	}

	@ModifyExpressionValue(method = "drawEntry", at = @At(value = "CONSTANT", args = "intValue=3158064"))
	private int etfuturum$modifyAddressColor(int color) {
		return ModernGuis.areActive() ? 0x808080 : color;
	}
}
