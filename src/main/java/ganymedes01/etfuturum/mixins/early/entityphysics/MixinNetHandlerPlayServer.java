package ganymedes01.etfuturum.mixins.early.entityphysics;

import ganymedes01.etfuturum.ducks.IMovingPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C03PacketPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer {

	@Shadow
	public EntityPlayerMP playerEntity;

	@Inject(method = "processPlayer", at = @At("HEAD"))
	private void etfuturum$rememberPosition(C03PacketPlayer packet, CallbackInfo ci) {
		if (playerEntity instanceof IMovingPlayer) {
			((IMovingPlayer) playerEntity).etfuturum$rememberPosition();
		}
	}
}
