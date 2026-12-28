package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.options.Inactivity;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiScreen.class)
public class MixinGuiScreen {

	@ModifyExpressionValue(method = "handleInput", at = {@At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;next()Z", remap = false), @At(value = "INVOKE", target = "Lorg/lwjgl/input/Keyboard;next()Z", remap = false)})
	private boolean noticeInput(boolean hasInput) {
		if (hasInput) {
			Inactivity.onInput();
		}
		return hasInput;
	}
}
