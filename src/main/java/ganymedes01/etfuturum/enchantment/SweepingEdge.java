package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

/**
 * Makes sweep attacks stronger, see {@link ganymedes01.etfuturum.core.handlers.SweepAttackHandler}.
 */
public class SweepingEdge extends Enchantment {

	public SweepingEdge() {
		super(ConfigEnchantsPotions.sweepingEdgeID, 2, EnumEnchantmentType.weapon);
		setName("sweeping_edge");
		Enchantment.addToBookList(this);
	}

	@Override
	public int getMinEnchantability(int level) {
		return 5 + (level - 1) * 9;
	}

	@Override
	public int getMaxEnchantability(int level) {
		return getMinEnchantability(level) + 15;
	}

	@Override
	public int getMaxLevel() {
		return 3;
	}

	@Override
	public boolean canApply(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemSword;
	}
}
