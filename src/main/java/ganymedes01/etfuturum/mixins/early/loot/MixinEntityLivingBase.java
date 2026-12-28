package ganymedes01.etfuturum.mixins.early.loot;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Each level of Looting makes rare drops, like wither skeleton skulls, 1% more likely instead of 0.5%.
 */
@Mixin(EntityLivingBase.class)
public class MixinEntityLivingBase {

	@ModifyExpressionValue(method = "onDeath", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", remap = false))
	private int etfuturum$lootMore(int roll, @Local(ordinal = 0) int looting) {
		return ModernMobs.isKnown((EntityLivingBase) (Object) this) ? roll - looting : roll;
	}
}
