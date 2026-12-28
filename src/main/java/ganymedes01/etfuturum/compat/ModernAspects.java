package ganymedes01.etfuturum.compat;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

import java.util.ArrayList;
import java.util.List;

/**
 * The Thaumcraft aspects of the blocks, items and creatures that came with newer versions. Without any, a thaumometer finds
 * nothing in them. What is crafted gets its aspects from the recipe, so only what the world gives is here, and what is too
 * little of anything to keep an aspect.
 */
class ModernAspects {

	static void register() {
		registerCreatures();
		registerStones();
		registerPlants();
		registerSea();
		registerCopper();
		registerModdedOres();
		registerDeep();
		registerMisc();
		registerItems();
	}

	private static void registerCreatures() {
		creature("allay", Aspect.FLIGHT, 2, Aspect.MAGIC, 2, Aspect.EXCHANGE, 1);
		creature("armadillo", Aspect.BEAST, 2, Aspect.ARMOR, 2, Aspect.EARTH, 1);
		creature("axolotl", Aspect.BEAST, 2, Aspect.WATER, 2, Aspect.HEAL, 1);
		creature("bogged", Aspect.UNDEAD, 3, Aspect.MAN, 1, Aspect.POISON, 2);
		creature("breeze", Aspect.AIR, 4, Aspect.MOTION, 2, Aspect.ELDRITCH, 1);
		creature("brown_mooshroom", Aspect.BEAST, 3, Aspect.PLANT, 1, Aspect.EARTH, 2);
		creature("camel", Aspect.BEAST, 4, Aspect.TRAVEL, 1, Aspect.EARTH, 1);
		creature("camel_husk", Aspect.UNDEAD, 3, Aspect.BEAST, 3, Aspect.FIRE, 1);
		creature("cat", Aspect.BEAST, 3, Aspect.ENTROPY, 1, Aspect.MIND, 1);
		creature("cod", Aspect.BEAST, 1, Aspect.WATER, 2);
		creature("copper_golem", Aspect.METAL, 3, Aspect.MECHANISM, 2, Aspect.EXCHANGE, 1);
		creature("creaking", Aspect.TREE, 4, Aspect.DARKNESS, 2, Aspect.ELDRITCH, 1);
		creature("dolphin", Aspect.BEAST, 3, Aspect.WATER, 3, Aspect.MOTION, 1);
		creature("drowned", Aspect.UNDEAD, 2, Aspect.MAN, 1, Aspect.WATER, 2);
		creature("elder_guardian", Aspect.BEAST, 6, Aspect.WATER, 6, Aspect.ELDRITCH, 4, Aspect.ARMOR, 2);
		creature("evoker", Aspect.MAN, 3, Aspect.MAGIC, 4, Aspect.ELDRITCH, 1);
		creature("fox", Aspect.BEAST, 3, Aspect.EARTH, 1, Aspect.MIND, 1);
		creature("frog", Aspect.BEAST, 2, Aspect.WATER, 1, Aspect.MOTION, 1);
		creature("frostbite", Aspect.UNDEAD, 2, Aspect.MAN, 1, Aspect.COLD, 2);
		creature("glow_squid", Aspect.BEAST, 2, Aspect.WATER, 2, Aspect.LIGHT, 2);
		creature("goat", Aspect.BEAST, 3, Aspect.EARTH, 1, Aspect.MOTION, 1);
		creature("guardian", Aspect.BEAST, 3, Aspect.WATER, 3, Aspect.ELDRITCH, 2);
		creature("happy_ghast", Aspect.BEAST, 3, Aspect.FLIGHT, 4, Aspect.HEAL, 2);
		creature("hoglin", Aspect.BEAST, 4, Aspect.FIRE, 2, Aspect.ENTROPY, 1);
		creature("illusioner", Aspect.MAN, 3, Aspect.MAGIC, 3, Aspect.SENSES, 2);
		creature("llama", Aspect.BEAST, 3, Aspect.WATER, 1, Aspect.EXCHANGE, 1);
		creature("mannequin", Aspect.MAN, 2, Aspect.CRAFT, 1);
		creature("nautilus", Aspect.BEAST, 2, Aspect.WATER, 3, Aspect.TRAVEL, 1);
		creature("panda", Aspect.BEAST, 3, Aspect.PLANT, 2, Aspect.EARTH, 1);
		creature("parched", Aspect.UNDEAD, 3, Aspect.MAN, 1, Aspect.FIRE, 2);
		creature("parrot", Aspect.BEAST, 2, Aspect.FLIGHT, 2, Aspect.SENSES, 1);
		creature("phantom", Aspect.UNDEAD, 3, Aspect.FLIGHT, 3, Aspect.DARKNESS, 2);
		creature("piglin", Aspect.BEAST, 1, Aspect.MAN, 2, Aspect.FIRE, 1, Aspect.GREED, 3);
		creature("piglin_brute", Aspect.BEAST, 1, Aspect.MAN, 2, Aspect.WEAPON, 3, Aspect.GREED, 1);
		creature("pillager", Aspect.MAN, 3, Aspect.WEAPON, 2, Aspect.ENTROPY, 1);
		creature("polar_bear", Aspect.BEAST, 4, Aspect.COLD, 2);
		creature("pufferfish", Aspect.BEAST, 1, Aspect.WATER, 2, Aspect.POISON, 2);
		creature("ravager", Aspect.BEAST, 6, Aspect.ENTROPY, 3, Aspect.ARMOR, 1);
		creature("salmon", Aspect.BEAST, 1, Aspect.WATER, 2, Aspect.MOTION, 1);
		creature("sniffer", Aspect.BEAST, 4, Aspect.PLANT, 2, Aspect.SENSES, 3);
		creature("strider", Aspect.BEAST, 2, Aspect.FIRE, 3, Aspect.TRAVEL, 1);
		creature("sulfur_cube", Aspect.SLIME, 2, Aspect.FIRE, 1, Aspect.EARTH, 1);
		creature("tadpole", Aspect.BEAST, 1, Aspect.WATER, 1, Aspect.LIFE, 1);
		creature("trader_llama", Aspect.BEAST, 3, Aspect.TRAVEL, 1, Aspect.EXCHANGE, 2);
		creature("tropical_fish", Aspect.BEAST, 1, Aspect.WATER, 2, Aspect.SENSES, 1);
		creature("turtle", Aspect.BEAST, 2, Aspect.WATER, 2, Aspect.ARMOR, 2);
		creature("vex", Aspect.ELDRITCH, 2, Aspect.FLIGHT, 2, Aspect.WEAPON, 1);
		creature("vindicator", Aspect.MAN, 3, Aspect.WEAPON, 3, Aspect.ENTROPY, 1);
		creature("wandering_trader", Aspect.MAN, 3, Aspect.EXCHANGE, 2, Aspect.TRAVEL, 2);
		creature("warden", Aspect.ELDRITCH, 10, Aspect.DARKNESS, 10, Aspect.SENSES, 8, Aspect.SOUL, 8);
		creature("zoglin", Aspect.UNDEAD, 4, Aspect.BEAST, 3, Aspect.FIRE, 1);
		creature("zombie_nautilus", Aspect.UNDEAD, 2, Aspect.BEAST, 2, Aspect.WATER, 3);
	}

