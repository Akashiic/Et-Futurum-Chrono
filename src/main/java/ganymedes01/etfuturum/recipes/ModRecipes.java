package ganymedes01.etfuturum.recipes;

import ganymedes01.etfuturum.items.ItemBannerPattern;
import ganymedes01.etfuturum.items.ItemSmithingTemplate;
import ganymedes01.etfuturum.items.ItemSpear;
import ganymedes01.etfuturum.potion.ModernEffectColors;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.ReflectionHelper;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.BlockModernSapling;
import ganymedes01.etfuturum.api.DeepslateOreRegistry;
import ganymedes01.etfuturum.api.NetherAPI;
import ganymedes01.etfuturum.api.RawOreRegistry;
import ganymedes01.etfuturum.blocks.BaseSlab;
import ganymedes01.etfuturum.blocks.IDegradable;
import ganymedes01.etfuturum.blocks.ores.BaseDeepslateOre;
import ganymedes01.etfuturum.blocks.ores.BaseSubtypesDeepslateOre;
import ganymedes01.etfuturum.blocks.ores.modded.BlockGeneralModdedDeepslateOre;
import ganymedes01.etfuturum.blocks.rawore.modded.BlockGeneralModdedRawOre;
import ganymedes01.etfuturum.compat.ExternalContent;
import ganymedes01.etfuturum.compat.ModsList;

import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigModCompat;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.core.utils.WoodVariant;
import ganymedes01.etfuturum.entities.FishingRules;
import ganymedes01.etfuturum.items.ItemNewBoat;
import ganymedes01.etfuturum.items.ItemSuspiciousStew;
import ganymedes01.etfuturum.items.rawore.modded.ItemGeneralModdedRawOre;
import ganymedes01.etfuturum.lib.EnumColor;
import ganymedes01.etfuturum.lib.Reference;

