package ganymedes01.etfuturum.core.handlers;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.items.ItemChorusFruit;
import ganymedes01.etfuturum.items.ItemSuspiciousStew;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/**
 * What food does to a mob that eats it. The items themselves only know how to feed players.
 */
public final class MobFood {

	private MobFood() {
	}

	public static boolean isFood(ItemStack stack) {
		return stack != null && (stack.getItem() instanceof ItemFood || stack.getItem() == ModItems.HONEY_BOTTLE.get());
	}

	/**
	 * @return What is left in the mouth of the mob, or null
	 */
	public static ItemStack eat(EntityLivingBase eater, ItemStack stack) {
		Item item = stack.getItem();
		ItemStack left = null;
		if (item instanceof ItemSoup) {
			left = new ItemStack(Items.bowl);
		} else if (item.hasContainerItem(stack)) {
			left = item.getContainerItem(stack);
		}
		addEffects(eater, stack);
		if (item instanceof ItemChorusFruit) {
			ItemChorusFruit.teleport(eater);
		}
		stack.stackSize--;
		return stack.stackSize > 0 ? stack : left;
	}

	private static void addEffects(EntityLivingBase eater, ItemStack stack) {
		Item item = stack.getItem();
		boolean modern = ConfigFunctions.enableModernFoodEffects;
		if (item == ModItems.HONEY_BOTTLE.get()) {
			eater.removePotionEffect(Potion.poison.id);
			return;
		}
		if (item instanceof ItemSuspiciousStew stew) {
			stew.applyPotionEffects(stack, eater);
		} else if (item instanceof ItemFishFood && ItemFishFood.FishType.func_150978_a/*byItemStack*/(stack) == ItemFishFood.FishType.PUFFERFISH) {
			add(eater, Potion.poison, 1200, modern ? 1 : 3);
			add(eater, Potion.hunger, 300, 2);
			add(eater, Potion.confusion, 300, modern ? 0 : 1);
		} else if (item instanceof ItemAppleGold) {
			boolean enchanted = stack.getItemDamage() > 0;
			add(eater, Potion.field_76444_x/*absorption*/, 2400, enchanted && modern ? 3 : 0);
			if (enchanted) {
				add(eater, Potion.regeneration, modern ? 400 : 600, modern ? 1 : 4);
				add(eater, Potion.resistance, 6000, 0);
				add(eater, Potion.fireResistance, 6000, 0);
				return;
			}
		}
		ItemFood food = (ItemFood) item;
		if (food.potionId > 0 && eater.getRNG().nextFloat() < food.potionEffectProbability) {
			eater.addPotionEffect(new PotionEffect(food.potionId, food.potionDuration * 20, food.potionAmplifier));
		}
	}

	private static void add(EntityLivingBase eater, Potion potion, int duration, int level) {
		eater.addPotionEffect(new PotionEffect(potion.id, duration, level));
	}
}
