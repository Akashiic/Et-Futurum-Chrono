package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.options.ToggleKeys;
import net.minecraft.client.settings.KeyBinding;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** After the one of Hodgepodge, which replaces the whole method of the state of the keys. */
@Mixin(value = KeyBinding.class, priority = 1100)
public class MixinKeyBinding {

	@WrapOperation(method = "setKeyBindState", at = @At(value = "FIELD", target = "Lnet/minecraft/client/settings/KeyBinding;pressed:Z", opcode = Opcodes.PUTFIELD))
	private static void toggleKey(KeyBinding key, boolean pressed, Operation<Void> original) {
		original.call(key, ToggleKeys.getState(key, pressed));
	}

	@Inject(method = "unPressAllKeys", at = @At("HEAD"))
	private static void rememberKeys(CallbackInfo ci) {
		ToggleKeys.rememberKeys();
	}
}
