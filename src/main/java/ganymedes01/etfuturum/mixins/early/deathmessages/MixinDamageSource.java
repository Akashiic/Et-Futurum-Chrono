package ganymedes01.etfuturum.mixins.early.deathmessages;

import ganymedes01.etfuturum.combat.BadRespawnPoint;
import net.minecraft.util.DamageSource;
import net.minecraft.world.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DamageSource.class)
public class MixinDamageSource {

	@Inject(method = "setExplosionSource", at = @At("HEAD"), cancellable = true)
	private static void etfuturum$useBadRespawnPoint(Explosion explosion, CallbackInfoReturnable<DamageSource> cir) {
		DamageSource source = BadRespawnPoint.getCurrent();
		if (source != null) {
			cir.setReturnValue(source);
		}
	}
}
