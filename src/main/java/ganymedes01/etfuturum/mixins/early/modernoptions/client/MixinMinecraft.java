package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.client.options.Inactivity;
import ganymedes01.etfuturum.client.options.ScrollWheel;
import ganymedes01.etfuturum.client.options.ToggleKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft {

	@Shadow
	public GameSettings gameSettings;
	@Shadow
	public boolean inGameHasFocus;

	@ModifyExpressionValue(method = "runTick", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I", remap = false))
	private int scaleWheel(int wheel) {
		return ScrollWheel.getSlots(wheel);
	}

	@ModifyExpressionValue(method = "runTick", at = {@At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;next()Z", remap = false), @At(value = "INVOKE", target = "Lorg/lwjgl/input/Keyboard;next()Z", remap = false)})
	private boolean noticeInput(boolean hasInput) {
		if (hasInput) {
			Inactivity.onInput();
		}
		return hasInput;
	}

	@Inject(method = "setIngameFocus", at = @At("TAIL"))
	private void restoreKeys(CallbackInfo ci) {
		if (inGameHasFocus) {
			ToggleKeys.restoreKeys();
		}
	}

	@ModifyReturnValue(method = "getLimitFramerate", at = @At("RETURN"))
	private int limitFramerate(int limit) {
		return Inactivity.getFrameLimit(gameSettings.limitFramerate);
	}
}