import ganymedes01.etfuturum.recipes.crafting.RecipeAddPattern;
import ganymedes01.etfuturum.recipes.crafting.RecipeBundleDye;
import ganymedes01.etfuturum.recipes.crafting.RecipeDecoratedPot;
import ganymedes01.etfuturum.recipes.crafting.RecipeDuplicatePattern;
import ganymedes01.etfuturum.recipes.crafting.RecipeDyedShulkerBox;
import ganymedes01.etfuturum.recipes.crafting.RecipeArmorDye;
import ganymedes01.etfuturum.recipes.crafting.RecipeFixedFireworks;
import ganymedes01.etfuturum.recipes.crafting.RecipeShieldDecoration;
import ganymedes01.etfuturum.recipes.crafting.RecipeTippedArrow;
import ganymedes01.etfuturum.recipes.crafting.ShapedEtFuturumRecipe;
import ganymedes01.etfuturum.recipes.crafting.ShapelessEtFuturumRecipe;
import ganymedes01.etfuturum.spear.SpearType;
import ganymedes01.etfuturum.trim.TrimPattern;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.RecipeFireworks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.WeightedRandomFishable;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.FishingHooks;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.commons.lang3.ArrayUtils;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.RecipeSorter.Category;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ModRecipes {

	public static final String[] ore_dyes = new String[]{"dyeBlack", "dyeRed", "dyeGreen", "dyeBrown", "dyeBlue", "dyePurple", "dyeCyan", "dyeLightGray", "dyeGray", "dyePink", "dyeLime", "dyeYellow", "dyeLightBlue", "dyeMagenta", "dyeOrange", "dyeWhite"};
	public static final String[] dye_names = new String[]{"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
	public static final String[] woodTypes = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
	public static final String[] modernWoodTypes = new String[]{"crimson", "warped", "mangrove", "cherry"};
	private static final Map<ItemStack, ItemStack> smelting = new LinkedHashMap<>();
	private static final boolean[] modernWoodTypesEnabled = new boolean[7];

	/**
	 * @return The colour of a dye of any mod in the order of wool, or -1 if it is none
	 */
	public static int getDyeColor(ItemStack stack) {
		if (stack == null || stack.getItem() == null) {
			return -1;
		}
		if (stack.getItem() == Items.dye) {
			return ~stack.getItemDamage() & 15;
		}
		for (int id : OreDictionary.getOreIDs(stack)) {
			int dye = ArrayUtils.indexOf(ore_dyes, OreDictionary.getOreName(id));
			if (dye >= 0) {
				return 15 - dye;
			}
		}
		return -1;
	}

	public static void init() {
		modernWoodTypesEnabled[0] = ConfigExperiments.enableCrimsonBlocks;
		modernWoodTypesEnabled[1] = ConfigExperiments.enableWarpedBlocks;
		modernWoodTypesEnabled[2] = ConfigExperiments.enableMangroveBlocks;
		modernWoodTypesEnabled[3] = ConfigBlocksItems.enableCherryBlocks;
		modernWoodTypesEnabled[4] = ConfigBlocksItems.enableBambooBlocks;
		modernWoodTypesEnabled[5] = ConfigBlocksItems.enablePaleOakBlocks;
		modernWoodTypesEnabled[6] = ConfigBlocksItems.enablePoplarBlocks;
		registerOreDictionary();
	}

	public static void postInit() {
		if (ConfigBlocksItems.enableBanners) {
			RecipeSorter.register(Reference.MOD_ID + ".RecipeDuplicatePattern", RecipeDuplicatePattern.class, Category.SHAPELESS, "after:minecraft:shapeless");
			RecipeSorter.register(Reference.MOD_ID + ".RecipeAddPattern", RecipeAddPattern.class, Category.SHAPED, "after:minecraft:shaped");
		}
		RecipeSorter.register(Reference.MOD_ID + ":shaped", ShapedEtFuturumRecipe.class, RecipeSorter.Category.SHAPED, "before:minecraft:shaped");
		RecipeSorter.register(Reference.MOD_ID + ":shapeless", ShapelessEtFuturumRecipe.class, RecipeSorter.Category.SHAPELESS, "before:minecraft:shapeless");

		registerRecipes();
		registerNewBlockRecipes();
		registerFurnitureRecipes();
		if (ConfigFunctions.enableModernRecipes && !ModsList.GTNH.isLoaded()) {
			registerModernVanillaRecipes();
		}
		tweakRecipes();
		registerLoot();
	}

	/**
	 * Recipes that newer versions added or changed for what 1.7.10 already has.
	 */
	private static void registerModernVanillaRecipes() {
		addShapelessRecipe(new ItemStack(Items.mushroom_stew), getMushrooms(), getMushrooms(), "bowlWood");
		// Shaped, because shapeless recipes come after those of other mods, and ExtraPlanets has two for nine blocks of ice
		addShapedRecipe(new ItemStack(Blocks.packed_ice), "xxx", "xxx", "xxx", 'x', Blocks.ice);
		addShapedRecipe(new ItemStack(Items.saddle), " x ", "xix", 'x', Items.leather, 'i', "ingotIron");
		for (Object nugget : new Object[]{"nuggetIron", "nuggetGold", "nuggetCopper"}) {
			addShapedRecipe(new ItemStack(Items.name_tag), " n", "p ", 'n', nugget, 'p', Items.paper);
		}
		addShapedRecipe(new ItemStack(Blocks.daylight_detector), "ggg", "qqq", "sss", 'g', new ItemStack(Blocks.glass), 'q', "gemQuartz", 's', "slabWood");

		removeFirstRecipeFor(Items.chest_minecart);
		removeFirstRecipeFor(Items.furnace_minecart);
		removeFirstRecipeFor(Items.tnt_minecart);
		removeFirstRecipeFor(Items.hopper_minecart);
		addShapelessRecipe(new ItemStack(Items.chest_minecart), Blocks.chest, Items.minecart);
		addShapelessRecipe(new ItemStack(Items.furnace_minecart), Blocks.furnace, Items.minecart);
		addShapelessRecipe(new ItemStack(Items.tnt_minecart), Blocks.tnt, Items.minecart);
		addShapelessRecipe(new ItemStack(Items.hopper_minecart), Blocks.hopper, Items.minecart);

		removeFirstRecipeFor(Items.golden_apple, 1); //Only found in chests
		removeFirstRecipeFor(Items.chainmail_helmet); //Made of fire, which can't be held
		removeFirstRecipeFor(Items.chainmail_chestplate);
		removeFirstRecipeFor(Items.chainmail_leggings);
		removeFirstRecipeFor(Items.chainmail_boots);

		if (FurnaceRecipes.smelting().getSmeltingResult(new ItemStack(Blocks.cactus)) != null) {
			setSmeltingExperience(new ItemStack(Items.dye, 1, 2), 1);
		}

		for (int color = 0; color < 16; color++) {
			String dye = ore_dyes[15 - color];
			addShapelessRecipe(new ItemStack(Blocks.wool, 1, color), dye, getOtherColors(color, other -> new ItemStack(Blocks.wool, 1, other)));
			addShapelessRecipe(new ItemStack(Blocks.carpet, 1, color), dye, getOtherColors(color, other -> new ItemStack(Blocks.carpet, 1, other)));
			addShapedRecipe(new ItemStack(Blocks.stained_glass_pane, 8, color), "ggg", "gdg", "ggg", 'g', Blocks.glass_pane, 'd', dye);
		}
	}

	private static void setSmeltingExperience(ItemStack result, float experience) {
		Map<ItemStack, Float> map = ReflectionHelper.getPrivateValue(FurnaceRecipes.class, FurnaceRecipes.smelting(), "experienceList", "field_77605_c");
		for (Map.Entry<ItemStack, Float> entry : map.entrySet()) {
			if (OreDictionary.itemMatches(entry.getKey(), result, false)) {
				entry.setValue(experience);
			}
		}
	}

	private static List<ItemStack> getMushrooms() {
		return getValid(new ItemStack(Blocks.brown_mushroom), new ItemStack(Blocks.red_mushroom), ModBlocks.SHELF_MUSHROOM.newItemStack());
	}

	/**
	 * @return The stacks of all colours but one, for recipes that dye something again
	 */
	private static List<ItemStack> getOtherColors(int color, IntFunction<ItemStack> stacks) {
		return getValid(IntStream.range(0, 16).filter(other -> other != color).mapToObj(stacks).toArray(ItemStack[]::new));
	}

	private static ItemStack getBed(int color) {
		return color == 14 ? new ItemStack(Items.bed) : ModBlocks.BEDS[color == 15 ? 14 : color].newItemStack();
	}

	private static List<ItemStack> getValid(ItemStack... stacks) {
		return Arrays.stream(stacks).filter(ModRecipes::validateItems).collect(Collectors.toList());
	}

	/**
	 * For what depends on the mods that register something at this one until postInit.
	 */
	public static void loadComplete() {
		if (!NetherAPI.hasGenerator()) { //A way to get soul soil without new Nether
			addShapelessRecipe(ModBlocks.SOUL_SOIL.newItemStack(5), Blocks.dirt, Blocks.soul_sand, Blocks.soul_sand, Blocks.soul_sand, Blocks.soul_sand);
		}
		restoreSmelting();
	}

	/**
	 * Other mods may melt the same things into something of theirs, and the last one to say so wins: Ars Magica 2 makes a
	 * rune out of stone, which leaves no way to smooth stone and the blast furnace.
	 */
	@SuppressWarnings("unchecked")
	private static void restoreSmelting() {
		for (Entry<ItemStack, ItemStack> recipe : smelting.entrySet()) {
			ItemStack input = recipe.getKey();
			ItemStack output = recipe.getValue();
			boolean isAnyDamage = input.getItemDamage() == OreDictionary.WILDCARD_VALUE;
			ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(isAnyDamage ? new ItemStack(input.getItem()) : input);
			if (result == null || result.isItemEqual(output)) {
				continue;
			}
			Logger.info("Smelting " + input.getUnlocalizedName() + " gives " + output.getUnlocalizedName() + " again, not " + result.getUnlocalizedName());
			FurnaceRecipes.smelting().getSmeltingList().keySet().removeIf(key -> key instanceof ItemStack && ((ItemStack) key).getItem() == input.getItem()
					&& (isAnyDamage || ((ItemStack) key).getItemDamage() == input.getItemDamage()));
			GameRegistry.addSmelting(input, output, FurnaceRecipes.smelting().func_151398_b/*getSmeltingExperience*/(output));
		}
	}

	private static void registerLoot() {
		if (ModItems.BEETROOT_SEEDS.isEnabled()) {
			ChestGenHooks.addItem(ChestGenHooks.MINESHAFT_CORRIDOR, new WeightedRandomChestContent(ModItems.BEETROOT_SEEDS.newItemStack(), 1, 2, 5));
			ChestGenHooks.addItem(ChestGenHooks.PYRAMID_DESERT_CHEST, new WeightedRandomChestContent(ModItems.BEETROOT_SEEDS.newItemStack(), 1, 2, 5));
			ChestGenHooks.addItem(ChestGenHooks.PYRAMID_JUNGLE_CHEST, new WeightedRandomChestContent(ModItems.BEETROOT_SEEDS.newItemStack(), 1, 2, 5));
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.BEETROOT_SEEDS.newItemStack(), 1, 2, 5));
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_LIBRARY, new WeightedRandomChestContent(ModItems.BEETROOT_SEEDS.newItemStack(), 1, 2, 5));
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CROSSING, new WeightedRandomChestContent(ModItems.BEETROOT_SEEDS.newItemStack(), 1, 2, 5));
			ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.BEETROOT_SEEDS.newItemStack(), 1, 2, 5));
		}
	}

	@SuppressWarnings("unchecked")
	private static void tweakRecipes() {
		if (ConfigBlocksItems.enableExtraVanillaSlabs && !ModsList.GTNH.isLoaded()) {
			removeFirstRecipeFor(Blocks.stone_slab, 0);
		}

		if (ConfigBlocksItems.enableVanillaDoors) {
			Items.wooden_door.setMaxStackSize(64);
			Items.iron_door.setMaxStackSize(64);
		}

		if (ConfigFunctions.enableDoorRecipeBuffs && !ModsList.GTNH.isLoaded()) {
			removeFirstRecipeFor(Items.wooden_door);
			GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(Items.wooden_door, 3), "xx", "xx", "xx", 'x', "plankWood"));
			removeFirstRecipeFor(Items.iron_door);
			GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(Items.iron_door, 3), "xx", "xx", "xx", 'x', "ingotIron"));
		}

		if (ConfigFunctions.enableModernLeads && !ModsList.GTNH.isLoaded()) {
			removeOldLeadRecipe();
			GameRegistry.addRecipe(new ItemStack(Items.lead, 2), "xx ", "xx ", "  x", 'x', Items.string);
		}

		if (ConfigBlocksItems.enableVanillaFences && !ModsList.GTNH.isLoaded()) {
			removeFirstRecipeFor(Blocks.fence);
			removeFirstRecipeFor(Blocks.nether_brick_fence);
		}

		if (ConfigBlocksItems.replaceOldBoats && ConfigBlocksItems.enableNewBoats) {
			if (!ModsList.GTNH.isLoaded()) {
				removeFirstRecipeFor(Items.boat);
			}
			Items.boat.setTextureName("oak_boat");
		}

		if (ConfigFunctions.enableExtraBurnableBlocks) {
			Blocks.fire.setFireInfo(Blocks.fence_gate, 5, 20);
			Blocks.fire.setFireInfo(Blocks.fence, 5, 20);
			Blocks.fire.setFireInfo(Blocks.deadbush, 60, 100);
			Blocks.fire.setFireInfo(Blocks.acacia_stairs, 5, 20);
			Blocks.fire.setFireInfo(Blocks.dark_oak_stairs, 5, 20);
		}

		for (ModBlocks[] woolBlocks : new ModBlocks[][]{ModBlocks.WOOL_STAIRS, ModBlocks.WOOL_SLABS, {ModBlocks.DOUBLE_WOOL_SLAB, ModBlocks.DOUBLE_WOOL_SLAB_2, ModBlocks.DRIED_KELP_BLOCK}}) {
			for (ModBlocks block : woolBlocks) {
				if (block.isEnabled()) {
					Blocks.fire.setFireInfo(block.get(), 30, 60);
				}
			}
		}

		for (ModBlocks wood : new ModBlocks[]{ModBlocks.MANGROVE_STAIRS, ModBlocks.CHERRY_STAIRS, ModBlocks.BAMBOO_STAIRS, ModBlocks.PALE_OAK_STAIRS, ModBlocks.POPLAR_STAIRS,
				ModBlocks.BAMBOO_MOSAIC_STAIRS, ModBlocks.BAMBOO_MOSAIC_SLAB, ModBlocks.DOUBLE_BAMBOO_MOSAIC_SLAB}) {
			setFireInfo(wood, 5, 20);
		}

		setPlantFireInfo();

		if (ModBlocks.DRIED_KELP_BLOCK.isEnabled()) {
			GameRegistry.registerFuelHandler(fuel -> fuel.getItem() == ModBlocks.DRIED_KELP_BLOCK.getItem() ? 4001 : 0);
		}

		if (ModItems.RABBIT_FOOT.isEnabled()) {
			PotionHelper.potionRequirements.put(Potion.jump.getId(), "0 & 1 & !2 & 3 & 3+6");
			PotionHelper.potionAmplifiers.put(Potion.jump.getId(), "5");
			Potion.jump.liquidColor = 0x22FF4C;
		}
		if (ConfigEnchantsPotions.modernEffectColors) {
			ModernEffectColors.apply();
		}

		if (ConfigFunctions.enableLangReplacements) {
			Blocks.wooden_button.setBlockName(Utils.getUnlocalisedName("oak_button"));
			Blocks.wooden_pressure_plate.setBlockName(Utils.getUnlocalisedName("oak_pressure_plate"));
			//The plants and the blocks of a mushroom share one name in 1.7.10
			Blocks.brown_mushroom.setBlockName(Utils.getUnlocalisedName("brown_mushroom_plant"));
			Blocks.red_mushroom.setBlockName(Utils.getUnlocalisedName("red_mushroom_plant"));
			Blocks.brown_mushroom_block.setBlockName(Utils.getUnlocalisedName("brown_mushroom"));
			Blocks.red_mushroom_block.setBlockName(Utils.getUnlocalisedName("red_mushroom"));
			//Neither do the block and the layers of snow in newer versions
			Blocks.snow.setBlockName(Utils.getUnlocalisedName("snow_block"));
		}

		if (ConfigBlocksItems.replaceOldBoats) {
			Items.boat.setUnlocalizedName(Utils.getUnlocalisedName("oak_boat"));
		}

		if (ConfigFunctions.fireworkRecipeFixes) {
			for (int i = 0; i < CraftingManager.getInstance().getRecipeList().size(); i++) {
				Object recipe = CraftingManager.getInstance().getRecipeList().get(i);
				if (recipe != null && recipe.getClass() == RecipeFireworks.class) {
					CraftingManager.getInstance().getRecipeList().remove(i);
					CraftingManager.getInstance().getRecipeList().add(i, new RecipeFixedFireworks());
					break;
				}
			}
		}
	}

	private static void registerOreDictionary() {
		OreDictionary.registerOre("chestWood", new ItemStack(Blocks.chest));
		OreDictionary.registerOre("bookshelfWood", new ItemStack(Blocks.bookshelf));
		OreDictionary.registerOre("doorWood", new ItemStack(Items.wooden_door));
		OreDictionary.registerOre("trapdoorWood", Blocks.trapdoor);
		OreDictionary.registerOre("fenceWood", new ItemStack(Blocks.fence));
		OreDictionary.registerOre("fenceGateWood", new ItemStack(Blocks.fence_gate));
		OreDictionary.registerOre("buttonWood", new ItemStack(Blocks.wooden_button));
		OreDictionary.registerOre("pressurePlateWood", new ItemStack(Blocks.wooden_pressure_plate));
		OreDictionary.registerOre("bedWood", new ItemStack(Items.bed));
		OreDictionary.registerOre("doorIron", new ItemStack(Items.iron_door));
		OreDictionary.registerOre("buttonStone", new ItemStack(Blocks.stone_button));
		OreDictionary.registerOre("pressurePlateStone", new ItemStack(Blocks.stone_pressure_plate));
		OreDictionary.registerOre("pressurePlateIron", new ItemStack(Blocks.heavy_weighted_pressure_plate));
		OreDictionary.registerOre("pressurePlateGold", new ItemStack(Blocks.light_weighted_pressure_plate));

		OreDictionary.registerOre("bowlWood", new ItemStack(Items.bowl));
		OreDictionary.registerOre("soulSand", Blocks.soul_sand);

		for (ModBlocks bed : ModBlocks.BEDS) {
			registerOre("bedWood", bed.get());
		}

		registerOre("treeLeaves", ModBlocks.LEAVES.newItemStack(1, OreDictionary.WILDCARD_VALUE));
		registerOre("treeLeaves", ModBlocks.POPLAR_LEAVES.newItemStack(1, OreDictionary.WILDCARD_VALUE));
		registerOre("treeLeaves", ModBlocks.AZALEA_LEAVES.newItemStack(1, OreDictionary.WILDCARD_VALUE));
		registerOre("treeSapling", ModBlocks.AZALEA.newItemStack(1, OreDictionary.WILDCARD_VALUE));

		registerOre("soulSoil", ModBlocks.SOUL_SOIL.get());

		registerOre("nuggetIron", ModItems.NUGGET_IRON.get());

		registerOre("foodMuttonraw", ModItems.MUTTON_RAW.get());
		registerOre("listAllmeatraw", ModItems.MUTTON_RAW.get());
		registerOre("listAllmuttonraw", ModItems.MUTTON_RAW.get());

		registerOre("foodMuttoncooked", ModItems.MUTTON_COOKED.get());
		registerOre("listAllmeatcooked", ModItems.MUTTON_COOKED.get());
		registerOre("listAllmuttoncooked", ModItems.MUTTON_COOKED.get());

		registerOre("listAllegg", ModItems.BROWN_EGG.get());
		registerOre("listAllegg", ModItems.BLUE_EGG.get());

		registerOre("listAllseed", ModItems.TORCHFLOWER_SEEDS.get());
		registerOre("listAllseed", ModItems.PITCHER_POD.get());
		registerOre("listAllfruit", ModItems.SWEET_BERRIES.get());
		registerOre("listAllberry", ModItems.SWEET_BERRIES.get());

		registerOre("cropPumpkin", ModBlocks.PUMPKIN.get());
		registerOre("listAllveggie", ModBlocks.PUMPKIN.get());

		for (ModBlocks flower : new ModBlocks[]{ModBlocks.CORNFLOWER, ModBlocks.LILY_OF_THE_VALLEY, ModBlocks.WITHER_ROSE, ModBlocks.ROSE, ModBlocks.TORCHFLOWER,
				ModBlocks.OPEN_EYEBLOSSOM, ModBlocks.CLOSED_EYEBLOSSOM}) {
			registerOre("flower", flower.get());
		}

		registerOre("sandstone", ModBlocks.RED_SANDSTONE.newItemStack(1, OreDictionary.WILDCARD_VALUE));

		registerOre("shardPrismarine", ModItems.PRISMARINE_SHARD.get());
		registerOre("crystalPrismarine", ModItems.PRISMARINE_CRYSTALS.get());
		registerOre("blockPrismarine", ModBlocks.PRISMARINE_BLOCK.newItemStack(1, OreDictionary.WILDCARD_VALUE));

		for (ModBlocks door : ModBlocks.DOORS) {
			registerOre("doorWood", door.get());
		}

		for (ModBlocks trapdoor : ModBlocks.TRAPDOORS) {
			registerOre("trapdoorWood", trapdoor.get());
		}

		for (ModBlocks fence : ModBlocks.FENCES) {
			registerOre("fenceWood", fence.get());
		}

		for (ModBlocks fenceGate : ModBlocks.FENCE_GATES) {
			registerOre("fenceGateWood", fenceGate.get());
		}

		for (ModBlocks button : ModBlocks.BUTTONS) {
			registerOre("buttonWood", button.get());
		}

		for (ModBlocks pressurePlate : ModBlocks.PRESSURE_PLATES) {
			registerOre("pressurePlateWood", pressurePlate.get());
		}

		registerOre("signWood", Items.sign);
		registerOre("signWood", ModItems.ITEM_SIGN_SPRUCE.get());
		registerOre("signWood", ModItems.ITEM_SIGN_BIRCH.get());
		registerOre("signWood", ModItems.ITEM_SIGN_JUNGLE.get());
		registerOre("signWood", ModItems.ITEM_SIGN_ACACIA.get());
		registerOre("signWood", ModItems.ITEM_SIGN_DARK_OAK.get());

		registerOre("signWood", ModBlocks.CRIMSON_SIGN.get());
		registerOre("signWood", ModBlocks.WARPED_SIGN.get());
		registerOre("signWood", ModBlocks.MANGROVE_SIGN.get());
		registerOre("signWood", ModBlocks.CHERRY_SIGN.get());
		registerOre("signWood", ModBlocks.BAMBOO_SIGN.get());
		registerOre("signWood", ModBlocks.PALE_OAK_SIGN.get());
		registerOre("signWood", ModBlocks.POPLAR_SIGN.get());

		if (ConfigExperiments.enableMangroveBlocks) {
			registerOre("treeSapling", ModBlocks.SAPLING.newItemStack(1, 0));
		}
		if (ConfigBlocksItems.enableCherryBlocks) {
			registerOre("treeSapling", ModBlocks.SAPLING.newItemStack(1, 1));
		}
		if (ConfigBlocksItems.enablePaleOakBlocks) {
			registerOre("treeSapling", ModBlocks.SAPLING.newItemStack(1, BlockModernSapling.PALE_OAK));
		}
		if (ConfigBlocksItems.enablePoplarBlocks) {
			registerOre("treeSapling", ModBlocks.SAPLING.newItemStack(1, BlockModernSapling.POPLAR));
		}

		for (ModBlocks slab : ModBlocks.WOOL_SLABS) {
			registerOre("slabWool", slab.newItemStack(1, OreDictionary.WILDCARD_VALUE));
		}
		for (ModBlocks stairs : ModBlocks.WOOL_STAIRS) {
			registerOre("stairWool", stairs.get());
		}

		for (int i = 0; i < modernWoodTypesEnabled.length; i++) {
			if (modernWoodTypesEnabled[i]) {
				registerOre("plankWood", ModBlocks.WOOD_PLANKS.newItemStack(1, i));
				registerOre("slabWood", ModBlocks.WOOD_SLAB.newItemStack(1, i));
				registerOre("fenceWood", ModBlocks.WOOD_FENCE.newItemStack(1, i));
			}
		}

		registerOre("stairWood", ModBlocks.CRIMSON_STAIRS.get());
		registerOre("stairWood", ModBlocks.WARPED_STAIRS.get());
		registerOre("stairWood", ModBlocks.MANGROVE_STAIRS.get());
		registerOre("stairWood", ModBlocks.CHERRY_STAIRS.get());
		registerOre("stairWood", ModBlocks.BAMBOO_STAIRS.get());
		registerOre("stairWood", ModBlocks.PALE_OAK_STAIRS.get());
		registerOre("stairWood", ModBlocks.POPLAR_STAIRS.get());

		// Log / Bark Variations
		for (int i = 0; i < 4; i++) {
			registerOre("logWood", ModBlocks.LOG_STRIPPED.newItemStack(1, i));
			registerOre("logWood", ModBlocks.LOG2_STRIPPED.newItemStack(1, i));
			registerOre("logWood", ModBlocks.WOOD_STRIPPED.newItemStack(1, i));
			registerOre("logWood", ModBlocks.WOOD2_STRIPPED.newItemStack(1, i));
			registerOre("logWood", ModBlocks.BARK.newItemStack(1, i));
			registerOre("logWood", ModBlocks.BARK2.newItemStack(1, i));

			if (ModsList.BIOMES_O_PLENTY.isLoaded()) {
				registerOre("logWood", ModBlocks.BOP_WOOD.newItemStack(1, i));
				registerOre("logWood", ModBlocks.BOP_WOOD2.newItemStack(1, i));
				registerOre("logWood", ModBlocks.BOP_WOOD3.newItemStack(1, i));
				registerOre("logWood", ModBlocks.BOP_WOOD4.newItemStack(1, i));

				if (ConfigBlocksItems.enableStrippedLogs) {
					registerOre("logWood", ModBlocks.BOP_LOG_STRIPPED.newItemStack(1, i));
					registerOre("logWood", ModBlocks.BOP_LOG_STRIPPED2.newItemStack(1, i));
					registerOre("logWood", ModBlocks.BOP_LOG_STRIPPED3.newItemStack(1, i));
					registerOre("logWood", ModBlocks.BOP_LOG_STRIPPED4.newItemStack(1, i));

					registerOre("logWood", ModBlocks.BOP_WOOD_STRIPPED.newItemStack(1, i));
					registerOre("logWood", ModBlocks.BOP_WOOD_STRIPPED2.newItemStack(1, i));
					registerOre("logWood", ModBlocks.BOP_WOOD_STRIPPED3.newItemStack(1, i));
					registerOre("logWood", ModBlocks.BOP_WOOD_STRIPPED4.newItemStack(1, i));
				}
			}

			if (ModsList.WITCHERY.isLoaded() && i != 3) {
				registerOre("logWood", ModBlocks.WITCHERY_WOOD.newItemStack(1, i));

				if (ConfigBlocksItems.enableStrippedLogs) {
					registerOre("logWood", ModBlocks.WITCHERY_LOG_STRIPPED.newItemStack(1, i));
					registerOre("logWood", ModBlocks.WITCHERY_WOOD_STRIPPED.newItemStack(1, i));
				}
			}

			if (i == 0
					|| (i == 1 && ConfigBlocksItems.enableStrippedLogs)
					|| (i == 2 && ConfigBlocksItems.enableBarkLogs)
					|| (i == 3 && ConfigBlocksItems.enableStrippedLogs && ConfigBlocksItems.enableBarkLogs)) {
				registerOre("logWood", ModBlocks.CRIMSON_STEM.newItemStack(1, i));
				registerOre("logWood", ModBlocks.WARPED_STEM.newItemStack(1, i));
				registerOre("logWood", ModBlocks.MANGROVE_LOG.newItemStack(1, i));
				registerOre("logWood", ModBlocks.CHERRY_LOG.newItemStack(1, i));
				registerOre("logWood", ModBlocks.PALE_OAK_LOG.newItemStack(1, i));
				registerOre("logWood", ModBlocks.POPLAR_LOG.newItemStack(1, i));
			}
		}

		registerOre("stoneGranite", ModBlocks.STONE.newItemStack(1, 1));
		registerOre("stoneDiorite", ModBlocks.STONE.newItemStack(1, 3));
		registerOre("stoneAndesite", ModBlocks.STONE.newItemStack(1, 5));
		registerOre("stoneGranitePolished", ModBlocks.STONE.newItemStack(1, 2));
		registerOre("stoneDioritePolished", ModBlocks.STONE.newItemStack(1, 4));
		registerOre("stoneAndesitePolished", ModBlocks.STONE.newItemStack(1, 6));

		registerOre("blockSlime", ModBlocks.SLIME.newItemStack());

		registerOre("trapdoorIron", ModBlocks.IRON_TRAPDOOR.get());

		registerOre("cropBeetroot", ModItems.BEETROOT.get());
		registerOre("listAllseed", ModItems.BEETROOT_SEEDS.get());
		registerOre("seedBeetroot", ModItems.BEETROOT_SEEDS.get());

		registerOre("foodRabbitraw", ModItems.RABBIT_RAW.newItemStack());
		registerOre("listAllmeatraw", ModItems.RABBIT_RAW.newItemStack());
		registerOre("listAllrabbitraw", ModItems.RABBIT_RAW.newItemStack());

		registerOre("foodRabbitcooked", ModItems.RABBIT_COOKED.newItemStack());
		registerOre("listAllmeatcooked", ModItems.RABBIT_COOKED.newItemStack());
		registerOre("listAllrabbitcooked", ModItems.RABBIT_COOKED.newItemStack());

		registerOre("brickEndStone", ModBlocks.END_BRICKS.get());

		registerOre("ingotNetherite", ModItems.NETHERITE_INGOT.get());
		registerOre("scrapDebris", ModItems.NETHERITE_SCRAP.get());
		registerOre("oreDebris", ModBlocks.ANCIENT_DEBRIS.get());
		registerOre("blockNetherite", ModBlocks.NETHERITE_BLOCK.get());

		registerOre("dye", ModItems.DYE.newItemStack(1, OreDictionary.WILDCARD_VALUE));
		registerOre("dyeWhite", ModItems.DYE.newItemStack());
		registerOre("dyeBlue", ModItems.DYE.newItemStack(1, 1));
		registerOre("dyeBrown", ModItems.DYE.newItemStack(1, 2));
		registerOre("dyeBlack", ModItems.DYE.newItemStack(1, 3));

		registerOre("oreCopper", ModBlocks.COPPER_ORE.newItemStack());
		registerOre("ingotCopper", ModItems.COPPER_INGOT.newItemStack());
		registerOre("nuggetCopper", ModItems.COPPER_NUGGET.newItemStack());
		registerOre("blockCopper", ModBlocks.COPPER_BLOCK.newItemStack());
		registerOre("blockCopperCut", ModBlocks.COPPER_BLOCK.newItemStack(1, 4));

		registerOre("cobblestone", ModBlocks.COBBLED_DEEPSLATE.newItemStack());

		registerOre("stone", ModBlocks.BASALT.newItemStack());
		registerOre("stone", ModBlocks.DEEPSLATE.newItemStack());
		registerOre("stone", ModBlocks.TUFF.newItemStack());

		registerOre("record", ModItems.PIGSTEP_RECORD.get());
		registerOre("record", ModItems.OTHERSIDE_RECORD.get());
		registerOre("record", ModItems.PRECIPICE_RECORD.get());
		registerOre("record", ModItems.CREATOR_MUSIC_BOX_RECORD.get());
		registerOre("record", ModItems.CREATOR_RECORD.get());
		registerOre("record", ModItems.TEARS_RECORD.get());
		registerOre("record", ModItems.LAVA_CHICKEN_RECORD.get());
		registerOre("record", ModItems.RELIC_RECORD.get());
		registerOre("record", ModItems.BOUNCE_RECORD.get());
		registerOre("record", ModItems.FLURRY_RECORD.get());
		registerOre("record", ModItems.FIVE_RECORD.get());

		registerOre("gemAmethyst", ModItems.AMETHYST_SHARD.get());
		registerOre("blockGlassTinted", ModBlocks.TINTED_GLASS.newItemStack());

		registerOre("cobblestone", ModBlocks.BLACKSTONE.get());
		registerOre("buttonStone", ModBlocks.POLISHED_BLACKSTONE_BUTTON.get());
		registerOre("pressurePlateStone", ModBlocks.POLISHED_BLACKSTONE_PRESSURE_PLATE.get());

		for (Map.Entry<String, ItemNewBoat.BoatInfo> entry : ItemNewBoat.BOAT_INFO.entrySet()) {
			String key = entry.getKey();
			if (key == null) continue;
			if (key.endsWith("_chest")) {
				registerOre("boatChestWood", entry.getValue().getBoatItem());
			} else {
				registerOre("boatWood", entry.getValue().getBoatItem());
			}
		}

		for (String waxString : IDegradable.waxStrings) {
			registerOre(waxString, ModItems.HONEYCOMB.get());
		}

		if (ConfigBlocksItems.enableColourfulBeacons && ModsList.TINKERS_CONSTRUCT.isLoaded()) { //TCon lacks proper tagging for their glass; let's add the right tags so beacons can see it
			Block glassBlock = GameRegistry.findBlock("TConstruct", "GlassBlock.StainedClear");
			Block glassPane = GameRegistry.findBlock("TConstruct", "GlassPaneClearStained");
			OreDictionary.registerOre("blockGlass", new ItemStack(glassBlock, 1, OreDictionary.WILDCARD_VALUE));
			OreDictionary.registerOre("paneGlass", new ItemStack(glassPane, 1, OreDictionary.WILDCARD_VALUE));
			for (int i = 0; i < ore_dyes.length; i++) {
				String capitalizedColor = ore_dyes[15 - i].substring(3);
				OreDictionary.registerOre("blockGlass" + capitalizedColor, new ItemStack(glassBlock, 1, i));
				OreDictionary.registerOre("paneGlass" + capitalizedColor, new ItemStack(glassPane, 1, i));
			}
		}

		registerOre("rawCopper", ModItems.RAW_ORE.newItemStack());
		registerOre("blockRawCopper", ModBlocks.RAW_ORE_BLOCK.newItemStack());
		registerOre("rawIron", ModItems.RAW_ORE.newItemStack(1, 1));
		registerOre("blockRawIron", ModBlocks.RAW_ORE_BLOCK.newItemStack(1, 1));
		registerOre("rawGold", ModItems.RAW_ORE.newItemStack(1, 2));
		registerOre("blockRawGold", ModBlocks.RAW_ORE_BLOCK.newItemStack(1, 2));

		if (ConfigFunctions.registerRawItemAsOre) {
			registerOre("oreCopper", ModItems.RAW_ORE.newItemStack()); //Todo: the registration of copper raw ore should be conditional because it is a configurable meta value, I may make the raw ore class itself provide enabled metas.
			registerOre("oreIron", ModItems.RAW_ORE.newItemStack(1, 1));
			registerOre("oreGold", ModItems.RAW_ORE.newItemStack(1, 2));
		}
	}

	/**
	 * Slab, stairs and wall of a block.
	 *
	 * @param shapeMeta metadata of the slab and wall
	 */
	private static void addShapesRecipes(ItemStack block, ModBlocks slab, ModBlocks stairs, ModBlocks wall, int shapeMeta) {
		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(slab.newItemStack(6, shapeMeta), "xxx", 'x', block);
		}
		addShapedRecipe(stairs.newItemStack(4), "x  ", "xx ", "xxx", 'x', block);
		addShapedRecipe(wall.newItemStack(6, shapeMeta), "xxx", "xxx", 'x', block);
	}

	/**
	 * Recipes of a stone which has polished, bricks and chiseled variants, in this order, in the same block.
	 */
	private static void addStoneFamilyRecipes(ModBlocks stone, ModBlocks slab, ModBlocks stairs, ModBlocks polishedStairs, ModBlocks brickStairs, ModBlocks wall) {
		addShapedRecipe(stone.newItemStack(4, 1), "xx", "xx", 'x', stone.newItemStack());
		addShapedRecipe(stone.newItemStack(4, 2), "xx", "xx", 'x', stone.newItemStack(1, 1));
		addShapedRecipe(stone.newItemStack(1, 3), "x", "x", 'x', slab.newItemStack());
		addShapesRecipes(stone.newItemStack(), slab, stairs, wall, 0);
		addShapesRecipes(stone.newItemStack(1, 1), slab, polishedStairs, wall, 1);
		addShapesRecipes(stone.newItemStack(1, 2), slab, brickStairs, wall, 2);
	}

	private static void registerNewBlockRecipes() {
		addStoneFamilyRecipes(ModBlocks.SULFUR, ModBlocks.SULFUR_SLAB, ModBlocks.SULFUR_STAIRS, ModBlocks.POLISHED_SULFUR_STAIRS, ModBlocks.SULFUR_BRICK_STAIRS, ModBlocks.SULFUR_WALL);
		addStoneFamilyRecipes(ModBlocks.CINNABAR, ModBlocks.CINNABAR_SLAB, ModBlocks.CINNABAR_STAIRS, ModBlocks.POLISHED_CINNABAR_STAIRS, ModBlocks.CINNABAR_BRICK_STAIRS, ModBlocks.CINNABAR_WALL);

		addShapedRecipe(ModBlocks.POLISHED_CALCITE.newItemStack(4), "xx", "xx", 'x', ModBlocks.CALCITE.newItemStack());
		addShapedRecipe(ModBlocks.POLISHED_CALCITE.newItemStack(4, 1), "xx", "xx", 'x', ModBlocks.POLISHED_CALCITE.newItemStack());
		addShapedRecipe(ModBlocks.CALCITE_PILLAR.newItemStack(2), "x", "x", 'x', ModBlocks.CALCITE.newItemStack());
		addShapesRecipes(ModBlocks.CALCITE.newItemStack(), ModBlocks.CALCITE_SLAB, ModBlocks.CALCITE_STAIRS, ModBlocks.CALCITE_WALL, 0);
		addShapesRecipes(ModBlocks.POLISHED_CALCITE.newItemStack(), ModBlocks.CALCITE_SLAB, ModBlocks.POLISHED_CALCITE_STAIRS, ModBlocks.CALCITE_WALL, 1);
		addShapesRecipes(ModBlocks.POLISHED_CALCITE.newItemStack(1, 1), ModBlocks.CALCITE_SLAB, ModBlocks.POLISHED_CALCITE_BRICK_STAIRS, ModBlocks.CALCITE_WALL, 2);

		addShapedRecipe(ModBlocks.PACKED_ICE_BRICKS.newItemStack(4), "xx", "xx", 'x', Blocks.packed_ice);
		addShapedRecipe(ModBlocks.PACKED_ICE_BRICKS.newItemStack(1, 1), "x", "x", 'x', ModBlocks.PACKED_ICE_BRICK_SLAB.newItemStack());
		addShapesRecipes(ModBlocks.PACKED_ICE_BRICKS.newItemStack(), ModBlocks.PACKED_ICE_BRICK_SLAB, ModBlocks.PACKED_ICE_BRICK_STAIRS, ModBlocks.PACKED_ICE_BRICK_WALL, 0);

		addShapedRecipe(ModBlocks.SNOW_BRICKS.newItemStack(4), "xx", "xx", 'x', Blocks.snow);
		addShapesRecipes(ModBlocks.SNOW_BRICKS.newItemStack(), ModBlocks.SNOW_BRICK_SLAB, ModBlocks.SNOW_BRICK_STAIRS, ModBlocks.SNOW_BRICK_WALL, 0);

		addShapedRecipe(ModBlocks.RESIN_BRICKS.newItemStack(1, 1), "x", "x", 'x', ModBlocks.RESIN_BRICK_SLAB.newItemStack());
		addShapesRecipes(ModBlocks.RESIN_BRICKS.newItemStack(), ModBlocks.RESIN_BRICK_SLAB, ModBlocks.RESIN_BRICK_STAIRS, ModBlocks.RESIN_BRICK_WALL, 0);

		for (int color = 0; color < 16; color++) {
			if (!ModsList.GTNH.isLoaded()) {
				addShapedRecipe(ModBlocks.CONCRETE_SLABS[color / 8].newItemStack(6, color % 8), "xxx", 'x', ModBlocks.CONCRETE.newItemStack(1, color));
				addShapedRecipe(ModBlocks.WOOL_SLABS[color / 8].newItemStack(6, color % 8), "xxx", 'x', new ItemStack(Blocks.wool, 1, color));
			}
			addShapedRecipe(ModBlocks.CONCRETE_STAIRS[color].newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.CONCRETE.newItemStack(1, color));
			addShapedRecipe(ModBlocks.WOOL_STAIRS[color].newItemStack(4), "x  ", "xx ", "xxx", 'x', new ItemStack(Blocks.wool, 1, color));
			addShapelessRecipe(ModBlocks.WOOL_SLABS[color / 8].newItemStack(1, color % 8), ore_dyes[15 - color], getOtherColors(color, other -> ModBlocks.WOOL_SLABS[other / 8].newItemStack(1, other % 8)));
			addShapelessRecipe(ModBlocks.WOOL_STAIRS[color].newItemStack(), ore_dyes[15 - color], "stairWool");
		}

		addShapedRecipe(ModBlocks.LODESTONE.newItemStack(), "xxx", "xix", "xxx", 'x', new ItemStack(Blocks.stonebrick, 1, 3), 'i', "ingotIron");
		addShapelessRecipe(new ItemStack(Items.pumpkin_seeds, 4), ModBlocks.PUMPKIN.newItemStack());
		addShapelessRecipe(new ItemStack(Items.pumpkin_pie), ModBlocks.PUMPKIN.newItemStack(), Items.sugar, Items.egg);
		for (ModItems egg : new ModItems[]{ModItems.BROWN_EGG, ModItems.BLUE_EGG}) {
			addShapedRecipe(new ItemStack(Items.cake), "MMM", "SES", "WWW", 'M', Items.milk_bucket, 'S', Items.sugar, 'E', egg.newItemStack(), 'W', Items.wheat);
			addShapelessRecipe(new ItemStack(Items.pumpkin_pie), Blocks.pumpkin, Items.sugar, egg.newItemStack());
			addShapelessRecipe(new ItemStack(Items.pumpkin_pie), ModBlocks.PUMPKIN.newItemStack(), Items.sugar, egg.newItemStack());
		}

		addPlantAndCaveRecipes();
	}

	private static void addPlantAndCaveRecipes() {
		addShapelessRecipe(new ItemStack(Items.dye, 2, 6), ModBlocks.PITCHER_PLANT.newItemStack());
		addShapelessRecipe(new ItemStack(Items.dye, 1, 8), ModBlocks.CLOSED_EYEBLOSSOM.newItemStack());
		addShapelessRecipe(new ItemStack(Items.dye, 1, 14), ModBlocks.OPEN_EYEBLOSSOM.newItemStack());
		addShapelessRecipe(new ItemStack(Items.dye, 1, 14), ModBlocks.TORCHFLOWER.newItemStack());
		addShapelessRecipe(new ItemStack(Items.dye, 1, 9), ModBlocks.CACTUS_FLOWER.newItemStack());
		addShapelessRecipe(new ItemStack(Items.dye, 1, 11), ModBlocks.GOLDEN_DANDELION.newItemStack());
		addShapelessRecipe(new ItemStack(Items.dye, 1, 11), ModBlocks.WILDFLOWERS.newItemStack());

		addShapedRecipe(ModBlocks.GOLDEN_DANDELION.newItemStack(), "xxx", "xfx", "xxx", 'x', "nuggetGold", 'f', new ItemStack(Blocks.yellow_flower));
		addShapedRecipe(ModBlocks.PALE_MOSS_CARPET.newItemStack(3), "xx", 'x', ModBlocks.PALE_MOSS_BLOCK.newItemStack());

		addShapedRecipe(ModBlocks.RESIN_BLOCK.newItemStack(), "xxx", "xxx", "xxx", 'x', ModBlocks.RESIN_CLUMP.newItemStack());
		addShapelessRecipe(ModBlocks.RESIN_CLUMP.newItemStack(9), ModBlocks.RESIN_BLOCK.newItemStack());
		addSmelting(ModBlocks.RESIN_CLUMP.newItemStack(), ModItems.RESIN_BRICK.newItemStack(), 0.1F);
		addShapedRecipe(ModBlocks.DRIED_KELP_BLOCK.newItemStack(), "xxx", "xxx", "xxx", 'x', ModItems.DRIED_KELP.newItemStack());
		addShapelessRecipe(ModItems.DRIED_KELP.newItemStack(9), ModBlocks.DRIED_KELP_BLOCK.newItemStack());
		addSmelting(ModBlocks.KELP.newItemStack(), ModItems.DRIED_KELP.newItemStack(), 0.1F);
		addSmelting(ModBlocks.SEA_PICKLE.newItemStack(), new ItemStack(Items.dye, 1, 10), 0.1F);
		addShapedRecipe(ModBlocks.CONDUIT.newItemStack(), "xxx", "xhx", "xxx", 'x', ModItems.NAUTILUS_SHELL.newItemStack(), 'h', ModItems.HEART_OF_THE_SEA.newItemStack());
		addShapedRecipe(ModBlocks.DRIED_GHAST.newItemStack(), "xxx", "xsx", "xxx", 'x', Items.ghast_tear, 's', Blocks.soul_sand);
		addShapedRecipe(ModBlocks.CREAKING_HEART.newItemStack(), "l", "r", "l", 'l', ModBlocks.PALE_OAK_LOG.newItemStack(), 'r', ModBlocks.RESIN_BLOCK.newItemStack());
		addShapedRecipe(ModItems.BRUSH.newItemStack(), "f", "c", "s", 'f', Items.feather, 'c', "ingotCopper", 's', "stickWood");
		addShapedRecipe(ModItems.CROSSBOW.newItemStack(), "#&#", "~$~", " # ", '#', "stickWood", '&', "ingotIron", '~', Items.string, '$', Blocks.tripwire_hook);
		addShapedRecipe(ModItems.SPECTRAL_ARROW.newItemStack(2), " # ", "#X#", " # ", '#', "dustGlowstone", 'X', Items.arrow);
		addShapelessRecipe(ModItems.GLOW_ITEM_FRAME.newItemStack(), Items.item_frame, ModItems.GLOW_INK_SAC.newItemStack());
		addShapedRecipe(ModItems.MACE.newItemStack(), "#", "I", '#', ModBlocks.HEAVY_CORE.newItemStack(), 'I', ModItems.BREEZE_ROD.newItemStack());
		addEquipmentRecipes();
		addShapelessRecipe(ModItems.WIND_CHARGE.newItemStack(4), ModItems.BREEZE_ROD.newItemStack());
		addShapedRecipe(ModItems.TURTLE_HELMET.newItemStack(), "xxx", "x x", 'x', ModItems.TURTLE_SCUTE.newItemStack());
		if (ConfigExperiments.enableWarpedBlocks) {
			addShapedRecipe(ModItems.WARPED_FUNGUS_ON_A_STICK.newItemStack(), "f ", " w", 'f', Items.fishing_rod, 'w', ModBlocks.NETHER_FUNGUS.newItemStack(1, 1));
		}
		if (ModItems.WOLF_ARMOR.isEnabled()) {
			addShapedRecipe(ModItems.WOLF_ARMOR.newItemStack(), "x  ", "xxx", "x x", 'x', ModItems.ARMADILLO_SCUTE.newItemStack());
		}
		if (ModItems.SHIELD.isEnabled()) {
			addShapedRecipe(ModItems.SHIELD.newItemStack(), "wiw", "www", " w ", 'w', "plankWood", 'i', "ingotIron");
			if (ModBlocks.BANNER.isEnabled()) {
				RecipeSorter.register(Reference.MOD_ID + ".RecipeShieldDecoration", RecipeShieldDecoration.class, Category.SHAPELESS, "after:minecraft:shapeless");
				GameRegistry.addRecipe(new RecipeShieldDecoration());
			}
		}
		if (ModItems.BUNDLE.isEnabled()) {
			addShapedRecipe(ModItems.BUNDLE.newItemStack(), "s", "l", 's', Items.string, 'l', Items.leather);
			RecipeSorter.register(Reference.MOD_ID + ".RecipeBundleDye", RecipeBundleDye.class, Category.SHAPELESS, "after:minecraft:shapeless");
			for (int i = 0; i < dye_names.length; i++) {
				GameRegistry.addRecipe(new RecipeBundleDye(i));
			}
		}
		addShapedRecipe(ModItems.SPYGLASS.newItemStack(), "a", "c", "c", 'a', ModItems.AMETHYST_SHARD.isEnabled() ? ModItems.AMETHYST_SHARD.newItemStack() : new ItemStack(Blocks.glass_pane), 'c', ModItems.COPPER_INGOT.isEnabled() ? "ingotCopper" : "ingotIron");
		addShapedRecipe(ModItems.RECOVERY_COMPASS.newItemStack(), "eee", "ece", "eee", 'e', ModItems.ECHO_SHARD.newItemStack(), 'c', Items.compass);
		if (ModItems.WOLF_ARMOR.isEnabled() || ModItems.LEATHER_HORSE_ARMOR.isEnabled()) {
			RecipeSorter.register(Reference.MOD_ID + ".RecipeArmorDye", RecipeArmorDye.class, Category.SHAPELESS, "after:minecraft:shapeless");
			GameRegistry.addRecipe(new RecipeArmorDye());
		}
		if (ModItems.CUSHION.isEnabled()) {
			for (int i = 0; i < dye_names.length; i++) {
				ModBlocks slab = ModBlocks.WOOL_SLABS[i / 8];
				addShapedRecipe(ModItems.CUSHION.newItemStack(1, i), "xxx", 'x', slab.isEnabled() ? slab.newItemStack(1, i % 8) : new ItemStack(Blocks.carpet, 1, i));
				addShapelessRecipe(ModItems.CUSHION.newItemStack(1, i), ModItems.CUSHION.newItemStack(1, OreDictionary.WILDCARD_VALUE), ore_dyes[15 - i]);
			}
			GameRegistry.registerFuelHandler(fuel -> fuel.getItem() == ModItems.CUSHION.get() ? 50 : 0);
		}
		if (ModItems.HARNESS.isEnabled()) {
			for (int i = 0; i < dye_names.length; i++) {
				addShapedRecipe(ModItems.HARNESS.newItemStack(1, i), "lll", "gwg", 'l', Items.leather, 'g', "blockGlassColorless", 'w', new ItemStack(Blocks.wool, 1, i));
				addShapelessRecipe(ModItems.HARNESS.newItemStack(1, i), ModItems.HARNESS.newItemStack(1, OreDictionary.WILDCARD_VALUE), ore_dyes[15 - i]);
			}
		}
		if (ConfigFunctions.enableModernFishing) {
			FishingRules.changeLoot();
		}
		if (ModItems.NAUTILUS_SHELL.isEnabled()) {
			FishingHooks.addTreasure(new WeightedRandomFishable(ModItems.NAUTILUS_SHELL.newItemStack(), 1));
		}

		addShapedRecipe(ModBlocks.RESIN_BRICKS.newItemStack(), "xx", "xx", 'x', ModItems.RESIN_BRICK.newItemStack());

		addShapedRecipe(ModBlocks.SULFUR.newItemStack(), "xx", "xx", 'x', ModBlocks.SULFUR_SPIKE.newItemStack());
		addShapedRecipe(ModBlocks.POTENT_SULFUR.newItemStack(), "xxx", "xxx", "xxx", 'x', ModBlocks.SULFUR.newItemStack());

		if (ModBlocks.LEAF_LITTER.isEnabled()) {
			addSmelting(new ItemStack(Blocks.leaves, 1, OreDictionary.WILDCARD_VALUE), ModBlocks.LEAF_LITTER.newItemStack(), 0.1F);
			addSmelting(new ItemStack(Blocks.leaves2, 1, OreDictionary.WILDCARD_VALUE), ModBlocks.LEAF_LITTER.newItemStack(), 0.1F);
			for (ModBlocks leaves : new ModBlocks[] {ModBlocks.LEAVES, ModBlocks.AZALEA_LEAVES, ModBlocks.POPLAR_LEAVES}) {
				addSmelting(leaves.newItemStack(1, OreDictionary.WILDCARD_VALUE), ModBlocks.LEAF_LITTER.newItemStack(), 0.1F);
			}
			GameRegistry.registerFuelHandler(fuel -> fuel.getItem() == ModBlocks.LEAF_LITTER.getItem() ? 100 : 0);
		}
	}

	private static void registerFurnitureRecipes() {
		for (int color = 0; color < dye_names.length; color++) {
			addShapelessRecipe(ModBlocks.CANDLES[color + 1].newItemStack(), ModBlocks.CANDLE.newItemStack(), ore_dyes[15 - color]);
		}
		Block chain = ModBlocks.CHAIN.isEnabled() ? ModBlocks.CHAIN.get() : Blocks.iron_bars;
		for (WoodVariant wood : WoodVariant.values()) {
			ItemStack log = wood.getStrippedLog();
			addShapedRecipe(ModBlocks.HANGING_SIGNS[wood.ordinal()].newItemStack(6), "c c", "xxx", "xxx", 'c', chain, 'x', log);
			ModBlocks shelf = ModBlocks.SHELVES[wood.ordinal()];
			addShapedRecipe(shelf.newItemStack(6), "xxx", "   ", "xxx", 'x', log);
			if (wood.isFlammable()) {
				setFireInfo(shelf, 30, 20);
			}
		}
		addShapedRecipe(ModBlocks.CAMPFIRE.newItemStack(), " s ", "scs", "lll", 's', "stickWood", 'c', new ItemStack(Items.coal, 1, OreDictionary.WILDCARD_VALUE), 'l', "logWood");
		addShapedRecipe(ModBlocks.SOUL_CAMPFIRE.newItemStack(), " s ", "scs", "lll", 's', "stickWood", 'c', Blocks.soul_sand, 'l', "logWood");
		addShapedRecipe(ModBlocks.SOUL_CAMPFIRE.newItemStack(), " s ", "scs", "lll", 's', "stickWood", 'c', ModBlocks.SOUL_SOIL.get(), 'l', "logWood");
		addShapedRecipe(ModBlocks.CHISELED_BOOKSHELF.newItemStack(), "ppp", "sss", "ppp", 'p', "plankWood", 's', "slabWood");
		addShapedRecipe(ModBlocks.CRAFTER.newItemStack(), "iii", "ici", "rdr", 'i', "ingotIron", 'c', Blocks.crafting_table, 'r', "dustRedstone", 'd', Blocks.dropper);
		addShapedRecipe(ModBlocks.GRINDSTONE.newItemStack(), "sxs", "p p", 's', "stickWood", 'x', getEnabledOr(ModBlocks.STONE_SLAB, Blocks.stone_slab), 'p', "plankWood");
		addShapedRecipe(ModBlocks.LECTERN.newItemStack(), "sss", " b ", " s ", 's', "slabWood", 'b', Blocks.bookshelf);
		addShapedRecipe(ModBlocks.RESPAWN_ANCHOR.newItemStack(), "ooo", "ggg", "ooo", 'o', ModBlocks.CRYING_OBSIDIAN.newItemStack(), 'g', Blocks.glowstone);
		addShapedRecipe(ModBlocks.SCAFFOLDING.newItemStack(6), "bsb", "b b", "b b", 'b', ModItems.BAMBOO.newItemStack(), 's', Items.string);
		addShapedRecipe(ModBlocks.STRAW_BED.newItemStack(4), "hhh", 'h', Blocks.hay_block);
		addShapedRecipe(ModBlocks.COPPER_CHEST.newItemStack(), "xxx", "xcx", "xxx", 'x', "ingotCopper", 'c', Blocks.chest);
		if (ModBlocks.DECORATED_POT.isEnabled()) {
			RecipeSorter.register(Reference.MOD_ID + ".RecipeDecoratedPot", RecipeDecoratedPot.class, Category.SHAPED, "after:minecraft:shaped");
			GameRegistry.addRecipe(new RecipeDecoratedPot());
		}
		setFireInfo(ModBlocks.LECTERN, 30, 20);
		setFireInfo(ModBlocks.SCAFFOLDING, 60, 60);
		setFireInfo(ModBlocks.STRAW_BED, 30, 60);
		setFireInfo(ModBlocks.TARGET, 15, 20);
		setFireInfo(ModBlocks.COMPOSTER, 5, 20);
		setFireInfo(ModBlocks.MANGROVE_ROOTS, 5, 20);
		if (ModBlocks.SCAFFOLDING.isEnabled()) {
			GameRegistry.registerFuelHandler(fuel -> fuel.getItem() == ModBlocks.SCAFFOLDING.getItem() ? 50 : 0);
		}
	}

	private static void setPlantFireInfo() {
		for (ModBlocks plant : new ModBlocks[] {ModBlocks.BUSH, ModBlocks.FIREFLY_BUSH, ModBlocks.SHORT_DRY_GRASS, ModBlocks.TALL_DRY_GRASS, ModBlocks.RED_SHRUB, ModBlocks.GOLDEN_DANDELION, ModBlocks.OPEN_EYEBLOSSOM,
				ModBlocks.CLOSED_EYEBLOSSOM, ModBlocks.TORCHFLOWER, ModBlocks.PITCHER_PLANT, ModBlocks.WILDFLOWERS, ModBlocks.LEAF_LITTER, ModBlocks.CACTUS_FLOWER, ModBlocks.SPORE_BLOSSOM, ModBlocks.SMALL_DRIPLEAF,
				ModBlocks.BIG_DRIPLEAF, ModBlocks.BIG_DRIPLEAF_STEM, ModBlocks.LILY_OF_THE_VALLEY, ModBlocks.CORNFLOWER, ModBlocks.WITHER_ROSE, ModBlocks.PINK_PETALS}) {
			setFireInfo(plant, 60, 100);
		}
		setFireInfo(ModBlocks.PALE_MOSS_BLOCK, 5, 100);
		setFireInfo(ModBlocks.PALE_MOSS_CARPET, 5, 100);
		setFireInfo(ModBlocks.PALE_HANGING_MOSS, 5, 100);
		setFireInfo(ModBlocks.HANGING_ROOTS, 30, 60);
		setFireInfo(ModBlocks.AZALEA, 30, 60);
		setFireInfo(ModBlocks.CAVE_VINE, 15, 60);
		setFireInfo(ModBlocks.CAVE_VINE_PLANT, 15, 60);
		setFireInfo(ModBlocks.GLOW_LICHEN, 15, 100);
	}

	private static void setFireInfo(ModBlocks block, int encouragement, int flammability) {
		if (block.isEnabled()) {
			Blocks.fire.setFireInfo(block.get(), encouragement, flammability);
		}
	}

	private static void registerRecipes() {
		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.OLD_GRAVEL.newItemStack(4), "xy", "yx", 'x', ModBlocks.COARSE_DIRT.get(), 'y', Blocks.gravel);
		}

		if (ConfigFunctions.enableStoneBrickRecipes && !ModsList.GTNH.isLoaded()) {
			GameRegistry.addShapelessRecipe(new ItemStack(Blocks.mossy_cobblestone), new ItemStack(Blocks.cobblestone), new ItemStack(Blocks.vine));
			GameRegistry.addShapelessRecipe(new ItemStack(Blocks.stonebrick, 1, 1), new ItemStack(Blocks.stonebrick), new ItemStack(Blocks.vine));
			GameRegistry.addShapedRecipe(new ItemStack(Blocks.stonebrick, 1, 3), "x", "x", 'x', new ItemStack(Blocks.stone_slab, 1, 5));
			GameRegistry.addSmelting(new ItemStack(Blocks.stonebrick), new ItemStack(Blocks.stonebrick, 1, 2), 0.1F);
		}

		if (!ModsList.GTNH.isLoaded()) {
			GameRegistry.addShapelessRecipe(new ItemStack(Blocks.mossy_cobblestone), new ItemStack(Blocks.cobblestone), ModBlocks.MOSS_BLOCK.newItemStack());
			GameRegistry.addShapelessRecipe(new ItemStack(Blocks.stonebrick, 1, 1), new ItemStack(Blocks.stonebrick), ModBlocks.MOSS_BLOCK.newItemStack());
		}

		if (ConfigFunctions.enableRecipeForTotem) {
			addShapedRecipe(ModItems.TOTEM_OF_UNDYING.newItemStack(), "EBE", "GBG", " G ", 'E', "gemEmerald", 'G', "ingotGold", 'B', "blockGold");
		}

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.SLIME.newItemStack(), "xxx", "xxx", "xxx", 'x', new ItemStack(Items.slime_ball));
			addShapelessRecipe(new ItemStack(Items.slime_ball, 9), ModBlocks.SLIME.get());

			addShapedRecipe(ModBlocks.COARSE_DIRT.newItemStack(4), "xy", "yx", 'x', new ItemStack(Blocks.dirt), 'y', new ItemStack(Blocks.gravel));
		}

		addSmelting(ModItems.MUTTON_RAW.get(), ModItems.MUTTON_COOKED.newItemStack(), 0.35F);

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(new ItemStack(Items.iron_ingot), "xxx", "xxx", "xxx", 'x', "nuggetIron");
			addShapelessRecipe(ModItems.NUGGET_IRON.newItemStack(9), "ingotIron");
		}

		// Granite
		addShapelessRecipe(ModBlocks.STONE.newItemStack(1, 1), "gemQuartz", "stoneDiorite");
		addShapedRecipe(ModBlocks.STONE.newItemStack(4, 2), "xx", "xx", 'x', "stoneGranite");
		// Diorite
		addShapedRecipe(ModBlocks.STONE.newItemStack(2, 3), "xy", "yx", 'x', new ItemStack(Blocks.cobblestone), 'y', "gemQuartz");
		addShapedRecipe(ModBlocks.STONE.newItemStack(4, 4), "xx", "xx", 'x', "stoneDiorite");
		// Andesite
		addShapelessRecipe(ModBlocks.STONE.newItemStack(2, 5), new ItemStack(Blocks.cobblestone), "stoneDiorite");
		addShapedRecipe(ModBlocks.STONE.newItemStack(4, 6), "xx", "xx", 'x', "stoneAndesite");
		Block[] stone_stairs = new Block[]{ModBlocks.GRANITE_STAIRS.get(), ModBlocks.POLISHED_GRANITE_STAIRS.get(), ModBlocks.DIORITE_STAIRS.get(), ModBlocks.POLISHED_DIORITE_STAIRS.get(), ModBlocks.ANDESITE_STAIRS.get(), ModBlocks.POLISHED_ANDESITE_STAIRS.get()};
		for (int i = 0; i < stone_stairs.length; i++) { //TODO: Rewrite this, this seems needlessly convoluted
			String dictName = "stone" + StringUtils.capitalize(((BaseSlab) ModBlocks.STONE_SLAB_2.get()).types[(i / 2) * 2]) + (i % 2 == 1 ? "Polished" : "");
			if (!ModsList.GTNH.isLoaded()) {
				addShapedRecipe(ModBlocks.STONE_SLAB_2.newItemStack(6, i), "xxx", 'x', dictName);
			}
			addShapedRecipe(new ItemStack(stone_stairs[i], 4), "x  ", "xx ", "xxx", 'x', dictName);
			if (i % 2 == 1) {
				addShapedRecipe(ModBlocks.STONE_WALL_2.newItemStack(6, i == 5 ? 2 : i == 3 ? 1 : 0), "xxx", "xxx", 'x', ModBlocks.STONE.newItemStack(1, i));
			}
		}

		addShapedRecipe(ModBlocks.PRISMARINE_BLOCK.newItemStack(), "xx", "xx", 'x', "shardPrismarine");
		addShapedRecipe(ModBlocks.PRISMARINE_BLOCK.newItemStack(1, 1), "xxx", "xxx", "xxx", 'x', "shardPrismarine");
		addShapedRecipe(ModBlocks.PRISMARINE_BLOCK.newItemStack(1, 2), "xxx", "xyx", "xxx", 'x', "shardPrismarine", 'y', "dyeBlack");
		addShapedRecipe(ModBlocks.SEA_LANTERN.newItemStack(), "xyx", "yyy", "xyx", 'x', "shardPrismarine", 'y', "crystalPrismarine");

		addShapedRecipe(ModBlocks.PRISMARINE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.PRISMARINE_BLOCK.newItemStack());
		addShapedRecipe(ModBlocks.PRISMARINE_STAIRS_BRICK.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.PRISMARINE_BLOCK.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.PRISMARINE_STAIRS_DARK.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.PRISMARINE_BLOCK.newItemStack(1, 2));
		addShapedRecipe(ModBlocks.PRISMARINE_WALL.newItemStack(6), "xxx", "xxx", 'x', ModBlocks.PRISMARINE_BLOCK.newItemStack());

		for (int i = 0; i < 3; i++) {
			addShapedRecipe(ModBlocks.PRISMARINE_SLAB.newItemStack(6, i), "xxx", 'x', ModBlocks.PRISMARINE_BLOCK.newItemStack(1, i));
		}

		if (!ModsList.BOTANIA.isLoaded()) {
			addShapedRecipe(ModItems.PRISMARINE_SHARD.newItemStack(4), "xy", "zx", 'x', "gemQuartz", 'y', "dyeBlue", 'z', "dyeGreen");
			addShapedRecipe(ModItems.PRISMARINE_CRYSTALS.newItemStack(4), "xy", "yx", 'x', "gemQuartz", 'y', "dustGlowstone");
		}

		if (!ModsList.GTNH.isLoaded()) {
			Block[] metaBlocks = new Block[]{Blocks.stone, Blocks.mossy_cobblestone, Blocks.stonebrick, Blocks.sandstone};
			for (int i = 0; i < metaBlocks.length; i++) {
				addShapedRecipe(ModBlocks.STONE_SLAB.newItemStack(6, i), "xxx", 'x', new ItemStack(metaBlocks[i], 1, i != 0 ? i - 1 : i));
			}
			addShapedRecipe(new ItemStack(Blocks.stone_slab, 6, 0), "xxx", 'x', ModBlocks.SMOOTH_STONE.newItemStack());
		}

		addShapedRecipe(ModBlocks.STONE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', new ItemStack(Blocks.stone, 1, 0));
		addShapedRecipe(ModBlocks.MOSSY_COBBLESTONE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', new ItemStack(Blocks.mossy_cobblestone, 1, 0));
		addShapedRecipe(ModBlocks.MOSSY_STONE_BRICK_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', new ItemStack(Blocks.stonebrick, 1, 1));

		if (!ModsList.GTNH.isLoaded()) {
			//Bark to planks
			addShapedRecipe(new ItemStack(Blocks.planks, 4), "x", 'x', ModBlocks.BARK.newItemStack(1));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 1), "x", 'x', ModBlocks.BARK.newItemStack(1, 1));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 2), "x", 'x', ModBlocks.BARK.newItemStack(1, 2));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 3), "x", 'x', ModBlocks.BARK.newItemStack(1, 3));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 4), "x", 'x', ModBlocks.BARK2.newItemStack(1));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 5), "x", 'x', ModBlocks.BARK2.newItemStack(1, 1));

			//Stripped log to planks
			addShapedRecipe(new ItemStack(Blocks.planks, 4), "x", 'x', ModBlocks.LOG_STRIPPED.newItemStack(1));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 1), "x", 'x', ModBlocks.LOG_STRIPPED.newItemStack(1, 1));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 2), "x", 'x', ModBlocks.LOG_STRIPPED.newItemStack(1, 2));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 3), "x", 'x', ModBlocks.LOG_STRIPPED.newItemStack(1, 3));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 4), "x", 'x', ModBlocks.LOG2_STRIPPED.newItemStack(1));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 5), "x", 'x', ModBlocks.LOG2_STRIPPED.newItemStack(1, 1));

			//Stripped bark to planks
			addShapedRecipe(new ItemStack(Blocks.planks, 4), "x", 'x', ModBlocks.WOOD_STRIPPED.newItemStack(1));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 1), "x", 'x', ModBlocks.WOOD_STRIPPED.newItemStack(1, 1));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 2), "x", 'x', ModBlocks.WOOD_STRIPPED.newItemStack(1, 2));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 3), "x", 'x', ModBlocks.WOOD_STRIPPED.newItemStack(1, 3));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 4), "x", 'x', ModBlocks.WOOD2_STRIPPED.newItemStack(1));
			addShapedRecipe(new ItemStack(Blocks.planks, 4, 5), "x", 'x', ModBlocks.WOOD2_STRIPPED.newItemStack(1, 1));

			for (int i = 0; i < 4; i++) {
				addSmelting(ModBlocks.LOG_STRIPPED.newItemStack(1, i), new ItemStack(Items.coal, 1, 1), 0.15F);
				addSmelting(ModBlocks.LOG2_STRIPPED.newItemStack(1, i), new ItemStack(Items.coal, 1, 1), 0.15F);
				addSmelting(ModBlocks.WOOD_STRIPPED.newItemStack(1, i), new ItemStack(Items.coal, 1, 1), 0.15F);
				addSmelting(ModBlocks.WOOD2_STRIPPED.newItemStack(1, i), new ItemStack(Items.coal, 1, 1), 0.15F);
				addSmelting(ModBlocks.BARK.newItemStack(1, i), new ItemStack(Items.coal, 1, 1), 0.15F);
				addSmelting(ModBlocks.BARK2.newItemStack(1, i), new ItemStack(Items.coal, 1, 1), 0.15F);

				addSmelting(ModBlocks.MANGROVE_LOG.newItemStack(1, i), new ItemStack(Items.coal, 1, 1), 0.15F);
				addSmelting(ModBlocks.CHERRY_LOG.newItemStack(1, i), new ItemStack(Items.coal, 1, 1), 0.15F);
				addSmelting(ModBlocks.PALE_OAK_LOG.newItemStack(1, i), new ItemStack(Items.coal, 1, 1), 0.15F);
				addSmelting(ModBlocks.POPLAR_LOG.newItemStack(1, i), new ItemStack(Items.coal, 1, 1), 0.15F);
			}
		}

		//Logs to bark
		addShapedRecipe(ModBlocks.BARK.newItemStack(3), "xx", "xx", 'x', new ItemStack(Blocks.log, 1));
		addShapedRecipe(ModBlocks.BARK.newItemStack(3, 1), "xx", "xx", 'x', new ItemStack(Blocks.log, 1, 1));
		addShapedRecipe(ModBlocks.BARK.newItemStack(3, 2), "xx", "xx", 'x', new ItemStack(Blocks.log, 1, 2));
		addShapedRecipe(ModBlocks.BARK.newItemStack(3, 3), "xx", "xx", 'x', new ItemStack(Blocks.log, 1, 3));
		addShapedRecipe(ModBlocks.BARK2.newItemStack(3), "xx", "xx", 'x', new ItemStack(Blocks.log2, 1));
		addShapedRecipe(ModBlocks.BARK2.newItemStack(3, 1), "xx", "xx", 'x', new ItemStack(Blocks.log2, 1, 1));

		//Stripped logs to stripped bark
		addShapedRecipe(ModBlocks.WOOD_STRIPPED.newItemStack(3), "xx", "xx", 'x', ModBlocks.LOG_STRIPPED.newItemStack(1));
		addShapedRecipe(ModBlocks.WOOD_STRIPPED.newItemStack(3, 1), "xx", "xx", 'x', ModBlocks.LOG_STRIPPED.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.WOOD_STRIPPED.newItemStack(3, 2), "xx", "xx", 'x', ModBlocks.LOG_STRIPPED.newItemStack(1, 2));
		addShapedRecipe(ModBlocks.WOOD_STRIPPED.newItemStack(3, 3), "xx", "xx", 'x', ModBlocks.LOG_STRIPPED.newItemStack(1, 3));
		addShapedRecipe(ModBlocks.WOOD2_STRIPPED.newItemStack(3), "xx", "xx", 'x', ModBlocks.LOG2_STRIPPED.newItemStack(1));
		addShapedRecipe(ModBlocks.WOOD2_STRIPPED.newItemStack(3, 1), "xx", "xx", 'x', ModBlocks.LOG2_STRIPPED.newItemStack(1, 1));

		if (!ModsList.GTNH.isLoaded()) {
			//New logs, bark, stripped log and stripped bark to planks
			addShapedRecipe(ModBlocks.WOOD_PLANKS.newItemStack(4), "x", 'x', ModBlocks.CRIMSON_STEM.newItemStack(1, OreDictionary.WILDCARD_VALUE));
			addShapedRecipe(ModBlocks.WOOD_PLANKS.newItemStack(4, 1), "x", 'x', ModBlocks.WARPED_STEM.newItemStack(1, OreDictionary.WILDCARD_VALUE));
			addShapedRecipe(ModBlocks.WOOD_PLANKS.newItemStack(4, 2), "x", 'x', ModBlocks.MANGROVE_LOG.newItemStack(1, OreDictionary.WILDCARD_VALUE));
			addShapedRecipe(ModBlocks.WOOD_PLANKS.newItemStack(4, 3), "x", 'x', ModBlocks.CHERRY_LOG.newItemStack(1, OreDictionary.WILDCARD_VALUE));
			addShapedRecipe(ModBlocks.WOOD_PLANKS.newItemStack(2, 4), "x", 'x', ModBlocks.BAMBOO_BLOCK.newItemStack(1, OreDictionary.WILDCARD_VALUE));
			addShapedRecipe(ModBlocks.WOOD_PLANKS.newItemStack(4, 5), "x", 'x', ModBlocks.PALE_OAK_LOG.newItemStack(1, OreDictionary.WILDCARD_VALUE));
			addShapedRecipe(ModBlocks.WOOD_PLANKS.newItemStack(4, 6), "x", 'x', ModBlocks.POPLAR_LOG.newItemStack(1, OreDictionary.WILDCARD_VALUE));
		}

		if (ConfigBlocksItems.enableStrippedLogs && ConfigBlocksItems.enableBarkLogs) {
			//New stripped logs to new stripped bark
			addShapedRecipe(ModBlocks.CRIMSON_STEM.newItemStack(3, 3), "xx", "xx", 'x', ModBlocks.CRIMSON_STEM.newItemStack(2, 2));
			addShapedRecipe(ModBlocks.WARPED_STEM.newItemStack(3, 3), "xx", "xx", 'x', ModBlocks.WARPED_STEM.newItemStack(2, 2));
			addShapedRecipe(ModBlocks.MANGROVE_LOG.newItemStack(3, 3), "xx", "xx", 'x', ModBlocks.MANGROVE_LOG.newItemStack(2, 2));
			addShapedRecipe(ModBlocks.CHERRY_LOG.newItemStack(3, 3), "xx", "xx", 'x', ModBlocks.CHERRY_LOG.newItemStack(2, 2));
			addShapedRecipe(ModBlocks.PALE_OAK_LOG.newItemStack(3, 3), "xx", "xx", 'x', ModBlocks.PALE_OAK_LOG.newItemStack(2, 2));
			addShapedRecipe(ModBlocks.POPLAR_LOG.newItemStack(3, 3), "xx", "xx", 'x', ModBlocks.POPLAR_LOG.newItemStack(2, 2));
		}

		if (ConfigBlocksItems.enableBarkLogs) {
			//New logs to new bark
			addShapedRecipe(ModBlocks.CRIMSON_STEM.newItemStack(3, 1), "xx", "xx", 'x', ModBlocks.CRIMSON_STEM.newItemStack(1));
			addShapedRecipe(ModBlocks.WARPED_STEM.newItemStack(3, 1), "xx", "xx", 'x', ModBlocks.WARPED_STEM.newItemStack(1));
			addShapedRecipe(ModBlocks.MANGROVE_LOG.newItemStack(3, 1), "xx", "xx", 'x', ModBlocks.MANGROVE_LOG.newItemStack(1));
			addShapedRecipe(ModBlocks.CHERRY_LOG.newItemStack(3, 1), "xx", "xx", 'x', ModBlocks.CHERRY_LOG.newItemStack(1));
			addShapedRecipe(ModBlocks.PALE_OAK_LOG.newItemStack(3, 1), "xx", "xx", 'x', ModBlocks.PALE_OAK_LOG.newItemStack(1));
			addShapedRecipe(ModBlocks.POPLAR_LOG.newItemStack(3, 1), "xx", "xx", 'x', ModBlocks.POPLAR_LOG.newItemStack(1));
		}

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.FENCE_SPRUCE.newItemStack(3), "xyx", "xyx", 'x', new ItemStack(Blocks.planks, 1, 1), 'y', "stickWood");
			addShapedRecipe(ModBlocks.FENCE_BIRCH.newItemStack(3), "xyx", "xyx", 'x', new ItemStack(Blocks.planks, 1, 2), 'y', "stickWood");
			addShapedRecipe(ModBlocks.FENCE_JUNGLE.newItemStack(3), "xyx", "xyx", 'x', new ItemStack(Blocks.planks, 1, 3), 'y', "stickWood");
			addShapedRecipe(ModBlocks.FENCE_ACACIA.newItemStack(3), "xyx", "xyx", 'x', new ItemStack(Blocks.planks, 1, 4), 'y', "stickWood");
			addShapedRecipe(ModBlocks.FENCE_DARK_OAK.newItemStack(3), "xyx", "xyx", 'x', new ItemStack(Blocks.planks, 1, 5), 'y', "stickWood");

			if (ConfigExperiments.enableCrimsonBlocks) {
				addShapedRecipe(ModBlocks.WOOD_FENCE.newItemStack(3), "xyx", "xyx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1), 'y', "stickWood");
				addShapedRecipe(ModBlocks.WOOD_SLAB.newItemStack(6, 0), "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 0));
			}
			if (ConfigExperiments.enableWarpedBlocks) {
				addShapedRecipe(ModBlocks.WOOD_FENCE.newItemStack(3, 1), "xyx", "xyx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 1), 'y', "stickWood");
				addShapedRecipe(ModBlocks.WOOD_SLAB.newItemStack(6, 1), "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 1));
			}
			if (ConfigExperiments.enableMangroveBlocks) {
				addShapedRecipe(ModBlocks.WOOD_FENCE.newItemStack(3, 2), "xyx", "xyx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 2), 'y', "stickWood");
				addShapedRecipe(ModBlocks.WOOD_SLAB.newItemStack(6, 2), "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 2));
			}
			if (ConfigBlocksItems.enableCherryBlocks) {
				addShapedRecipe(ModBlocks.WOOD_FENCE.newItemStack(3, 3), "xyx", "xyx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 3), 'y', "stickWood");
				addShapedRecipe(ModBlocks.WOOD_SLAB.newItemStack(6, 3), "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 3));
			}
			if (ConfigBlocksItems.enableBambooBlocks) {
				addShapedRecipe(ModBlocks.WOOD_FENCE.newItemStack(3, 4), "xyx", "xyx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 4), 'y', "stickWood");
				addShapedRecipe(ModBlocks.WOOD_SLAB.newItemStack(6, 4), "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 4));
			}
			if (ConfigBlocksItems.enablePaleOakBlocks) {
				addShapedRecipe(ModBlocks.WOOD_FENCE.newItemStack(3, 5), "xyx", "xyx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 5), 'y', "stickWood");
				addShapedRecipe(ModBlocks.WOOD_SLAB.newItemStack(6, 5), "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 5));
			}
			if (ConfigBlocksItems.enablePoplarBlocks) {
				addShapedRecipe(ModBlocks.WOOD_FENCE.newItemStack(3, 6), "xyx", "xyx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 6), 'y', "stickWood");
				addShapedRecipe(ModBlocks.WOOD_SLAB.newItemStack(6, 6), "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 6));
			}
		}

		addShapedRecipe(ModBlocks.CRIMSON_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 0));
		addShapedRecipe(ModBlocks.WARPED_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.MANGROVE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 2));
		addShapedRecipe(ModBlocks.CHERRY_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 3));
		addShapedRecipe(ModBlocks.BAMBOO_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 4));
		addShapedRecipe(ModBlocks.PALE_OAK_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 5));
		addShapedRecipe(ModBlocks.POPLAR_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 6));

		addShapedRecipe(ModBlocks.BAMBOO_BLOCK.newItemStack(), "bbb", "bbb", "bbb", 'b', ModItems.BAMBOO.newItemStack());
		addShapedRecipe(new ItemStack(Items.stick), "b", "b", 'b', ModItems.BAMBOO.newItemStack());

		// Bamboo Mosaic
		addShapedRecipe(ModBlocks.BAMBOO_MOSAIC.newItemStack(1, 0), "x", "x", 'x', ModBlocks.WOOD_SLAB.newItemStack(1, 4));
		addShapedRecipe(ModBlocks.BAMBOO_MOSAIC_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.BAMBOO_MOSAIC.newItemStack(1, 0));
		addShapedRecipe(ModBlocks.BAMBOO_MOSAIC_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.BAMBOO_MOSAIC.newItemStack(1, 0));

		addShapedRecipe(ModBlocks.FENCE_GATE_SPRUCE.newItemStack(), "yxy", "yxy", 'x', new ItemStack(Blocks.planks, 1, 1), 'y', "stickWood");
		addShapedRecipe(ModBlocks.FENCE_GATE_BIRCH.newItemStack(), "yxy", "yxy", 'x', new ItemStack(Blocks.planks, 1, 2), 'y', "stickWood");
		addShapedRecipe(ModBlocks.FENCE_GATE_JUNGLE.newItemStack(), "yxy", "yxy", 'x', new ItemStack(Blocks.planks, 1, 3), 'y', "stickWood");
		addShapedRecipe(ModBlocks.FENCE_GATE_ACACIA.newItemStack(), "yxy", "yxy", 'x', new ItemStack(Blocks.planks, 1, 4), 'y', "stickWood");
		addShapedRecipe(ModBlocks.FENCE_GATE_DARK_OAK.newItemStack(), "yxy", "yxy", 'x', new ItemStack(Blocks.planks, 1, 5), 'y', "stickWood");

		addShapedRecipe(ModBlocks.CRIMSON_FENCE_GATE.newItemStack(), "yxy", "yxy", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1), 'y', "stickWood");
		addShapedRecipe(ModBlocks.WARPED_FENCE_GATE.newItemStack(), "yxy", "yxy", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 1), 'y', "stickWood");
		addShapedRecipe(ModBlocks.MANGROVE_FENCE_GATE.newItemStack(), "yxy", "yxy", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 2), 'y', "stickWood");
		addShapedRecipe(ModBlocks.CHERRY_FENCE_GATE.newItemStack(), "yxy", "yxy", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 3), 'y', "stickWood");
		addShapedRecipe(ModBlocks.BAMBOO_FENCE_GATE.newItemStack(), "yxy", "yxy", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 4), 'y', "stickWood");
		addShapedRecipe(ModBlocks.PALE_OAK_FENCE_GATE.newItemStack(), "yxy", "yxy", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 5), 'y', "stickWood");
		addShapedRecipe(ModBlocks.POPLAR_FENCE_GATE.newItemStack(), "yxy", "yxy", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 6), 'y', "stickWood");

		int output = ConfigFunctions.enableDoorRecipeBuffs ? 3 : 1;
		addShapedRecipe(ModBlocks.DOOR_SPRUCE.newItemStack(output), "xx", "xx", "xx", 'x', new ItemStack(Blocks.planks, 1, 1));
		addShapedRecipe(ModBlocks.DOOR_BIRCH.newItemStack(output), "xx", "xx", "xx", 'x', new ItemStack(Blocks.planks, 1, 2));
		addShapedRecipe(ModBlocks.DOOR_JUNGLE.newItemStack(output), "xx", "xx", "xx", 'x', new ItemStack(Blocks.planks, 1, 3));
		addShapedRecipe(ModBlocks.DOOR_ACACIA.newItemStack(output), "xx", "xx", "xx", 'x', new ItemStack(Blocks.planks, 1, 4));
		addShapedRecipe(ModBlocks.DOOR_DARK_OAK.newItemStack(output), "xx", "xx", "xx", 'x', new ItemStack(Blocks.planks, 1, 5));

		addShapedRecipe(ModBlocks.CRIMSON_DOOR.newItemStack(output), "xx", "xx", "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1));
		addShapedRecipe(ModBlocks.WARPED_DOOR.newItemStack(output), "xx", "xx", "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.MANGROVE_DOOR.newItemStack(output), "xx", "xx", "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 2));
		addShapedRecipe(ModBlocks.CHERRY_DOOR.newItemStack(output), "xx", "xx", "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 3));
		addShapedRecipe(ModBlocks.BAMBOO_DOOR.newItemStack(output), "xx", "xx", "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 4));
		addShapedRecipe(ModBlocks.PALE_OAK_DOOR.newItemStack(output), "xx", "xx", "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 5));
		addShapedRecipe(ModBlocks.POPLAR_DOOR.newItemStack(output), "xx", "xx", "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 6));

		addShapedRecipe(ModBlocks.TRAPDOOR_SPRUCE.newItemStack(2), "xxx", "xxx", 'x', new ItemStack(Blocks.planks, 1, 1));
		addShapedRecipe(ModBlocks.TRAPDOOR_BIRCH.newItemStack(2), "xxx", "xxx", 'x', new ItemStack(Blocks.planks, 1, 2));
		addShapedRecipe(ModBlocks.TRAPDOOR_JUNGLE.newItemStack(2), "xxx", "xxx", 'x', new ItemStack(Blocks.planks, 1, 3));
		addShapedRecipe(ModBlocks.TRAPDOOR_ACACIA.newItemStack(2), "xxx", "xxx", 'x', new ItemStack(Blocks.planks, 1, 4));
		addShapedRecipe(ModBlocks.TRAPDOOR_DARK_OAK.newItemStack(2), "xxx", "xxx", 'x', new ItemStack(Blocks.planks, 1, 5));

		addShapedRecipe(ModBlocks.CRIMSON_TRAPDOOR.newItemStack(2), "xxx", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1));
		addShapedRecipe(ModBlocks.WARPED_TRAPDOOR.newItemStack(2), "xxx", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.MANGROVE_TRAPDOOR.newItemStack(2), "xxx", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 2));
		addShapedRecipe(ModBlocks.CHERRY_TRAPDOOR.newItemStack(2), "xxx", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 3));
		addShapedRecipe(ModBlocks.BAMBOO_TRAPDOOR.newItemStack(2), "xxx", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 4));
		addShapedRecipe(ModBlocks.PALE_OAK_TRAPDOOR.newItemStack(2), "xxx", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 5));
		addShapedRecipe(ModBlocks.POPLAR_TRAPDOOR.newItemStack(2), "xxx", "xxx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 6));

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.IRON_TRAPDOOR.newItemStack(), "xx", "xx", 'x', "ingotIron");

			addShapedRecipe(ModBlocks.BUTTON_SPRUCE.newItemStack(), "x", 'x', new ItemStack(Blocks.planks, 1, 1));
			addShapedRecipe(ModBlocks.BUTTON_BIRCH.newItemStack(), "x", 'x', new ItemStack(Blocks.planks, 1, 2));
			addShapedRecipe(ModBlocks.BUTTON_JUNGLE.newItemStack(), "x", 'x', new ItemStack(Blocks.planks, 1, 3));
			addShapedRecipe(ModBlocks.BUTTON_ACACIA.newItemStack(), "x", 'x', new ItemStack(Blocks.planks, 1, 4));
			addShapedRecipe(ModBlocks.BUTTON_DARK_OAK.newItemStack(), "x", 'x', new ItemStack(Blocks.planks, 1, 5));

			addShapedRecipe(ModBlocks.CRIMSON_BUTTON.newItemStack(), "x", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1));
			addShapedRecipe(ModBlocks.WARPED_BUTTON.newItemStack(), "x", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 1));
			addShapedRecipe(ModBlocks.MANGROVE_BUTTON.newItemStack(), "x", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 2));
			addShapedRecipe(ModBlocks.CHERRY_BUTTON.newItemStack(), "x", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 3));
			addShapedRecipe(ModBlocks.BAMBOO_BUTTON.newItemStack(), "x", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 4));
			addShapedRecipe(ModBlocks.PALE_OAK_BUTTON.newItemStack(), "x", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 5));
			addShapedRecipe(ModBlocks.POPLAR_BUTTON.newItemStack(), "x", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 6));

			addShapedRecipe(ModBlocks.PRESSURE_PLATE_SPRUCE.newItemStack(), "xx", 'x', new ItemStack(Blocks.planks, 1, 1));
			addShapedRecipe(ModBlocks.PRESSURE_PLATE_BIRCH.newItemStack(), "xx", 'x', new ItemStack(Blocks.planks, 1, 2));
			addShapedRecipe(ModBlocks.PRESSURE_PLATE_JUNGLE.newItemStack(), "xx", 'x', new ItemStack(Blocks.planks, 1, 3));
			addShapedRecipe(ModBlocks.PRESSURE_PLATE_ACACIA.newItemStack(), "xx", 'x', new ItemStack(Blocks.planks, 1, 4));
			addShapedRecipe(ModBlocks.PRESSURE_PLATE_DARK_OAK.newItemStack(), "xx", 'x', new ItemStack(Blocks.planks, 1, 5));

			addShapedRecipe(ModBlocks.CRIMSON_PRESSURE_PLATE.newItemStack(), "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1));
			addShapedRecipe(ModBlocks.WARPED_PRESSURE_PLATE.newItemStack(), "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 1));
			addShapedRecipe(ModBlocks.MANGROVE_PRESSURE_PLATE.newItemStack(), "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 2));
			addShapedRecipe(ModBlocks.CHERRY_PRESSURE_PLATE.newItemStack(), "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 3));
			addShapedRecipe(ModBlocks.BAMBOO_PRESSURE_PLATE.newItemStack(), "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 4));
			addShapedRecipe(ModBlocks.PALE_OAK_PRESSURE_PLATE.newItemStack(), "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 5));
			addShapedRecipe(ModBlocks.POPLAR_PRESSURE_PLATE.newItemStack(), "xx", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 6));

			addShapedRecipe(ModItems.ITEM_SIGN_SPRUCE.newItemStack(3), "xxx", "xxx", " y ", 'x', new ItemStack(Blocks.planks, 1, 1), 'y', "stickWood");
			addShapedRecipe(ModItems.ITEM_SIGN_BIRCH.newItemStack(3), "xxx", "xxx", " y ", 'x', new ItemStack(Blocks.planks, 1, 2), 'y', "stickWood");
			addShapedRecipe(ModItems.ITEM_SIGN_JUNGLE.newItemStack(3), "xxx", "xxx", " y ", 'x', new ItemStack(Blocks.planks, 1, 3), 'y', "stickWood");
			addShapedRecipe(ModItems.ITEM_SIGN_ACACIA.newItemStack(3), "xxx", "xxx", " y ", 'x', new ItemStack(Blocks.planks, 1, 4), 'y', "stickWood");
			addShapedRecipe(ModItems.ITEM_SIGN_DARK_OAK.newItemStack(3), "xxx", "xxx", " y ", 'x', new ItemStack(Blocks.planks, 1, 5), 'y', "stickWood");

			addShapedRecipe(ModBlocks.CRIMSON_SIGN.newItemStack(3), "xxx", "xxx", " y ", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1), 'y', "stickWood");
			addShapedRecipe(ModBlocks.WARPED_SIGN.newItemStack(3), "xxx", "xxx", " y ", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 1), 'y', "stickWood");
			addShapedRecipe(ModBlocks.MANGROVE_SIGN.newItemStack(3), "xxx", "xxx", " y ", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 2), 'y', "stickWood");
			addShapedRecipe(ModBlocks.CHERRY_SIGN.newItemStack(3), "xxx", "xxx", " y ", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 3), 'y', "stickWood");
			addShapedRecipe(ModBlocks.BAMBOO_SIGN.newItemStack(3), "xxx", "xxx", " y ", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 4), 'y', "stickWood");
			addShapedRecipe(ModBlocks.PALE_OAK_SIGN.newItemStack(3), "xxx", "xxx", " y ", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 5), 'y', "stickWood");
			addShapedRecipe(ModBlocks.POPLAR_SIGN.newItemStack(3), "xxx", "xxx", " y ", 'x', ModBlocks.WOOD_PLANKS.newItemStack(1, 6), 'y', "stickWood");
		}

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.RED_SANDSTONE.newItemStack(), "xx", "xx", 'x', new ItemStack(Blocks.sand, 1, 1));
			addShapedRecipe(ModBlocks.RED_SANDSTONE_SLAB.newItemStack(6, 1), "xxx", 'x', ModBlocks.RED_SANDSTONE.newItemStack(1, 2));
			addShapedRecipe(ModBlocks.RED_SANDSTONE_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.RED_SANDSTONE.newItemStack(1, OreDictionary.WILDCARD_VALUE));
		}
		addShapedRecipe(ModBlocks.RED_SANDSTONE.newItemStack(1, 1), "x", "x", 'x', ModBlocks.RED_SANDSTONE_SLAB.newItemStack());
		addShapedRecipe(ModBlocks.RED_SANDSTONE.newItemStack(4, 2), "xx", "xx", 'x', ModBlocks.RED_SANDSTONE.newItemStack());
		addShapedRecipe(ModBlocks.RED_SANDSTONE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.RED_SANDSTONE.get());
		addShapedRecipe(ModBlocks.RED_SANDSTONE_WALL.newItemStack(6), "xxx", "xxx", 'x', ModBlocks.RED_SANDSTONE.newItemStack());

		if (ConfigBlocksItems.enableVanillaFences && !ModsList.GTNH.isLoaded()) {
			GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(Blocks.fence, 3), "xyx", "xyx", 'x', "plankWood", 'y', "stickWood"));
			GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(Blocks.nether_brick_fence, 6), "xyx", "xyx", 'x', Blocks.nether_brick, 'y', "ingotBrickNether"));
		}

		for (EnumColor colour : EnumColor.VALUES) {
			addShapedRecipe(ModBlocks.BANNER.newItemStack(1, colour.getDamage()), "xxx", "xxx", " y ", 'x', new ItemStack(Blocks.wool, 1, colour.getDamage()), 'y', "stickWood");
		}
		GameRegistry.addRecipe(new RecipeDuplicatePattern());
		GameRegistry.addRecipe(new RecipeAddPattern());

		addShapedRecipe(ModItems.WOODEN_ARMORSTAND.newItemStack(), "xxx", " x ", "xyx", 'x', "stickWood", 'y', new ItemStack(Blocks.stone_slab));

		addShapelessRecipe(ModItems.RABBIT_STEW.newItemStack(), Items.baked_potato, ModItems.RABBIT_COOKED.newItemStack(), "bowlWood", Items.carrot, getMushrooms());
		addSmelting(ModItems.RABBIT_RAW.get(), ModItems.RABBIT_COOKED.newItemStack(), 0.35F);
		addShapedRecipe(new ItemStack(Items.leather), "xx", "xx", 'x', ModItems.RABBIT_HIDE.get());

		addSmelting(ModBlocks.SPONGE.newItemStack(1, 1), ConfigWorld.tileReplacementMode == -1 ? ModBlocks.SPONGE.newItemStack() : new ItemStack(Blocks.sponge), 0.15F);

		addShapelessRecipe(ModItems.BEETROOT_SOUP.newItemStack(), "bowlWood", "cropBeetroot", "cropBeetroot", "cropBeetroot", "cropBeetroot", "cropBeetroot", "cropBeetroot");
		GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(Items.dye, 1, 1), "cropBeetroot"));

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.END_BRICK_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.END_BRICKS.get());
		}
		addShapedRecipe(ModBlocks.END_BRICK_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.END_BRICKS.get());
		addShapedRecipe(ModBlocks.END_BRICK_WALL.newItemStack(6), "xxx", "xxx", 'x', ModBlocks.END_BRICKS.newItemStack());

		addShapedRecipe(ModBlocks.PURPUR_BLOCK.newItemStack(4), "xx", "xx", 'x', ModItems.CHORUS_FRUIT_POPPED.get());
		addShapedRecipe(ModBlocks.PURPUR_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.PURPUR_BLOCK.get());
		addShapedRecipe(ModBlocks.PURPUR_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.PURPUR_PILLAR.get());
		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.PURPUR_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.PURPUR_BLOCK.get());
			addShapedRecipe(ModBlocks.PURPUR_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.PURPUR_PILLAR.get());
		}
		addShapedRecipe(ModBlocks.PURPUR_PILLAR.newItemStack(), "x", "x", 'x', ModBlocks.PURPUR_SLAB.get());
		addShapedRecipe(ModBlocks.END_BRICKS.newItemStack(4), "xx", "xx", 'x', Blocks.end_stone);

		addSmelting(ModItems.CHORUS_FRUIT.newItemStack(), ModItems.CHORUS_FRUIT_POPPED.newItemStack(), 0.1F);
		addShapedRecipe(ModBlocks.END_ROD.newItemStack(4), "x", "y", 'x', Items.blaze_rod, 'y', ModItems.CHORUS_FRUIT_POPPED.get());

		addShapedRecipe(ModItems.END_CRYSTAL.newItemStack(), "xxx", "xyx", "xzx", 'x', "blockGlassColorless", 'y', Items.ender_eye, 'z', Items.ghast_tear);

		addShapelessRecipe(new ItemStack(Items.dye, 1, 1), ModBlocks.ROSE.get());
		addShapedRecipe(new ItemStack(Blocks.double_plant, 1, 4), "xx", "xx", "xx", 'x', ModBlocks.ROSE.newItemStack());
		addShapedRecipe(ModBlocks.ROSE.newItemStack(12), "xx", 'x', new ItemStack(Blocks.double_plant, 1, 4));

		if (ModItems.TIPPED_ARROW.isEnabled() && ModItems.LINGERING_POTION.isEnabled()) {
			RecipeSorter.register(Reference.MOD_ID + ".RecipeTippedArrow", RecipeTippedArrow.class, Category.SHAPED, "after:minecraft:shaped");
			GameRegistry.addRecipe(new RecipeTippedArrow(ModItems.TIPPED_ARROW.newItemStack(), "xxx", "xyx", "xxx", 'x', Items.arrow, 'y', ModItems.LINGERING_POTION.newItemStack(1, OreDictionary.WILDCARD_VALUE)));
		}

		if (!ModsList.GTNH.isLoaded()) {
			for (int i = 0; i < ModBlocks.BEDS.length; i++) {
				int j = i == 14 ? 15 : i;
				addShapedRecipe(ModBlocks.BEDS[i].newItemStack(1), "###", "XXX", '#', new ItemStack(Blocks.wool, 1, j), 'X', "plankWood");
				addShapelessRecipe(ModBlocks.BEDS[i].newItemStack(1), getOtherColors(j, ModRecipes::getBed), ore_dyes[~j & 15]);
			}
			addShapelessRecipe(new ItemStack(Items.bed, 1), getOtherColors(14, ModRecipes::getBed), ore_dyes[1]);

			addShapedRecipe(ModBlocks.MAGMA.newItemStack(), "xx", "xx", 'x', new ItemStack(Items.magma_cream));
		}

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.RED_NETHERBRICK.newItemStack(), "xi", "ix", 'x', Items.nether_wart, 'i', "ingotBrickNether");
			addShapedRecipe(ModBlocks.RED_NETHERBRICK.newItemStack(1, 2), "x", "x", 'x', new ItemStack(Blocks.stone_slab, 1, 6));
			addSmelting(Blocks.nether_brick, ModBlocks.RED_NETHERBRICK.newItemStack(1, 1), .1F);
			addShapedRecipe(ModBlocks.RED_NETHERBRICK_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.RED_NETHERBRICK.newItemStack());
		}
		addShapedRecipe(ModBlocks.RED_NETHERBRICK_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.RED_NETHERBRICK.newItemStack());
		addShapedRecipe(ModBlocks.RED_NETHER_BRICK_WALL.newItemStack(6), "xxx", "xxx", 'x', ModBlocks.RED_NETHERBRICK.newItemStack());

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.NETHER_WART.newItemStack(), "xxx", "xxx", "xxx", 'x', Items.nether_wart);
			addShapedRecipe(ModBlocks.BONE.newItemStack(), "xxx", "xxx", "xxx", 'x', new ItemStack(Items.dye, 1, 15));
		}
		addShapelessRecipe(new ItemStack(Items.dye, 9, 15), ModBlocks.BONE.newItemStack());

		if (!ModsList.GTNH.isLoaded()) {
			for (int i = 0; i < ore_dyes.length; i++) {
				int dye = ~i & 15;
				addShapelessRecipe(ModBlocks.CONCRETE_POWDER.newItemStack(8, i),
						ore_dyes[dye], new ItemStack(Blocks.sand, 1, 0), new ItemStack(Blocks.sand, 1, 0), new ItemStack(Blocks.sand, 1, 0),
						new ItemStack(Blocks.sand, 1, 0), Blocks.gravel, Blocks.gravel, Blocks.gravel, Blocks.gravel);
				addSmelting(new ItemStack(Blocks.stained_hardened_clay, 1, i), ModBlocks.TERRACOTTA[i].newItemStack(), 0.1F);
			}
		}

		if (!ModsList.GTNH.isLoaded()) {
			if (!OreDictionary.getOres("nuggetIron").isEmpty()) {
				addShapedRecipe(ModBlocks.LANTERN.newItemStack(), "xxx", "xix", "xxx", 'x', "nuggetIron", 'i', Blocks.torch);
				addShapedRecipe(ModBlocks.SOUL_LANTERN.newItemStack(), "xxx", "xix", "xxx", 'x', "nuggetIron", 'i', ModBlocks.SOUL_TORCH.get());
			} else {
				addShapedRecipe(ModBlocks.LANTERN.newItemStack(), "i", "x", 'x', "ingotIron", 'i', Blocks.torch);
				addShapedRecipe(ModBlocks.SOUL_LANTERN.newItemStack(), "i", "x", 'x', "ingotIron", 'i', ModBlocks.SOUL_TORCH.get());
			}
		}
		addShapedRecipe(ModBlocks.SOUL_TORCH.newItemStack(4), "i", "x", "s", 'x', "stickWood", 'i', new ItemStack(Items.coal, 1, OreDictionary.WILDCARD_VALUE), 's', "soulSand");
		addShapedRecipe(ModBlocks.SOUL_TORCH.newItemStack(4), "i", "x", "s", 'x', "stickWood", 'i', new ItemStack(Items.coal, 1, OreDictionary.WILDCARD_VALUE), 's', "soulSoil");

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.BARREL.newItemStack(), "xsx", "x x", "xsx", 'x', "plankWood", 's', "slabWood");
			addShapedRecipe(ModBlocks.IRON_BARREL.newItemStack(), "xxx", "xsx", "xxx", 'x', "ingotIron", 's', ModBlocks.BARREL.get());
			addShapedRecipe(ModBlocks.GOLD_BARREL.newItemStack(), "xxx", "xsx", "xxx", 'x', "ingotGold", 's', ModBlocks.IRON_BARREL.get());
			addShapedRecipe(ModBlocks.DIAMOND_BARREL.newItemStack(), "ggg", "xsx", "ggg", 'x', "gemDiamond", 's', ModBlocks.GOLD_BARREL.get(), 'g', "blockGlassColorless");
			addShapedRecipe(ModBlocks.COPPER_BARREL.newItemStack(), "xxx", "xsx", "xxx", 'x', "ingotCopper", 's', ModBlocks.BARREL.get());
			addShapedRecipe(ModBlocks.SILVER_BARREL.newItemStack(), "xxx", "xsx", "xxx", 'x', "ingotSilver", 's', ModBlocks.COPPER_BARREL.get());
			addShapedRecipe(ModBlocks.STEEL_BARREL.newItemStack(), "xxx", "xsx", "xxx", 'x', "ingotSteel", 's', ModBlocks.COPPER_BARREL.get());
			addShapedRecipe(ModBlocks.OBSIDIAN_BARREL.newItemStack(), "xxx", "xsx", "xxx", 'x', Blocks.obsidian, 's', ModBlocks.DIAMOND_BARREL.get());
			addShapedRecipe(ModBlocks.DARKSTEEL_BARREL.newItemStack(), "xxx", "xsx", "xxx", 'x', "ingotDarkSteel", 's', ModBlocks.STEEL_BARREL.get());
			addShapedRecipe(ModBlocks.NETHERITE_BARREL.newItemStack(), "xxx", "nsn", "xxx", 'x', Blocks.obsidian, 's', ModBlocks.OBSIDIAN_BARREL.get(), 'n', ModItems.NETHERITE_INGOT.get());

			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(), "XXX", "XYX", "XXX", 'X', "ingotIron", 'Y', "slabWood");
			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(1, 1), "XXX", "XYX", "XXX", 'X', "ingotCopper", 'Y', "slabWood");
			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(1, 2), "XXX", "XXX", "XYX", 'X', "ingotGold", 'Y', "ingotIron");
			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(1, 3), "XGG", "GYG", "GGX", 'X', "gemDiamond", 'Y', "ingotGold", 'G', "blockGlassColorless");
			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(1, 4), "XXX", "XXX", "XYX", 'X', "ingotGold", 'Y', "ingotSteel");
			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(1, 5), "XXX", "XXX", "XYX", 'X', Blocks.obsidian, 'Y', "gemDiamond");
			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(1, 6), "XXX", "XXX", "XYX", 'X', ModItems.NETHERITE_INGOT.get(), 'Y', Blocks.obsidian);
			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(1, 7), "XXX", "XXX", "XYX", 'X', "ingotDarkSteel", 'Y', Blocks.obsidian);		
			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(1, 8), "XGX", "XYX", "GGG", 'X', "ingotIron", 'Y', "ingotCopper", 'G', "blockGlassColorless");
			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(1, 9), "XXX", "XXX", "XYX", 'X', "ingotSilver", 'Y', "ingotCopper");
			addShapedRecipe(ModItems.BARREL_UPGRADE.newItemStack(1, 10), "XGX", "GGG", "XYX", 'X', "ingotGold", 'Y', "ingotSilver", 'G', "blockGlassColorless");

			addShapedRecipe(ModBlocks.BLUE_ICE.newItemStack(), "xxx", "xxx", "xxx", 'x', Blocks.packed_ice);
		}

		if (!ModsList.GTNH.isLoaded() && ModItems.COOPERS_MALLET.isEnabled()) {
			addShapedRecipe(ModItems.COOPERS_MALLET.newItemStack(), "cbr", " s ", " s ", 'c', Blocks.chest, 'b', "blockCopper", 'r', ModBlocks.BARREL.get(), 's', "stickWood");
		}

		addShapedRecipe(ModBlocks.SMOKER.newItemStack(), " l ", "lxl", " l ", 'x', Blocks.furnace, 'l', "logWood");

		addShapedRecipe(ModBlocks.BLAST_FURNACE.newItemStack(), "iii", "ixi", "sss", 'x', Blocks.furnace, 'i', "ingotIron", 's', ConfigBlocksItems.enableSmoothStone ? ModBlocks.SMOOTH_STONE.get() : Blocks.stone);

		addSmelting(ModBlocks.ANCIENT_DEBRIS.get(), ModItems.NETHERITE_SCRAP.newItemStack(), 2F);
		addShapelessRecipe(ModItems.NETHERITE_INGOT.newItemStack(), ModItems.NETHERITE_SCRAP.newItemStack(), ModItems.NETHERITE_SCRAP.newItemStack(),
				ModItems.NETHERITE_SCRAP.newItemStack(), ModItems.NETHERITE_SCRAP.newItemStack(), "ingotGold", "ingotGold", "ingotGold", "ingotGold");
		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.NETHERITE_BLOCK.newItemStack(), "xxx", "xxx", "xxx", 'x', ModItems.NETHERITE_INGOT.get());
		}
		addShapedRecipe(ModItems.NETHERITE_INGOT.newItemStack(9), "x", 'x', ModBlocks.NETHERITE_BLOCK.get());

		addSmelting(ModBlocks.NETHER_GOLD_ORE.newItemStack(), new ItemStack(Items.gold_ingot), 1);

		if (!ModsList.GTNH.isLoaded()) {
			addSmelting(new ItemStack(Blocks.stone), ModBlocks.SMOOTH_STONE.newItemStack(), .1F);

			if (ModBlocks.SMOOTH_STONE.isEnabled()) {
				ItemStack stoneTile = ExternalContent.Items.BLUEPOWER_CIRCUIT_PLATE.isEnabled() ? ExternalContent.Items.BLUEPOWER_CIRCUIT_PLATE.newItemStack(2)
						: ExternalContent.Items.PROJECTRED_CIRCUIT_PLATE.isEnabled() ? ExternalContent.Items.PROJECTRED_CIRCUIT_PLATE.newItemStack(2)
						: null;
				if (stoneTile != null) {
					removeFurnaceRecipeFor(new ItemStack(Blocks.stone), stoneTile);
					addShapedRecipe(stoneTile, "x", 'x', ModBlocks.SMOOTH_STONE.newItemStack());
				}
			}

			addSmelting(new ItemStack(Blocks.sandstone, 1, 0), ModBlocks.SMOOTH_SANDSTONE.newItemStack(), .1F);
			addShapedRecipe(ModBlocks.SMOOTH_SANDSTONE_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.SMOOTH_SANDSTONE.newItemStack());
			addSmelting(ModBlocks.RED_SANDSTONE.newItemStack(), ModBlocks.SMOOTH_RED_SANDSTONE.newItemStack(), .1F);
			addShapedRecipe(ModBlocks.SMOOTH_RED_SANDSTONE_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.SMOOTH_RED_SANDSTONE.newItemStack());
		}
		addShapedRecipe(ModBlocks.SMOOTH_SANDSTONE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.SMOOTH_SANDSTONE.newItemStack());
		addShapedRecipe(ModBlocks.SMOOTH_RED_SANDSTONE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.SMOOTH_RED_SANDSTONE.newItemStack());

		if (!ModsList.GTNH.isLoaded()) {
			addSmelting(new ItemStack(Blocks.quartz_block, 1, 0), ModBlocks.SMOOTH_QUARTZ.newItemStack(), .1F);
			addShapedRecipe(ModBlocks.SMOOTH_QUARTZ_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.SMOOTH_QUARTZ.newItemStack());
		}
		addShapedRecipe(ModBlocks.SMOOTH_QUARTZ_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.SMOOTH_QUARTZ.newItemStack());

		addShapedRecipe(ModBlocks.QUARTZ_BRICKS.newItemStack(4), "xx", "xx", 'x', new ItemStack(Blocks.quartz_block, 1, 0));

		addShapelessRecipe(ModItems.DYE.newItemStack(), ModBlocks.LILY_OF_THE_VALLEY.newItemStack());
		addShapelessRecipe(ModItems.DYE.newItemStack(1, 1), ModBlocks.CORNFLOWER.newItemStack());
		addShapelessRecipe(ModItems.DYE.newItemStack(1, 3), ModBlocks.WITHER_ROSE.newItemStack());
		addShapelessRecipe(ModItems.DYE.newItemStack(), new ItemStack(Items.dye, 1, 15));
		addShapelessRecipe(ModItems.DYE.newItemStack(1, 1), new ItemStack(Items.dye, 1, 4));
		addShapelessRecipe(ModItems.DYE.newItemStack(1, 2), new ItemStack(Items.dye, 1, 3));
		addShapelessRecipe(ModItems.DYE.newItemStack(1, 3), new ItemStack(Items.dye, 1, 0));

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.COPPER_BLOCK.newItemStack(1), "xxx", "xxx", "xxx", 'x', ModItems.COPPER_INGOT.newItemStack());
			addShapedRecipe(ModItems.COPPER_INGOT.newItemStack(9), "x", 'x', ModBlocks.COPPER_BLOCK.newItemStack());
			addShapedRecipe(ModItems.COPPER_INGOT.newItemStack(9), "x", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 8));
		}

		addSmelting(ModBlocks.COPPER_ORE.newItemStack(), ModItems.COPPER_INGOT.newItemStack(), .7F);
		addShapedRecipe(ModBlocks.LIGHTNING_ROD.newItemStack(), "x", "x", "x", 'x', "ingotCopper");

		//Copper block to cut copper block
		addShapedRecipe(ModBlocks.COPPER_BLOCK.newItemStack(4, 4), "xx", "xx", 'x', ModBlocks.COPPER_BLOCK.newItemStack());
		addShapedRecipe(ModBlocks.COPPER_BLOCK.newItemStack(4, 5), "xx", "xx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.COPPER_BLOCK.newItemStack(4, 6), "xx", "xx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 2));
		addShapedRecipe(ModBlocks.COPPER_BLOCK.newItemStack(4, 7), "xx", "xx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 3));

		//Waxed copper block to waxed cut copper block
		addShapedRecipe(ModBlocks.COPPER_BLOCK.newItemStack(4, 12), "xx", "xx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 8));
		addShapedRecipe(ModBlocks.COPPER_BLOCK.newItemStack(4, 13), "xx", "xx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 9));
		addShapedRecipe(ModBlocks.COPPER_BLOCK.newItemStack(4, 14), "xx", "xx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 10));
		addShapedRecipe(ModBlocks.COPPER_BLOCK.newItemStack(4, 15), "xx", "xx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 11));

		//Copper block to copper grate
		addShapedRecipe(ModBlocks.COPPER_GRATE.newItemStack(4), " x ", "x x", " x ", 'x', ModBlocks.COPPER_BLOCK.newItemStack());
		addShapedRecipe(ModBlocks.COPPER_GRATE.newItemStack(4, 1), " x ", "x x", " x ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.COPPER_GRATE.newItemStack(4, 2), " x ", "x x", " x ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 2));
		addShapedRecipe(ModBlocks.COPPER_GRATE.newItemStack(4, 3), " x ", "x x", " x ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 3));

		//Waxed copper block to waxed copper grate
		addShapedRecipe(ModBlocks.COPPER_GRATE.newItemStack(4, 4), " x ", "x x", " x ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 8));
		addShapedRecipe(ModBlocks.COPPER_GRATE.newItemStack(4, 5), " x ", "x x", " x ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 9));
		addShapedRecipe(ModBlocks.COPPER_GRATE.newItemStack(4, 6), " x ", "x x", " x ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 10));
		addShapedRecipe(ModBlocks.COPPER_GRATE.newItemStack(4, 7), " x ", "x x", " x ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 11));

		//Copper block to copper grate
		addShapedRecipe(ModBlocks.COPPER_BULB.newItemStack(4), " x ", "xbx", " r ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(), 'b', Items.blaze_rod, 'r', "dustRedstone");
		addShapedRecipe(ModBlocks.COPPER_BULB.newItemStack(4, 1), " x ", "xbx", " r ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 1), 'b', Items.blaze_rod, 'r', "dustRedstone");
		addShapedRecipe(ModBlocks.COPPER_BULB.newItemStack(4, 2), " x ", "xbx", " r ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 2), 'b', Items.blaze_rod, 'r', "dustRedstone");
		addShapedRecipe(ModBlocks.COPPER_BULB.newItemStack(4, 3), " x ", "xbx", " r ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 3), 'b', Items.blaze_rod, 'r', "dustRedstone");

		//Waxed copper block to waxed copper grate
		addShapedRecipe(ModBlocks.COPPER_BULB.newItemStack(4, 8), " x ", "xbx", " r ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 8), 'b', Items.blaze_rod, 'r', "dustRedstone");
		addShapedRecipe(ModBlocks.COPPER_BULB.newItemStack(4, 9), " x ", "xbx", " r ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 9), 'b', Items.blaze_rod, 'r', "dustRedstone");
		addShapedRecipe(ModBlocks.COPPER_BULB.newItemStack(4, 10), " x ", "xbx", " r ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 10), 'b', Items.blaze_rod, 'r', "dustRedstone");
		addShapedRecipe(ModBlocks.COPPER_BULB.newItemStack(4, 11), " x ", "xbx", " r ", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 11), 'b', Items.blaze_rod, 'r', "dustRedstone");

		//Copper block to copper grate
		addShapedRecipe(ModBlocks.CHISELED_COPPER.newItemStack(), "x", "x", 'x', ModBlocks.CUT_COPPER_SLAB.newItemStack());
		addShapedRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 1), "x", "x", 'x', ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 2), "x", "x", 'x', ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 2));
		addShapedRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 3), "x", "x", 'x', ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 3));

		//Waxed copper block to waxed copper grate
		addShapedRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 4), "x", "x", 'x', ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 4));
		addShapedRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 5), "x", "x", 'x', ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 5));
		addShapedRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 6), "x", "x", 'x', ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 6));
		addShapedRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 7), "x", "x", 'x', ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 7));

		//Cut copper to cut copper slab
		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 4));
			addShapedRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(6, 1), "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 5));
			addShapedRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(6, 2), "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 6));
			addShapedRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(6, 3), "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 7));

			//Waxed cut copper to waxed cut copper slab
			addShapedRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(6, 4), "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 12));
			addShapedRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(6, 5), "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 13));
			addShapedRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(6, 6), "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 14));
			addShapedRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(6, 7), "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 15));
		}

		//Cut copper to cut copper stairs
		addShapedRecipe(ModBlocks.CUT_COPPER_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 4));
		addShapedRecipe(ModBlocks.EXPOSED_CUT_COPPER_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 5));
		addShapedRecipe(ModBlocks.WEATHERED_CUT_COPPER_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 6));
		addShapedRecipe(ModBlocks.OXIDIZED_CUT_COPPER_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 7));

		//Waxed cut copper to waxed cut copper stairs
		addShapedRecipe(ModBlocks.WAXED_CUT_COPPER_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 12));
		addShapedRecipe(ModBlocks.WAXED_EXPOSED_CUT_COPPER_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 13));
		addShapedRecipe(ModBlocks.WAXED_WEATHERED_CUT_COPPER_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 14));
		addShapedRecipe(ModBlocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.COPPER_BLOCK.newItemStack(1, 15));

		//Copper door/trapdoor
		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.COPPER_DOOR.newItemStack(3), "xx", "xx", "xx", 'x', ModItems.COPPER_INGOT.newItemStack());
			addShapedRecipe(ModBlocks.COPPER_TRAPDOOR.newItemStack(), "xx", "xx", 'x', ModItems.COPPER_INGOT.newItemStack());
			addShapedRecipe(ModBlocks.COPPER_BARS.newItemStack(16), "xxx", "xxx", 'x', "ingotCopper");
			addShapedRecipe(ModItems.COPPER_NUGGET.newItemStack(9), "x", 'x', ModItems.COPPER_INGOT.newItemStack());
			addShapedRecipe(ModItems.COPPER_INGOT.newItemStack(), "xxx", "xxx", "xxx", 'x', "nuggetCopper");
		}
		addShapedRecipe(ModBlocks.COPPER_CHAIN.newItemStack(), "n", "i", "n", 'n', "nuggetCopper", 'i', "ingotCopper");
		addShapedRecipe(ModBlocks.COPPER_LANTERN.newItemStack(), "xxx", "xix", "xxx", 'x', "nuggetCopper", 'i', ModBlocks.COPPER_TORCH.get());
		addShapedRecipe(ModBlocks.COPPER_TORCH.newItemStack(4), "n", "c", "s", 'n', "nuggetCopper", 'c', new ItemStack(Items.coal, 1, OreDictionary.WILDCARD_VALUE), 's', "stickWood");


		boolean slimeball = true;
		for (int k = 0; k <= IDegradable.waxStrings.length; k++) {
			String waxString;
			if (k == IDegradable.waxStrings.length) {
				if (!slimeball) {
					break;
				}
				waxString = "slimeball";
			} else {
				waxString = IDegradable.waxStrings[k];
			}

			if (OreDictionary.doesOreNameExist(waxString)) {
				slimeball = false;
				addShapedRecipe(ModBlocks.CANDLE.newItemStack(), "s", "w", 's', Items.string, 'w', waxString);

				//Copper block to waxed copper block
				addShapelessRecipe(ModBlocks.COPPER_BLOCK.newItemStack(1, 8), waxString, ModBlocks.COPPER_BLOCK.newItemStack(1));
				addShapelessRecipe(ModBlocks.COPPER_BLOCK.newItemStack(1, 9), waxString, ModBlocks.COPPER_BLOCK.newItemStack(1, 1));
				addShapelessRecipe(ModBlocks.COPPER_BLOCK.newItemStack(1, 10), waxString, ModBlocks.COPPER_BLOCK.newItemStack(1, 2));
				addShapelessRecipe(ModBlocks.COPPER_BLOCK.newItemStack(1, 11), waxString, ModBlocks.COPPER_BLOCK.newItemStack(1, 3));

				//Cut copper block to waxed cut copper blocks
				addShapelessRecipe(ModBlocks.COPPER_BLOCK.newItemStack(1, 12), waxString, ModBlocks.COPPER_BLOCK.newItemStack(1, 4));
				addShapelessRecipe(ModBlocks.COPPER_BLOCK.newItemStack(1, 13), waxString, ModBlocks.COPPER_BLOCK.newItemStack(1, 5));
				addShapelessRecipe(ModBlocks.COPPER_BLOCK.newItemStack(1, 14), waxString, ModBlocks.COPPER_BLOCK.newItemStack(1, 6));
				addShapelessRecipe(ModBlocks.COPPER_BLOCK.newItemStack(1, 15), waxString, ModBlocks.COPPER_BLOCK.newItemStack(1, 7));

				//Copper grate to waxed copper grate
				addShapelessRecipe(ModBlocks.COPPER_GRATE.newItemStack(1, 4), waxString, ModBlocks.COPPER_GRATE.newItemStack(1));
				addShapelessRecipe(ModBlocks.COPPER_GRATE.newItemStack(1, 5), waxString, ModBlocks.COPPER_GRATE.newItemStack(1, 1));
				addShapelessRecipe(ModBlocks.COPPER_GRATE.newItemStack(1, 6), waxString, ModBlocks.COPPER_GRATE.newItemStack(1, 2));
				addShapelessRecipe(ModBlocks.COPPER_GRATE.newItemStack(1, 7), waxString, ModBlocks.COPPER_GRATE.newItemStack(1, 3));

				//Copper grate to waxed copper grate
				addShapelessRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 4), waxString, ModBlocks.CHISELED_COPPER.newItemStack(1));
				addShapelessRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 5), waxString, ModBlocks.CHISELED_COPPER.newItemStack(1, 1));
				addShapelessRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 6), waxString, ModBlocks.CHISELED_COPPER.newItemStack(1, 2));
				addShapelessRecipe(ModBlocks.CHISELED_COPPER.newItemStack(1, 7), waxString, ModBlocks.CHISELED_COPPER.newItemStack(1, 3));

				//Copper bulb to waxed copper bulb
				addShapelessRecipe(ModBlocks.COPPER_BULB.newItemStack(1, 8), waxString, ModBlocks.COPPER_BULB.newItemStack(1, 0));
				addShapelessRecipe(ModBlocks.COPPER_BULB.newItemStack(1, 9), waxString, ModBlocks.COPPER_BULB.newItemStack(1, 1));
				addShapelessRecipe(ModBlocks.COPPER_BULB.newItemStack(1, 10), waxString, ModBlocks.COPPER_BULB.newItemStack(1, 2));
				addShapelessRecipe(ModBlocks.COPPER_BULB.newItemStack(1, 11), waxString, ModBlocks.COPPER_BULB.newItemStack(1, 3));

				//Cut copper slabs to waxed cut copper slabs
				addShapelessRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 4), waxString, ModBlocks.CUT_COPPER_SLAB.newItemStack(1));
				addShapelessRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 5), waxString, ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 1));
				addShapelessRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 6), waxString, ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 2));
				addShapelessRecipe(ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 7), waxString, ModBlocks.CUT_COPPER_SLAB.newItemStack(1, 3));

				//Cut copper stairs to waxed cut copper stairs
				addShapelessRecipe(ModBlocks.WAXED_CUT_COPPER_STAIRS.newItemStack(), waxString, ModBlocks.CUT_COPPER_STAIRS.newItemStack());
				addShapelessRecipe(ModBlocks.WAXED_EXPOSED_CUT_COPPER_STAIRS.newItemStack(), waxString, ModBlocks.EXPOSED_CUT_COPPER_STAIRS.newItemStack());
				addShapelessRecipe(ModBlocks.WAXED_WEATHERED_CUT_COPPER_STAIRS.newItemStack(), waxString, ModBlocks.WEATHERED_CUT_COPPER_STAIRS.newItemStack());
				addShapelessRecipe(ModBlocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS.newItemStack(), waxString, ModBlocks.OXIDIZED_CUT_COPPER_STAIRS.newItemStack());

				//Copper door to waxed copper door
				addShapelessRecipe(ModBlocks.WAXED_COPPER_DOOR.newItemStack(), waxString, ModBlocks.COPPER_DOOR.newItemStack());
				addShapelessRecipe(ModBlocks.WAXED_EXPOSED_COPPER_DOOR.newItemStack(), waxString, ModBlocks.EXPOSED_COPPER_DOOR.newItemStack());
				addShapelessRecipe(ModBlocks.WAXED_WEATHERED_COPPER_DOOR.newItemStack(), waxString, ModBlocks.WEATHERED_COPPER_DOOR.newItemStack());
				addShapelessRecipe(ModBlocks.WAXED_OXIDIZED_COPPER_DOOR.newItemStack(), waxString, ModBlocks.OXIDIZED_COPPER_DOOR.newItemStack());

				//Copper trapdoor to waxed cut copper trapdoor
				addShapelessRecipe(ModBlocks.WAXED_COPPER_TRAPDOOR.newItemStack(), waxString, ModBlocks.COPPER_TRAPDOOR.newItemStack());
				addShapelessRecipe(ModBlocks.WAXED_EXPOSED_COPPER_TRAPDOOR.newItemStack(), waxString, ModBlocks.EXPOSED_COPPER_TRAPDOOR.newItemStack());
				addShapelessRecipe(ModBlocks.WAXED_WEATHERED_COPPER_TRAPDOOR.newItemStack(), waxString, ModBlocks.WEATHERED_COPPER_TRAPDOOR.newItemStack());
				addShapelessRecipe(ModBlocks.WAXED_OXIDIZED_COPPER_TRAPDOOR.newItemStack(), waxString, ModBlocks.OXIDIZED_COPPER_TRAPDOOR.newItemStack());

				//Copper bars, chains, lanterns and lightning rods to their waxed variants
				for (ModBlocks[] stages : new ModBlocks[][]{ModBlocks.COPPER_BARS_STAGES, ModBlocks.COPPER_CHAIN_STAGES, ModBlocks.COPPER_LANTERN_STAGES, ModBlocks.LIGHTNING_ROD_STAGES,
						ModBlocks.COPPER_CHEST_STAGES, ModBlocks.COPPER_GOLEM_STATUE_STAGES}) {
					for (int stage = 0; stage < 4; stage++) {
						addShapelessRecipe(stages[stage + 4].newItemStack(), waxString, stages[stage].newItemStack());
					}
				}
			}
		}

		addSmelting(ModBlocks.COBBLED_DEEPSLATE.get(), ModBlocks.DEEPSLATE.newItemStack(), 0.1F);
		addSmelting(ModBlocks.DEEPSLATE_BRICKS.newItemStack(), ModBlocks.DEEPSLATE_BRICKS.newItemStack(1, 1), 0.1F);
		addSmelting(ModBlocks.DEEPSLATE_BRICKS.newItemStack(1, 2), ModBlocks.DEEPSLATE_BRICKS.newItemStack(1, 3), 0.1F);

		addShapedRecipe(ModBlocks.POLISHED_DEEPSLATE.newItemStack(4), "xx", "xx", 'x', ModBlocks.COBBLED_DEEPSLATE.newItemStack());
		addShapedRecipe(ModBlocks.DEEPSLATE_BRICKS.newItemStack(4), "xx", "xx", 'x', ModBlocks.POLISHED_DEEPSLATE.newItemStack());
		addShapedRecipe(ModBlocks.DEEPSLATE_BRICKS.newItemStack(4, 2), "xx", "xx", 'x', ModBlocks.DEEPSLATE_BRICKS.newItemStack());
		addShapedRecipe(ModBlocks.DEEPSLATE_BRICKS.newItemStack(1, 4), "x", "x", 'x', ModBlocks.DEEPSLATE_SLAB.newItemStack());

		addShapedRecipe(ModBlocks.TUFF.newItemStack(4, 1), "xx", "xx", 'x', ModBlocks.TUFF.newItemStack());
		addShapedRecipe(ModBlocks.TUFF.newItemStack(4, 2), "xx", "xx", 'x', ModBlocks.TUFF.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.TUFF.newItemStack(1, 3), "x", "x", 'x', ModBlocks.TUFF_SLAB.newItemStack());
		addShapedRecipe(ModBlocks.TUFF.newItemStack(1, 4), "x", "x", 'x', ModBlocks.TUFF_SLAB.newItemStack(1, 2));

		addShapedRecipe(ModBlocks.COBBLED_DEEPSLATE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.COBBLED_DEEPSLATE.newItemStack());
		addShapedRecipe(ModBlocks.POLISHED_DEEPSLATE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.POLISHED_DEEPSLATE.newItemStack());
		addShapedRecipe(ModBlocks.DEEPSLATE_BRICK_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.DEEPSLATE_BRICKS.newItemStack());
		addShapedRecipe(ModBlocks.DEEPSLATE_TILE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.DEEPSLATE_BRICKS.newItemStack(1, 2));
		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.DEEPSLATE_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.COBBLED_DEEPSLATE.newItemStack());
			addShapedRecipe(ModBlocks.DEEPSLATE_SLAB.newItemStack(6, 1), "xxx", 'x', ModBlocks.POLISHED_DEEPSLATE.newItemStack());
			addShapedRecipe(ModBlocks.DEEPSLATE_BRICK_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.DEEPSLATE_BRICKS.newItemStack());
			addShapedRecipe(ModBlocks.DEEPSLATE_BRICK_SLAB.newItemStack(6, 1), "xxx", 'x', ModBlocks.DEEPSLATE_BRICKS.newItemStack(1, 2));
		}
		addShapedRecipe(ModBlocks.DEEPSLATE_WALL.newItemStack(6), "xxx", "xxx", 'x', ModBlocks.COBBLED_DEEPSLATE.newItemStack());
		addShapedRecipe(ModBlocks.DEEPSLATE_WALL.newItemStack(6, 1), "xxx", "xxx", 'x', ModBlocks.POLISHED_DEEPSLATE.newItemStack());
		addShapedRecipe(ModBlocks.DEEPSLATE_BRICK_WALL.newItemStack(6), "xxx", "xxx", 'x', ModBlocks.DEEPSLATE_BRICKS.newItemStack());
		addShapedRecipe(ModBlocks.DEEPSLATE_BRICK_WALL.newItemStack(6, 1), "xxx", "xxx", 'x', ModBlocks.DEEPSLATE_BRICKS.newItemStack(1, 2));

		addShapedRecipe(ModBlocks.TUFF_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.TUFF.newItemStack());
		addShapedRecipe(ModBlocks.POLISHED_TUFF_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.TUFF.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.TUFF_BRICK_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.TUFF.newItemStack(1, 2));
		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.TUFF_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.TUFF.newItemStack());
			addShapedRecipe(ModBlocks.TUFF_SLAB.newItemStack(6, 1), "xxx", 'x', ModBlocks.TUFF.newItemStack(1, 1));
			addShapedRecipe(ModBlocks.TUFF_SLAB.newItemStack(6, 2), "xxx", 'x', ModBlocks.TUFF.newItemStack(1, 2));
		}
		addShapedRecipe(ModBlocks.TUFF_WALL.newItemStack(6), "xxx", "xxx", 'x', ModBlocks.TUFF.newItemStack());
		addShapedRecipe(ModBlocks.TUFF_WALL.newItemStack(6, 1), "xxx", "xxx", 'x', ModBlocks.TUFF.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.TUFF_WALL.newItemStack(6, 2), "xxx", "xxx", 'x', ModBlocks.TUFF.newItemStack(1, 2));


		// Mud Recipes
		addShapelessRecipe(ModBlocks.MUDDY_MANGROVE_ROOTS.newItemStack(1), ModBlocks.MUD.newItemStack(), ModBlocks.MANGROVE_ROOTS.newItemStack());

		// VANILLA
		addShapelessRecipe(ModBlocks.PACKED_MUD.newItemStack(1, 0), ModBlocks.MUD.newItemStack(1), new ItemStack(Items.wheat, 1));
		addShapedRecipe(ModBlocks.PACKED_MUD.newItemStack(4, 1), "xx", "xx", 'x', ModBlocks.PACKED_MUD.newItemStack(1, 0));

		addShapedRecipe(ModBlocks.MUD_BRICK_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.PACKED_MUD.newItemStack(1, 1));
		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.MUD_BRICK_SLAB.newItemStack(6, 0), "xxx", 'x', ModBlocks.PACKED_MUD.newItemStack(1, 1));
		}
		addShapedRecipe(ModBlocks.MUD_BRICK_WALL.newItemStack(6, 0), "xxx", "xxx", 'x', ModBlocks.PACKED_MUD.newItemStack(1, 1));

		addShapedRecipe(ModBlocks.MOSS_BLOCK.newItemStack(1, 0), "xxx", "xyx", "xxx", 'x', new ItemStack(Blocks.vine, 1), 'y', new ItemStack(Blocks.dirt, 1));

		addShapedRecipe(ModBlocks.MOSS_CARPET.newItemStack(3), "xx", 'x', ModBlocks.MOSS_BLOCK.newItemStack());

		addShapedRecipe(ModBlocks.DRIPSTONE_BLOCK.newItemStack(), "xx", "xx", 'x', ModBlocks.POINTED_DRIPSTONE.newItemStack());

		for (ItemStack flower : getStewFlowers()) {
			addShapelessRecipe(createStew(flower), getMushrooms(), getMushrooms(), "bowlWood", flower);
		}

		if (!ModsList.GTNH.isLoaded()) {
			for (Map.Entry<String, ItemNewBoat.BoatInfo> entry : ItemNewBoat.BOAT_INFO.entrySet()) {
				String key = entry.getKey();
				if (key == null) continue;
				boolean isOak = entry.getKey().equals("minecraft:oak");
				ItemStack boat = (isOak && ConfigBlocksItems.replaceOldBoats ? new ItemStack(Items.boat) : entry.getValue().getBoatItem());
				if (key.endsWith("_chest")) {
					String wood = key.substring(0, key.indexOf("_chest"));
					ItemStack inputBoat = wood.equals("minecraft:oak") && ConfigBlocksItems.replaceOldBoats ? new ItemStack(Items.boat) : ItemNewBoat.BOAT_INFO.get(wood).getBoatItem();
					addShapelessRecipe(boat, "chestWood", inputBoat);
				} else {
					if (isOak) { //We're using the plankWood tag for this, so it needs to be in the vanilla sorter
						GameRegistry.addRecipe(new ShapedOreRecipe(boat, (ConfigBlocksItems.replaceOldBoats ? "x x" : "xyx"), "xxx", 'x', "plankWood", 'y', new ItemStack(Items.wooden_shovel, 1)));
					} else { //Not a tagged recipe, we sort this before vanilla recipes, so it takes precedent over them
						addShapedRecipe(boat, (ConfigBlocksItems.replaceOldBoats ? "x x" : "xyx"), "xxx", 'x', entry.getValue().getPlank(), 'y', new ItemStack(Items.wooden_shovel, 1));
					}
				}
			}
			if (!ConfigBlocksItems.replaceOldBoats) {
				addShapelessRecipe(new ItemStack(Items.boat), "boatWood");
				addShapelessRecipe(ModItems.BOATS[0].newItemStack(), Items.wooden_shovel, Items.boat);
			}

			addShapedRecipe(ModBlocks.SHULKER_BOX.newItemStack(), "x", "c", "x", 'x', ModItems.SHULKER_SHELL.newItemStack(), 'c', new ItemStack(Blocks.chest));
		}
		if (ModBlocks.SHULKER_BOX.isEnabled()) {
			for (int i = ore_dyes.length - 1; i >= 0; i--) {//Dyed box recipes
				ItemStack shulker = ModBlocks.SHULKER_BOX.newItemStack();
				shulker.setTagCompound(new NBTTagCompound());
				shulker.getTagCompound().setByte("Color", (byte) (16 - i));
				GameRegistry.addRecipe(new RecipeDyedShulkerBox(shulker, new Object[]{ModBlocks.SHULKER_BOX.get(), ore_dyes[i]}));
			}
		}
		addShapedRecipe(ModItems.SHULKER_BOX_UPGRADE.newItemStack(), "XXX", "XYX", "XXX", 'X', "ingotIron", 'Y', ModItems.SHULKER_SHELL.get());
		addShapedRecipe(ModItems.SHULKER_BOX_UPGRADE.newItemStack(1, 1), "XXX", "XYX", "XXX", 'X', "ingotCopper", 'Y', ModItems.SHULKER_SHELL.get());
		addShapedRecipe(ModItems.SHULKER_BOX_UPGRADE.newItemStack(1, 2), "XYX", "XXX", "XXX", 'X', "ingotGold", 'Y', "ingotIron");
		addShapedRecipe(ModItems.SHULKER_BOX_UPGRADE.newItemStack(1, 3), "GXG", "GYG", "GXG", 'X', "gemDiamond", 'Y', "ingotGold", 'G', "blockGlassColorless");
		addShapedRecipe(ModItems.SHULKER_BOX_UPGRADE.newItemStack(1, 4), "XYX", "XXX", "XXX", 'X', Blocks.obsidian, 'Y', "blockGlassColorless");
		addShapedRecipe(ModItems.SHULKER_BOX_UPGRADE.newItemStack(1, 5), "XYX", "XXX", "XXX", 'X', "blockGlassColorless", 'Y', Blocks.obsidian);
		addShapedRecipe(ModItems.SHULKER_BOX_UPGRADE.newItemStack(1, 6), "GGG", "XYX", "XGX", 'X', "ingotIron", 'Y', "ingotCopper", 'G', "blockGlassColorless");
		addShapedRecipe(ModItems.SHULKER_BOX_UPGRADE.newItemStack(1, 7), "XYX", "XXX", "XXX", 'X', "ingotSilver", 'Y', "ingotCopper");
		addShapedRecipe(ModItems.SHULKER_BOX_UPGRADE.newItemStack(1, 8), "XYX", "GGG", "XGX", 'X', "ingotGold", 'Y', "ingotSilver", 'G', "blockGlassColorless");

		if (ConfigWorld.tileReplacementMode == -1) {
			//We keep the original enabled checks inside of the booleans and use the original addShapedRecipe function because we need to check it anyways for recipe removal
			if (ModBlocks.ANVIL.isEnabled()) {
				GameRegistry.addShapedRecipe(ModBlocks.ANVIL.newItemStack(), "BBB", " I ", "III", 'I', new ItemStack(Items.iron_ingot), 'B', new ItemStack(Blocks.iron_block));
				removeFirstRecipeFor(Blocks.anvil);
			}

			if (ModBlocks.BREWING_STAND.isEnabled()) {
				GameRegistry.addShapedRecipe(ModBlocks.BREWING_STAND.newItemStack(), " B ", "CCC", 'C', new ItemStack(Blocks.cobblestone), 'B', new ItemStack(Items.blaze_rod));
				removeFirstRecipeFor(Blocks.brewing_stand);
			}

			if (ModBlocks.BEACON.isEnabled()) {
				GameRegistry.addShapedRecipe(ModBlocks.BEACON.newItemStack(), "GGG", "GNG", "OOO", 'G', new ItemStack(Blocks.glass), 'N', new ItemStack(Items.nether_star), 'O', new ItemStack(Blocks.obsidian));
				removeFirstRecipeFor(Blocks.beacon);
			}

			if (ModBlocks.ENCHANTMENT_TABLE.isEnabled()) {
				GameRegistry.addRecipe(new ShapedOreRecipe(ModBlocks.ENCHANTMENT_TABLE.newItemStack(), " B ", "D#D", "###", '#', Blocks.obsidian, 'B', Items.book, 'D', "gemDiamond"));
				removeFirstRecipeFor(Blocks.enchanting_table);
			}

			if (ModBlocks.SPONGE.isEnabled()) {
				addShapelessRecipe(ModBlocks.SPONGE.newItemStack(), Blocks.sponge);
				addShapelessRecipe(new ItemStack(Blocks.sponge), ModBlocks.SPONGE.get()); //For recipes that want the vanilla sponge you can convert it
			}
		}

		addShapedRecipe(ModBlocks.STONE_WALL.newItemStack(6), "BBB", "BBB", 'B', new ItemStack(Blocks.stonebrick, 1, 0));
		addShapedRecipe(ModBlocks.STONE_WALL.newItemStack(6, 1), "BBB", "BBB", 'B', new ItemStack(Blocks.stonebrick, 1, 1));
		addShapedRecipe(ModBlocks.STONE_WALL.newItemStack(6, 2), "BBB", "BBB", 'B', new ItemStack(Blocks.sandstone, 1, 0));
		addShapedRecipe(ModBlocks.STONE_WALL.newItemStack(6, 3), "BBB", "BBB", 'B', new ItemStack(Blocks.brick_block, 1, 0));

		//TODO Nether brick wall should be individually toggleable because of Netherlicious
		addShapedRecipe(ModBlocks.NETHER_BRICK_WALL.newItemStack(6), "BBB", "BBB", 'B', new ItemStack(Blocks.nether_brick));

		addShapedRecipe(ModBlocks.SMITHING_TABLE.newItemStack(), "II", "PP", "PP", 'P', "plankWood", 'I', "ingotIron");

		addShapedRecipe(ModBlocks.FLETCHING_TABLE.newItemStack(), "FF", "PP", "PP", 'P', "plankWood", 'F', new ItemStack(Items.flint, 1, 0));

		addShapedRecipe(ModBlocks.STONECUTTER.newItemStack(), " I ", "SSS", 'S', "stone", 'I', "ingotIron");

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.COMPOSTER.newItemStack(), "S S", "S S", "SSS", 'S', "slabWood");
		}

		addShapedRecipe(ModBlocks.CARTOGRAPHY_TABLE.newItemStack(), "pp", "PP", "PP", 'P', "plankWood", 'p', new ItemStack(Items.paper, 1, 0));

		addShapedRecipe(ModBlocks.LOOM.newItemStack(), "SS", "PP", 'P', "plankWood", 'S', new ItemStack(Items.string, 1, 0));

		addShapedRecipe(ModBlocks.AMETHYST_BLOCK.newItemStack(), "AA", "AA", 'A', "gemAmethyst");
		addShapedRecipe(ModBlocks.TINTED_GLASS.newItemStack(2, 0), " A ", "AGA", " A ", 'A', "gemAmethyst", 'G', "blockGlassColorless");
		addShapedRecipe(ModBlocks.CALIBRATED_SCULK_SENSOR.newItemStack(), " A ", "ASA", 'A', "gemAmethyst", 'S', ModBlocks.SCULK_SENSOR.newItemStack());

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.TARGET.newItemStack(), " R ", "RHR", " R ", 'R', "dustRedstone", 'H', Blocks.hay_block);

			addShapedRecipe(ModBlocks.OBSERVER.newItemStack(), "CCC", "RRQ", "CCC", 'R', "dustRedstone", 'C', "cobblestone", 'Q', "gemQuartz");
		}

		addShapedRecipe(ModBlocks.HONEY_BLOCK.newItemStack(), "HH", "HH", 'H', ModItems.HONEY_BOTTLE.get());
		addShapelessRecipe(ModItems.HONEY_BOTTLE.newItemStack(4), ModBlocks.HONEY_BLOCK.newItemStack(), Items.glass_bottle, Items.glass_bottle, Items.glass_bottle, Items.glass_bottle);
		addShapelessRecipe(new ItemStack(Items.sugar, 3), ModItems.HONEY_BOTTLE.newItemStack());
		addShapedRecipe(ModBlocks.HONEYCOMB_BLOCK.newItemStack(), "HH", "HH", 'H', "materialHoneycomb");
		addShapedRecipe(ModBlocks.BEEHIVE.newItemStack(), "WWW", "HHH", "WWW", 'W', "plankWood", 'H', "materialHoneycomb");

		addShapedRecipe(ModBlocks.CHAIN.newItemStack(), "N", "G", "N", 'N', "nuggetIron", 'G', "ingotIron");

		addShapedRecipe(ModBlocks.BLACKSTONE.newItemStack(4, 1), "xx", "xx", 'x', ModBlocks.BLACKSTONE.newItemStack());
		addShapedRecipe(ModBlocks.BLACKSTONE.newItemStack(4, 2), "xx", "xx", 'x', ModBlocks.BLACKSTONE.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.BLACKSTONE.newItemStack(1, 4), "x", "x", 'x', ModBlocks.BLACKSTONE_SLAB.newItemStack(1, 1));

		addSmelting(ModBlocks.BLACKSTONE.newItemStack(1, 2), ModBlocks.BLACKSTONE.newItemStack(1, 3), 0.1F);

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.BLACKSTONE_SLAB.newItemStack(6), "xxx", 'x', ModBlocks.BLACKSTONE.newItemStack());
			addShapedRecipe(ModBlocks.BLACKSTONE_SLAB.newItemStack(6, 1), "xxx", 'x', ModBlocks.BLACKSTONE.newItemStack(1, 1));
			addShapedRecipe(ModBlocks.BLACKSTONE_SLAB.newItemStack(6, 2), "xxx", 'x', ModBlocks.BLACKSTONE.newItemStack(1, 2));
		}

		addShapedRecipe(ModBlocks.BLACKSTONE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.BLACKSTONE.newItemStack());
		addShapedRecipe(ModBlocks.POLISHED_BLACKSTONE_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.BLACKSTONE.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.POLISHED_BLACKSTONE_BRICK_STAIRS.newItemStack(4), "x  ", "xx ", "xxx", 'x', ModBlocks.BLACKSTONE.newItemStack(1, 2));

		addShapedRecipe(ModBlocks.BLACKSTONE_WALL.newItemStack(6), "xxx", "xxx", 'x', ModBlocks.BLACKSTONE.newItemStack());
		addShapedRecipe(ModBlocks.BLACKSTONE_WALL.newItemStack(6, 1), "xxx", "xxx", 'x', ModBlocks.BLACKSTONE.newItemStack(1, 1));
		addShapedRecipe(ModBlocks.BLACKSTONE_WALL.newItemStack(6, 2), "xxx", "xxx", 'x', ModBlocks.BLACKSTONE.newItemStack(1, 2));

		if (!ModsList.GTNH.isLoaded()) {
			addShapedRecipe(ModBlocks.POLISHED_BLACKSTONE_BUTTON.newItemStack(1), "x", 'x', ModBlocks.BLACKSTONE.newItemStack(1, 1));
			addShapedRecipe(ModBlocks.POLISHED_BLACKSTONE_PRESSURE_PLATE.newItemStack(1), "xx", 'x', ModBlocks.BLACKSTONE.newItemStack(1, 1));
		}

		addShapedRecipe(ModItems.FIVE_RECORD.newItemStack(), "xxx", "xxx", "xxx", 'x', ModItems.DISC_FRAGMENT_5.get());

		addShapedRecipe(ModBlocks.BASALT.newItemStack(4, 1), "xx", "xx", 'x', ModBlocks.BASALT.newItemStack());
		addSmelting(ModBlocks.BASALT.newItemStack(), ModBlocks.SMOOTH_BASALT.newItemStack(), 0.1F);

		if (ModsList.LOTR.isLoaded()) {//LoTR ores and ingots stupidly lack dictionary entries; let's add them so the code below can find them.
			if (ConfigModCompat.moddedRawOres) {
				registerOre("oreCopper", GameRegistry.findBlock("lotr", "tile.oreCopper"));
				registerOre("ingotCopper", GameRegistry.findItem("lotr", "item.copper"));

				registerOre("oreTin", GameRegistry.findBlock("lotr", "tile.oreTin"));
				registerOre("ingotTin", GameRegistry.findItem("lotr", "item.tin"));
				registerOre("oreSilver", GameRegistry.findBlock("lotr", "tile.oreSilver"));
				registerOre("ingotSilver", GameRegistry.findItem("lotr", "item.silver"));
				registerOre("oreMithril", GameRegistry.findBlock("lotr", "tile.oreMithril"));
				registerOre("ingotMithril", GameRegistry.findItem("lotr", "item.mithril"));
			}
		}

		if (ModsList.BIG_REACTORS.isLoaded()) {
			if (ConfigModCompat.moddedRawOres) {
				registerOre("oreUranium", ExternalContent.Blocks.BR_YELLORITE_ORE.get());
			}
		}

		addShapelessRecipe(new ItemStack(Items.dye, 1, 9), ModBlocks.PINK_PETALS.get());

		if (ConfigModCompat.moddedDeepslateOres) { //OreDict-based registration is only used when mod support is enabled
			DeepslateOreRegistry.addOreByOreDict("oreCoal", ModBlocks.DEEPSLATE_COAL_ORE.get());
			DeepslateOreRegistry.addOreByOreDict("oreLapis", ModBlocks.DEEPSLATE_LAPIS_ORE.get());
			DeepslateOreRegistry.addOreByOreDict("oreDiamond", ModBlocks.DEEPSLATE_DIAMOND_ORE.get());
			DeepslateOreRegistry.addOreByOreDict("oreEmerald", ModBlocks.DEEPSLATE_EMERALD_ORE.get());
			DeepslateOreRegistry.addOreByOreDict("oreCopper", ModBlocks.DEEPSLATE_COPPER_ORE.get());
			DeepslateOreRegistry.addOreByOreDict("oreIron", ModBlocks.DEEPSLATE_IRON_ORE.get());
			DeepslateOreRegistry.addOreByOreDict("oreGold", ModBlocks.DEEPSLATE_GOLD_ORE.get());
			DeepslateOreRegistry.addOreByOreDict("oreRedstone", ModBlocks.DEEPSLATE_REDSTONE_ORE.get());
		}

		addTagsAndDeepslate("Coal", ModBlocks.DEEPSLATE_COAL_ORE.newItemStack());
		addTagsAndDeepslate("Lapis", ModBlocks.DEEPSLATE_LAPIS_ORE.newItemStack());
		addTagsAndDeepslate("Diamond", ModBlocks.DEEPSLATE_DIAMOND_ORE.newItemStack());
		addTagsAndDeepslate("Emerald", ModBlocks.DEEPSLATE_EMERALD_ORE.newItemStack());
		addTagsAndDeepslate("Copper", ModBlocks.DEEPSLATE_COPPER_ORE.newItemStack());
		addTagsAndDeepslate("Iron", ModBlocks.DEEPSLATE_IRON_ORE.newItemStack());
		addTagsAndDeepslate("Gold", ModBlocks.DEEPSLATE_GOLD_ORE.newItemStack());
		addTagsAndDeepslate("Redstone", ModBlocks.DEEPSLATE_REDSTONE_ORE.newItemStack());

		registerGeneralDeepslateOres();
		registerModSupportDeepslateOres();

		ItemStack result;
		if (ModItems.COPPER_INGOT.isEnabled()) {
			result = ModItems.COPPER_INGOT.newItemStack();
		} else {
			result = Utils.getFirstStackFromTag("ingotCopper");
		}

		addShapedRecipe(ModBlocks.RAW_ORE_BLOCK.newItemStack(), "xxx", "xxx", "xxx", 'x', ModItems.RAW_ORE.newItemStack());
		addShapedRecipe(ModItems.RAW_ORE.newItemStack(9), "x", 'x', ModBlocks.RAW_ORE_BLOCK.newItemStack());
		if (result != null) {
			addSmelting(ModItems.RAW_ORE.newItemStack(), result, 0.7F);
		}

		addShapedRecipe(ModBlocks.RAW_ORE_BLOCK.newItemStack(1, 1), "xxx", "xxx", "xxx", 'x', ModItems.RAW_ORE.newItemStack(1, 1));
		addShapedRecipe(ModItems.RAW_ORE.newItemStack(9, 1), "x", 'x', ModBlocks.RAW_ORE_BLOCK.newItemStack(1, 1));
		addSmelting(ModItems.RAW_ORE.newItemStack(1, 1), new ItemStack(Items.iron_ingot, 1, 0), 0.7F);

		addShapedRecipe(ModBlocks.RAW_ORE_BLOCK.newItemStack(1, 2), "xxx", "xxx", "xxx", 'x', ModItems.RAW_ORE.newItemStack(1, 2));
		addShapedRecipe(ModItems.RAW_ORE.newItemStack(9, 2), "x", 'x', ModBlocks.RAW_ORE_BLOCK.newItemStack(1, 2));
		addSmelting(ModItems.RAW_ORE.newItemStack(1, 2), new ItemStack(Items.gold_ingot, 1, 0), 1);

		registerGeneralRawOres();
		registerModSupportRawOres();
	}

	public static void registerGeneralDeepslateOres() {
		//Insert alternate Mythril spelling to list. Yes I know "mithril" is technically the primary spelling but "mythril" is used by most mods, so "mithril" is secondary to it here.
		for (BlockGeneralModdedDeepslateOre block : BlockGeneralModdedDeepslateOre.loaded) { //Future-proofing in case I add more than one
			for (int i = 0; i < block.ores.length; i++) {
				String type = block.ores[i];
				//This can run post-load, so don't register multiple tags if the deepslate ore already got one.
				//We have to do this since it is impossible to remove OreDictionary entries.
				//Well it's probably *technically* possible but I don't want to do it, PR an OD remover if you need EFR to do it.
				//For now just restart your game to clear entries that would no longer get a tag.
				for (int j = 0; j < 1; j++) { //If it's mythril, we'll run this once more, changing the spelling to mithril to account for both tags.
					if (Utils.listGeneralModdedDeepslateOre(type)) { //Make sure an ore is present.
//						registerOre(type, ModBlocks.MODDED_DEEPSLATE_ORE.newItemStack(1, i));
						DeepslateOreRegistry.addOreByOreDict(type, ModBlocks.MODDED_DEEPSLATE_ORE.get(), i);
						registerOre(type, ModBlocks.MODDED_DEEPSLATE_ORE.newItemStack(1, i));
						registerOre(type.replace("ore", "oreDeepslate"), ModBlocks.MODDED_DEEPSLATE_ORE.newItemStack(1, i));
					}
					//We put this outside of the if statement so additional tags added with CT get added.
					if (type.endsWith("Mythril")) {
						type = type.replace("Mythril", "Mithril"); //Redoes it once more for mithril spelling
						j = -1;
					}
				}
			}
		}
	}

	public static void unregisterGeneralRawOres() {
		Pair<List<ItemGeneralModdedRawOre>, List<BlockGeneralModdedRawOre>> pair = Pair.of(ItemGeneralModdedRawOre.loaded, BlockGeneralModdedRawOre.loaded);
		if (pair.getLeft().isEmpty()) {
			return;
		}
		for (int j = 0; j < pair.getLeft().size(); j++) {
			ItemGeneralModdedRawOre oreItem = pair.getLeft().get(j);
			BlockGeneralModdedRawOre oreBlock = pair.getRight().get(j);
			for (int i = 0; i < oreItem.ores.length; i++) {
				removeAllEFRRecipesFor(oreItem, i);
				removeAllEFRRecipesFor(oreBlock, i);
				ItemStack stack = new ItemStack(oreItem, 1, i);
				Iterator<ItemStack> iterator = FurnaceRecipes.smelting().getSmeltingList().keySet().iterator();
				while (iterator.hasNext()) {
					ItemStack smeltingInput = iterator.next();
					if (stack.getItem() == smeltingInput.getItem() && stack.getItemDamage() == smeltingInput.getItemDamage()) {
						iterator.remove();
					}
				}
			}
		}
	}

	public static void registerGeneralRawOres() {
		//Future-proofing in case I add more of these. Also will have only the meta-combined versions when enabled for the eventual NEID/EID support
		Pair<List<ItemGeneralModdedRawOre>, List<BlockGeneralModdedRawOre>> pair = Pair.of(ItemGeneralModdedRawOre.loaded, BlockGeneralModdedRawOre.loaded);
		if (pair.getLeft().size() != pair.getRight().size()) {
			throw new RuntimeException("Modded raw ore block count does not match modded raw ore item count!");
		}
		if (pair.getLeft().isEmpty()) {
			return;
		}
		for (int k = 0; k < pair.getLeft().size(); k++) {
			ItemGeneralModdedRawOre oreItem = pair.getLeft().get(k);
			BlockGeneralModdedRawOre oreBlock = pair.getRight().get(k);
			//Insert alternate Mythril spelling to list. Yes I know "mithril" is technically the primary spelling but "mythril" is used by most mods, so "mithril" is secondary to it here.
			for (int i = 0; i < oreItem.ores.length; i++) {
				String type = oreItem.ores[i];
				//This can run post-load, so don't register multiple tags if the raw ore already got one.
				//We have to do this since it is impossible to remove OreDictionary entries.
				//Well it's probably *technically* possible but I don't want to do it, PR an OD remover if you need EFR to do it.
				//For now just restart your game to clear entries that would no longer get a tag.
				boolean registeredRecipe = false;
				for (int j = 0; j < 1; j++) { //If it's mythril, we'll run this once more, changing the spelling to mithril to account for both tags.
					if (Utils.listGeneralModdedRawOre(type)) { //Make sure an ingot AND ore is present
						registerOre(type.replace("ingot", "raw"), new ItemStack(oreItem, 1, i));
						registerOre(type.replace("ingot", "blockRaw"), new ItemStack(oreBlock, 1, i));
						if (ConfigFunctions.registerRawItemAsOre) {
							registerOre(type.replace("ingot", "ore"), new ItemStack(oreItem, 1, i));
						}
						if (!registeredRecipe) {
							addShapedRecipe(new ItemStack(oreBlock, 1, i), "xxx", "xxx", "xxx", 'x', new ItemStack(oreItem, 1, i));
							addShapedRecipe(new ItemStack(oreItem, 9, i), "x", 'x', new ItemStack(oreBlock, 1, i));
							registeredRecipe = true;
						}
						addSmelting(new ItemStack(oreItem, 1, i), Utils.getFirstStackFromTag(type), 0.7F);
					}
					if (type.endsWith("Mythril")) {
						type = type.replace("Mythril", "Mithril"); //Redoes it once more for mithril spelling
						j = -1;
					}
				}
			}
		}
	}

	private static void registerModSupportDeepslateOres() {
		if (Utils.enableModdedDeepslateOres()) {
			for (BaseDeepslateOre ore : BaseDeepslateOre.loaded) {
				ItemStack baseStack = new ItemStack(ore.getBase(), 1, ore.getBaseMeta());
				ItemStack stack = new ItemStack(ore);
				for (String tag : EtFuturum.getOreStrings(baseStack)) {
					if (tag.startsWith("ore")) {
						addTagsAndDeepslate(tag.replace("ore", ""), stack);
					} else {
						registerOre(tag, stack);
					}
				}
				if (validateItems(ore)) {
					DeepslateOreRegistry.addOre(ore.getBase(), ore.getBaseMeta(), ore, 0);
				}
			}
			for (BaseSubtypesDeepslateOre ore : BaseSubtypesDeepslateOre.loaded) {
				for (int i = 0; i < ore.getTypes().length; i++) {
					ItemStack baseStack = new ItemStack(ore.getBase(i), 1, ore.getBaseMeta(i));
					ItemStack stack = new ItemStack(ore, 1, i);
					for (String tag : EtFuturum.getOreStrings(baseStack)) {
						if (tag.startsWith("ore")) {
							addTagsAndDeepslate(tag.replace("ore", ""), stack);
						} else {
							registerOre(tag, stack);
						}
					}
					if (validateItems(ore)) {
						DeepslateOreRegistry.addOre(ore.getBase(i), ore.getBaseMeta(i), ore, i);
					}
				}
			}
		}
	}

	private static void registerModSupportRawOres() {
		if (ModItems.RAW_ADAMANTIUM.isEnabled() && ModBlocks.RAW_ADAMANTIUM_BLOCK.isEnabled()) {
			addTagsAndRawOre("Adamantium", ModItems.RAW_ADAMANTIUM.newItemStack());
			addTagsAndRawOre("Adamantite", ModItems.RAW_ADAMANTIUM.newItemStack());
			addTagsAndRawOre("Adamantine", ModItems.RAW_ADAMANTIUM.newItemStack());
			registerOre("blockRawAdamantium", ModBlocks.RAW_ADAMANTIUM_BLOCK.newItemStack());
			registerOre("blockRawAdamantite", ModBlocks.RAW_ADAMANTIUM_BLOCK.newItemStack());
			registerOre("blockRawAdamantine", ModBlocks.RAW_ADAMANTIUM_BLOCK.newItemStack());
			addShapedRecipe(ModBlocks.RAW_ADAMANTIUM_BLOCK.newItemStack(), "xxx", "xxx", "xxx", 'x', ModItems.RAW_ADAMANTIUM.newItemStack());
			addShapedRecipe(ModItems.RAW_ADAMANTIUM.newItemStack(9), "x", 'x', ModBlocks.RAW_ADAMANTIUM_BLOCK.newItemStack());
			addSmelting(ModItems.RAW_ADAMANTIUM.newItemStack(), ExternalContent.Items.SIMPLEORES_ADAMANTIUM_INGOT.newItemStack(),
					ExternalContent.Items.SIMPLEORES_ADAMANTIUM_INGOT.get().getSmeltingExperience(ExternalContent.Items.SIMPLEORES_ADAMANTIUM_INGOT.newItemStack()));
			RawOreRegistry.addOre("oreAdamantium", ModItems.RAW_ADAMANTIUM.get(), 0);
		}
	}

	private static void addTagsAndDeepslate(String tagNoPrefix, ItemStack stack) {
		registerOre("ore" + StringUtils.capitalize(tagNoPrefix), stack);
		registerOre("oreDeepslate" + StringUtils.capitalize(tagNoPrefix), stack);
	}

	private static void addTagsAndRawOre(String tagNoPrefix, ItemStack stack) {
		if (ConfigFunctions.registerRawItemAsOre) {
			registerOre("ore" + StringUtils.capitalize(tagNoPrefix), stack);
		}
		registerOre("raw" + StringUtils.capitalize(tagNoPrefix), stack);
	}

	private static ItemStack createStew(ItemStack flower) {
		PotionEffect effect = EtFuturum.getSuspiciousStewEffect(flower);
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setByte(ItemSuspiciousStew.stewEffect, (byte) effect.getPotionID());
		nbt.setInteger(ItemSuspiciousStew.stewEffectDuration, effect.getDuration());
		NBTTagList effects = new NBTTagList();
		effects.appendTag(nbt);
		ItemStack stew = ModItems.SUSPICIOUS_STEW.newItemStack();
		stew.setTagInfo(ItemSuspiciousStew.effectsList, effects);
		return stew;
	}

	/**
	 * One of each effect, in the order of the flowers, or none if they are turned off.
	 */
	public static List<ItemStack> getSuspiciousStews() {
		List<ItemStack> stews = new ArrayList<>();
		if (ModItems.SUSPICIOUS_STEW.isEnabled()) {
			for (ItemStack flower : getStewFlowers()) {
				ItemStack stew = createStew(flower);
				if (stews.stream().noneMatch(other -> ItemStack.areItemStackTagsEqual(other, stew))) {
					stews.add(stew);
				}
			}
		}
		return stews;
	}

	/**
	 * In the order that their items have in newer versions.
	 */
	private static List<ItemStack> getStewFlowers() {
		List<ItemStack> list = new ArrayList<>();

		list.add(new ItemStack(Blocks.yellow_flower, 1));
		list.add(ModBlocks.GOLDEN_DANDELION.newItemStack());
		list.add(ModBlocks.OPEN_EYEBLOSSOM.newItemStack());
		list.add(ModBlocks.CLOSED_EYEBLOSSOM.newItemStack());
		for (int i = 0; i <= 8; i++) {
			list.add(new ItemStack(Blocks.red_flower, 1, i));
		}
		list.add(ModBlocks.CORNFLOWER.newItemStack());
		list.add(ModBlocks.LILY_OF_THE_VALLEY.newItemStack());
		list.add(ModBlocks.WITHER_ROSE.newItemStack());
		list.add(ModBlocks.TORCHFLOWER.newItemStack());

		return list;
	}

	private static void removeFurnaceRecipeFor(ItemStack input, ItemStack output) {
		for (Map.Entry<ItemStack, ItemStack> set : FurnaceRecipes.smelting().getSmeltingList().entrySet()) {
			ItemStack setInput = set.getKey();
			ItemStack setOutput = set.getValue();
			int wildcard = OreDictionary.WILDCARD_VALUE;
			if (input.getItem() == setInput.getItem() && (input.getItemDamage() == wildcard || setInput.getItemDamage() == wildcard || (input.getItemDamage() == setInput.getItemDamage()))) {
				if (output.getItem() == setOutput.getItem() && (output.getItemDamage() == wildcard || setOutput.getItemDamage() == wildcard || (output.getItemDamage() == setOutput.getItemDamage()))) {
					FurnaceRecipes.smelting().getSmeltingList().remove(setInput, setOutput);
					return;
				}
			}
		}
	}

	private static void registerOre(String oreName, ItemStack ore) {
		if (validateItems(ore)) {
			OreDictionary.registerOre(oreName, ore);
		}
	}

	private static void registerOre(String oreName, Item ore) {
		if (validateItems(ore)) {
			OreDictionary.registerOre(oreName, ore);
		}
	}

	private static void registerOre(String oreName, Block ore) {
		if (validateItems(ore)) {
			OreDictionary.registerOre(oreName, ore);
		}
	}

	private static void addSmelting(Item input, ItemStack output, float exp) {
		if (validateItems(input)) {
			addSmelting(new ItemStack(input, 1, OreDictionary.WILDCARD_VALUE), output, exp);
		}
	}

	private static void addEquipmentRecipes() {
		for (ModItems item : ModItems.values()) {
			if (item.get() instanceof ItemSpear) {
				SpearType type = ((ItemSpear) item.get()).getType();
				if (type != SpearType.NETHERITE) {
					addShapedRecipe(item.newItemStack(), "  X", " # ", "#  ", 'X', type.ore, '#', "stickWood");
				}
			}
		}

		addShapedRecipe(ModItems.COPPER_HELMET.newItemStack(), "xxx", "x x", 'x', "ingotCopper");
		addShapedRecipe(ModItems.COPPER_CHESTPLATE.newItemStack(), "x x", "xxx", "xxx", 'x', "ingotCopper");
		addShapedRecipe(ModItems.COPPER_LEGGINGS.newItemStack(), "xxx", "x x", "x x", 'x', "ingotCopper");
		addShapedRecipe(ModItems.COPPER_BOOTS.newItemStack(), "x x", "x x", 'x', "ingotCopper");
		addShapedRecipe(ModItems.COPPER_PICKAXE.newItemStack(), "xxx", " s ", " s ", 'x', "ingotCopper", 's', "stickWood");
		addShapedRecipe(ModItems.COPPER_SHOVEL.newItemStack(), "x", "s", "s", 'x', "ingotCopper", 's', "stickWood");
		addShapedRecipe(ModItems.COPPER_AXE.newItemStack(), "xx", "xs", " s", 'x', "ingotCopper", 's', "stickWood");
		addShapedRecipe(ModItems.COPPER_HOE.newItemStack(), "xx", " s", " s", 'x', "ingotCopper", 's', "stickWood");
		addShapedRecipe(ModItems.COPPER_SWORD.newItemStack(), "x", "x", "s", 'x', "ingotCopper", 's', "stickWood");
		addBannerPatternRecipe(ItemBannerPattern.Type.CREEPER, new ItemStack(Items.skull, 1, 4));
		addBannerPatternRecipe(ItemBannerPattern.Type.SKULL, new ItemStack(Items.skull, 1, 1));
		addBannerPatternRecipe(ItemBannerPattern.Type.FLOWER, new ItemStack(Blocks.red_flower, 1, 8));
		addBannerPatternRecipe(ItemBannerPattern.Type.MOJANG, new ItemStack(Items.golden_apple, 1, 1));
		addBannerPatternRecipe(ItemBannerPattern.Type.FIELD_MASONED, new ItemStack(Blocks.brick_block));
		addBannerPatternRecipe(ItemBannerPattern.Type.BORDURE_INDENTED, new ItemStack(Blocks.vine));
		if (ModItems.SMITHING_TEMPLATE.isEnabled()) {
			addTemplateRecipe(ModItems.SMITHING_TEMPLATE.newItemStack(), new ItemStack(Blocks.netherrack));
			for (TrimPattern pattern : TrimPattern.VALUES) {
				addTemplateRecipe(ItemSmithingTemplate.newStack(pattern, 1), getTemplateBlock(pattern));
				if (pattern == TrimPattern.BOLT) {
					addTemplateRecipe(ItemSmithingTemplate.newStack(pattern, 1), ModBlocks.COPPER_BLOCK.newItemStack(1, 8));
				}
			}
		}
		addShapedRecipe(ModItems.LEATHER_HORSE_ARMOR.newItemStack(), "x x", "xxx", "x x", 'x', Items.leather);

		if (ConfigBlocksItems.enableGearSmelting) {
			smeltGear(new ItemStack(Items.gold_nugget), Items.golden_helmet, Items.golden_chestplate, Items.golden_leggings, Items.golden_boots, Items.golden_pickaxe,
					Items.golden_shovel, Items.golden_axe, Items.golden_hoe, Items.golden_sword, Items.golden_horse_armor, ModItems.GOLDEN_SPEAR.get());
			smeltGear(ModItems.NUGGET_IRON.newItemStack(), Items.iron_helmet, Items.iron_chestplate, Items.iron_leggings, Items.iron_boots, Items.iron_pickaxe,
					Items.iron_shovel, Items.iron_axe, Items.iron_hoe, Items.iron_sword, Items.iron_horse_armor, Items.chainmail_helmet, Items.chainmail_chestplate,
					Items.chainmail_leggings, Items.chainmail_boots, ModItems.IRON_SPEAR.get());
			smeltGear(ModItems.COPPER_NUGGET.newItemStack(), ModItems.COPPER_HELMET.get(), ModItems.COPPER_CHESTPLATE.get(), ModItems.COPPER_LEGGINGS.get(), ModItems.COPPER_BOOTS.get(),
					ModItems.COPPER_PICKAXE.get(), ModItems.COPPER_SHOVEL.get(), ModItems.COPPER_AXE.get(), ModItems.COPPER_HOE.get(), ModItems.COPPER_SWORD.get(),
					ModItems.COPPER_HORSE_ARMOR.get(), ModItems.COPPER_SPEAR.get());
			addSmelting(ModItems.NAUTILUS_ARMOR.newItemStack(1, 0), ModItems.COPPER_NUGGET.newItemStack(), 0.1F);
			addSmelting(ModItems.NAUTILUS_ARMOR.newItemStack(1, 1), ModItems.NUGGET_IRON.newItemStack(), 0.1F);
			addSmelting(ModItems.NAUTILUS_ARMOR.newItemStack(1, 2), new ItemStack(Items.gold_nugget), 0.1F);
		}
	}

	/**
	 * Leaves alone what another mod already smelts.
	 */
	private static void smeltGear(ItemStack nugget, Item... gear) {
		for (Item item : gear) {
			ItemStack stack = new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE);
			if (FurnaceRecipes.smelting().getSmeltingResult(new ItemStack(item)) == null) {
				addSmelting(stack, nugget.copy(), 0.1F);
			}
		}
	}

	private static void addSmelting(Block input, ItemStack output, float exp) {
		if (validateItems(input)) {
			addSmelting(new ItemStack(input, 1, OreDictionary.WILDCARD_VALUE), output, exp);
		}
	}

	private static void addSmelting(ItemStack input, ItemStack output, float exp) {
		if (validateItems(input) && validateItems(output)) {
			smelting.put(input, output);
			GameRegistry.addSmelting(input, output, exp);
		}
	}

	private static void addBannerPatternRecipe(ItemBannerPattern.Type type, ItemStack ingredient) {
		if (ModItems.BANNER_PATTERN.isEnabled()) {
			addShapelessRecipe(ModItems.BANNER_PATTERN.newItemStack(1, type.ordinal()), Items.paper, ingredient);
		}
	}

	/**
	 * Copies a smithing template.
	 */
	private static void addTemplateRecipe(ItemStack template, Object block) {
		ItemStack result = template.copy();
		result.stackSize = 2;
		addShapedRecipe(result, "dtd", "dbd", "ddd", 'd', "gemDiamond", 't', template, 'b', block);
	}

	/**
	 * @return A block of the structure with the template, or one like it if that is disabled
	 */
	private static Object getTemplateBlock(TrimPattern pattern) {
		return switch (pattern) {
			case BOLT -> ConfigBlocksItems.enableCopper ? "blockCopper" : new ItemStack(Blocks.cobblestone);
			case COAST, SENTRY, VEX -> new ItemStack(Blocks.cobblestone);
			case DUNE -> new ItemStack(Blocks.sandstone);
			case EYE -> new ItemStack(Blocks.end_stone);
			case FLOW -> ModItems.BREEZE_ROD.isEnabled() ? ModItems.BREEZE_ROD.newItemStack() : new ItemStack(Items.blaze_rod);
			case HOST, RAISER, SHAPER, WAYFINDER -> new ItemStack(Blocks.hardened_clay);
			case RIB -> new ItemStack(Blocks.netherrack);
			case SILENCE, WARD -> getEnabledOr(ModBlocks.COBBLED_DEEPSLATE, Blocks.cobblestone);
			case SNOUT -> getEnabledOr(ModBlocks.BLACKSTONE, Blocks.nether_brick);
			case SPIRE -> getEnabledOr(ModBlocks.PURPUR_BLOCK, Blocks.end_stone);
			case TIDE -> getEnabledOr(ModBlocks.PRISMARINE_BLOCK, Blocks.lapis_block);
			case WILD -> new ItemStack(Blocks.mossy_cobblestone);
		};
	}

	private static ItemStack getEnabledOr(ModBlocks block, Block other) {
		return block.isEnabled() ? block.newItemStack() : new ItemStack(other);
	}

	private static void addShapedRecipe(ItemStack output, Object... objects) {
		if (validateItems(output) && validateItems(objects)) {
			GameRegistry.addRecipe(new ShapedEtFuturumRecipe(output, objects));
		}
	}

	private static void addShapelessRecipe(ItemStack output, Object... objects) {
		if (validateItems(output) && validateItems(objects)) {
			GameRegistry.addRecipe(new ShapelessEtFuturumRecipe(output, objects));
		}
	}

	public static boolean validateItems(Object... objects) {
		for (Object object : objects) {
			if (object == null || object == Blocks.air) return false;
			if (object instanceof List && ((List<?>) object).isEmpty()) return false;
			if (object instanceof String) continue;

			if (object instanceof ItemStack) {
				if (((ItemStack) object).getItem() == null || Item.itemRegistry.getNameForObject(((ItemStack) object).getItem()) == null) {
					return false;
				}
			}
			if (object instanceof Item) {
				if (Item.itemRegistry.getNameForObject(object) == null) {
					return false;
				}
			}
			if (object instanceof Block) {
				if (Block.blockRegistry.getNameForObject(object) == null) {
					return false;
				}
			}
		}
		return true;
	}

	private static void removeFirstRecipeFor(Block block) {
		removeFirstRecipeFor(Item.getItemFromBlock(block));
	}

	private static void removeFirstRecipeFor(Block block, int meta) {
		removeFirstRecipeFor(Item.getItemFromBlock(block), meta);
	}

	private static void removeFirstRecipeFor(Item item) {
		removeFirstRecipeFor(item, OreDictionary.WILDCARD_VALUE);
	}

	/**
	 * Other mods have recipes for leads too, which can come first.
	 */
	private static void removeOldLeadRecipe() {
		InventoryCrafting grid = new InventoryCrafting(new Container() {
			@Override
			public boolean canInteractWith(EntityPlayer player) {
				return false;
			}

			@Override
			public void onCraftMatrixChanged(IInventory inventory) {
			}
		}, 3, 3);
		for (int slot : new int[]{0, 1, 3, 8}) {
			grid.setInventorySlotContents(slot, new ItemStack(Items.string));
		}
		grid.setInventorySlotContents(4, new ItemStack(Items.slime_ball));
		Iterator<IRecipe> iterator = CraftingManager.getInstance().getRecipeList().iterator();
		while (iterator.hasNext()) {
			IRecipe recipe = iterator.next();
			if (recipe != null && recipe.getRecipeOutput() != null && recipe.getRecipeOutput().getItem() == Items.lead && recipe.matches(grid, null)) {
				iterator.remove();
				return;
			}
		}
	}

	private static void removeFirstRecipeFor(Item item, int meta) {
		Iterator<IRecipe> iterator = CraftingManager.getInstance().getRecipeList().iterator();
		while (iterator.hasNext()) {
			IRecipe recipe = iterator.next();
			if (recipe != null) {
				ItemStack stack = recipe.getRecipeOutput();
				if (stack != null && stack.getItem() != null && stack.getItem() == item && (meta == OreDictionary.WILDCARD_VALUE || meta == stack.getItemDamage())) {
					iterator.remove();
					return;
				}
			}
		}
	}

	private static void removeAllEFRRecipesFor(Block block) {
		removeAllEFRRecipesFor(Item.getItemFromBlock(block));
	}

	private static void removeAllEFRRecipesFor(Block block, int meta) {
		removeAllEFRRecipesFor(Item.getItemFromBlock(block), meta);
	}

	private static void removeAllEFRRecipesFor(Item item) {
		removeAllEFRRecipesFor(item, OreDictionary.WILDCARD_VALUE);
	}

	private static void removeAllEFRRecipesFor(Item item, int meta) {
		Iterator<IRecipe> iterator = CraftingManager.getInstance().getRecipeList().iterator();
		while (iterator.hasNext()) {
			IRecipe recipe = iterator.next();
			if ((recipe instanceof ShapedEtFuturumRecipe || recipe instanceof ShapelessEtFuturumRecipe)) {
				ItemStack stack = recipe.getRecipeOutput();
				if (stack != null && stack.getItem() != null && stack.getItem() == item && (meta == OreDictionary.WILDCARD_VALUE || meta == stack.getItemDamage())) {
					iterator.remove();
				}
			}
		}
	}
}
