package ganymedes01.etfuturum.mixins.early.endportal;

import ganymedes01.etfuturum.world.end.fight.EndCredits;
import net.minecraft.entity.player.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerMP.class)
public class MixinEntityPlayerMP {

	@Inject(method = "travelToDimension", at = @At("HEAD"), cancellable = true)
	private void skipCredits(int dimension, CallbackInfo ci) {
		EntityPlayerMP player = (EntityPlayerMP) (Object) this;
		if (player.dimension == 1 && dimension == 1 && EndCredits.skip(player)) {
			ci.cancel();
		}
	}
}