	private static void registerStones() {
		like(ModBlocks.QUARTZ_BRICKS, Blocks.quartz_block);
		like(ModBlocks.POLISHED_DEEPSLATE, Blocks.stone);
		block(ModBlocks.POLISHED_CALCITE, Aspect.EARTH, 1, Aspect.CRYSTAL, 1);
		block(ModBlocks.CALCITE_PILLAR, Aspect.EARTH, 1, Aspect.CRYSTAL, 1);
		block(ModBlocks.DRIPSTONE_BLOCK, Aspect.EARTH, 2, Aspect.WATER, 1);
		block(ModBlocks.POINTED_DRIPSTONE, Aspect.EARTH, 1, Aspect.WATER, 1);
		block(ModBlocks.SULFUR, Aspect.EARTH, 1, Aspect.FIRE, 1, Aspect.POISON, 1);
		block(ModBlocks.POTENT_SULFUR, Aspect.EARTH, 1, Aspect.FIRE, 1, Aspect.POISON, 2);
		block(ModBlocks.SULFUR_SPIKE, Aspect.FIRE, 1, Aspect.POISON, 1);
		block(ModBlocks.CINNABAR, Aspect.EARTH, 1, Aspect.EXCHANGE, 1, Aspect.POISON, 1);
		block(ModBlocks.CHISELED_SOULSHALE, Aspect.EARTH, 1, Aspect.SOUL, 1);
		block(ModBlocks.PACKED_ICE_BRICKS, Aspect.COLD, 3);
		block(ModBlocks.ICICLE, Aspect.COLD, 2, Aspect.WATER, 1);
		block(ModBlocks.BRITTLE_ICE, Aspect.COLD, 2, Aspect.ENTROPY, 1);
		block(ModBlocks.ICE_CRYSTAL, Aspect.COLD, 2, Aspect.CRYSTAL, 1);
		block(ModBlocks.REINFORCED_DEEPSLATE, Aspect.EARTH, 8, Aspect.ARMOR, 8, Aspect.DARKNESS, 4);
		block(ModBlocks.INFESTED_DEEPSLATE, Aspect.EARTH, 2, Aspect.BEAST, 1);
		block(ModBlocks.SUSPICIOUS_SAND, Aspect.EARTH, 1, Aspect.ENTROPY, 1, Aspect.MIND, 1);
		block(ModBlocks.SUSPICIOUS_GRAVEL, Aspect.EARTH, 2, Aspect.MIND, 1);
	}

