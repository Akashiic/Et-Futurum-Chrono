package ganymedes01.etfuturum.mixins.early.vibrations;

import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.monster.EntityWitch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityWitch.class)
public class MixinEntityWitch {

	/**
	 * It has just finished its potion.
	 */
	@Inject(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityWitch;setAggressive(Z)V", ordinal = 0))
	private void emitDrink(CallbackInfo ci) {
		VibrationManager.emit(VibrationEvent.DRINK, (EntityWitch) (Object) this);
	}
}
