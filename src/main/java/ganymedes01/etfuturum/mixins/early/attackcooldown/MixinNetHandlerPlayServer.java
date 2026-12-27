package ganymedes01.etfuturum.mixins.early.attackcooldown;

import ganymedes01.etfuturum.combat.AttackCharge;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C0APacketAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer {

	@Shadow
	public EntityPlayerMP playerEntity;

	@Inject(method = "processAnimation", at = @At("HEAD"))
	private void restartOnSwing(C0APacketAnimation packet, CallbackInfo ci) {
		AttackCharge charge = AttackCharge.get(playerEntity);
		if (charge != null && packet.func_149421_d/*getAnimation*/() == 1 && !Offhand.isSwapped(playerEntity)) {
			charge.swing();
		}
	}
}
