package ganymedes01.etfuturum.mixins.early.bundles.client;

import ganymedes01.etfuturum.client.gui.BundleSelection;
import net.minecraft.client.entity.EntityClientPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityClientPlayerMP.class)
public class MixinEntityClientPlayerMP {

	/**
	 * Before the server closes the container.
	 */
	@Inject(method = "closeScreen", at = @At("HEAD"))
	private void leaveBundle(CallbackInfo ci) {
		BundleSelection.onHover(null);
	}
}
