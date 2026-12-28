package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.items.ItemTrident;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDamage;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

public class TridentEnchantment extends Enchantment {

	private static final int MAX_COST = 50;

	private final int maxLevel;
	private final int cost;
	private final int costPerLevel;

	/**
	 * The type is that of swords for the sake of the creative tab.
	 */
	public TridentEnchantment(int id, String name, int weight, int maxLevel, int cost, int costPerLevel) {
		super(id, weight, EnumEnchantmentType.weapon);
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
		return this == ModEnchantments.impaling ? getMinEnchantability(level) + 20 : MAX_COST;
	}

	@Override
	public int getMaxLevel() {
		return maxLevel;
	}

	@Override
	public boolean canApply(ItemStack stack) {
		return stack != null && stack.getItem() instanceof ItemTrident;
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return canApply(stack);
	}

	@Override
	public boolean canApplyTogether(Enchantment other) {
		if (this == ModEnchantments.riptide && isExclusiveToRiptide(other) || other == ModEnchantments.riptide && isExclusiveToRiptide(this)) {
			return false;
		}
		return !(this == ModEnchantments.impaling && (other instanceof EnchantmentDamage || MaceEnchantment.changesDamage(other))) && super.canApplyTogether(other);
	}

	private static boolean isExclusiveToRiptide(Enchantment enchantment) {
		return enchantment != null && (enchantment == ModEnchantments.loyalty || enchantment == ModEnchantments.channeling);
	}
}
