package ganymedes01.etfuturum.mixins.early.shaders.client;

import ganymedes01.etfuturum.client.renderer.ShaderNames;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

/**
 * Angelica reads here which blocks, items and entities a shader pack gives an effect to.
 */
@Pseudo
@Mixin(targets = "net.coderbot.iris.shaderpack.IdMap", remap = false)
public class MixinIdMap {

	@Inject(method = "loadProperties", at = @At("RETURN"), require = 0)
	private static void etfuturum$addNames(Path directory, String file, @Coerce Object options, Iterable<?> defines, CallbackInfoReturnable<Optional<Properties>> cir) {
		cir.getReturnValue().ifPresent(names -> ShaderNames.addTo(names, directory, file, options, defines));
	}
}
