package ganymedes01.etfuturum.mixins.early.sounds;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.passive.EntityHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse {

	@Shadow
	public abstract int getHorseType();

	/**
	 * Zombie horses had no angry sound.
	 */
	@Inject(method = "getAngrySoundName", at = @At("RETURN"), cancellable = true)
	private void getZombieHorseAngrySound(CallbackInfoReturnable<String> cir) {
		if (cir.getReturnValue() == null && getHorseType() == 3) {
			cir.setReturnValue(Reference.MCAssetVer + ":entity.zombie_horse.angry");
		}
	}
}