	private static void registerPlants() {
		block(ModBlocks.ROOTED_DIRT, Aspect.EARTH, 2, Aspect.PLANT, 1);
		block(ModBlocks.HANGING_ROOTS, Aspect.PLANT, 1, Aspect.EARTH, 1);
		block(ModBlocks.MANGROVE_ROOTS, Aspect.TREE, 2, Aspect.WATER, 1);
		block(ModBlocks.PALE_MOSS_BLOCK, Aspect.PLANT, 2, Aspect.DARKNESS, 1);
		block(ModBlocks.PALE_MOSS_CARPET, Aspect.PLANT, 1, Aspect.DARKNESS, 1);
		block(ModBlocks.PALE_HANGING_MOSS, Aspect.PLANT, 1, Aspect.DARKNESS, 1);
		block(ModBlocks.CLOSED_EYEBLOSSOM, Aspect.PLANT, 1, Aspect.DARKNESS, 1, Aspect.SENSES, 1);
		block(ModBlocks.OPEN_EYEBLOSSOM, Aspect.PLANT, 1, Aspect.LIGHT, 1, Aspect.SENSES, 1);
		block(ModBlocks.RESIN_BLOCK, Aspect.TREE, 6, Aspect.TRAP, 6);
		block(ModBlocks.RESIN_BRICKS, Aspect.TREE, 3, Aspect.TRAP, 2, Aspect.FIRE, 1);
		block(ModBlocks.RESIN_CLUMP, Aspect.TREE, 1, Aspect.TRAP, 1);
		like(ModBlocks.PUMPKIN, Blocks.pumpkin);
		block(ModBlocks.GLOW_LICHEN, Aspect.PLANT, 1, Aspect.LIGHT, 1);
		block(ModBlocks.CAVE_VINE, Aspect.PLANT, 1, Aspect.LIGHT, 1);
		block(ModBlocks.CAVE_VINE_PLANT, Aspect.PLANT, 1, Aspect.LIGHT, 1);
		block(ModBlocks.BUSH, Aspect.PLANT, 1, Aspect.AIR, 1);
		block(ModBlocks.FIREFLY_BUSH, Aspect.PLANT, 1, Aspect.LIGHT, 1, Aspect.BEAST, 1);
		block(ModBlocks.CACTUS_FLOWER, Aspect.PLANT, 1, Aspect.LIFE, 1, Aspect.SENSES, 1);
		block(ModBlocks.SHORT_DRY_GRASS, Aspect.PLANT, 1, Aspect.ENTROPY, 1);
		block(ModBlocks.TALL_DRY_GRASS, Aspect.PLANT, 1, Aspect.ENTROPY, 1);
		block(ModBlocks.RED_SHRUB, Aspect.PLANT, 1, Aspect.ENTROPY, 1);
		block(ModBlocks.LEAF_LITTER, Aspect.PLANT, 1, Aspect.ENTROPY, 1);
		block(ModBlocks.WILDFLOWERS, Aspect.PLANT, 1, Aspect.SENSES, 1);
		block(ModBlocks.TORCHFLOWER, Aspect.PLANT, 1, Aspect.FIRE, 1, Aspect.SENSES, 1);
		block(ModBlocks.PITCHER_PLANT, Aspect.PLANT, 2, Aspect.WATER, 1, Aspect.SENSES, 1);
		block(ModBlocks.SHELF_MUSHROOM, Aspect.PLANT, 1, Aspect.DARKNESS, 1, Aspect.EARTH, 1);
		block(ModBlocks.SMALL_DRIPLEAF, Aspect.PLANT, 1, Aspect.WATER, 1);
		block(ModBlocks.BIG_DRIPLEAF, Aspect.PLANT, 2, Aspect.WATER, 1, Aspect.MOTION, 1);
		block(ModBlocks.SPORE_BLOSSOM, Aspect.PLANT, 2, Aspect.AIR, 1, Aspect.SENSES, 1);
		block(ModBlocks.SHROOMLIGHT, Aspect.PLANT, 2, Aspect.LIGHT, 3);
		block(ModBlocks.NYLIUM, Aspect.EARTH, 1, Aspect.FIRE, 1, Aspect.PLANT, 1);
		block(ModBlocks.NETHER_ROOTS, Aspect.PLANT, 1, Aspect.FIRE, 1);
		block(ModBlocks.NETHER_FUNGUS, Aspect.PLANT, 1, Aspect.FIRE, 1, Aspect.DARKNESS, 1);
		block(ModBlocks.NETHER_SPROUTS, Aspect.PLANT, 1, Aspect.FIRE, 1);
		block(ModBlocks.WEEPING_VINES, Aspect.PLANT, 1, Aspect.FIRE, 1);
		block(ModBlocks.TWISTING_VINES, Aspect.PLANT, 1, Aspect.FIRE, 1);
	}

