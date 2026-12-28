package ganymedes01.etfuturum.mixins.early.vibrations;

import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityItemFrame.class)
public class MixinEntityItemFrame {

	@Inject(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityItemFrame;func_146065_b(Lnet/minecraft/entity/Entity;Z)V"))
	private void emitChange(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		Entity frame = (Entity) (Object) this;
		VibrationManager.emit(frame.worldObj, VibrationEvent.BLOCK_CHANGE, frame.posX, frame.boundingBox.minY, frame.posZ, source.getEntity(), null);
	}
}
