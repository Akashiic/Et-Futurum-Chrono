package ganymedes01.etfuturum.configuration.configs;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import ganymedes01.etfuturum.mixinplugin.EtFuturumEarlyMixins;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.configuration.ConfigBase;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ConfigFunctions extends ConfigBase {

	public static boolean enableBowRendering;
	public static boolean enableSkullDrop;
	public static boolean enableRecipeForPrismarine;
	public static boolean enableFancySkulls;
	public static boolean enableTransparentAmour;
	public static boolean enableUpdatedFoodValues;
	public static boolean enablePlayerSkinOverlay;
	public static boolean enableModernDefaultSkins;
	public static boolean enableAutoAddSmoker;
	public static boolean enableAutoAddBlastFurnace;
	public static boolean enableAutoAddComposter;
	public static boolean enableMeltGear = false;
	public static boolean enableRecipeForTotem;
	public static boolean enableGamemodeSwitcher;
	public static List<Item> shulkerBans;
	public static String[] shulkerBansString;
	public static int shulkerBoxTooltipLines;
	public static boolean enableEffectIcons;
	public static int effectIconsX;
	public static int effectIconsY;
	public static boolean enableFallingLeaves;
	public static boolean enableExtraF3HTooltips;
	public static boolean enableModernTooltips;
	public static final String[] shulkerDefaultBans = new String[]{
			"adventurebackpack:adventureBackpack",
			"arsmagica2:essenceBag",
			"arsmagica2:runeBag",
			"betterstorage:backpack",
			"betterstorage:cardboardBox",
			"betterstorage:thaumcraftBackpack",
			"BiblioCraft:item.BigBook",
			"Botania:baubleBox",
			"Botania:flowerBag",
			"cardboardboxes:cbCardboardBox",
			"dendrology:fullDrawers1",
			"dendrology:fullDrawers2",
			"dendrology:fullDrawers4",
			"dendrology:halfDrawers2",
			"dendrology:halfDrawers4",
			"DQMIIINext:ItemMahounoTutu11",
			"DQMIIINext:ItemOokinaFukuro",
			"DQMIIINext:ItemOokinaFukuroB",
			"DQMIIINext:ItemOokinaFukuroG",
			"DQMIIINext:ItemOokinaFukuroR",
			"DQMIIINext:ItemOokinaFukuroY",
			"ExtraSimple:bedrockium",
			"ExtraSimple:bedrockiumBlock",
			"ExtraSimple:goldenBag",
			"ExtraSimple:lasso",
			"ExtraUtilities:bedrockiumIngot",
			"ExtraUtilities:block_bedrockium",
			"ExtraUtilities:golden_bag",
			"ExtraUtilities:golden_lasso",
			"Forestry:adventurerBag",
			"Forestry:adventurerBagT2",
			"Forestry:apiaristBag",
			"Forestry:builderBag",
			"Forestry:builderBagT2",
			"Forestry:diggerBag",
			"Forestry:diggerBagT2",
			"Forestry:foresterBag",
			"Forestry:foresterBagT2",
			"Forestry:hunterBag",
			"Forestry:hunterBagT2",
			"Forestry:lepidopteristBag",
			"Forestry:minerBag",
			"Forestry:minerBagT2",
			"HardcoreEnderExpansion:charm_pouch",
			"ImmersiveEngineering:toolbox",
			"ironbackpacks:basicBackpack",
			"ironbackpacks:diamondBackpack",
			"ironbackpacks:goldBackpack",
			"ironbackpacks:ironBackpack",
			"JABBA:mover",
			"JABBA:moverDiamond",
			"MagicBees:backpack.thaumaturgeT1",
			"MagicBees:backpack.thaumaturgeT2",
			"minecraft:writable_book",
			"minecraft:written_book",
			"MineFactoryReloaded:plastic.bag",
			"MineFactoryReloaded:safarinet.reusable",
			"MineFactoryReloaded:safarinet.singleuse",
			"OpenBlocks:devnull",
			"ProjectE:item.pe_alchemical_bag",
			"ProjRed|Exploration:projectred.exploration.backpack",
			"sgs_treasure:dread_pirate_chest",
			"sgs_treasure:iron_chest",
			"sgs_treasure:locked_wooden_chest",
			"sgs_treasure:obsidian_chest",
			"sgs_treasure:pirate_chest",
			"sgs_treasure:wither_chest",
			"sgs_treasure:wooden_chest",
			"StorageDrawers:compDrawers",
			"StorageDrawers:fullCustom1",
			"StorageDrawers:fullCustom2",
			"StorageDrawers:fullCustom4",
			"StorageDrawers:fullDrawers1",
			"StorageDrawers:fullDrawers2",
			"StorageDrawers:fullDrawers4",
			"StorageDrawers:halfCustom2",
			"StorageDrawers:halfCustom4",
			"StorageDrawers:halfDrawers2",
			"StorageDrawers:halfDrawers4",
			"StorageDrawersBop:fullDrawers1",
			"StorageDrawersBop:fullDrawers1",
			"StorageDrawersBop:fullDrawers2",
			"StorageDrawersBop:fullDrawers2",
			"StorageDrawersBop:fullDrawers4",
			"StorageDrawersBop:fullDrawers4",
			"StorageDrawersBop:halfDrawers2",
			"StorageDrawersBop:halfDrawers2",
			"StorageDrawersBop:halfDrawers4",
			"StorageDrawersBop:halfDrawers4",
			"StorageDrawersForestry:fullDrawers1A",
			"StorageDrawersForestry:fullDrawers2A",
			"StorageDrawersForestry:fullDrawers4A",
			"StorageDrawersForestry:halfDrawers2A",
			"StorageDrawersForestry:halfDrawers4A",
			"StorageDrawersNatura:fullDrawers1",
			"StorageDrawersNatura:fullDrawers2",
			"StorageDrawersNatura:fullDrawers4",
			"StorageDrawersNatura:halfDrawers2",
			"StorageDrawersNatura:halfDrawers4",
			"Thaumcraft:FocusPouch",
			"ThaumicTinkerer:ichorPouch",
			"thebetweenlands:lurkerSkinPouch",
			"warpbook:warpbook",
			"witchery:brewbag",
			"WitchingGadgets:item.WG_Bag"
	};
	public static boolean enableSilkTouchingMushrooms;
	public static boolean enableSticksFromDeadBushes;
	public static boolean enableStoneBrickRecipes;
	public static boolean enableShearableCobwebs;
	public static boolean enableModernPlantDrops;
	public static boolean registerRawItemAsOre;
	public static boolean enableFloatingTrapDoors;
	public static boolean enableHoeMining;
	public static boolean enableModernHunger;
	public static boolean enableModernFoodEffects;
	public static boolean enableHayBaleFalls;
	public static int hayBaleReducePercent;
	public static int totemHealPercent;
	public static boolean enableNetheriteFlammable;
	public static boolean enableExtraBurnableBlocks;
	public static boolean enableModernBlockProperties;
	public static boolean enableModernMapColors;
	public static boolean enableShiftClickIntoCraftingTable;
	public static boolean enableModernItemProperties;
	public static boolean enableModernBlockShapes;
	public static boolean enableModernBlockPlacement;
	public static boolean enableModernToolUse;
	public static boolean enableModernItemUse;
	public static boolean enableModernEntityReach;
	public static boolean enableModernItemFrames;
	public static boolean enableModernPickBlock;
	public static boolean enableModernRedstone;
	public static boolean enableModernJukebox;
	public static boolean enableModernCauldrons;
	public static boolean enableModernPlants;
	public static boolean enableModernFire;
	public static int fireSpreadRadiusAroundPlayers;
	public static boolean enableModernArmor;
	public static boolean enableModernKnockback;
	public static boolean enableModernExplosions;
	public static boolean enableModernFalls;
	public static boolean enableModernFishing;
	public static boolean enableModernBeacons;
	public static boolean enableModernFurnaces;
	public static boolean enableModernChests;
	public static boolean enableModernHoppers;
	public static boolean modernExperienceLevels;
	public static boolean enableModernSleeping;
	public static boolean enableModernLightning;
	public static boolean enableModernDeathMessages;
	public static boolean enableModernEntityPhysics;
	public static boolean enableBookGenerations;
	public static boolean stemsGrowUncarvedPumpkins;
	public static boolean enableUpdatedHarvestLevels;
	public static boolean dropVehiclesTogether;
	public static boolean enableNewF3Behavior;
	public static boolean enableNewTextures;
	public static boolean enableNewTexturesInMods;
	public static boolean enableModernDyeColors;
	public static boolean enableModernUndeadArms;
	public static boolean enableModernGuis;
	public static boolean enableModernHud;
	public static boolean enableModernAirSupply;
	public static boolean enableModernCreativeTabs;
	public static boolean enableSavedHotbars;
	public static boolean operatorItemsTab;
	public static boolean enableRecipeBook;
	public static boolean recipeBookShowsEverything;
	public static boolean enableLangReplacements;
	public static boolean enableFillCommand;
	public static boolean enableModernSigns;
	public static boolean enableSignEditing;
	public static boolean enableModernLeads;
	public static boolean enableEquipmentShearing;
	public static boolean enableModernDispensers;
	public static boolean enableModernGameRules;
	public static boolean enableNetherAdvancements;
	public static boolean enableEndAdvancements;
	public static boolean enableModernAdvancements;
	public static boolean enableModernCommands;
	public static boolean enableSwimming;
	public static boolean enableCrawling;
	public static boolean enableLowerSneaking;
	public static boolean enableModernStepHeight;
	public static boolean enableModernSneakingLook;
	public static boolean enableModernPlayerTurning;
	public static boolean enablePlayerPushing;
	public static boolean enableItemCooldowns;
	public static boolean enableArmorSwap;
	public static boolean enableUpdateChecker;
	public static boolean enableModernCamera;
	public static boolean enableModernFirstPersonHand;
	/** Names of classes. */
	public static Set<String> flatItemRenderers = Collections.emptySet();
	public static boolean enableAttackedAtYawFix = true; //Servers should always send the packet, it's up to the client to disable handling of this feature
	public static boolean enableSubtitles;
	public static byte elytraDataWatcherFlag;
	public static boolean enableGlowingOutline;
	public static boolean useStoneHardnessForDeepslate;
	public static boolean enableDoorRecipeBuffs;
	public static boolean enableModernRecipes;
	public static boolean inventoryBedModels;
	public static boolean enableModernHeldItemPose;
	public static boolean mobSpawnerEgging;
	public static boolean fireworkRecipeFixes;
    public static boolean petDeathMessages;
	public static String subtitleBlacklist;
	public static String[] extraDropRawOres = new String[]{"oreCopper", "oreTin"};

	static final String catChanges = "changes";
	static final String catSettings = "settings";
	static final String catClient = "client";
	static final String catCommands = "client";

	public ConfigFunctions(File file) {
		super(file);
		setCategoryComment(catChanges, "Changes to existing content.");
		setCategoryComment(catSettings, "Settings for Et Futurum content.");
		setCategoryComment(catCommands, "New commands");
		setCategoryComment(catClient, "Client-side settings or changes.");

		configCats.add(getCategory(catChanges));
		configCats.add(getCategory(catSettings));
		configCats.add(getCategory(catCommands));
		configCats.add(getCategory(catClient));
	}

	@Override
	protected void syncConfigOptions() {
		if (EtFuturumEarlyMixins.side == MixinEnvironment.Side.CLIENT) {
			enableAttackedAtYawFix = getBoolean("enableAttackedAtYawFix", catChanges, true, "Adds a packet to send the attackedAtYaw field value to the client, which allows the screen to tilt based on where damage came from, and either left or right for direction-less sources like drowning or burning, instead of tilting to the left no matter what.");
		}

		//changes
		enableExtraBurnableBlocks = getBoolean("enableExtraBurnableBlocks", catChanges, true, "Fences, gates and dead bushes burn");
		enableModernBlockProperties = getBoolean("enableModernBlockProperties", catChanges, true, "Vanilla blocks whose hardness, blast resistance or preferred tool has changed since 1.7.10, such as pistons, buttons and pressure plates, get the new values, and lapis lazuli ore drops up to 9. Values that another mod has changed are kept. Entities also suffocate in ice, glowstone, slime blocks, pistons, TNT and similar blocks.");
		enableShiftClickIntoCraftingTable = getBoolean("enableShiftClickIntoCraftingTable", catChanges, true, "Shift-clicking an item of the inventory in the screen of the crafting table puts it in the grid, like in newer versions.");
		enableModernMapColors = getBoolean("enableModernMapColors", catChanges, true, "Maps show blocks with the colors of newer versions, which have 26 more colors, find the highest block like them, and are drawn faster.");
		enableModernBlockShapes = getBoolean("enableModernBlockShapes", catChanges, true, "Anvils, hoppers, beds, cauldrons, plants, redstone, torches and other blocks have the outline, the clickable area and the collision box of the newest version, and plants are moved away from the center of their block the same way. Has to be the same on the server and the clients.");
		enableModernBlockPlacement = getBoolean("enableModernBlockPlacement", catChanges, true, "Blocks can be placed and stay where they can in the newest version: torches, buttons and levers on glass, rails and repeaters on cauldrons, lanterns below fences, snow on glass, flower pots, beds, fence gates, heads and carved pumpkins anywhere. Fences, walls and panes connect to every full side. Blocks for walls look for another side if the clicked one cannot hold them. Buttons on the floor, trapdoors on the floor or the ceiling and rails turn to the player, and signs replace grass. Pistons, dispensers, droppers, observers, barrels, crafters and command blocks face the player by where they look, not by where they stand. Tripwires and candles stay without a block below. Water and lava do not wash away rails, candles, scaffolding and other blocks that can hold water there. Mobs also spawn on the same blocks as there. Has to be the same on the server and the clients.");
		enableModernToolUse = getBoolean("enableModernToolUse", catChanges, true, "Tools change blocks like in the newest version: shovels make paths of coarse and rooted dirt too and only below air, hoes till paths but not podzol, and axes and honeycombs change all copper blocks when sneaking, and doors, trapdoors and chests only then. Clicks with items do nothing more on lecterns, and neither do those with items that aren't blocks on redstone ore, and dragon eggs only teleport above a block. Ender pearls can be thrown in creative mode.");
		enableModernItemUse = getBoolean("enableModernItemUse", catChanges, true, "Clicks on blocks with an item do the same as in the newest version: buckets hit plants, torches and others without a collision box, clicks take plants out of flower pots, cakes let items be used when the player is not hungry and are not eaten when hit, heads can be placed on note blocks, fire charges light TNT, end crystals can be placed with any side of the obsidian and boats need enough space.");
		enableModernEntityReach = getBoolean("enableModernEntityReach", catChanges, true, "Players reach entities like in the newest version: hits on the part of an entity that can be seen are no longer lost when its eyes are hidden or its feet are far away, entities can only be hit where they are instead of 0.1 blocks around them, and creative mode players reach 5 instead of 6 blocks.");
		enableModernPickBlock = getBoolean("enableModernPickBlock", catChanges, true, "Picking a block (middle mouse button) works like in the newest version: it is also taken out of the rest of the inventory in survival mode, what is in the hotbar is moved to a free slot instead of being thrown away in creative mode, enchanted items stay in the hotbar, and dragon eggs, monster spawners, farmland and mushroom blocks can be picked.");
		enableModernItemFrames = getBoolean("enableModernItemFrames", catChanges, true, "Item frames work like in the newest version: they can be placed on floors and ceilings, items turn in eighths instead of quarters, comparators behind the block they are on measure the rotation, compasses in them point to the right place when they are turned, and explosions break them at once. If this is turned off, frames on floors and ceilings drop as items. Should be the same on the server and the clients.");
		enableModernRedstone = getBoolean("enableModernRedstone", catChanges, true, "Redstone works with the blocks of the game like in the newest version: wires give power to all sides they are connected to and connect to jukeboxes and to wires on glass, slabs and similar blocks, power goes through shulker boxes, slime blocks, targets and mangrove roots but not through copper bulbs, copper grates and observers, comparators measure cakes, and burned out redstone torches light up again after 8 seconds. Should be the same on the server and the clients.");
		enableModernJukebox = getBoolean("enableModernJukebox", catChanges, true, "Jukeboxes work like in the newest version: hoppers put records in and take them out, they give power while the music plays (if enableModernRedstone is on), comparators get the right signal from every record, notes come out of them, and a small chest on top is a playlist whose records are played one after the other.");
		enableModernCauldrons = getBoolean("enableModernCauldrons", catChanges, true, "Cauldrons work like in the newest version: buckets take the water, the lava and the powder snow back out and replace what is inside, bottles of water fill them, powder snow gathers in them when it snows, and washing a banner only takes its last pattern off.");
		enableModernFire = getBoolean("enableModernFire", catChanges, true, "Fire burns like in the newest version: rain needs some time to put it out, it waits while no player is around, blocks with water in them don't burn, and lava sets the same plants on fire.");
		fireSpreadRadiusAroundPlayers = getInt("fireSpreadRadiusAroundPlayers", catChanges, 128, -1, 10000, "Needs enableModernFire. Fire only burns and spreads if a player is at most this many blocks away. -1 means everywhere.");
		enableModernPlants = getBoolean("enableModernPlants", catChanges, true, "Plants grow like in the newest version: crops, stems, bamboo and sweet berries also grow at night if they see the sky, crops need light to stay, mushrooms stay in any light, cactuses grow flowers, leaves stay up to six blocks away from logs instead of four, grass and mycelium die under water, bone meal makes tall grass, and giant spruces make podzol and giant jungle trees get vines when they grow from saplings.");
		enableModernArmor = getBoolean("enableModernArmor", catChanges, true, "Armor works like in the newest version: strong hits go through a part of it, diamond and netherite armor have toughness against that, and Protection and similar enchantments always take the same part of the damage. Armor of other mods with rules of its own, or with more than 20 armor points in total, keeps the old rules.");
		enableModernKnockback = getBoolean("enableModernKnockback", catChanges, true, "Knockback resistance makes knockback weaker instead of sometimes stopping it, netherite armor has some of it, and hits do not throw someone in the air higher. Sprinting and the knockback enchantment push like another hit, a bit less far than before.");
		enableModernExplosions = getBoolean("enableModernExplosions", catChanges, true, "Explosions work like in the newest version: they hurt a bit less, plants don't protect from them, TNT explodes at its bottom and digs deeper, each piece of armor with Blast Protection weakens the push, and flying in creative there is none. Without the mobGriefing game rule they also spare items, item frames and armor stands, and ghasts and blazes set no fire. The smoke fills the hole evenly and there is less of it in big explosions.");
		enableModernFishing = getBoolean("enableModernFishing", catChanges, true, "Fishing works like in the newest version: fish come sooner and can be caught for longer, treasure is only found in open water, luck changes the chances like there, lily pads are junk, jungles have bamboo, the bobber flies and floats like there, and it hooks lying items too and doesn't hurt or push what it hooks.");
		enableModernBeacons = getBoolean("enableModernBeacons", catChanges, true, "The beam of a beacon passes water, ice, leaves, slabs, stairs and bedrock, and its effects last longer the bigger the pyramid is.");
		enableModernFurnaces = getBoolean("enableModernFurnaces", catChanges, true, "Furnaces, blast furnaces and smokers work like in the newest version: they remember the experience of everything they cooked, even if hoppers take it out, and give all of it to the first player who takes something, the progress goes back slowly without fuel and starts again with another ingredient, wet sponges fill a bucket in the slot for fuel, and that slot only takes fuel. Furnaces of other mods stay as they are.");
		enableModernChests = getBoolean("enableModernChests", catChanges, true, "Chests can be opened below slabs, stairs and other blocks that are not full, like in the newest version.");
		enableModernHoppers = getBoolean("enableModernHoppers", catChanges, true, "Hoppers work like in the newest version: they take items that lie inside them, try all items above and not only one, and can't reach through full blocks. They also reach into chests that a block or a cat keeps closed. Only empty hoppers wait after they were given something, which makes chains of hoppers even, and hoppers in minecarts take something on every tick and look at the middle of their block.");
		modernExperienceLevels = getBoolean("modernExperienceLevels", catChanges, true, "Each level needs as much experience as in the newest version: the first levels less, and the ones above 5 more than in 1.7.10. Left out if EnderIO or OpenBlocks is installed, because their tanks for experience only know the old levels and would make experience out of nothing.");
		enableModernSleeping = getBoolean("enableModernSleeping", catChanges, true, "Beds work like in the newest version: clicking on one sets the respawn point, also at day, and says so. Players can also use a bed from its foot, but not if there are full blocks above it, monsters nearby don't matter in creative mode, and zombified piglins only if they are angry at the player.");
		enableModernLightning = getBoolean("enableModernLightning", catChanges, true, "Lightning works like in the newest version: it hits players and mobs under the sky near the place where it would hit, being safe from fire doesn't help against its damage, and it removes the oxidation of copper.");
		enableModernDeathMessages = getBoolean("enableModernDeathMessages", catChanges, true, "Those who die by the explosion of a bed or a respawn anchor, by the skull of a wither or by falling from scaffolding, vines of the Nether and other things to climb have the messages of the newest version. The skulls count as projectiles.");
		enableModernFalls = getBoolean("enableModernFalls", catChanges, true, "Falls hurt like in the newest version: the whole way counts, cobwebs, berry bushes, vines and ladders stop even the fastest fall, hay and honey keep a fifth of the damage, small animals don't trample farmland, and nobody sinks into farmland or a path that becomes dirt.");
		enableModernEntityPhysics = getBoolean("enableModernEntityPhysics", catChanges, true, "Things move like in the newest version: items and experience rise in water, snowballs, pearls, potions and arrows in water don't fly as far, what players throw and shoot starts in their middle and moves with them, projectiles don't hit who shot them or their horse at once and react to blocks where they hit them, firework rockets with stars explode at what they hit and hurt, experience flies to the middle of players and bounces, currents of water and lava move everything with the same speed, honey and soul sand slow down as much no matter how many of their blocks are touched, powder snow and berry bushes slow down more evenly, minecarts are slower in water and break in lava, those with a furnace have half the speed but climb better, and lava doesn't also hurt with the fire it causes.");
		enableBookGenerations = getBoolean("enableBookGenerations", catChanges, true, "Copies of written books say how far they are from the original, and copies of copies can not be copied again.");
		stemsGrowUncarvedPumpkins = getBoolean("stemsGrowUncarvedPumpkins", catChanges, true, "Pumpkin stems grow the pumpkin without a face, which shears carve. Turn it off if machines of other mods do not harvest it. Needs enableModernPlants and enableUncarvedPumpkin.");
		enableModernItemProperties = getBoolean("enableModernItemProperties", catChanges, true, "Items burn as long as in the newest version, such as boats, wool, bows and buttons, and have the name color of their new rarity. Burn times that another mod has added are kept.");
		enableUpdatedHarvestLevels = getBoolean("enableUpdatedHarvestLevels", catChanges, true, "Packed Ice, ladders and melons have preferred tools");
		enableSilkTouchingMushrooms = getBoolean("enableSilkMushroom", catChanges, true, "Mushroom blocks can be silk-touched");
		enableSticksFromDeadBushes = getBoolean("enableBushSticks", catChanges, true, "Dead Bushes drop sticks");
		enableSkullDrop = getBoolean("enableSkullDrop", catChanges, true, "Skulls drop from charged creeper kills");
		enableUpdatedFoodValues = getBoolean("enableUpdatedFood", catChanges, true, "Use updated food values");
		enableModernPlantDrops = getBoolean("enableModernPlantDrops", catChanges, true, "Leaves sometimes drop sticks and tall grass drops seeds, silk touch gets snow layers, wheat, carrots, potatoes and beetroots give one more seed and work with fortune, and leaves and grass that are cut with shears only drop themselves.");
		enableShearableCobwebs = getBoolean("enableShearableCobwebs", catChanges, true, "");
		enableStoneBrickRecipes = getBoolean("enableStoneBrickRecipes", catChanges, true, "Makes mossy, cracked and chiseled stone brick craftable");
		enableFloatingTrapDoors = getBoolean("enableFloatingTrapDoors", catChanges, true, "");
		enableHayBaleFalls = getBoolean("enableHayBaleFalls", catChanges, true, "If true, fall damage on a hay bale will be reduced");
		enableModernHunger = getBoolean("enableModernHunger", catChanges, true, "Hunger works like in newer versions: whoever isn't hungry heals fast as long as there is saturation, healing costs more, and jumping, fighting, mining and being hurt make less hungry. Fast healing is left out if AppleCore is installed.");
		enableModernAirSupply = getBoolean("enableModernAirSupply", catChanges, true, "Air comes back bit by bit after leaving the water, like in newer versions, instead of all at once.");
		enableModernFoodEffects = getBoolean("enableModernFoodEffects", catChanges, true, "Enchanted golden apples give less regeneration but four times the absorption, and pufferfish are less poisonous, like in newer versions.");
		enableHoeMining = getBoolean("enableHoeMining", catChanges, true, "Allows blocks like hay bales, leaves etc to mine faster with hoes");
		hayBaleReducePercent = getInt("hayBaleReducePercent", catChanges, 20, 0, 99, "If enableHayBaleFalls is true, what percent should we keep for the fall damage?");
		enableModernRecipes = getBoolean("enableModernRecipes", catChanges, true, "Recipes of newer versions for what 1.7.10 already has: saddles, name tags, packed ice, stained glass panes from panes, any two mushrooms for stew, and wool and carpets of any colour can be dyed. Enchanted golden apples can't be crafted.");
		enableDoorRecipeBuffs = getBoolean("enableDoorRecipeBuffs", catChanges, true, "Backports recipe buffs to doors (from 1 to 3)");
		mobSpawnerEgging = getBoolean("mobSpawnerEgging", catChanges, true, "Click a mob spawner with a vanilla or EFR egg, and it'll change the mob inside. Doesn't support modded eggs.");
		fireworkRecipeFixes = getBoolean("fireworkRecipeFixes", catChanges, true, "Fixes fireworks not being able to have an extra duration without a star, and they'll output 3 instead of 1. Note: This currently does NOT update NEI, it'll still show the old recipe outputs.");
        petDeathMessages = getBoolean("petDeathMessages", catChanges, true, "Sends a death message to the owner of a tamed mob when the mob dies while the player is online.");

		enableModernSigns = getBoolean("enableModernSigns", catChanges, true, "Signs have text on both sides, which can be dyed, made to glow with a glow ink sac, and protected from changes with wax.");
		enableSignEditing = getBoolean("enableSignEditing", catChanges, true, "Signs can be edited again by clicking on them. Needs enableModernSigns. Turn it off if clicks on signs do something else on your server and open the text as well.");
		enableEquipmentShearing = getBoolean("enableEquipmentShearing", catChanges, true, "Shears take the armor and saddle off horses, camels, pigs and striders, and the carpet off llamas, if nobody rides them and the player isn't sneaking.");
		enableModernLeads = getBoolean("enableModernLeads", catChanges, true, "Leads can be used on boats (the ones of this mod), tie mobs to each other when sneaking, are cut by shears, are taken off a fence together, and break after 12 blocks instead of 10. Two leads are made of 5 string.");
		enableModernDispensers = getBoolean("enableModernDispensers", catChanges, true, "Dispensers use shears, glass bottles, honeycomb, glowstone and water bottles on what is in front of them, put saddles, armor and chests on horses, place carved pumpkins that complete a golem, grow water plants with bone meal, shoot projectiles a bit higher and straight on, put up armor stands, dress who stands in front of them and shoot firework rockets forward.");
		enableModernGameRules = getBoolean("enableModernGameRules", catChanges, true, "Adds game rules of newer versions, for example doImmediateRespawn, fallDamage, pvp, tntExplodes and maxEntityCramming. Like in the newer versions more than 24 mobs in one place hurt each other (maxEntityCramming, 0 turns it off), and TNT destroys no drops (tntExplosionDropDecay, true is how it was).");
		enableNetherAdvancements = getBoolean("enableNetherAdvancements", catChanges, true, "Adds the advancements of the Nether page of newer versions as achievements, on their own page. Set it the same on the server and the clients.");
		enableEndAdvancements = getBoolean("enableEndAdvancements", catChanges, true, "Adds the advancements of the End page of newer versions as achievements, on their own page. Set it the same on the server and the clients.");
		enableModernAdvancements = getBoolean("enableModernAdvancements", catChanges, true, "Adds the pages Minecraft, Adventure and Husbandry of the advancements in newer versions as achievements. The achievements of vanilla are hidden and have no messages, but players still get them for mods that need them. Set it the same on the server and the clients.");
		enableSwimming = getBoolean("enableSwimming", catChanges, true, "Players that sprint under water swim: they lie, go to where they look, are faster and fit through holes of one block. Sneaking makes them sink. Set it the same on the server and the clients.");
		enableCrawling = getBoolean("enableCrawling", catChanges, true, "Players crawl where there is no room to stand, for example after closing a trapdoor above them. Set it the same on the server and the clients.");
		enableLowerSneaking = getBoolean("enableLowerSneaking", catChanges, true, "Players that sneak are 1.5 blocks high instead of 1.8 and fit under slabs. Set it the same on the server and the clients.");
		enableModernStepHeight = getBoolean("enableModernStepHeight", catChanges, true, "Players step onto what is 0.6 blocks high instead of 0.5, and when they sneak they only stop at edges that go down further than they can step. Set it the same on the server and the clients.");
		enableModernSneakingLook = getBoolean("enableModernSneakingLook", catChanges, true, "Sneaking players bend like in newer versions. Turn it off if things that other mods draw on players are not at the right place.");
		enableModernPlayerTurning = getBoolean("enableModernPlayerTurning", catChanges, true, "The bodies of players turn with their heads earlier, and the heads of other players move smoothly.");
		enablePlayerPushing = getBoolean("enablePlayerPushing", catChanges, true, "Mobs and other players push the player away. Only used on the client.");
		if (hasPlayerBackport()) {
			//It does the same, and both change the size of players
			enableSwimming = enableCrawling = enableLowerSneaking = enableModernStepHeight = enableModernSneakingLook = enableModernPlayerTurning = enablePlayerPushing = false;
			Logger.warn("Akashic Player Backport is installed, so swimming, crawling and the other changes to how players move are left to it.");
		}
		enableItemCooldowns = getBoolean("enableItemCooldowns", catChanges, true, "Ender pearls and chorus fruits can only be used once per second.");
		enableArmorSwap = getBoolean("enableArmorSwap", catChanges, true, "Using armor or an elytra swaps it with the one that is worn.");

		//settings
		enableNetheriteFlammable = getBoolean("enableNetheriteFlammable", catSettings, false, "Set to true to disable the fireproof item entity Netherite/ancient debris etc uses");
		enableRecipeForPrismarine = getBoolean("enablePrismarineRecipes", catSettings, true, "Recipe for prismarine if you want it without the temples, or want it craftable alongside temples.");
		enableAutoAddSmoker = getBoolean("enableAutoAddSmoker", catSettings, true, "Seeks all available edible foods from the furnace and adds them to the smoker, if it's off it will only smelt things specified from CraftTweaker.");
		enableAutoAddBlastFurnace = getBoolean("enableAutoAddBlastFurnace", catSettings, true, "Seeks all available smeltable ores, metals, etc (using OreDict tags like \"ore\", \"cluster\", \"ingot\", etc) from the furnace and adds them to the Blast Furnace, if it's off it will only smelt things specified from CraftTweaker.");
		enableAutoAddComposter = getBoolean("enableAutoAddComposter", catSettings, true, "Seeks compostable items like plants and leaves, and automatically adds them to the composter. If this is off it will only compost things specified from CraftTweaker and nothing by default.");
		enableRecipeForTotem = getBoolean("enableRecipeForTotem", catSettings, false, "Recipe for totems, which are otherwise only dropped by evokers.");
		shulkerBansString = getStringList("shulkerBans", catSettings, shulkerDefaultBans, "Things (namespaced:id) that should not go inside a Shulker Box. Used to ensure recursive storage, book banning and data overloads with certain items can be stopped. A default list is provided, but it might not cover everything so be sure to check with the mods you have. Be sure to check the default list for this frequently, it will be updated frequently.");
		totemHealPercent = getInt("totemHealPercent", catSettings, 5, 5, 100, "Percentage of max health for totem to set you at if you die with it. (5% is 0.05, 20 * 0.05 = 1, 1 health is one half-heart)");
		registerRawItemAsOre = getBoolean("registerRawItemAsOre", catSettings, true, "Register the raw ore items in the OreDictionary as if they were the actual ore block. Such as raw iron being registered as an iron ore, etc...\nTurn this off if you have an ore dictionary converter mod or experience other issues.");
		extraDropRawOres = getStringList("extraDropRawOres", catSettings, new String[]{"oreCopper", "oreTin"}, "OreDictionary values for ore blocks that should drop extra items (2-3) instead of the usual one, before fortune.");
		elytraDataWatcherFlag = (byte) getInt("elytraDataWatcherFlag", catSettings, 7, 0, 31, "The data watcher flag for the Elytra, used to sync the elytra animation with other players. In vanilla the max value is 7, players use 0-4, so you can set this to 6 or 7 by default. ASJCore increases the max value to 31.\nDo not change this value if you don't need to, or do not know what you're doing.");
		useStoneHardnessForDeepslate = getBoolean("useStoneHardnessForDeepslate", catSettings, false, "Whether deepslate blocks should have the same hardness as their stone counterparts. This allows the asthetics of deepslate without the added hardness.");

		//client
		enableTransparentAmour = getBoolean("enableTransparentAmour", catClient, true, "Allow non-opaque armour");
		enableModernCamera = getBoolean("enableModernCamera", catClient, true, "The camera is in the eyes of the player and doesn't nod in jumps, the third person view goes through plants and glass, and the cinematic camera follows the mouse like in newer versions. If Kunftig is installed, its option for the camera is not used then.");
		enableModernFirstPersonHand = getBoolean("enableModernFirstPersonHand", catClient, true, "Items, blocks, maps and the arms are held and moved like in newer versions in the first person view. The arm also swings after an item has been used. If Kunftig is installed, its option for the hand is not used then.");
		flatItemRenderers = new HashSet<>(Arrays.asList(getStringList("flatItemRenderers", catClient, new String[]{"tconstruct.client.FlexibleToolRenderer"}, "Classes with which mods draw their items as a flat icon, like the game would. These are held like in newer versions too, while other items with a renderer of their own stay where their mod puts them.")));
		enableBowRendering = getBoolean("enableBowRendering", catClient, true, "Bows render pulling animation in inventory");
		enableFancySkulls = getBoolean("enableFancySkulls", catClient, true, "Skulls render 3D in inventory");
		enableGlowingOutline = getBoolean("enableGlowingOutline", catClient, true, "Shows the outline of mobs and players with the glowing effect. It needs framebuffers (FBOs) to be enabled in the video settings, and is not shown while a shader pack is in use.");
		enablePlayerSkinOverlay = getBoolean("enablePlayerSkinOverlay", catClient, true, "Players are shown with all layers of their skin, their own texture for each arm and leg, and slim arms if the skin has them. Also includes some fixes from SkinPort. (Per SkinPort author's permission) Disable if skin is displaying oddly. Not compatible with OptiFine, use FastCraft instead.");
		enableModernDefaultSkins = getBoolean("enableModernDefaultSkins", catClient, true, "Players without a skin look like one of the nine default players of newer versions, always the same one for each player. Without enablePlayerSkinOverlay all of them have wide arms.");
		enableEffectIcons = getBoolean("enableEffectIcons", catClient, true, "Shows the icons of the potion effects of the player in the corner of the screen. Turn it off if another mod does that too.");
		effectIconsX = getInt("effectIconsX", catClient, 0, 0, Short.MAX_VALUE, "Distance of the effect icons from the right side of the screen, for example to make room for a minimap.");
		effectIconsY = getInt("effectIconsY", catClient, 0, 0, Short.MAX_VALUE, "Distance of the effect icons from the top of the screen, for example to put them below a minimap.");
		enableFallingLeaves = getBoolean("enableFallingLeaves", catClient, true, "Leaves fall from most trees, not only from cherry trees. Turn it off if another mod does that too.");
		enableExtraF3HTooltips = getBoolean("enableExtraF3HTooltips", catClient, true, "Enables NBT tag count and item namespace label on F3 + H debug item labels");
		enableModernTooltips = getBoolean("enableModernTooltips", catClient, true, "Items show the same lines as in the newest version: the armor points of armor, sorted enchantments, blue effects on potions, the honey in beehives and more.");
		shulkerBoxTooltipLines = getInt("shulkerBoxTooltipLines", catClient, 5, 0, Byte.MAX_VALUE, "The maximum amount of items a Shulker box can display on its tooltip. When the box has more stacks inside than this number, the rest of the stacks are displayed as \"And x more...\". Set to 0 to disable Shulker Box tooltips.");
		enableGamemodeSwitcher = getBoolean("enableGamemodeSwitcher", catClient, true, "Enable the new F3+F4 gamemode switcher from 1.16+");
		enableNewF3Behavior = getBoolean("enableNewF3Behavior", catClient, true, "Make F3 only show/hide info on release, and not if another key is pressed");
		enableNewTextures = getBoolean("enableNewTextures", catClient, true, "Replace the old textures of blocks, items, mobs and effect icons with the ones of a modern version. They are downloaded from Mojang the first time the game is opened (about 42 MB).");
		enableNewTexturesInMods = getBoolean("enableNewTexturesInMods", catClient, true, "The blocks of other mods that are drawn over the old stone, netherrack, end stone, gravel, planks, etc., such as their ores, get the new ones behind them. Needs enableNewTextures.");
		enableModernGuis = getBoolean("enableModernGuis", catClient, true, "The screens look and work like in newer versions: the inventory, the menus, the buttons and the title screen. Their textures are downloaded from Mojang the first time the game is opened, with the ones of enableNewTextures (and 3 MB more for the title screen).");
		enableModernHud = getBoolean("enableModernHud", catClient, true, "The bars above the hotbar look like in newer versions: bubbles that are gone leave an empty one, hearts freeze in powder snow and blink when they come back, the hunger bar and the level stay while riding, messages are above the bars instead of over them, the ones about beds and the build height are there instead of in the chat, and there is no crosshair in third person. Needs enableModernGuis.");
		enableModernCreativeTabs = getBoolean("enableModernCreativeTabs", catClient, true, "The creative inventory has the tabs of newer versions, with the items in their places and in their order. The tabs of other mods stay, and what they have in the old tabs goes to the new tab that is most like it. Needs enableModernGuis.");
		enableSavedHotbars = getBoolean("enableSavedHotbars", catClient, true, "In creative mode, holding C with the key of a hotbar slot saves the hotbar, and X brings it back. The creative inventory has a tab with the saved hotbars, which needs enableModernCreativeTabs. They are kept in hotbar.nbt, in the folder of the game.");
		operatorItemsTab = getBoolean("operatorItemsTab", catClient, false, "The creative inventory has a tab with the blocks and items for operators, like command blocks, barriers, light and structure blocks. It is off by default, like in newer versions. Needs enableModernCreativeTabs.");
		enableModernDyeColors = getBoolean("enableModernDyeColors", catSettings, true, "Sheep, collars, banners, shields, beacon beams and leather armor have the dye colors of newer versions. Use the same setting on the server and the client.");
		enableModernUndeadArms = getBoolean("enableModernUndeadArms", catSettings, true, "Skeletons let their arms hang until they see a target, and zombies lift theirs before they hit. The server tells the clients when, so both need it.");
		enableRecipeBook = getBoolean("enableRecipeBook", catSettings, true, "The inventory, the crafting table and the furnaces have the recipe book of newer versions, which shows the known recipes and puts their ingredients in place. A recipe is known after having one of its ingredients. Both the server and the client need it, and the client needs enableModernGuis too. Recipes that other mods make in their own way are not in the book.");
		recipeBookShowsEverything = getBoolean("recipeBookShowsEverything", catSettings, false, "Every recipe is in the recipe book from the start. The server decides it.");
		enableLangReplacements = getBoolean("enableLangReplacements", catClient, true, "Replaces some lang keys with a more modern version, such as calling some old wood items \"oak\", calling beds \"Red Bed\", and so on. Full list of replaced keys can be seen in the mod jar at resources/resourcepacks/vanilla_overrides/assets/minecraft/lang");
		inventoryBedModels = getBoolean("inventoryBedModels", catClient, true, "Render beds with a 3D inventory model instead of a 2D sprite.");
		enableModernHeldItemPose = getBoolean("enableModernHeldItemPose", catClient, true, "Players and mobs hold swords, tools and flat items at the place and the angle of newer versions, seen from the outside. Items that other mods draw in their own way stay as they are.");

		//commands
		enableFillCommand = getBoolean("enableFillCommand", catCommands, true, "Enable the /fill command.");
		enableModernCommands = getBoolean("enableModernCommands", catCommands, true, "Enable commands of newer versions: /clone, /damage, /execute, /particle, /random, /ride, /rotate, /stopsound and /tag, and targets for /kill. They accept @e and @s, for example @e[type=Cow,r=10]. One that another mod already has is left out.");

		enableSubtitles = getBoolean("enableSubtitles", catClient, false, "Enable subtitles");
		subtitleBlacklist = getString("subtitleBlacklist", catClient, "^(dig\\.*)", "Regex of subtitles to blacklist");
	}

	@Override
	protected void initValues() {
		ConfigFunctions.shulkerBans = new ArrayList<Item>();
		for (String itemName : ConfigFunctions.shulkerBansString) {
			String[] nameAndID;
			if (itemName.contains(":") && (nameAndID = itemName.split(":")).length == 2) {
				Item item = GameRegistry.findItem(nameAndID[0], nameAndID[1]);
				if (item != null) {
					if (!ConfigFunctions.shulkerBans.contains(item)) {
						ConfigFunctions.shulkerBans.add(item);
					} else {
						System.err.println("Shulker ban list entry \"" + itemName + "\" is already added!");
					}
				}
			} else {
				System.err.println("Shulker ban list entry \"" + itemName + "\" is formatted incorrectly!");
			}
		}

		if (EtFuturumEarlyMixins.side == MixinEnvironment.Side.CLIENT && ConfigFunctions.enablePlayerSkinOverlay) {
			if (ModsList.EARS.isLoaded() || ModsList.FOAMFIX.isLoaded() || ModsList.SKINPORT.isLoaded() || ModsList.MOREPLAYERMODELS.isLoaded()
					|| ModsList.DRAGON_BLOCK_C.isLoaded() || FMLClientHandler.instance().hasOptifine()) {
				ConfigFunctions.enablePlayerSkinOverlay = false;
				Logger.warn("Another skin backporting mod is in use, which introduce changes to player skins.");
				Logger.warn("Either Ears, FoamFix, MorePlayerModels, SkinPort, Dragon Block C or OptiFine is installed.");
				Logger.warn("Et Futurum Requiem's skin backport has been disabled to prevent conflicts.");
			}
		}
	}

	/**
	 * The list of mods does not exist yet when this is needed.
	 */
	private static boolean hasPlayerBackport() {
		return ConfigFunctions.class.getClassLoader().getResource("dev/akashic/playerbackport/core/AkashicPlayerLoadingPlugin.class") != null;
	}

	public static boolean arePlayerPosesEnabled() {
		return enableSwimming || enableCrawling || enableLowerSneaking;
	}

	public static boolean needsModernTextures() {
		return enableEffectIcons || enableModernGuis || enableModernDefaultSkins || enableFallingLeaves || ConfigEnchantsPotions.modernEffectColors
				|| ConfigEnchantsPotions.enableTrialEffects || ConfigEnchantsPotions.enableLuck || ConfigEnchantsPotions.enableSoulSpeed
				|| ConfigMechanics.enableOffhand;
	}
}
