package ganymedes01.etfuturum;

import cpw.mods.fml.common.registry.GameRegistry;
import ganymedes01.etfuturum.blocks.BlockWoodSign;
import ganymedes01.etfuturum.compat.ModsList;

import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.configuration.configs.ConfigModCompat;
import ganymedes01.etfuturum.core.utils.Utils;

import ganymedes01.etfuturum.entities.EntityAxolotl;
import ganymedes01.etfuturum.entities.EntityCod;
import ganymedes01.etfuturum.entities.EntityPufferfish;
import ganymedes01.etfuturum.entities.EntitySalmon;
import ganymedes01.etfuturum.entities.EntityTadpole;
import ganymedes01.etfuturum.items.BaseFood;
import ganymedes01.etfuturum.items.BaseItem;
import ganymedes01.etfuturum.items.BaseSeeds;
import ganymedes01.etfuturum.items.BaseSubtypesItem;
import ganymedes01.etfuturum.items.DebugTestItem;
import ganymedes01.etfuturum.items.ItemArmorStand;
import ganymedes01.etfuturum.items.ItemArrowTipped;
import ganymedes01.etfuturum.items.ItemBamboo;
import ganymedes01.etfuturum.items.ItemBannerPattern;
import ganymedes01.etfuturum.items.ItemBundle;
import ganymedes01.etfuturum.items.ItemCoopersMallet;
import ganymedes01.etfuturum.items.ItemBarrelUpgrade;
import ganymedes01.etfuturum.items.ItemBeetrootSeeds;
import ganymedes01.etfuturum.items.ItemBeetrootSoup;
import ganymedes01.etfuturum.items.ItemBrush;
import ganymedes01.etfuturum.items.ItemCrossbow;
import ganymedes01.etfuturum.items.ItemChorusFruit;
import ganymedes01.etfuturum.items.ItemDebugStick;
import ganymedes01.etfuturum.items.ItemDriedKelp;
import ganymedes01.etfuturum.items.ItemCushion;
import ganymedes01.etfuturum.items.ItemGlowItemFrame;
import ganymedes01.etfuturum.items.ItemGoatHorn;
import ganymedes01.etfuturum.items.ItemEndCrystal;
import ganymedes01.etfuturum.items.ItemEtFuturumRecord;
import ganymedes01.etfuturum.items.ItemFungusOnAStick;
import ganymedes01.etfuturum.items.ItemGlowBerries;
import ganymedes01.etfuturum.items.ItemHarness;
import ganymedes01.etfuturum.items.ItemHoneyBottle;
import ganymedes01.etfuturum.items.ItemHorseArmor;
import ganymedes01.etfuturum.items.ItemIceBall;
import ganymedes01.etfuturum.items.ItemLingeringPotion;
import ganymedes01.etfuturum.items.ItemLodestoneCompass;
import ganymedes01.etfuturum.items.ItemMace;
import ganymedes01.etfuturum.items.ItemMobBucket;
import ganymedes01.etfuturum.items.ItemRecoveryCompass;
import ganymedes01.etfuturum.items.ItemShield;
import ganymedes01.etfuturum.items.ItemSmithingTemplate;
import ganymedes01.etfuturum.items.ItemSpear;
import ganymedes01.etfuturum.items.ItemSpyglass;
import ganymedes01.etfuturum.items.ItemSulfurCubeBucket;
import ganymedes01.etfuturum.items.ItemMobSpawnEgg;
import ganymedes01.etfuturum.items.ItemNautilusArmor;
import ganymedes01.etfuturum.items.ItemNetheriteIngot;
import ganymedes01.etfuturum.items.ItemNewBoat;
import ganymedes01.etfuturum.items.ItemOminousBottle;
import ganymedes01.etfuturum.items.ItemPotterySherd;
import ganymedes01.etfuturum.items.ItemPowderSnowBucket;
import ganymedes01.etfuturum.items.ItemRabbitStew;
import ganymedes01.etfuturum.items.ItemShulkerBoxUpgrade;
import ganymedes01.etfuturum.items.ItemSpectralArrow;
import ganymedes01.etfuturum.items.ItemSuspiciousStew;
import ganymedes01.etfuturum.items.ItemSweetBerries;
import ganymedes01.etfuturum.items.ItemTrident;
import ganymedes01.etfuturum.items.ItemTropicalFishBucket;
import ganymedes01.etfuturum.items.ItemUncommon;
import ganymedes01.etfuturum.items.ItemVariantEgg;
import ganymedes01.etfuturum.items.ItemWindCharge;
import ganymedes01.etfuturum.items.ItemWolfArmor;
import ganymedes01.etfuturum.items.ItemWoodSign;
import ganymedes01.etfuturum.items.equipment.ItemArmorElytra;
import ganymedes01.etfuturum.items.equipment.ItemCopperArmour;
import ganymedes01.etfuturum.items.equipment.ItemEFRArmour;
import ganymedes01.etfuturum.items.equipment.ItemEFRAxe;
import ganymedes01.etfuturum.items.equipment.ItemEFRHoe;
import ganymedes01.etfuturum.items.equipment.ItemEFRPickaxe;
import ganymedes01.etfuturum.items.equipment.ItemEFRSpade;
import ganymedes01.etfuturum.items.equipment.ItemEFRSword;
import ganymedes01.etfuturum.items.equipment.ItemTurtleHelmet;
import ganymedes01.etfuturum.items.rawore.modded.BaseRawOre;
import ganymedes01.etfuturum.items.rawore.modded.ItemGeneralModdedRawOre;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModernBrewing;
import ganymedes01.etfuturum.potion.PotionSlowFalling;
import ganymedes01.etfuturum.spear.SpearType;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public enum ModItems {
	MUTTON_RAW(ConfigBlocksItems.enableMutton, new BaseFood(2, 0.3F, true).setNames("mutton")),
	MUTTON_COOKED(ConfigBlocksItems.enableMutton, new BaseFood(6, 0.8F, true).setNames("cooked_mutton")),
	PRISMARINE_SHARD(ConfigBlocksItems.enablePrismarine, new BaseItem("prismarine_shard")),
	PRISMARINE_CRYSTALS(ConfigBlocksItems.enablePrismarine, new BaseItem("prismarine_crystals")),
	WOODEN_ARMORSTAND(ConfigBlocksItems.enableArmourStand, new ItemArmorStand()),
	RABBIT_RAW(ConfigEntities.enableRabbit, new BaseFood(3, 0.3F, true).setNames("rabbit")),
	RABBIT_COOKED(ConfigEntities.enableRabbit, new BaseFood(5, 0.6F, true).setNames("cooked_rabbit")),
	RABBIT_FOOT(ConfigEntities.enableRabbit, new BaseItem("rabbit_foot").setPotionEffect(ModernBrewing.LEAPING_INGREDIENT)),
	RABBIT_HIDE(ConfigEntities.enableRabbit, new BaseItem("rabbit_hide")),
	RABBIT_STEW(ConfigEntities.enableRabbit, new ItemRabbitStew()),
	BEETROOT(ConfigBlocksItems.enableBeetroot, new BaseFood(1, 0.6F, false).setNames("beetroot")),
	BEETROOT_SEEDS(ConfigBlocksItems.enableBeetroot, new ItemBeetrootSeeds()),
	BEETROOT_SOUP(ConfigBlocksItems.enableBeetroot, new ItemBeetrootSoup()),
	CHORUS_FRUIT(ConfigBlocksItems.enableChorusFruit, new ItemChorusFruit()),
	CHORUS_FRUIT_POPPED(ConfigBlocksItems.enableChorusFruit, new BaseItem("popped_chorus_fruit")),
	TIPPED_ARROW(ConfigBlocksItems.enableTippedArrows, new ItemArrowTipped()),
	SPECTRAL_ARROW(ConfigBlocksItems.enableSpectralArrows, new ItemSpectralArrow()),
	LINGERING_POTION(ConfigBlocksItems.enableLingeringPotions, new ItemLingeringPotion()),
	DRAGON_BREATH(ConfigBlocksItems.enableLingeringPotions, new BaseItem("dragon_breath").setContainerItem(Items.glass_bottle).setPotionEffect("-14+13")),
	ELYTRA(ConfigMixins.enableElytra, new ItemArmorElytra()),
	END_CRYSTAL(ConfigEntities.enableDragonRespawn, new ItemEndCrystal()),
	NUGGET_IRON(ConfigBlocksItems.enableIronNugget, new BaseItem("iron_nugget")),
	RAW_ORE(ConfigBlocksItems.enableRawOres, new BaseSubtypesItem("raw_copper", "raw_iron", "raw_gold").setNames("raw_ore")),
	//modded_raw_ore(true, new ItemRawOre(true)),
	NETHERITE_SCRAP(ConfigBlocksItems.enableNetherite, new BaseItem("netherite_scrap")),
	NETHERITE_INGOT(ConfigBlocksItems.enableNetherite, new ItemNetheriteIngot()),
	TURTLE_HELMET(ConfigEntities.enableTurtles, new ItemTurtleHelmet(ModMaterials.TURTLE_ARMOUR)),
	HARNESS(ConfigEntities.enableHappyGhasts, new ItemHarness()),
	WARPED_FUNGUS_ON_A_STICK(ConfigEntities.enableStriders, new ItemFungusOnAStick()),
	GOAT_HORN(ConfigEntities.enableGoats, new ItemGoatHorn()),
	TURTLE_SCUTE(ConfigEntities.enableTurtles, new BaseItem("turtle_scute")),
	ARMADILLO_SCUTE(ConfigEntities.enableArmadillos, new BaseItem("armadillo_scute")),
	WOLF_ARMOR(ConfigEntities.enableArmadillos, new ItemWolfArmor()),
	GLOW_INK_SAC(ConfigEntities.enableGlowSquids, new BaseItem("glow_ink_sac")),
	CUSHION(ConfigBlocksItems.enableCushions, new ItemCushion()),
	GLOW_ITEM_FRAME(ConfigBlocksItems.enableGlowItemFrames, new ItemGlowItemFrame()),
	BREEZE_ROD(ConfigEntities.enableBreezes, new BaseItem("breeze_rod")),
	WIND_CHARGE(ConfigEntities.enableBreezes, new ItemWindCharge()),
	BROWN_EGG(ConfigEntities.enableChickenVariants, new ItemVariantEgg("brown_egg", false)),
	BLUE_EGG(ConfigEntities.enableChickenVariants, new ItemVariantEgg("blue_egg", true)),
	ICE_BALL(ConfigEntities.enableFrostbites, new ItemIceBall()),
	PHANTOM_MEMBRANE(ConfigEntities.enablePhantoms, new BaseItem("phantom_membrane").setPotionEffect(PotionSlowFalling.INGREDIENT)),
	NETHERITE_HELMET(ConfigBlocksItems.enableNetherite, new ItemEFRArmour(ModMaterials.NETHERITE_ARMOUR, 0, ConfigBlocksItems.netheriteHelmetDurability)),
	NETHERITE_CHESTPLATE(ConfigBlocksItems.enableNetherite, new ItemEFRArmour(ModMaterials.NETHERITE_ARMOUR, 1, ConfigBlocksItems.netheriteChestplateDurability)),
	NETHERITE_LEGGINGS(ConfigBlocksItems.enableNetherite, new ItemEFRArmour(ModMaterials.NETHERITE_ARMOUR, 2, ConfigBlocksItems.netheriteLeggingsDurability)),
	NETHERITE_BOOTS(ConfigBlocksItems.enableNetherite, new ItemEFRArmour(ModMaterials.NETHERITE_ARMOUR, 3, ConfigBlocksItems.netheriteBootsDurability)),
	NETHERITE_PICKAXE(ConfigBlocksItems.enableNetherite, new ItemEFRPickaxe(ModMaterials.NETHERITE_TOOL, ConfigBlocksItems.netheritePickaxeDurability)),
	NETHERITE_SPADE(ConfigBlocksItems.enableNetherite, new ItemEFRSpade(ModMaterials.NETHERITE_TOOL, ConfigBlocksItems.netheriteSpadeDurability)),
	NETHERITE_AXE(ConfigBlocksItems.enableNetherite, new ItemEFRAxe(ModMaterials.NETHERITE_TOOL, ConfigBlocksItems.netheriteAxeDurability)),
	NETHERITE_HOE(ConfigBlocksItems.enableNetherite, new ItemEFRHoe(ModMaterials.NETHERITE_TOOL, ConfigBlocksItems.netheriteHoeDurability)),
	NETHERITE_SWORD(ConfigBlocksItems.enableNetherite, new ItemEFRSword(ModMaterials.NETHERITE_TOOL, ConfigBlocksItems.netheriteSwordDurability)),
	TOTEM_OF_UNDYING(ConfigBlocksItems.enableTotemUndying, new BaseItem("totem_of_undying").setMaxStackSize(1)),
	DYE(ConfigBlocksItems.enableNewDyes, new BaseSubtypesItem("white_dye", "blue_dye", "brown_dye", "black_dye").setNames("dye")),
	COPPER_INGOT(ConfigBlocksItems.enableCopper && !ConfigModCompat.disableCopperOreAndIngotOnly, new BaseItem("copper_ingot")),
	COPPER_NUGGET(ConfigBlocksItems.enableCopper && !ConfigModCompat.disableCopperOreAndIngotOnly, new BaseItem("copper_nugget")),
	SUSPICIOUS_STEW(ConfigBlocksItems.enableSuspiciousStew, new ItemSuspiciousStew()),
	SWEET_BERRIES(ConfigBlocksItems.enableSweetBerryBushes, new ItemSweetBerries()),
	GLOW_BERRIES_ITEM(ConfigBlocksItems.enableGlowBerries, new ItemGlowBerries(ModBlocks.CAVE_VINE.get())),
	SHULKER_SHELL(ConfigBlocksItems.enableShulkerBoxes, new BaseItem("shulker_shell")),
	PIGSTEP_RECORD(ConfigBlocksItems.enablePigstep, new ItemEtFuturumRecord("pigstep")),
	OTHERSIDE_RECORD(ConfigBlocksItems.enableOtherside, new ItemEtFuturumRecord("otherside")),
	PRECIPICE_RECORD(ConfigBlocksItems.enablePrecipice, new ItemEtFuturumRecord("precipice")),
	CREATOR_MUSIC_BOX_RECORD(ConfigBlocksItems.enableCreatorMusicBox, new ItemEtFuturumRecord("creator_music_box")),
	CREATOR_RECORD(ConfigBlocksItems.enableCreator, new ItemEtFuturumRecord("creator")),
	TEARS_RECORD(ConfigBlocksItems.enableTears, new ItemEtFuturumRecord("tears")),
	LAVA_CHICKEN_RECORD(ConfigBlocksItems.enableLavaChicken, new ItemEtFuturumRecord("lava_chicken")),
	RELIC_RECORD(ConfigBlocksItems.enableRelic, new ItemEtFuturumRecord("relic")),
	BOUNCE_RECORD(ConfigBlocksItems.enableBounce, new ItemEtFuturumRecord("bounce")),
	FLURRY_RECORD(ConfigBlocksItems.enableFlurry, new ItemEtFuturumRecord("flurry")),
	FIVE_RECORD(ConfigBlocksItems.enable5, new ItemEtFuturumRecord("5")),
	DISC_FRAGMENT_5(ConfigBlocksItems.enable5, new BaseItem("disc_fragment_5", true)),
	AMETHYST_SHARD(ConfigBlocksItems.enableAmethyst, new BaseItem("amethyst_shard")),
	SHULKER_BOX_UPGRADE(ModsList.IRON_CHEST.isLoaded() && ConfigModCompat.shulkerBoxesIronChest, new ItemShulkerBoxUpgrade()),
	BARREL_UPGRADE(ModsList.IRON_CHEST.isLoaded() && ConfigModCompat.barrelIronChest, new ItemBarrelUpgrade()),
	COOPERS_MALLET(ConfigBlocksItems.enableBarrel && ConfigBlocksItems.enableCoopersMallet, new ItemCoopersMallet()),
	HONEYCOMB(ConfigBlocksItems.enableHoney, new BaseItem("honeycomb")),
	HONEY_BOTTLE(ConfigBlocksItems.enableHoney, new ItemHoneyBottle()),
	BAMBOO(ConfigBlocksItems.enableBambooBlocks, new ItemBamboo()),
	TORCHFLOWER_SEEDS(ConfigBlocksItems.enableTorchflower, new BaseSeeds("torchflower_seeds", ModBlocks.TORCHFLOWER_CROP.get())),
	PITCHER_POD(ConfigBlocksItems.enablePitcherPlant, new BaseSeeds("pitcher_pod", ModBlocks.PITCHER_CROP.get())),
	RESIN_BRICK(ConfigBlocksItems.enableResin, new BaseItem("resin_brick")),

	OAK_BOAT(ConfigBlocksItems.enableNewBoats && !ConfigBlocksItems.replaceOldBoats, new ItemNewBoat("minecraft", "oak", () -> Item.getItemFromBlock(Blocks.planks), 0, false, false)),
	OAK_CHEST_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "oak", () -> Item.getItemFromBlock(Blocks.planks), 0, true, false)),
	SPRUCE_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "spruce", () -> Item.getItemFromBlock(Blocks.planks), 1, false, false)),
	SPRUCE_CHEST_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "spruce", () -> Item.getItemFromBlock(Blocks.planks), 1, true, false)),
	BIRCH_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "birch", () -> Item.getItemFromBlock(Blocks.planks), 2, false, false)),
	BIRCH_CHEST_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "birch", () -> Item.getItemFromBlock(Blocks.planks), 2, true, false)),
	JUNGLE_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "jungle", () -> Item.getItemFromBlock(Blocks.planks), 3, false, false)),
	JUNGLE_CHEST_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "jungle", () -> Item.getItemFromBlock(Blocks.planks), 3, true, false)),
	ACACIA_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "acacia", () -> Item.getItemFromBlock(Blocks.planks), 4, false, false)),
	ACACIA_CHEST_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "acacia", () -> Item.getItemFromBlock(Blocks.planks), 4, true, false)),
	DARK_OAK_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "dark_oak", () -> Item.getItemFromBlock(Blocks.planks), 5, false, false)),
	DARK_OAK_CHEST_BOAT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "dark_oak", () -> Item.getItemFromBlock(Blocks.planks), 5, true, false)),
	MANGROVE_OAK_BOAT(ConfigBlocksItems.enableNewBoats && ConfigExperiments.enableMangroveBlocks, new ItemNewBoat("minecraft", "mangrove", ModBlocks.WOOD_PLANKS::getItem, 2, false, false)),
	MANGROVE_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ConfigExperiments.enableMangroveBlocks, new ItemNewBoat("minecraft", "mangrove", ModBlocks.WOOD_PLANKS::getItem, 2, true, false)),
	CHERRY_BOAT(ConfigBlocksItems.enableNewBoats && ConfigBlocksItems.enableCherryBlocks, new ItemNewBoat("minecraft", "cherry", ModBlocks.WOOD_PLANKS::getItem, 3, false, false)),
	CHERRY_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ConfigBlocksItems.enableCherryBlocks, new ItemNewBoat("minecraft", "cherry", ModBlocks.WOOD_PLANKS::getItem, 3, true, false)),
	BAMBOO_RAFT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "bamboo", ModBlocks.WOOD_PLANKS::getItem, 4, false, true)),
	BAMBOO_CHEST_RAFT(ConfigBlocksItems.enableNewBoats, new ItemNewBoat("minecraft", "bamboo", ModBlocks.WOOD_PLANKS::getItem, 4, true, true)),
	PALE_OAK_BOAT(ConfigBlocksItems.enableNewBoats && ConfigBlocksItems.enablePaleOakBlocks, new ItemNewBoat("minecraft", "pale_oak", ModBlocks.WOOD_PLANKS::getItem, 5, false, false)),
	PALE_OAK_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ConfigBlocksItems.enablePaleOakBlocks, new ItemNewBoat("minecraft", "pale_oak", ModBlocks.WOOD_PLANKS::getItem, 5, true, false)),
	POPLAR_BOAT(ConfigBlocksItems.enableNewBoats && ConfigBlocksItems.enablePoplarBlocks, new ItemNewBoat("minecraft", "poplar", ModBlocks.WOOD_PLANKS::getItem, 6, false, false)),
	POPLAR_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ConfigBlocksItems.enablePoplarBlocks, new ItemNewBoat("minecraft", "poplar", ModBlocks.WOOD_PLANKS::getItem, 6, true, false)),

	BOP_SACREDOAK_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "sacredoak", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 0, false, false)),
	BOP_SACREDOAK_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "sacredoak", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 0, true, false)),
	BOP_CHERRY_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "cherry", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 1, false, false)),
	BOP_CHERRY_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "cherry", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 1, true, false)),
	BOP_DARK_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "dark", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 2, false, false)),
	BOP_DARK_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "dark", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 2, true, false)),
	BOP_FIR_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "fir", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 3, false, false)),
	BOP_FIR_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "fir", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 3, true, false)),
	BOP_ETHEREAL_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "ethereal", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 4, false, false)),
	BOP_ETHEREAL_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "ethereal", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 4, true, false)),
	BOP_MAGIC_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "magic", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 5, false, false)),
	BOP_MAGIC_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "magic", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 5, true, false)),
	BOP_MANGROVE_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "mangrove", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 6, false, false)),
	BOP_MANGROVE_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "mangrove", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 6, true, false)),
	BOP_PALM_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "palm", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 7, false, false)),
	BOP_PALM_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "palm", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 7, true, false)),
	BOP_REDWOOD_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "redwood", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 8, false, false)),
	BOP_REDWOOD_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "redwood", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 8, true, false)),
	BOP_WILLOW_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "willow", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 9, false, false)),
	BOP_WILLOW_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "willow", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 9, true, false)),
	BOP_BAMBOO_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "bamboo", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 10, false, true)),
	BOP_BAMBOO_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "bamboo", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 10, true, true)),
	BOP_PINE_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "pine", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 11, false, false)),
	BOP_PINE_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "pine", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 11, true, false)),
	BOP_HELLBARK_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "hellbark", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 12, false, false)),
	BOP_HELLBARK_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "hellbark", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 12, true, false)),
	BOP_JACARANDA_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "jacaranda", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 13, false, false)),
	BOP_JACARANDA_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "jacaranda", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 13, true, false)),
	BOP_MAHOGANY_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "mahogany", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 14, false, false)),
	BOP_MAHOGANY_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.BIOMES_O_PLENTY.isLoaded(), new ItemNewBoat("biomesoplenty", "mahogany", () -> GameRegistry.findItem("BiomesOPlenty", "planks"), 14, true, false)),

	WITCHERY_ROWAN_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.WITCHERY.isLoaded(), new ItemNewBoat("witchery", "rowan", () -> GameRegistry.findItem("witchery", "witchwood"), 0, false, false)),
	WITCHERY_ROWAN_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.WITCHERY.isLoaded(), new ItemNewBoat("witchery", "rowan", () -> GameRegistry.findItem("witchery", "witchwood"), 0, true, false)),
	WITCHERY_ALDER_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.WITCHERY.isLoaded(), new ItemNewBoat("witchery", "alder", () -> GameRegistry.findItem("witchery", "witchwood"), 1, false, false)),
	WITCHERY_ALDER_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.WITCHERY.isLoaded(), new ItemNewBoat("witchery", "alder", () -> GameRegistry.findItem("witchery", "witchwood"), 1, true, false)),
	WITCHERY_HAWTHORN_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.WITCHERY.isLoaded(), new ItemNewBoat("witchery", "hawthorn", () -> GameRegistry.findItem("witchery", "witchwood"), 2, false, false)),
	WITCHERY_HAWTHORN_CHEST_BOAT(ConfigBlocksItems.enableNewBoats && ModsList.WITCHERY.isLoaded(), new ItemNewBoat("witchery", "hawthorn", () -> GameRegistry.findItem("witchery", "witchwood"), 2, true, false)),

	//legacy sign items -- new signs use their ItemBlock as the sign item instead
	ITEM_SIGN_SPRUCE(ConfigBlocksItems.enableVanillaSigns, new ItemWoodSign((BlockWoodSign) ModBlocks.SIGN_SPRUCE.get())),
	ITEM_SIGN_BIRCH(ConfigBlocksItems.enableVanillaSigns, new ItemWoodSign((BlockWoodSign) ModBlocks.SIGN_BIRCH.get())),
	ITEM_SIGN_JUNGLE(ConfigBlocksItems.enableVanillaSigns, new ItemWoodSign((BlockWoodSign) ModBlocks.SIGN_JUNGLE.get())),
	ITEM_SIGN_ACACIA(ConfigBlocksItems.enableVanillaSigns, new ItemWoodSign((BlockWoodSign) ModBlocks.SIGN_ACACIA.get())),
	ITEM_SIGN_DARK_OAK(ConfigBlocksItems.enableVanillaSigns, new ItemWoodSign((BlockWoodSign) ModBlocks.SIGN_DARK_OAK.get())),

	//Mod Support
	MODDED_RAW_ORE(Utils.enableModdedRawOres(), new ItemGeneralModdedRawOre("raw_aluminum", "raw_tin", "raw_silver", "raw_lead", "raw_nickel", "raw_platinum", "raw_mythril",
			"raw_uranium", "raw_thorium", "raw_tungsten", "raw_titanium", "raw_zinc", "raw_magnesium", "raw_boron")),
	RAW_ADAMANTIUM(Utils.enableModdedRawOres(ModsList.SIMPLEORES), new BaseRawOre("simpleores", "adamantium")),

	POTTERY_SHERD(ConfigBlocksItems.enableDecoratedPot, new ItemPotterySherd()),
	TADPOLE_BUCKET(ConfigEntities.enableFrogs, new ItemMobBucket(ConfigEntities.enableFrogs, "tadpole_bucket", "tadpole", EntityTadpole::new)),
	COD_BUCKET(ConfigEntities.enableFish, new ItemMobBucket(ConfigEntities.enableFish, "cod_bucket", "fish", EntityCod::new)),
	SALMON_BUCKET(ConfigEntities.enableFish, new ItemMobBucket(ConfigEntities.enableFish, "salmon_bucket", "fish", EntitySalmon::new)),
	TROPICAL_FISH_BUCKET(ConfigEntities.enableFish, new ItemTropicalFishBucket(ConfigEntities.enableFish)),
	AXOLOTL_BUCKET(ConfigEntities.enableAxolotls, new ItemMobBucket(ConfigEntities.enableAxolotls, "axolotl_bucket", "axolotl", EntityAxolotl::new)),
	PUFFERFISH_BUCKET(ConfigEntities.enableFish, new ItemMobBucket(ConfigEntities.enableFish, "pufferfish_bucket", "fish", EntityPufferfish::new)),
	SULFUR_CUBE_BUCKET(ConfigEntities.enableSulfurCubes, new ItemSulfurCubeBucket(ConfigEntities.enableSulfurCubes)),
	POWDER_SNOW_BUCKET(ConfigBlocksItems.enablePowderSnow, new ItemPowderSnowBucket()),

	DRIED_KELP(ConfigBlocksItems.enableKelp, new ItemDriedKelp()),
	NAUTILUS_SHELL(ConfigBlocksItems.enableConduit, new BaseItem("nautilus_shell")),
	HEART_OF_THE_SEA(ConfigBlocksItems.enableConduit, new BaseItem("heart_of_the_sea")),
	BRUSH(ConfigBlocksItems.enableSuspiciousBlocks, new ItemBrush()),
	CROSSBOW(ConfigBlocksItems.enableCrossbow, new ItemCrossbow()),
	TRIDENT(ConfigBlocksItems.enableTrident, new ItemTrident()),
	MACE(ConfigBlocksItems.enableMace, new ItemMace()),
	TRIAL_KEY(ConfigBlocksItems.enableTrialChamberBlocks, new BaseItem("trial_key")),
	OMINOUS_TRIAL_KEY(ConfigBlocksItems.enableTrialChamberBlocks, new BaseItem("ominous_trial_key")),
	OMINOUS_BOTTLE(ConfigBlocksItems.enableTrialChamberBlocks, new ItemOminousBottle()),

	//Debug Item
	NAUTILUS_ARMOR(ConfigEntities.enableNautilus, new ItemNautilusArmor()),
	WOODEN_SPEAR(ConfigBlocksItems.enableSpears, new ItemSpear(SpearType.WOODEN)),
	STONE_SPEAR(ConfigBlocksItems.enableSpears, new ItemSpear(SpearType.STONE)),
	COPPER_SPEAR(ConfigBlocksItems.enableSpears, new ItemSpear(SpearType.COPPER)),
	IRON_SPEAR(ConfigBlocksItems.enableSpears, new ItemSpear(SpearType.IRON)),
	GOLDEN_SPEAR(ConfigBlocksItems.enableSpears, new ItemSpear(SpearType.GOLDEN)),
	DIAMOND_SPEAR(ConfigBlocksItems.enableSpears, new ItemSpear(SpearType.DIAMOND)),
	NETHERITE_SPEAR(ConfigBlocksItems.enableSpears && ConfigBlocksItems.enableNetherite, new ItemSpear(SpearType.NETHERITE)),
	COPPER_HELMET(ConfigBlocksItems.enableCopperEquipment, new ItemCopperArmour(0)),
	COPPER_CHESTPLATE(ConfigBlocksItems.enableCopperEquipment, new ItemCopperArmour(1)),
	COPPER_LEGGINGS(ConfigBlocksItems.enableCopperEquipment, new ItemCopperArmour(2)),
	COPPER_BOOTS(ConfigBlocksItems.enableCopperEquipment, new ItemCopperArmour(3)),
	COPPER_PICKAXE(ConfigBlocksItems.enableCopperEquipment, new ItemEFRPickaxe(ModMaterials.COPPER_TOOL, -1, "copper_pickaxe", "copper_pickaxe", "ingotCopper")),
	COPPER_SHOVEL(ConfigBlocksItems.enableCopperEquipment, new ItemEFRSpade(ModMaterials.COPPER_TOOL, -1, "copper_shovel", "copper_shovel", "ingotCopper")),
	COPPER_AXE(ConfigBlocksItems.enableCopperEquipment, new ItemEFRAxe(ModMaterials.COPPER_TOOL, -1, "copper_axe", "copper_axe", "ingotCopper")),
	COPPER_HOE(ConfigBlocksItems.enableCopperEquipment, new ItemEFRHoe(ModMaterials.COPPER_TOOL, -1, "copper_hoe", "copper_hoe", "ingotCopper")),
	COPPER_SWORD(ConfigBlocksItems.enableCopperEquipment, new ItemEFRSword(ModMaterials.COPPER_TOOL, -1, "copper_sword", "copper_sword", "ingotCopper")),
	MOB_SPAWN_EGG(ConfigBlocksItems.enableMissingSpawnEggs, new ItemMobSpawnEgg()),
	LEATHER_HORSE_ARMOR(ConfigBlocksItems.enableHorseArmors, new ItemHorseArmor(ItemHorseArmor.Type.LEATHER)),
	COPPER_HORSE_ARMOR(ConfigBlocksItems.enableHorseArmors, new ItemHorseArmor(ItemHorseArmor.Type.COPPER)),
	NETHERITE_HORSE_ARMOR(ConfigBlocksItems.enableHorseArmors && ConfigBlocksItems.enableNetherite, new ItemHorseArmor(ItemHorseArmor.Type.NETHERITE)),
	LODESTONE_COMPASS(ConfigBlocksItems.enableLodestone && ConfigBlocksItems.enableLodestoneCompass, new ItemLodestoneCompass()),
	BANNER_PATTERN(ConfigBlocksItems.enableBanners && ConfigBlocksItems.enableLoom && ConfigBlocksItems.enableBannerPatterns, new ItemBannerPattern()),
	SMITHING_TEMPLATE(ConfigBlocksItems.enableSmithingTable && ConfigBlocksItems.enableSmithingTemplates, new ItemSmithingTemplate()),
	SHIELD(ConfigBlocksItems.enableShield, new ItemShield()),
	BUNDLE(ConfigBlocksItems.enableBundles, new ItemBundle()),
	SPYGLASS(ConfigBlocksItems.enableSpyglass, new ItemSpyglass()),
	ECHO_SHARD(ConfigBlocksItems.enableRecoveryCompass, new ItemUncommon("echo_shard")),
	RECOVERY_COMPASS(ConfigBlocksItems.enableRecoveryCompass, new ItemRecoveryCompass()),
	DEBUG_STICK(ConfigBlocksItems.enableDebugStick, new ItemDebugStick()),
	DEBUGGING_TOOL(Reference.DEV_ENVIRONMENT, new DebugTestItem());

	public static final ModItems[] CHEST_BOATS = new ModItems[]{OAK_CHEST_BOAT, SPRUCE_CHEST_BOAT, BIRCH_CHEST_BOAT, JUNGLE_CHEST_BOAT, ACACIA_CHEST_BOAT, DARK_OAK_CHEST_BOAT, MANGROVE_CHEST_BOAT, CHERRY_CHEST_BOAT, BAMBOO_CHEST_RAFT, PALE_OAK_CHEST_BOAT, POPLAR_CHEST_BOAT};
	public static final ModItems[] BOATS = new ModItems[]{OAK_BOAT, SPRUCE_BOAT, BIRCH_BOAT, JUNGLE_BOAT, ACACIA_BOAT, DARK_OAK_BOAT, MANGROVE_OAK_BOAT, CHERRY_BOAT, BAMBOO_RAFT, PALE_OAK_BOAT, POPLAR_BOAT};
	public static final ModItems[] OLD_SIGN_ITEMS = new ModItems[]{ITEM_SIGN_SPRUCE, ITEM_SIGN_BIRCH, ITEM_SIGN_JUNGLE, ITEM_SIGN_ACACIA, ITEM_SIGN_DARK_OAK};

	/*
	 * Stand-in static final fields because some mods incorrectly referenced my code directly.
	 * They should be using GameRegistry.findItem but it is what it is I guess.
	 */

	//D-Mod
	@Deprecated
	public static final Item sweet_berries = SWEET_BERRIES.get();

	public static final ModItems[] VALUES = values();

	public static void init() {
		for (ModItems item : VALUES) {
			if (item.isEnabled()) { //Honestly what do you think it's doing lmfao
				GameRegistry.registerItem(item.get(), item.name().toLowerCase());
			}
		}
	}

	final private boolean isEnabled;
	final private Item theItem;

	ModItems(boolean enabled, Item item) {
		isEnabled = enabled;
		theItem = item;
	}

	public boolean isEnabled() {
		return isEnabled;
	}

	public Item get() {
		return theItem;
	}

	public ItemStack newItemStack() {
		return newItemStack(1);
	}

	public ItemStack newItemStack(int count) {
		return newItemStack(count, 0);
	}

	public ItemStack newItemStack(int count, int meta) {
		return new ItemStack(this.get(), count, meta);
	}
}