	private static void registerSea() {
		block(ModBlocks.CORAL_BLOCK, Aspect.WATER, 2, Aspect.BEAST, 1, Aspect.LIFE, 1);
		block(ModBlocks.CORAL, Aspect.WATER, 1, Aspect.LIFE, 1);
		block(ModBlocks.DEAD_CORAL_BLOCK, Aspect.EARTH, 2, Aspect.DEATH, 1);
		block(ModBlocks.DEAD_CORAL, Aspect.EARTH, 1, Aspect.DEATH, 1);
		for (ModBlocks fan : new ModBlocks[]{ModBlocks.TUBE_CORAL_FAN, ModBlocks.BRAIN_CORAL_FAN, ModBlocks.BUBBLE_CORAL_FAN, ModBlocks.FIRE_CORAL_FAN, ModBlocks.HORN_CORAL_FAN}) {
			block(fan, Aspect.WATER, 1, Aspect.LIFE, 1);
		}
		for (ModBlocks fan : new ModBlocks[]{ModBlocks.DEAD_TUBE_CORAL_FAN, ModBlocks.DEAD_BRAIN_CORAL_FAN, ModBlocks.DEAD_BUBBLE_CORAL_FAN, ModBlocks.DEAD_FIRE_CORAL_FAN, ModBlocks.DEAD_HORN_CORAL_FAN}) {
			block(fan, Aspect.EARTH, 1, Aspect.DEATH, 1);
		}
		block(ModBlocks.KELP, Aspect.PLANT, 1, Aspect.WATER, 1);
		block(ModBlocks.SEAGRASS, Aspect.PLANT, 1, Aspect.WATER, 1);
		block(ModBlocks.DRIED_KELP_BLOCK, Aspect.PLANT, 4, Aspect.HUNGER, 4, Aspect.FIRE, 2);
		block(ModBlocks.SEA_PICKLE, Aspect.WATER, 1, Aspect.LIGHT, 1, Aspect.LIFE, 1);
		block(ModBlocks.CONDUIT, Aspect.WATER, 8, Aspect.MAGIC, 4, Aspect.ENERGY, 4, Aspect.ELDRITCH, 2);
		block(ModBlocks.FROGSPAWN, Aspect.LIFE, 1, Aspect.WATER, 1, Aspect.SLIME, 1);
		block(ModBlocks.TURTLE_EGG, Aspect.LIFE, 1, Aspect.BEAST, 1, Aspect.WATER, 1);
		block(ModBlocks.SNIFFER_EGG, Aspect.LIFE, 2, Aspect.BEAST, 2, Aspect.PLANT, 1);
	}

