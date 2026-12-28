package ganymedes01.etfuturum.mixins.early.enchantments;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.enchantment.EnchantmentRules;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public class MixinEnchantmentHelper {

	@WrapOperation(method = "mapEnchantmentData", at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/Enchantment;getMaxEnchantability(I)I"))
	private static int etfuturum$changeMaxCost(Enchantment enchantment, int level, Operation<Integer> original) {
		return EnchantmentRules.getMaxCost(enchantment, level, original.call(enchantment, level));
	}

	@WrapOperation(method = "mapEnchantmentData", at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/Enchantment;canApplyAtEnchantingTable(Lnet/minecraft/item/ItemStack;)Z", remap = false))
	private static boolean etfuturum$leaveToBooks(Enchantment enchantment, ItemStack stack, Operation<Boolean> original) {
		return !EnchantmentRules.isOnlyFromBooks(enchantment, stack) && original.call(enchantment, stack);
	}
}
