package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.items.ItemCrossbow;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

public class CrossbowEnchantment extends Enchantment {

	private static final int MAX_COST = 50;

	private final int maxLevel;
	private final int cost;
	private final int costPerLevel;

	/**
	 * The type is that of the bow for the sake of the creative tab.
	 */
	public CrossbowEnchantment(int id, String name, int weight, int maxLevel, int cost, int costPerLevel) {
		super(id, weight, EnumEnchantmentType.bow);
		this.maxLevel = maxLevel;
		this.cost = cost;
		this.costPerLevel = costPerLevel;
		setName(name);
		Enchantment.addToBookList(this);
	}

	@Override
	public int getMinEnchantability(int level) {
		return cost + (level - 1) * costPerLevel;
	}

	@Override
	public int getMaxEnchantability(int level) {
		return MAX_COST;
	}

	@Override
	public int getMaxLevel() {
		return maxLevel;
	}

	@Override
	public boolean canApply(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemCrossbow;
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return canApply(stack);
	}

	@Override
	public boolean canApplyTogether(Enchantment other) {
		boolean exclusive = this == ModEnchantments.multishot && other == ModEnchantments.piercing || this == ModEnchantments.piercing && other == ModEnchantments.multishot;
		return !exclusive && super.canApplyTogether(other);
	}
}
