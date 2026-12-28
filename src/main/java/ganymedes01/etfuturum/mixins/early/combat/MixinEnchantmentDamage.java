package ganymedes01.etfuturum.mixins.early.combat;

import net.minecraft.enchantment.EnchantmentDamage;
import net.minecraft.entity.EnumCreatureAttribute;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sharpness is weaker in newer versions. Mods extend this class for enchantments of their own, which stay as they are.
 */
@Mixin(EnchantmentDamage.class)
public class MixinEnchantmentDamage {

	@Shadow
	@Final
	public int damageType;

	@Inject(method = "func_152376_a", at = @At("HEAD"), cancellable = true)
	private void weakenSharpness(int level, EnumCreatureAttribute attribute, CallbackInfoReturnable<Float> cir) {
		if (damageType == 0 && getClass() == (Class<?>) EnchantmentDamage.class) {
			cir.setReturnValue(level > 0 ? 0.5F + level * 0.5F : 0F);
		}
	}
}
