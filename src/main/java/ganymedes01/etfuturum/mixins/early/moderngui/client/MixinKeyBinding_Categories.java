package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.client.gui.modern.KeyCategories;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.settings.KeyBinding;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyBinding.class)
public class MixinKeyBinding_Categories {

	@Shadow
	@Final
	private String keyDescription;

	@ModifyReturnValue(method = "getKeyCategory", at = @At("RETURN"))
	private String moveToModernCategory(String category) {
		return ModernGuis.areActive() ? KeyCategories.get(keyDescription, category) : category;
	}

	@ModifyReturnValue(method = "compareTo(Lnet/minecraft/client/settings/KeyBinding;)I", at = @At("RETURN"))
	private int sortLikeModern(int order, KeyBinding other) {
		return ModernGuis.areActive() ? KeyCategories.compare((KeyBinding) (Object) this, other) : order;
	}
}
