package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import ganymedes01.etfuturum.client.options.ToggleKeys;
import net.minecraft.client.entity.EntityClientPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityClientPlayerMP.class)
public class MixinEntityClientPlayerMP {

	@Inject(method = "respawnPlayer", at = @At("HEAD"))
	private void resetKeys(CallbackInfo ci) {
		ToggleKeys.reset();
	}
}
