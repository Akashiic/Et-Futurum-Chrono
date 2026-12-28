package ganymedes01.etfuturum.mixins.early.vibrations;

import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.item.EntityFireworkRocket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityFireworkRocket.class)
public class MixinEntityFireworkRocket {

	@Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setEntityState(Lnet/minecraft/entity/Entity;B)V"))
	private void emitExplode(CallbackInfo ci) {
		VibrationManager.emit(VibrationEvent.EXPLODE, (EntityFireworkRocket) (Object) this);
	}
}
