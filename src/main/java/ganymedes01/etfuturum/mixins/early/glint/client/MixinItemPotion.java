package ganymedes01.etfuturum.mixins.early.glint.client;

import ganymedes01.etfuturum.client.renderer.ModernGlint;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Potions have no glint in newer versions, so that their color can be seen.
 */
@Mixin(ItemPotion.class)
public abstract class MixinItemPotion {

	@Inject(method = "hasEffect(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
	private void etfuturum$removeGlint(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (ModernGlint.isEnabled()) {
			cir.setReturnValue(stack.isItemEnchanted());
		}
	}
}
