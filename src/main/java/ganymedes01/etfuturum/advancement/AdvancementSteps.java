package ganymedes01.etfuturum.advancement;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.api.OverworldAPI;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.DimensionManager;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Everything that has to be done for the advancements with more than one step, with the names of newer versions. What isn't in the game, for example
 * because it is turned off, isn't needed.
 */
enum AdvancementSteps {

	MONSTERS("blaze", "bogged", "breeze", "camel_husk", "cave_spider", "creaking", "creeper", "drowned", "elder_guardian", "ender_dragon", "enderman", "endermite", "evoker",
			"frostbite", "ghast", "guardian", "hoglin", "husk", "magma_cube", "parched", "phantom", "piglin", "piglin_brute", "pillager", "ravager", "shulker", "silverfish",
			"skeleton", "slime", "spider", "stray", "vex", "vindicator", "witch", "wither", "wither_skeleton", "zoglin", "zombie", "zombie_horse", "zombie_nautilus",
			"zombie_villager", "zombified_piglin") {
		@Override
		boolean exists(String name) {
			return AdvancementMobs.exists(name);
		}
	},
	ANIMALS("armadillo", "axolotl", "bee", "camel", "cat", "chicken", "cow", "donkey", "fox", "frog", "goat", "hoglin", "horse", "llama", "mooshroom", "mule", "nautilus",
			"ocelot", "panda", "pig", "rabbit", "sheep", "sniffer", "strider", "turtle", "wolf") {
		@Override
		boolean exists(String name) {
			return AdvancementMobs.exists(name);
		}
	},
	FOODS("apple", "baked_potato", "beef", "beetroot", "beetroot_soup", "bread", "carrot", "chicken", "chorus_fruit", "cod", "cooked_beef", "cooked_chicken", "cooked_cod",
			"cooked_mutton", "cooked_porkchop", "cooked_rabbit", "cooked_salmon", "cookie", "dried_kelp", "enchanted_golden_apple", "glow_berries", "golden_apple",
			"golden_carrot", "honey_bottle", "melon_slice", "mushroom_stew", "mutton", "poisonous_potato", "porkchop", "potato", "pufferfish", "pumpkin_pie", "rabbit",
			"rabbit_stew", "rotten_flesh", "salmon", "spider_eye", "suspicious_stew", "sweet_berries", "tropical_fish") {
		@Override
		boolean exists(String name) {
			return getFood(name) != null;
		}
	},
	BIOMES("badlands", "bamboo_jungle", "beach", "birch_forest", "cherry_grove", "cold_ocean", "dappled_forest", "dark_forest", "deep_cold_ocean", "deep_dark",
			"deep_frozen_ocean", "deep_lukewarm_ocean", "deep_ocean", "desert", "dripstone_caves", "eroded_badlands", "flower_forest", "forest", "frozen_ocean",
			"frozen_peaks", "frozen_river", "grove", "ice_caves", "ice_spikes", "jagged_peaks", "jungle", "lukewarm_ocean", "lush_caves", "mangrove_swamp", "meadow",
			"mushroom_fields", "ocean", "old_growth_birch_forest", "old_growth_pine_taiga", "old_growth_spruce_taiga", "pale_garden", "plains", "river", "savanna",
			"savanna_plateau", "snowy_beach", "snowy_plains", "snowy_slopes", "snowy_taiga", "sparse_jungle", "stony_peaks", "stony_shore", "sulfur_caves",
			"sunflower_plains", "swamp", "taiga", "warm_ocean", "windswept_forest", "windswept_gravelly_hills", "windswept_hills", "windswept_savanna", "wooded_badlands") {
		/**
		 * Without a generator for them the new biomes are nowhere.
		 */
		@Override
		boolean exists(String name) {
			BiomeGenBase biome = OverworldAPI.getBiome(name);
			World overworld = DimensionManager.getWorld(0);
			return biome != null && (!OverworldAPI.isNew(biome) || overworld != null && OverworldAPI.isGenerated(overworld));
		}
	},
	TRIMS("rib", "silence", "snout", "spire", "tide", "vex", "ward", "wayfinder"),
	FROGS("temperate", "warm", "cold"),
	CATS("tabby", "black", "red", "siamese", "british_shorthair", "calico", "persian", "ragdoll", "white", "jellie", "all_black"),
	WOLVES("ashen", "black", "chestnut", "pale", "rusty", "snowy", "spotted", "striped", "woods");

