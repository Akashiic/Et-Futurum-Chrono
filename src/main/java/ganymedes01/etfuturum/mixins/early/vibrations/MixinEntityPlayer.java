package ganymedes01.etfuturum.mixins.early.vibrations;

import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer {

	@Inject(method = "interactWith", at = @At("RETURN"))
	private void etfuturum$emitInteract(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && !entity.worldObj.isRemote) {
			VibrationManager.emit(entity.worldObj, entity instanceof EntityItemFrame ? VibrationEvent.BLOCK_CHANGE : VibrationEvent.ENTITY_INTERACT,
					entity.posX, entity.posY, entity.posZ, (Entity) (Object) this, null);
		}
	}

	/**
	 * Players don't use the code of other entities to leave what they ride
	 */
	@Inject(method = "mountEntity", at = @At("HEAD"))
	private void etfuturum$emitDismount(Entity entity, CallbackInfo ci) {
		Entity player = (Entity) (Object) this;
		if (entity == null && player.ridingEntity != null && !player.worldObj.isRemote) {
			VibrationManager.emit(VibrationEvent.ENTITY_DISMOUNT, player);
		}
	}
}
