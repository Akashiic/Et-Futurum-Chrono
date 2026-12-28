package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.items.equipment.ItemArmorElytra;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import java.util.Random;

/**
 * An enchantment nobody wants. It can't be got from an enchanting table, only from books that are found or bought.
 */
public class Curse extends Enchantment {

	/** How many of the books in chests have a curse. */
	private static final float LOOT_CHANCE = 0.05F;

	private final boolean onlyWearable;

	/**
	 * @param onlyWearable If it only makes sense for things that are worn
	 */
	public Curse(int id, String name, boolean onlyWearable) {
		super(id, 1, onlyWearable ? EnumEnchantmentType.armor : EnumEnchantmentType.breakable);
		this.onlyWearable = onlyWearable;
		setName(name);
		Enchantment.addToBookList(this);
	}

	public static boolean isBound(ItemStack stack) {
		return has(ModEnchantments.bindingCurse, stack);
	}

	public static boolean vanishes(ItemStack stack) {
		return has(ModEnchantments.vanishingCurse, stack);
	}

	public static boolean isCurse(Enchantment enchantment) {
		return enchantment instanceof Curse;
	}

	private static boolean has(Enchantment curse, ItemStack stack) {
		return curse != null && stack != null && EnchantmentHelper.getEnchantmentLevel(curse.effectId, stack) > 0;
	}

	/**
	 * @return The book, or sometimes one with a curse instead
	 */
	public static ItemStack replaceBook(Random rand, ItemStack book) {
		Enchantment curse = rand.nextBoolean() ? ModEnchantments.bindingCurse : ModEnchantments.vanishingCurse;
		return curse != null && rand.nextFloat() < LOOT_CHANCE ? Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(curse, 1)) : book;
	}

	@Override
	public int getMinEnchantability(int level) {
		return 25;
	}

	@Override
	public int getMaxEnchantability(int level) {
		return 50;
	}

	@Override
	public boolean canApply(ItemStack stack) {
		Item item = stack.getItem();
		if (item instanceof ItemArmor || item instanceof ItemArmorElytra || item == Items.skull || item == Item.getItemFromBlock(Blocks.pumpkin)) {
			return true;
		}
		for (int slot = 0; slot < 4; slot++) {
			if (item.isValidArmor(stack, slot, null)) {
				return true;
			}
		}
		return !onlyWearable && (item.isDamageable() || item == Items.compass);
	}

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return false;
	}

	@Override
	public boolean isAllowedOnBooks() {
		return false;
	}

	@Override
	public String getTranslatedName(int level) {
		//Both classes that could remove the codes only do it on clients
		return EnumChatFormatting.RED + StatCollector.translateToLocal(getName()).replaceAll("(?i)\u00a7[0-9A-FK-OR]", "");
	}
}
