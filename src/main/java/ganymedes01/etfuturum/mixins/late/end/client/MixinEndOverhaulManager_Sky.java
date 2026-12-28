package ganymedes01.etfuturum.mixins.late.end.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * This runs each tick and is all that gives the End its sky, lights and fog. The fog of every other place goes through its values too, which stay at
 * those that change nothing.
 */
@Pseudo
@Mixin(targets = "Reika.ChromatiCraft.World.EndOverhaulManager", remap = false)
public class MixinEndOverhaulManager_Sky {

	@Inject(method = "updateRenderer", at = @At("HEAD"), cancellable = true)
	private void keepVanillaSky(CallbackInfo ci) {
		ci.cancel();
	}
}
