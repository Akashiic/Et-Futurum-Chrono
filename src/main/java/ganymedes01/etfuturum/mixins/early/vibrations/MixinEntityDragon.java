package ganymedes01.etfuturum.mixins.early.vibrations;

import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityDragon.class)
public class MixinEntityDragon {

	@Shadow
	public float prevAnimTime;
	@Shadow
	public float animTime;

	@Inject(method = "onLivingUpdate", at = @At("RETURN"))
	private void emitFlap(CallbackInfo ci) {
		float last = MathHelper.cos(prevAnimTime * (float) Math.PI * 2);
		float current = MathHelper.cos(animTime * (float) Math.PI * 2);
		if (last <= -0.3F && current >= -0.3F) {
			VibrationManager.emit(VibrationEvent.FLAP, (EntityDragon) (Object) this);
		}
	}
}