	private static void registerCopper() {
		for (ModBlocks rod : new ModBlocks[]{ModBlocks.EXPOSED_LIGHTNING_ROD, ModBlocks.WEATHERED_LIGHTNING_ROD, ModBlocks.OXIDIZED_LIGHTNING_ROD}) {
			block(rod, Aspect.METAL, 6, Aspect.EXCHANGE, 2, Aspect.WEATHER, 1);
		}
		for (ModBlocks part : new ModBlocks[]{ModBlocks.EXPOSED_COPPER_BARS, ModBlocks.WEATHERED_COPPER_BARS, ModBlocks.OXIDIZED_COPPER_BARS}) {
			block(part, Aspect.METAL, 1);
		}
		for (ModBlocks part : new ModBlocks[]{ModBlocks.EXPOSED_COPPER_CHAIN, ModBlocks.WEATHERED_COPPER_CHAIN, ModBlocks.OXIDIZED_COPPER_CHAIN}) {
			block(part, Aspect.METAL, 2);
		}
		for (ModBlocks part : new ModBlocks[]{ModBlocks.EXPOSED_COPPER_LANTERN, ModBlocks.WEATHERED_COPPER_LANTERN, ModBlocks.OXIDIZED_COPPER_LANTERN}) {
			block(part, Aspect.METAL, 4, Aspect.LIGHT, 2);
		}
		for (ModBlocks chest : new ModBlocks[]{ModBlocks.EXPOSED_COPPER_CHEST, ModBlocks.WEATHERED_COPPER_CHEST, ModBlocks.OXIDIZED_COPPER_CHEST}) {
			block(chest, Aspect.METAL, 18, Aspect.TREE, 6, Aspect.VOID, 4);
		}
		for (ModBlocks statue : new ModBlocks[]{ModBlocks.COPPER_GOLEM_STATUE, ModBlocks.EXPOSED_COPPER_GOLEM_STATUE, ModBlocks.WEATHERED_COPPER_GOLEM_STATUE, ModBlocks.OXIDIZED_COPPER_GOLEM_STATUE}) {
			block(statue, Aspect.METAL, 6, Aspect.MECHANISM, 1, Aspect.SENSES, 1);
		}
		block(ModBlocks.COPPER_TORCH, Aspect.LIGHT, 1, Aspect.METAL, 1);
	}

