package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

public class Mending extends Enchantment {

	public Mending() {
		super(ConfigEnchantsPotions.mendingID, 2, EnumEnchantmentType.breakable);
		Enchantment.addToBookList(this);
		setName("mending");
	}

	@Override
	public int getMinEnchantability(int enchantmentLevel) {
		return enchantmentLevel * 25;
	}

	@Override
	public int getMaxEnchantability(int enchantmentLevel) {
		return this.getMinEnchantability(enchantmentLevel) + 50;
	}

	@Override
	public boolean canApplyTogether(Enchantment other) {
		return other != Enchantment.infinity && super.canApplyTogether(other);
	}

	/**
	 * No enchanting table gives it, not even to books.
	 */
	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return false;
	}

	@Override
	public boolean isAllowedOnBooks() {
		return false;
	}
}