package ganymedes01.etfuturum.mixins.late.end;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * ChromatiCraft connects the main island with islands of its own at the outer ones by 30 paths of obsidian, so nobody needs a gateway.
 */
@Pseudo
@Mixin(targets = "Reika.ChromatiCraft.World.EndOverhaulManager", remap = false)
public class MixinEndOverhaulManager {

	@Inject(method = "generate(Ljava/util/Random;IILnet/minecraft/world/World;Lnet/minecraft/world/chunk/IChunkProvider;Lnet/minecraft/world/chunk/IChunkProvider;)V", at = @At("HEAD"), cancellable = true)
	private void noPaths(CallbackInfo ci) {
		ci.cancel();
	}
}
