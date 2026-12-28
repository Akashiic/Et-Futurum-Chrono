package ganymedes01.etfuturum.potion;

import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What newer versions brew. 1.7.10 changes single bits of the metadata of a potion, so it also makes a lot of things that newer versions don't, like
 * weakness out of strength or a potion that becomes longer instead of stronger again.
 */
public final class ModernBrewing {

	/** Of the foot of a rabbit. */
	public static final String LEAPING_INGREDIENT = "+0+1-2+3&4-4+13";

	private static final int WATER = 0;
	private static final int DRINKABLE = 1 << 13;
	private static final int SPLASH = 1 << 14;

	private static final int EFFECT_BITS = 15;
	private static final int AWKWARD = 16;
	private static final int STRONG = 32;
	private static final int LONG = 64;
	private static final int LOW_BITS = 127;
	/** Without an effect. */
	private static final int THICK = 32;
	private static final int MUNDANE = 0;

	private static final int REGENERATION = 1;
	private static final int SWIFTNESS = 2;
	private static final int FIRE_RESISTANCE = 3;
	private static final int POISON = 4;
	private static final int HEALING = 5;
	private static final int NIGHT_VISION = 6;
	private static final int SLOW_FALLING = 7;
	private static final int WEAKNESS = 8;
	private static final int STRENGTH = 9;
	private static final int SLOWNESS = 10;
	private static final int LEAPING = 11;
	private static final int HARMING = 12;
	private static final int WATER_BREATHING = 13;
	private static final int INVISIBILITY = 14;
	private static final int FREEZING = 15;

	private static final int STRONG_POISON_TIME = 432;
	private static final int STRONG_SLOWNESS_TIME = 400;
	private static final int STRONG_SLOWNESS_LEVEL = 3;
	private static final int LONG_REGENERATION_TIME = 1800;

	private static final String GUNPOWDER = PotionHelper.gunpowderEffect;
	private static final String REDSTONE = PotionHelper.redstoneEffect;
	private static final String GLOWSTONE = PotionHelper.glowstoneEffect;
	private static final String FERMENTED_EYE = PotionHelper.fermentedSpiderEyeEffect;
	private static final Map<String, Integer> EFFECTS = new HashMap<>();
	private static String netherWart;

	static {
		EFFECTS.put(PotionHelper.ghastTearEffect, REGENERATION);
		EFFECTS.put(PotionHelper.sugarEffect, SWIFTNESS);
		EFFECTS.put(PotionHelper.magmaCreamEffect, FIRE_RESISTANCE);
		EFFECTS.put(PotionHelper.spiderEyeEffect, POISON);
		EFFECTS.put(PotionHelper.speckledMelonEffect, HEALING);
		EFFECTS.put(PotionHelper.goldenCarrotEffect, NIGHT_VISION);
		EFFECTS.put(PotionSlowFalling.INGREDIENT, SLOW_FALLING);
		EFFECTS.put(PotionHelper.blazePowderEffect, STRENGTH);
		EFFECTS.put(LEAPING_INGREDIENT, LEAPING);
		EFFECTS.put(PotionHelper.field_151423_m/*pufferfishEffect*/, WATER_BREATHING);
		EFFECTS.put(PotionFreezing.INGREDIENT, FREEZING);
	}

	private ModernBrewing() {
	}

	/**
	 * @param ingredient The potion effect of the item, see {@link Item#getPotionEffect(ItemStack)}
	 * @return If the item is one of newer versions, and not of another mod
	 */
	public static boolean isKnown(String ingredient) {
		return ingredient.equals(GUNPOWDER) || ingredient.equals(REDSTONE) || ingredient.equals(GLOWSTONE) || ingredient.equals(FERMENTED_EYE)
				|| ingredient.equals(getNetherWart()) || EFFECTS.containsKey(ingredient) || ingredient.startsWith(ModernPotion.INGREDIENT_PREFIX);
	}

	private static String getNetherWart() {
		if (netherWart == null) {
			netherWart = Items.nether_wart.getPotionEffect(new ItemStack(Items.nether_wart));
		}
		return netherWart;
	}

	/**
	 * @return The metadata of a potion after it was brewed with an ingredient that is known, which stays the same if they don't fit together
	 */
	public static int brew(int metadata, String ingredient) {
		ModernPotion modern = ModernPotion.get(metadata);
		if (modern != null && modern != ModernPotion.WATER) {
			return ModernPotion.brew(metadata, ingredient);
		}
		boolean splash = ItemPotion.isSplash(metadata);
		if (modern == ModernPotion.WATER || metadata == WATER) {
			if (ingredient.equals(GUNPOWDER)) {
				return ModernPotion.WATER.getMetadata(true);
			}
			int brewed = brewWater(ingredient);
			return brewed < 0 ? metadata : getMetadata(brewed, splash);
		}
		int bits = metadata & LOW_BITS;
		if (ingredient.equals(GUNPOWDER)) {
			return getMetadata(bits, true);
		}
		if (bits == AWKWARD && ingredient.startsWith(ModernPotion.INGREDIENT_PREFIX)) {
			return ModernPotion.valueOf(ingredient.substring(ModernPotion.INGREDIENT_PREFIX.length())).getMetadata(splash);
		}
		int brewed = bits == AWKWARD ? EFFECTS.getOrDefault(ingredient, bits) : brewEffect(bits, ingredient);
		return brewed == bits ? metadata : getMetadata(brewed, splash);
	}

