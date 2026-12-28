package ganymedes01.etfuturum.world;

import ganymedes01.etfuturum.ModEnchantments;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandom;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Enchants loot like an enchanting table, but also with what no table gives: mending, frost walker and the curses.
 */
public final class LootEnchanter {

	private static final int CHANCE = 50;
	private static final float SPREAD = 0.15F;

	private LootEnchanter() {
	}

	/**
	 * Enchants the stack itself. A book becomes an enchanted one.
	 */
	public static void enchant(ItemStack stack, int levels, Random random) {
		int bonus = stack.getItem().getItemEnchantability(stack) / 4 + 1;
		int cost = levels + 1 + random.nextInt(bonus) + random.nextInt(bonus);
		cost = Math.max(Math.round(cost + cost * (random.nextFloat() + random.nextFloat() - 1.0F) * SPREAD), 1);

		List<EnchantmentData> possible = getPossible(stack, cost);
		if (possible.isEmpty()) {
			return;
		}
		if (stack.getItem() == Items.book) {
			stack.func_150996_a/*setItem*/(Items.enchanted_book);
		}
		EnchantmentData last = (EnchantmentData) WeightedRandom.getRandomItem(random, possible);
		add(stack, last);
		while (random.nextInt(CHANCE) <= cost) {
			removeOthers(possible, last.enchantmentobj);
			if (possible.isEmpty()) {
				break;
			}
			last = (EnchantmentData) WeightedRandom.getRandomItem(random, possible);
			add(stack, last);
			cost /= 2;
		}
	}

	private static List<EnchantmentData> getPossible(ItemStack stack, int cost) {
		Map<Integer, EnchantmentData> possible = new HashMap<>();
		Map<Integer, EnchantmentData> table = EnchantmentHelper.mapEnchantmentData(cost, stack);
		if (table != null) {
			possible.putAll(table);
		}
		//No table and no such loot has these
		remove(possible, ModEnchantments.swiftSneak);
		remove(possible, ModEnchantments.soulSpeed);
		remove(possible, ModEnchantments.windBurst);
		for (Enchantment found : new Enchantment[]{ModEnchantments.mending, ModEnchantments.frostWalker, ModEnchantments.bindingCurse, ModEnchantments.vanishingCurse}) {
			if (found == null || stack.getItem() != Items.book && !found.canApply(stack)) {
				continue;
			}
			for (int level = found.getMaxLevel(); level >= found.getMinLevel(); level--) {
				if (cost >= found.getMinEnchantability(level) && cost <= found.getMaxEnchantability(level)) {
					possible.put(found.effectId, new EnchantmentData(found, level));
					break;
				}
			}
		}
		return new ArrayList<>(possible.values());
	}

	private static void remove(Map<Integer, EnchantmentData> possible, Enchantment enchantment) {
		if (enchantment != null) {
			possible.remove(enchantment.effectId);
		}
	}

	private static void removeOthers(List<EnchantmentData> possible, Enchantment chosen) {
		for (Iterator<EnchantmentData> iterator = possible.iterator(); iterator.hasNext(); ) {
			Enchantment other = iterator.next().enchantmentobj;
			if (other == chosen || !chosen.canApplyTogether(other) || !other.canApplyTogether(chosen)) {
				iterator.remove();
			}
		}
	}

	private static void add(ItemStack stack, EnchantmentData data) {
		if (stack.getItem() == Items.enchanted_book) {
			Items.enchanted_book.addEnchantment(stack, data);
		} else {
			stack.addEnchantment(data.enchantmentobj, data.enchantmentLevel);
		}
	}
}