	/** The ores of other mods in deepslate, by metadata: some of those mods give theirs no aspects either. */
	private static void registerModdedOres() {
		ore(1, Aspect.CRYSTAL);
		ore(2, Aspect.GREED);
		ore(3, Aspect.ORDER);
		ore(4, Aspect.ORDER);
		ore(7, Aspect.POISON);
		ore(8, Aspect.ENERGY);
		ore(9, Aspect.WEAPON);
		ore(10, Aspect.ARMOR);
		ore(12, Aspect.LIGHT);
		ore(13, Aspect.ENTROPY);
		block(ModBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE, Aspect.EARTH, 1, Aspect.CRYSTAL, 2, Aspect.ENERGY, 1);
		block(ModBlocks.DEEPSLATE_DRACONIUM_ORE, Aspect.EARTH, 1, Aspect.METAL, 2, Aspect.ELDRITCH, 2);
		block(ModBlocks.DEEPSLATE_AM2_ORE, Aspect.EARTH, 1, Aspect.CRYSTAL, 2, Aspect.MAGIC, 1);
	}

	private static void ore(int meta, Aspect kind) {
		if (ModBlocks.MODDED_DEEPSLATE_ORE.isEnabled()) {
			tag(ModBlocks.MODDED_DEEPSLATE_ORE.newItemStack(1, meta), Aspect.METAL, 2, Aspect.EARTH, 1, kind, 1);
		}
		if (ModItems.MODDED_RAW_ORE.isEnabled()) {
			tag(ModItems.MODDED_RAW_ORE.newItemStack(1, meta), Aspect.METAL, 2, Aspect.EARTH, 1, kind, 1);
		}
		if (ModBlocks.MODDED_RAW_ORE_BLOCK.isEnabled()) {
			tag(ModBlocks.MODDED_RAW_ORE_BLOCK.newItemStack(1, meta), Aspect.METAL, 14, Aspect.EARTH, 7, kind, 7);
		}
	}

	private static void registerDeep() {
		block(ModBlocks.SCULK, Aspect.DARKNESS, 1, Aspect.SOUL, 1);
		block(ModBlocks.SCULK_VEIN, Aspect.DARKNESS, 1, Aspect.SOUL, 1);
		block(ModBlocks.SCULK_CATALYST, Aspect.DARKNESS, 4, Aspect.SOUL, 4, Aspect.EXCHANGE, 2);
		block(ModBlocks.SCULK_SENSOR, Aspect.DARKNESS, 2, Aspect.SENSES, 4, Aspect.MECHANISM, 1);
		block(ModBlocks.SCULK_SHRIEKER, Aspect.DARKNESS, 4, Aspect.SENSES, 2, Aspect.SOUL, 4);
		block(ModBlocks.TRIAL_SPAWNER, Aspect.METAL, 4, Aspect.MAGIC, 4, Aspect.BEAST, 4);
		block(ModBlocks.VAULT, Aspect.METAL, 4, Aspect.GREED, 4, Aspect.VOID, 4);
		block(ModBlocks.HEAVY_CORE, Aspect.METAL, 12, Aspect.EARTH, 4, Aspect.ENERGY, 4);
	}

