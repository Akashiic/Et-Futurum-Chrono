package ganymedes01.etfuturum.mixins.early.hunger;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DamageSource.class)
public class MixinDamageSource {

	@ModifyReturnValue(method = "getHungerDamage", at = @At("RETURN"))
	private float etfuturum$changeDefault(float amount) {
		return amount == 0.3F ? 0.1F : amount;
	}
}
