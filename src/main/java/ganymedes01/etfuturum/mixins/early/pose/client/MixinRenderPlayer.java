package ganymedes01.etfuturum.mixins.early.pose.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.model.SwimPose;
import ganymedes01.etfuturum.pose.PlayerPoses;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPlayer.class)
public class MixinRenderPlayer {

	@Inject(method = "rotateCorpse(Lnet/minecraft/client/entity/AbstractClientPlayer;FFF)V", at = @At("TAIL"))
	private void layDown(AbstractClientPlayer player, float age, float yaw, float partialTicks, CallbackInfo ci) {
		SwimPose.rotate(player, partialTicks);
	}

	@Inject(method = "renderFirstPersonArm", at = @At("HEAD"))
	private void beginFirstPerson(EntityPlayer player, CallbackInfo ci) {
		SwimPose.isFirstPerson = true;
	}

	@Inject(method = "renderFirstPersonArm", at = @At("RETURN"))
	private void endFirstPerson(EntityPlayer player, CallbackInfo ci) {
		SwimPose.isFirstPerson = false;
	}

	@ModifyExpressionValue(method = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/AbstractClientPlayer;isSneaking()Z"))
	private boolean dontBendLyingPlayer(boolean sneaking, AbstractClientPlayer player, double x, double y, double z, float yaw, float partialTicks) {
		return sneaking && !PlayerPoses.isLying(player);
	}
}
