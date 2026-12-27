package ganymedes01.etfuturum.mixins.early.savedhotbars.client;

import ganymedes01.etfuturum.client.gui.creative.SavedHotbarKeys;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.IntHashMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(KeyBinding.class)
public class MixinKeyBinding {

	@Shadow
	@Final
	private static List<KeyBinding> keybindArray;
	@Shadow
	@Final
	private static IntHashMap hash;

	/**
	 * Of the key bindings with the same key, the game only knows the last one.
	 */
	@Inject(method = "resetKeyBindingArrayAndHash", at = @At("RETURN"))
	private static void letOthersHaveTheKey(CallbackInfo ci) {
		for (KeyBinding key : keybindArray) {
			if (!(key instanceof SavedHotbarKeys.Activator) && hash.lookup(key.getKeyCode()) instanceof SavedHotbarKeys.Activator) {
				hash.addKey(key.getKeyCode(), key);
			}
		}
	}
}
