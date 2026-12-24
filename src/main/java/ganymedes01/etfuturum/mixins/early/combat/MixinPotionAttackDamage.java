package ganymedes01.etfuturum.mixins.early.combat;

import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.potion.PotionAttackDamage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla ignores the amounts that strength and weakness were created with.
 */
@Mixin(PotionAttackDamage.class)
public class MixinPotionAttackDamage {

	@Inject(method = "func_111183_a", at = @At("HEAD"), cancellable = true)
	private void useAmount(int level, AttributeModifier modifier, CallbackInfoReturnable<Double> cir) {
		cir.setReturnValue(modifier.getAmount() * (level + 1));
	}
}
