package ganymedes01.etfuturum.mixins.early.offhand.client;

import ganymedes01.etfuturum.client.offhand.OffhandClient;
import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetworkManager.class)
public class MixinNetworkManager {

	@Inject(method = "scheduleOutboundPacket", at = @At("HEAD"), cancellable = true)
	private void sendHand(Packet packet, GenericFutureListener[] listeners, CallbackInfo ci) {
		if (OffhandClient.send((NetworkManager) (Object) this, packet)) {
			ci.cancel();
		}
	}
}
