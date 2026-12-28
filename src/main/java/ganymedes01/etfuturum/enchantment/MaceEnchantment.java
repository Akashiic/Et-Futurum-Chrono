package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.items.ItemMace;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDamage;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

public class MaceEnchantment extends Enchantment {

	private final int maxLevel;
	private final int cost;
	private final int costPerLevel;
	private final int costRange;
	private final boolean treasure;

	/**
	 * The type is that of swords for the sake of the creative tab.
	 *
	 * @param treasure If neither enchanting tables nor villagers have it
	 */
	public MaceEnchantment(int id, String name, int weight, int maxLevel, int cost, int costPerLevel, int costRange, boolean treasure) {
		super(id, weight, EnumEnchantmentType.weapon);
		this.maxLevel = maxLevel;
		this.cost = cost;
		this.costPerLevel = costPerLevel;
		this.costRange = costRange;
		this.treasure = treasure;
		setName(name);
		if (!treasure) {
			Enchantment.addToBookList(this);
		}
	}

	@Override
	public int getMinEnchantability(int level) {
		return cost + (level - 1) * costPerLevel;
	}

	@Override
	public int getMaxEnchantability(int level) {
		return getMinEnchantability(level) + costRange;
	}

	@Override
	public int getMaxLevel() {
		return maxLevel;
	}

	@Override
	public boolean canApply(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemMace;
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return !treasure && canApply(stack);
	}

	@Override
	public boolean isAllowedOnBooks() {
		return !treasure;
	}

	@Override
	public boolean canApplyTogether(Enchantment other) {
		return !(changesDamage(this) && (changesDamage(other) || other instanceof EnchantmentDamage || other == ModEnchantments.impaling)) && super.canApplyTogether(other);
	}

	static boolean changesDamage(Enchantment enchantment) {
		return enchantment != null && (enchantment == ModEnchantments.density || enchantment == ModEnchantments.breach);
	}
}