	private static int brewWater(String ingredient) {
		if (ingredient.equals(getNetherWart())) {
			return AWKWARD;
		} else if (ingredient.equals(GLOWSTONE)) {
			return THICK;
		} else if (ingredient.equals(FERMENTED_EYE)) {
			return WEAKNESS;
		}
		return switch (EFFECTS.getOrDefault(ingredient, MUNDANE)) {
			case NIGHT_VISION, WATER_BREATHING, SLOW_FALLING -> -1;
			default -> ingredient.equals(ModernPotion.INGREDIENT_PREFIX + ModernPotion.TURTLE_MASTER.name()) ? -1 : MUNDANE;
		};
	}

	private static int brewEffect(int bits, String ingredient) {
		int effect = bits & EFFECT_BITS;
		if (effect == 0 || (bits & AWKWARD) != 0) {
			return bits;
		}
		if (ingredient.equals(FERMENTED_EYE)) {
			return switch (effect) {
				case NIGHT_VISION -> INVISIBILITY | bits & LONG;
				case SWIFTNESS, LEAPING -> (bits & STRONG) != 0 ? bits : SLOWNESS | bits & LONG;
				case HEALING, POISON -> HARMING | bits & STRONG;
				default -> bits;
			};
		}
		if ((bits & (STRONG | LONG)) != 0) {
			return bits;
		}
		if (ingredient.equals(REDSTONE)) {
			return effect == HEALING || effect == HARMING ? bits : bits | LONG;
		}
		if (ingredient.equals(GLOWSTONE)) {
			return switch (effect) {
				case REGENERATION, SWIFTNESS, POISON, HEALING, STRENGTH, SLOWNESS, LEAPING, HARMING -> bits | STRONG;
				default -> bits;
			};
		}
		return bits;
	}

	/**
	 * @param metadata Of a lingering potion
	 * @return The one of the arrow, so that it doesn't matter how it was brewed
	 */
	public static int getArrowMetadata(int metadata) {
		ModernPotion modern = ModernPotion.get(metadata);
		if (modern != null) {
			return modern.getMetadata(modern == ModernPotion.WATER);
		}
		return ItemPotion.isSplash(metadata) ? getMetadata(metadata & LOW_BITS, false) : metadata;
	}

	private static int getMetadata(int bits, boolean splash) {
		if (splash) {
			return SPLASH | bits;
		}
		return bits == THICK || bits == AWKWARD ? bits : DRINKABLE | bits;
	}

	/**
	 * Changes how long and how strong some potions of 1.7.10 are.
	 */
	public static void adjustEffects(int metadata, List<PotionEffect> effects) {
		for (int i = 0; i < effects.size(); i++) {
			PotionEffect effect = effects.get(i);
			int id = effect.getPotionID();
			int time = effect.getDuration();
			int level = effect.getAmplifier();
			if (id == Potion.poison.id && level == 1) {
				time = STRONG_POISON_TIME;
			} else if (id == Potion.moveSlowdown.id && (metadata & STRONG) != 0) {
				time = STRONG_SLOWNESS_TIME;
				level = STRONG_SLOWNESS_LEVEL;
			} else if ((metadata & LONG) != 0 && level == 0 && (id == Potion.poison.id || id == Potion.regeneration.id || ModPotions.freezing != null && id == ModPotions.freezing.id)) {
				time = LONG_REGENERATION_TIME;
			}
			if (time != effect.getDuration() || level != effect.getAmplifier()) {
				PotionEffect changed = new PotionEffect(id, time, level);
				changed.setSplashPotion(ItemPotion.isSplash(metadata));
				effects.set(i, changed);
			}
		}
	}

	/**
	 * Adds the potions without an effect, which 1.7.10 leaves out.
	 */
	public static void addItems(List<ItemStack> list, Item item, boolean drinkable, boolean splash) {
		if (!ConfigEnchantsPotions.modernBrewing) {
			return;
		}
		for (int bits : new int[]{MUNDANE, THICK, AWKWARD}) {
			if (drinkable) {
				list.add(new ItemStack(item, 1, getMetadata(bits, false)));
			}
		}
		if (splash) {
			list.add(new ItemStack(item, 1, ModernPotion.WATER.getMetadata(true)));
			for (int bits : new int[]{MUNDANE, THICK, AWKWARD}) {
				list.add(new ItemStack(item, 1, getMetadata(bits, true)));
			}
		}
	}
}
