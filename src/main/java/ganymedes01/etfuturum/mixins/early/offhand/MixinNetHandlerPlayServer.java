package ganymedes01.etfuturum.mixins.early.offhand;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.offhand.OffhandServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer {

	@Shadow
	public EntityPlayerMP playerEntity;

	@Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
	private void postponeSlots(Packet packet, CallbackInfo ci) {
		if (OffhandServer.postpone(playerEntity, packet)) {
			ci.cancel();
		}
	}

	@WrapMethod(method = "processPlayerBlockPlacement")
	private void rememberUse(C08PacketPlayerBlockPlacement packet, Operation<Void> original) {
		OffhandServer.recordUse(playerEntity, () -> original.call(packet));
	}

	@WrapMethod(method = "processUseEntity")
	private void rememberInteraction(C02PacketUseEntity packet, Operation<Void> original) {
		if (packet.func_149565_c/*getAction*/() == C02PacketUseEntity.Action.INTERACT) {
			OffhandServer.recordUse(playerEntity, () -> original.call(packet));
		} else {
			original.call(packet);
		}
	}

	/**
	 * The slot of the off hand is the one after the hotbar.
	 */
	@ModifyExpressionValue(method = "processCreativeInventoryAction", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/InventoryPlayer;getHotbarSize()I"))
	private int allowOffhand(int hotbarSize) {
		return hotbarSize + 1;
	}
}
