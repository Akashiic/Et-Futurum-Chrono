package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import ganymedes01.etfuturum.items.ItemSpear;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

/**
 * Jabs with a spear move the player forward.
 */
public class Lunge extends Enchantment {

	/**
	 * The type is that of swords for the sake of the creative tab.
	 */
	public Lunge() {
		super(ConfigEnchantsPotions.lungeID, 5, EnumEnchantmentType.weapon);
		setName("lunge");
		Enchantment.addToBookList(this);
	}

	@Override
	public int getMinEnchantability(int level) {
		return 5 + (level - 1) * 8;
	}

	@Override
	public int getMaxEnchantability(int level) {
		return getMinEnchantability(level) + 20;
	}

	@Override
	public int getMaxLevel() {
		return 3;
	}

	@Override
	public boolean canApply(ItemStack stack) {
		return ItemSpear.isSpear(stack);
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return canApply(stack);
	}
}
