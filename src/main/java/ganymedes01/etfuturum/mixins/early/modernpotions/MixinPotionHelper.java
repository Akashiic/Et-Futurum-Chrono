package ganymedes01.etfuturum.mixins.early.modernpotions;

import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import ganymedes01.etfuturum.potion.ModernBrewing;
import ganymedes01.etfuturum.potion.ModernPotion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(PotionHelper.class)
public class MixinPotionHelper {

	@Inject(method = "getPotionEffects", at = @At("HEAD"), cancellable = true)
	private static void getModernEffects(int metadata, boolean all, CallbackInfoReturnable<List<PotionEffect>> cir) {
		ModernPotion potion = ModernPotion.get(metadata);
		if (potion != null) {
			cir.setReturnValue(potion.createEffects());
		}
	}

	@Inject(method = "getPotionEffects", at = @At("RETURN"))
	private static void useModernTimes(int metadata, boolean all, CallbackInfoReturnable<List<PotionEffect>> cir) {
		if (ConfigEnchantsPotions.modernBrewing && cir.getReturnValue() != null) {
			ModernBrewing.adjustEffects(metadata, cir.getReturnValue());
		}
	}

	/**
	 * Splash potions last as long as the ones to drink.
	 */
	@ModifyConstant(method = "getPotionEffects", constant = @Constant(doubleValue = 0.75D))
	private static double keepSplashTime(double factor) {
		return ConfigEnchantsPotions.modernBrewing ? 1 : factor;
	}

	@ModifyConstant(method = "getPotionEffects", constant = @Constant(doubleValue = 0.5D))
	private static double keepSplashRounding(double rounding) {
		return ConfigEnchantsPotions.modernBrewing ? 0 : rounding;
	}

	@Inject(method = "applyIngredient", at = @At("HEAD"), cancellable = true)
	private static void brewModernPotion(int metadata, String ingredient, CallbackInfoReturnable<Integer> cir) {
		if (ConfigEnchantsPotions.modernBrewing && ModernBrewing.isKnown(ingredient)) {
			cir.setReturnValue(ModernBrewing.brew(metadata, ingredient));
		} else if (ModernPotion.get(metadata) != null || ingredient.startsWith(ModernPotion.INGREDIENT_PREFIX)) {
			cir.setReturnValue(ModernPotion.brew(metadata, ingredient));
		}
	}
}
