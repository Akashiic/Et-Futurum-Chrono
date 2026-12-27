package ganymedes01.etfuturum.mixins.early.offhand.client;

import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S01PacketJoinGame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayClient.class)
public class MixinNetHandlerPlayClient {

	/**
	 * Servers with an off hand say so after this.
	 */
	@Inject(method = "handleJoinGame", at = @At("HEAD"))
	private void forgetLastServer(S01PacketJoinGame packet, CallbackInfo ci) {
		Offhand.setEnabledOnServer(false);
	}

	/**
	 * The off hand is updated like the hotbar, also if another screen is open.
	 */
	@ModifyConstant(method = "handleSetSlot", constant = @Constant(intValue = Offhand.CONTAINER_SLOT))
	private int includeOffhand(int end) {
		return end + 1;
	}
}
