package ganymedes01.etfuturum.mixins.early.vibrations;

import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityHorse.class)
public class MixinEntityHorse {

	@Inject(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityHorse;func_110266_cB()V"))
	private void emitEat(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
		VibrationManager.emit(VibrationEvent.EAT, (EntityHorse) (Object) this);
	}
}
