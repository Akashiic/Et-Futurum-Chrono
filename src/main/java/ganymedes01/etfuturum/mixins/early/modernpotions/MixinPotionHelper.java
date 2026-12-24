package ganymedes01.etfuturum.mixins.early.modernpotions;

import ganymedes01.etfuturum.potion.ModernPotion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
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

	@Inject(method = "applyIngredient", at = @At("HEAD"), cancellable = true)
	private static void brewModernPotion(int metadata, String ingredient, CallbackInfoReturnable<Integer> cir) {
		if (ModernPotion.get(metadata) != null || ingredient.startsWith(ModernPotion.INGREDIENT_PREFIX)) {
			cir.setReturnValue(ModernPotion.brew(metadata, ingredient));
		}
	}
}
