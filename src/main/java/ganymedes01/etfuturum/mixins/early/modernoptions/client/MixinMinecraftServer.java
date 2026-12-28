package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.client.options.AutosaveIndicator;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MinecraftServer.class)
public class MixinMinecraftServer {

	@WrapMethod(method = "saveAllWorlds")
	private void showSaving(boolean isSilent, Operation<Void> original) {
		AutosaveIndicator.onStart();
		try {
			original.call(isSilent);
		} finally {
			AutosaveIndicator.onEnd();
		}
	}
}
