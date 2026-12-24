package ganymedes01.etfuturum.mixins.early.playermovement;

import ganymedes01.etfuturum.pose.PlayerMovement;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer {

	@Inject(method = "onUpdate", at = @At("TAIL"))
	private void stepHigher(CallbackInfo ci) {
		PlayerMovement.updateStepHeight((EntityPlayer) (Object) this);
	}
}
