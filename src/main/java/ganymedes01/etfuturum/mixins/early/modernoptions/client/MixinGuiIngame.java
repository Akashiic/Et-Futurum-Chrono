package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.options.ModernOption;
import net.minecraft.client.gui.GuiIngame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiIngame.class)
public class MixinGuiIngame {

	/**
	 * How long the name of the held item is shown.
	 */
	@ModifyExpressionValue(method = "updateTick", at = @At(value = "CONSTANT", args = "intValue=40"), require = 0)
	private int getNameTime(int ticks) {
		return (int) (ticks * ModernOption.NOTIFICATION_TIME.getFactor());
	}
}
