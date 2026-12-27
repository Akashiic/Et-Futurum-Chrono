package ganymedes01.etfuturum.mixins.early.offhand;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import ganymedes01.etfuturum.offhand.Offhand;
import ganymedes01.etfuturum.offhand.OffhandServer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLivingBase.class)
public class MixinEntityLivingBase {

	@Inject(method = "swingItem", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;isSwingInProgress:Z", opcode = Opcodes.PUTFIELD))
	private void rememberHand(CallbackInfo ci) {
		if ((Object) this instanceof EntityPlayer player) {
			Offhand.getState(player).setSwinging(Offhand.isSwapped(player));
		}
	}

	@WrapWithCondition(method = "swingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityTracker;func_151247_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/network/Packet;)V"))
	private boolean showOtherArm(EntityTracker tracker, Entity entity, Packet packet) {
		if (entity instanceof EntityPlayer player && Offhand.isSwapped(player)) {
			OffhandServer.sendSwing(player);
			return false;
		}
		return true;
	}
}
