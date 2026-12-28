package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.KeyNames;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameSettings.class)
public class MixinGameSettings_KeyNames {

	@Inject(method = "getKeyDisplayString", at = @At("HEAD"), cancellable = true)
	private static void getModernName(int key, CallbackInfoReturnable<String> cir) {
		String name = ModernGuis.areActive() ? KeyNames.get(key) : null;
		if (name != null) {
			cir.setReturnValue(name);
		}
	}
}