	private final String[] names;
	private Set<String> existing;

	AdvancementSteps(String... names) {
		this.names = names;
	}

	boolean exists(String name) {
		return true;
	}

	/**
	 * Only works when a world is loaded.
	 */
	Set<String> get() {
		//Another world can have another generator
		if (existing == null || this == BIOMES) {
			existing = new LinkedHashSet<>(Arrays.asList(names));
			existing.removeIf(name -> !exists(name));
		}
		return existing;
	}

	/**
	 * @return Null if it isn't one of the foods
	 */
	static String getFoodName(ItemStack stack) {
		for (String name : FOODS.names) {
			ItemStack food = getFood(name);
			if (food != null && food.getItem() == stack.getItem() && (!food.getHasSubtypes() || food.getItemDamage() == stack.getItemDamage())) {
				return name;
			}
		}
		return null;
	}

	/**
	 * @return Null if it is turned off
	 */
	private static ItemStack getFood(String name) {
		return switch (name) {
			case "apple" -> new ItemStack(Items.apple);
			case "baked_potato" -> new ItemStack(Items.baked_potato);
			case "beef" -> new ItemStack(Items.beef);
			case "beetroot" -> item(ModItems.BEETROOT);
			case "beetroot_soup" -> item(ModItems.BEETROOT_SOUP);
			case "bread" -> new ItemStack(Items.bread);
			case "carrot" -> new ItemStack(Items.carrot);
			case "chicken" -> new ItemStack(Items.chicken);
			case "chorus_fruit" -> item(ModItems.CHORUS_FRUIT);
			case "cod" -> fish(Items.fish, 0);
			case "cooked_beef" -> new ItemStack(Items.cooked_beef);
			case "cooked_chicken" -> new ItemStack(Items.cooked_chicken);
			case "cooked_cod" -> fish(Items.cooked_fished, 0);
			case "cooked_mutton" -> item(ModItems.MUTTON_COOKED);
			case "cooked_porkchop" -> new ItemStack(Items.cooked_porkchop);
			case "cooked_rabbit" -> item(ModItems.RABBIT_COOKED);
			case "cooked_salmon" -> fish(Items.cooked_fished, 1);
			case "cookie" -> new ItemStack(Items.cookie);
			case "dried_kelp" -> item(ModItems.DRIED_KELP);
			case "enchanted_golden_apple" -> new ItemStack(Items.golden_apple, 1, 1);
			case "glow_berries" -> item(ModItems.GLOW_BERRIES_ITEM);
			case "golden_apple" -> new ItemStack(Items.golden_apple);
			case "golden_carrot" -> new ItemStack(Items.golden_carrot);
			case "honey_bottle" -> item(ModItems.HONEY_BOTTLE);
			case "melon_slice" -> new ItemStack(Items.melon);
			case "mushroom_stew" -> new ItemStack(Items.mushroom_stew);
			case "mutton" -> item(ModItems.MUTTON_RAW);
			case "poisonous_potato" -> new ItemStack(Items.poisonous_potato);
			case "porkchop" -> new ItemStack(Items.porkchop);
			case "potato" -> new ItemStack(Items.potato);
			case "pufferfish" -> fish(Items.fish, 3);
			case "pumpkin_pie" -> new ItemStack(Items.pumpkin_pie);
			case "rabbit" -> item(ModItems.RABBIT_RAW);
			case "rabbit_stew" -> item(ModItems.RABBIT_STEW);
			case "rotten_flesh" -> new ItemStack(Items.rotten_flesh);
			case "salmon" -> fish(Items.fish, 1);
			case "spider_eye" -> new ItemStack(Items.spider_eye);
			case "suspicious_stew" -> item(ModItems.SUSPICIOUS_STEW);
			case "sweet_berries" -> item(ModItems.SWEET_BERRIES);
			case "tropical_fish" -> fish(Items.fish, 2);
			default -> null;
		};
	}

	private static ItemStack item(ModItems item) {
		return item.isEnabled() ? item.newItemStack() : null;
	}

	private static ItemStack fish(Item item, int type) {
		return new ItemStack(item, 1, type);
	}
}
