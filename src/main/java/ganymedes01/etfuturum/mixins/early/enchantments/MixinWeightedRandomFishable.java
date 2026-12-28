package ganymedes01.etfuturum.mixins.early.enchantments;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.world.LootEnchanter;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomFishable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Random;

/**
 * Rods, bows and books that are fished can have what no enchanting table gives, such as mending.
 */
@Mixin(WeightedRandomFishable.class)
public class MixinWeightedRandomFishable {

	@WrapOperation(method = "func_150708_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/EnchantmentHelper;addRandomEnchantment(Ljava/util/Random;Lnet/minecraft/item/ItemStack;I)Lnet/minecraft/item/ItemStack;"))
	private ItemStack etfuturum$enchantLikeLoot(Random random, ItemStack stack, int levels, Operation<ItemStack> original) {
		LootEnchanter.enchant(stack, levels, random);
		return stack;
	}
}
