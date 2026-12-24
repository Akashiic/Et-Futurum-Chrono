package ganymedes01.etfuturum.mixins.early.earlyconnection;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.NetworkSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A new connection is in the list shortly before it has its channel. If the server ticks in between, 1.7.10 takes it for a closed one and forgets it,
 * so nobody answers the login and the player waits forever. As in 1.8, it is left alone until the channel is there.
 */
@Mixin(NetworkSystem.class)
public class MixinNetworkSystem {

	@WrapOperation(method = "networkTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/NetworkManager;isChannelOpen()Z"))
	private boolean keepNewConnection(NetworkManager manager, Operation<Boolean> original) {
		return manager.channel() == null || original.call(manager);
	}

	@WrapOperation(method = "networkTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/NetworkManager;processReceivedPackets()V"))
	private void skipNewConnection(NetworkManager manager, Operation<Void> original) {
		if (manager.channel() != null) {
			original.call(manager);
		}
	}
}
