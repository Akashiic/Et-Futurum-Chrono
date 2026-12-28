package ganymedes01.etfuturum.potion;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Potions of newer versions. 1.7.10 makes the effects of a potion out of the lowest 7 bits of its metadata and has no combination left, so these
 * leave them empty and have a number in the ones above, which nothing else uses.
 */
public enum ModernPotion {
	//The numbers are saved in worlds, never change them
	WIND_CHARGED(1),
	WEAVING(2),
	OOZING(3),
	INFESTED(4),
	TURTLE_MASTER(5),
	LONG_TURTLE_MASTER(6),
	STRONG_TURTLE_MASTER(7),
	LUCK(8),
	/** Only as a splash potion, the bottle of water has no metadata. */
	WATER(9);

	public static final String INGREDIENT_PREFIX = "etfuturum:";

	private static final int AWKWARD = 16;
	private static final int DRINKABLE = 1 << 13;
	private static final int SPLASH = 1 << 14;
	private static final int NUMBER_SHIFT = 7;
	private static final int NUMBER_MASK = 63 << NUMBER_SHIFT;
	private static final int LOW_BITS = (1 << NUMBER_SHIFT) - 1;

	private static final ModernPotion[] VALUES = values();
	private static final int LONG_TIME = 3600;
	private static final int LUCK_TIME = 6000;
	private static final int TURTLE_TIME = 400;

	private final int number;

	ModernPotion(int number) {
		this.number = number;
	}

	/**
	 * Tells what the potions are brewed with. The items have to exist.
	 */
	public static void initIngredients() {
		if (ModItems.BREEZE_ROD.isEnabled()) {
			WIND_CHARGED.setIngredient(ModItems.BREEZE_ROD.get());
		}
		WEAVING.setIngredient(Item.getItemFromBlock(Blocks.web));
		if (ModBlocks.SLIME.isEnabled()) {
			OOZING.setIngredient(ModBlocks.SLIME.getItem());
		}
		INFESTED.setIngredient(Item.getItemFromBlock(Blocks.stone));
		if (ModItems.TURTLE_HELMET.isEnabled()) {
			TURTLE_MASTER.setIngredient(ModItems.TURTLE_HELMET.get());
		}
	}

	private void setIngredient(Item item) {
		if (isEnabled() && item.getPotionEffect(new ItemStack(item)) == null) {
			item.setPotionEffect(INGREDIENT_PREFIX + name());
		}
	}

	public boolean isEnabled() {
		return switch (this) {
			case WIND_CHARGED, WEAVING, OOZING, INFESTED -> ConfigEnchantsPotions.enableTrialEffects;
			case TURTLE_MASTER, LONG_TURTLE_MASTER, STRONG_TURTLE_MASTER -> ConfigEnchantsPotions.enableTurtleMaster;
			case LUCK -> ConfigEnchantsPotions.enableLuck;
			case WATER -> ConfigEnchantsPotions.modernBrewing;
		};
	}

	/**
	 * @return The potion with that metadata, or null if it is one of 1.7.10 or disabled
	 */
	public static ModernPotion get(int metadata) {
		if ((metadata & NUMBER_MASK) == 0 || (metadata & LOW_BITS) != 0 || metadata >>> 15 != 0 || (metadata & DRINKABLE) != 0 == ((metadata & SPLASH) != 0)) {
			return null;
		}
		int number = (metadata & NUMBER_MASK) >> NUMBER_SHIFT;
		for (ModernPotion potion : VALUES) {
			if (potion.number == number) {
				return potion.isEnabled() && (potion != WATER || (metadata & SPLASH) != 0) ? potion : null;
			}
		}
		return null;
	}

	public int getMetadata(boolean splash) {
		return (splash ? SPLASH : DRINKABLE) | number << NUMBER_SHIFT;
	}

	/**
	 * @return A new list, because some change it
	 */
	public List<PotionEffect> createEffects() {
		List<PotionEffect> effects = new ArrayList<>();
		switch (this) {
			case WIND_CHARGED -> effects.add(new PotionEffect(ModPotions.windCharged.id, LONG_TIME));
			case WEAVING -> effects.add(new PotionEffect(ModPotions.weaving.id, LONG_TIME));
			case OOZING -> effects.add(new PotionEffect(ModPotions.oozing.id, LONG_TIME));
			case INFESTED -> effects.add(new PotionEffect(ModPotions.infested.id, LONG_TIME));
			case LUCK -> effects.add(new PotionEffect(ModPotions.luck.id, LUCK_TIME));
			case TURTLE_MASTER -> addTurtleEffects(effects, TURTLE_TIME, 3, 2);
			case LONG_TURTLE_MASTER -> addTurtleEffects(effects, TURTLE_TIME * 2, 3, 2);
			case STRONG_TURTLE_MASTER -> addTurtleEffects(effects, TURTLE_TIME, 5, 3);
			case WATER -> {
			}
		}
		return effects;
	}

	private static void addTurtleEffects(List<PotionEffect> effects, int time, int slowness, int resistance) {
		effects.add(new PotionEffect(Potion.moveSlowdown.id, time, slowness));
		effects.add(new PotionEffect(Potion.resistance.id, time, resistance));
	}

	/**
	 * @return The metadata of a potion after it was brewed with the ingredient, which stays the same if they don't fit together
	 */
	public static int brew(int metadata, String ingredient) {
		ModernPotion potion = get(metadata);
		if (potion == null) {
			return metadata == AWKWARD ? valueOf(ingredient.substring(INGREDIENT_PREFIX.length())).getMetadata(false) : metadata;
		}
		boolean splash = (metadata & SPLASH) != 0;
		if (ingredient.equals(PotionHelper.gunpowderEffect)) {
			splash = true;
		} else if (potion == TURTLE_MASTER && ingredient.equals(PotionHelper.redstoneEffect)) {
			potion = LONG_TURTLE_MASTER;
		} else if (potion == TURTLE_MASTER && ingredient.equals(PotionHelper.glowstoneEffect)) {
			potion = STRONG_TURTLE_MASTER;
		}
		return potion.getMetadata(splash);
	}

	/**
	 * @return The beginning of the translation keys if the potion isn't named after its first effect, null otherwise
	 */
	public static String getOwnName(ItemStack stack) {
		if (stack.hasTagCompound() && (stack.getTagCompound().hasKey("CustomPotionEffects") || stack.getTagCompound().hasKey("Potion"))) {
			return null;
		}
		ModernPotion potion = get(stack.getItemDamage());
		if (potion == WATER) {
			return "potion.water";
		}
		return potion == TURTLE_MASTER || potion == LONG_TURTLE_MASTER || potion == STRONG_TURTLE_MASTER ? "potion.turtle_master" : null;
	}

	public static void addItems(List<ItemStack> list, Item item, boolean withSplash) {
		for (ModernPotion potion : VALUES) {
			if (potion.isEnabled() && potion != WATER) {
				list.add(new ItemStack(item, 1, potion.getMetadata(false)));
				if (withSplash) {
					list.add(new ItemStack(item, 1, potion.getMetadata(true)));
				}
			}
		}
	}
}