	private static void registerMisc() {
		block(ModBlocks.FROGLIGHT, Aspect.LIGHT, 3, Aspect.SLIME, 1);
		block(ModBlocks.CANDLE, Aspect.LIGHT, 1, Aspect.ORDER, 1);
		for (Item item : getItems("_candle")) {
			tag(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE), Aspect.LIGHT, 1, Aspect.ORDER, 1);
		}
		block(ModBlocks.BELL, Aspect.METAL, 6, Aspect.GREED, 4, Aspect.SENSES, 4);
		block(ModBlocks.DECORATED_POT, Aspect.EARTH, 4, Aspect.FIRE, 2, Aspect.VOID, 2);
		block(ModBlocks.SCAFFOLDING, Aspect.TREE, 1, Aspect.CRAFT, 1);
		block(ModBlocks.DRAGON_HEAD, Aspect.DEATH, 4, Aspect.SOUL, 4, Aspect.ELDRITCH, 4);
		block(ModBlocks.PIGLIN_HEAD, Aspect.DEATH, 4, Aspect.SOUL, 4, Aspect.GREED, 1);
	}

	private static void registerItems() {
		item(ModItems.GOAT_HORN, Aspect.BEAST, 2, Aspect.SENSES, 2, Aspect.AIR, 1);
		item(ModItems.TURTLE_SCUTE, Aspect.ARMOR, 2, Aspect.WATER, 1, Aspect.BEAST, 1);
		item(ModItems.ARMADILLO_SCUTE, Aspect.ARMOR, 2, Aspect.BEAST, 1);
		item(ModItems.WOLF_ARMOR, Aspect.ARMOR, 6, Aspect.BEAST, 3);
		item(ModItems.GLOW_INK_SAC, Aspect.LIGHT, 1, Aspect.WATER, 1, Aspect.SENSES, 1);
		item(ModItems.BREEZE_ROD, Aspect.AIR, 4, Aspect.MAGIC, 2, Aspect.MOTION, 2);
		item(ModItems.WIND_CHARGE, Aspect.AIR, 1, Aspect.MOTION, 1);
		like(ModItems.BROWN_EGG, Items.egg);
		like(ModItems.BLUE_EGG, Items.egg);
		item(ModItems.ICE_BALL, Aspect.COLD, 1);
		item(ModItems.PHANTOM_MEMBRANE, Aspect.FLIGHT, 2, Aspect.DARKNESS, 1, Aspect.UNDEAD, 1);
		item(ModItems.DISC_FRAGMENT_5, Aspect.SENSES, 1, Aspect.GREED, 1);
		item(ModItems.TORCHFLOWER_SEEDS, Aspect.PLANT, 1, Aspect.FIRE, 1);
		item(ModItems.PITCHER_POD, Aspect.PLANT, 1, Aspect.WATER, 1);
		item(ModItems.RESIN_BRICK, Aspect.TREE, 1, Aspect.FIRE, 1);
		item(ModItems.POTTERY_SHERD, Aspect.EARTH, 2, Aspect.MIND, 1, Aspect.SENSES, 1);
		for (ModItems bucket : new ModItems[]{ModItems.TADPOLE_BUCKET, ModItems.COD_BUCKET, ModItems.SALMON_BUCKET, ModItems.TROPICAL_FISH_BUCKET, ModItems.AXOLOTL_BUCKET, ModItems.PUFFERFISH_BUCKET}) {
			if (bucket.isEnabled()) {
				ThaumcraftApi.registerObjectTag(getAnyDamage(bucket), new AspectList(new ItemStack(Items.water_bucket)).add(Aspect.BEAST, 1));
			}
		}
		if (ModItems.SULFUR_CUBE_BUCKET.isEnabled()) {
			ThaumcraftApi.registerObjectTag(getAnyDamage(ModItems.SULFUR_CUBE_BUCKET), new AspectList(new ItemStack(Items.bucket)).add(Aspect.SLIME, 2).add(Aspect.FIRE, 1));
		}
		if (ModItems.POWDER_SNOW_BUCKET.isEnabled()) {
			ThaumcraftApi.registerObjectTag(getAnyDamage(ModItems.POWDER_SNOW_BUCKET), new AspectList(new ItemStack(Items.bucket)).add(Aspect.COLD, 4));
		}
		item(ModItems.DRIED_KELP, Aspect.PLANT, 1, Aspect.HUNGER, 1);
		item(ModItems.NAUTILUS_SHELL, Aspect.WATER, 2, Aspect.ARMOR, 1, Aspect.GREED, 1);
		item(ModItems.HEART_OF_THE_SEA, Aspect.WATER, 8, Aspect.MAGIC, 4, Aspect.GREED, 4);
		item(ModItems.TRIDENT, Aspect.WEAPON, 6, Aspect.WATER, 6, Aspect.METAL, 3);
		item(ModItems.MACE, Aspect.WEAPON, 8, Aspect.METAL, 12, Aspect.AIR, 4);
		item(ModItems.TRIAL_KEY, Aspect.METAL, 2, Aspect.TOOL, 1, Aspect.GREED, 1);
		item(ModItems.OMINOUS_TRIAL_KEY, Aspect.METAL, 2, Aspect.TOOL, 1, Aspect.GREED, 1, Aspect.DARKNESS, 1);
		item(ModItems.OMINOUS_BOTTLE, Aspect.CRYSTAL, 1, Aspect.DARKNESS, 2, Aspect.ENTROPY, 2);
		item(ModItems.NAUTILUS_ARMOR, Aspect.METAL, 6, Aspect.ARMOR, 4, Aspect.WATER, 1);
		item(ModItems.COPPER_HORSE_ARMOR, Aspect.METAL, 12, Aspect.ARMOR, 4, Aspect.BEAST, 2);
		item(ModItems.NETHERITE_HORSE_ARMOR, Aspect.METAL, 16, Aspect.ARMOR, 8, Aspect.BEAST, 2, Aspect.GREED, 4);
		item(ModItems.NETHERITE_SPEAR, Aspect.WEAPON, 5, Aspect.METAL, 8, Aspect.GREED, 4, Aspect.CRYSTAL, 2);
		like(ModItems.LODESTONE_COMPASS, Items.compass);
		item(ModItems.BANNER_PATTERN, Aspect.MIND, 2, Aspect.SENSES, 1);
		item(ModItems.ECHO_SHARD, Aspect.CRYSTAL, 1, Aspect.DARKNESS, 2, Aspect.SOUL, 1);
		for (Item item : getItems(":glow_berries_item")) {
			tag(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE), Aspect.PLANT, 1, Aspect.HUNGER, 1, Aspect.LIGHT, 1);
		}
	}

	private static List<Item> getItems(String end) {
		List<Item> items = new ArrayList<>();
		for (Object item : Item.itemRegistry) {
			String name = Item.itemRegistry.getNameForObject(item);
			if (name != null && name.startsWith("etfuturum:") && name.endsWith(end)) {
				items.add((Item) item);
			}
		}
		return items;
	}

	private static void creature(String name, Object... aspects) {
		ThaumcraftApi.registerEntityTag("etfuturum." + name, getAspects(aspects));
	}

	private static void block(ModBlocks block, Object... aspects) {
		if (block.isEnabled()) {
			tag(getAnyDamage(block), aspects);
		}
	}

	private static void item(ModItems item, Object... aspects) {
		if (item.isEnabled()) {
			tag(getAnyDamage(item), aspects);
		}
	}

	private static void like(ModBlocks block, Block other) {
		if (block.isEnabled()) {
			ThaumcraftApi.registerObjectTag(getAnyDamage(block), new AspectList(new ItemStack(other)));
		}
	}

	private static void like(ModItems item, Item other) {
		if (item.isEnabled()) {
			ThaumcraftApi.registerObjectTag(getAnyDamage(item), new AspectList(new ItemStack(other)));
		}
	}

	private static ItemStack getAnyDamage(ModBlocks block) {
		return block.newItemStack(1, OreDictionary.WILDCARD_VALUE);
	}

	private static ItemStack getAnyDamage(ModItems item) {
		return item.newItemStack(1, OreDictionary.WILDCARD_VALUE);
	}

	private static void tag(ItemStack stack, Object... aspects) {
		ThaumcraftApi.registerObjectTag(stack, getAspects(aspects));
	}

	private static AspectList getAspects(Object... aspects) {
		AspectList list = new AspectList();
		for (int i = 0; i < aspects.length; i += 2) {
			list.add((Aspect) aspects[i], (Integer) aspects[i + 1]);
		}
		return list;
	}

}
