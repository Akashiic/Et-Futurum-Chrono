package ganymedes01.etfuturum;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.SidedProxy;

import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms.IMCEvent;
import cpw.mods.fml.common.event.FMLInterModComms.IMCMessage;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerAboutToStartEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.ReflectionHelper;
import cpw.mods.fml.relauncher.Side;

import ganymedes01.etfuturum.api.BeePlantRegistry;
import ganymedes01.etfuturum.api.BrewingFuelRegistry;
import ganymedes01.etfuturum.api.CompostingRegistry;
import ganymedes01.etfuturum.api.DeepslateOreRegistry;
import ganymedes01.etfuturum.api.HoeRegistry;
import ganymedes01.etfuturum.api.MultiBlockSoundRegistry;
import ganymedes01.etfuturum.api.PistonBehaviorRegistry;
import ganymedes01.etfuturum.api.RawOreRegistry;
import ganymedes01.etfuturum.api.StrippedLogRegistry;
import ganymedes01.etfuturum.api.mappings.BasicMultiBlockSound;
import ganymedes01.etfuturum.blocks.BlockSculk;
import ganymedes01.etfuturum.blocks.BlockSculkCatalyst;
import ganymedes01.etfuturum.blocks.BlockSculkSensor;
import ganymedes01.etfuturum.blocks.BlockSculkShrieker;
import ganymedes01.etfuturum.blocks.BlockSculkVein;
import ganymedes01.etfuturum.blocks.BlockSponge;
import ganymedes01.etfuturum.blocks.ModernBlockProperties;
import ganymedes01.etfuturum.client.BuiltInResourcePack;
import ganymedes01.etfuturum.client.DynamicSoundsResourcePack;
import ganymedes01.etfuturum.client.GrayscaleWaterResourcePack;
import ganymedes01.etfuturum.client.ModernBlockTexturesResourcePack;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.sound.ModernSoundEvents;
import ganymedes01.etfuturum.client.subtitle.ModernSubtitles;
import ganymedes01.etfuturum.command.CommandFill;
import ganymedes01.etfuturum.command.CommandLocate;
import ganymedes01.etfuturum.command.ModernCommands;

import ganymedes01.etfuturum.combat.WeaponDamage;
import ganymedes01.etfuturum.compat.CompatBaublesExpanded;
import ganymedes01.etfuturum.compat.CompatChisel;
import ganymedes01.etfuturum.compat.CompatMisc;
import ganymedes01.etfuturum.compat.CompatRPLEEventHandler;
import ganymedes01.etfuturum.compat.CompatTinkersConstruct;
import ganymedes01.etfuturum.compat.CompatWaila;
import ganymedes01.etfuturum.compat.ExternalContent;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.compat.netherlicious.NetherliciousMigration;
import ganymedes01.etfuturum.configuration.ConfigBase;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.configuration.configs.ConfigModCompat;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.core.handlers.ServerEventHandler;
import ganymedes01.etfuturum.core.handlers.StatsHandler;
import ganymedes01.etfuturum.core.handlers.WorldEventHandler;
import ganymedes01.etfuturum.core.proxy.CommonProxy;
import ganymedes01.etfuturum.core.utils.IInitAction;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourSulfurCube;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourWitherSpawning;
import ganymedes01.etfuturum.dispenser.ModernDispenserUses;
import ganymedes01.etfuturum.entities.EntityParrot;
import ganymedes01.etfuturum.entities.ModEntityList;
import ganymedes01.etfuturum.entities.PiglinItems;
import ganymedes01.etfuturum.items.ModernItemProperties;
import ganymedes01.etfuturum.items.ItemWoodSign;
import ganymedes01.etfuturum.items.ModernPaintings;
import ganymedes01.etfuturum.lib.Reference;

import ganymedes01.etfuturum.entities.villager.VillagerJob;
import ganymedes01.etfuturum.entities.villager.VillagerTrades;
import ganymedes01.etfuturum.lib.ModernDyeColors;
import ganymedes01.etfuturum.network.HealthScoresHandler;
import ganymedes01.etfuturum.network.HealthScoresMessage;
import ganymedes01.etfuturum.network.DeathCauseHandler;
import ganymedes01.etfuturum.network.DeathCauseMessage;
import ganymedes01.etfuturum.network.DragonFightHandler;
import ganymedes01.etfuturum.network.DragonFightMessage;
import ganymedes01.etfuturum.network.GhostRecipeHandler;
import ganymedes01.etfuturum.network.GhostRecipeMessage;
import ganymedes01.etfuturum.network.PlaceRecipeHandler;
import ganymedes01.etfuturum.network.PlaceRecipeMessage;
import ganymedes01.etfuturum.network.OffhandActionHandler;
import ganymedes01.etfuturum.network.OffhandActionMessage;
import ganymedes01.etfuturum.network.OffhandPacketHandler;
import ganymedes01.etfuturum.network.OffhandPacketMessage;
import ganymedes01.etfuturum.network.OffhandRulesHandler;
import ganymedes01.etfuturum.network.OffhandRulesMessage;
import ganymedes01.etfuturum.network.OffhandStackHandler;
import ganymedes01.etfuturum.network.OffhandStackMessage;
import ganymedes01.etfuturum.network.OffhandSwapHandler;
import ganymedes01.etfuturum.network.OffhandSwapMessage;
import ganymedes01.etfuturum.network.PlayerPoseHandler;
import ganymedes01.etfuturum.network.PlayerPoseMessage;
import ganymedes01.etfuturum.network.RecipeBookSettingsHandler;
import ganymedes01.etfuturum.network.RecipeBookSettingsMessage;
import ganymedes01.etfuturum.network.RecipeBookSyncHandler;
import ganymedes01.etfuturum.network.RecipeBookSyncMessage;
import ganymedes01.etfuturum.network.SkinOptionsHandler;
import ganymedes01.etfuturum.network.SkinOptionsMessage;
import ganymedes01.etfuturum.network.StopSoundHandler;
import ganymedes01.etfuturum.network.StopSoundMessage;
import ganymedes01.etfuturum.network.AnimalVariantHandler;
import ganymedes01.etfuturum.network.AnimalVariantMessage;
import ganymedes01.etfuturum.network.AttackYawHandler;
import ganymedes01.etfuturum.network.AttackYawMessage;
import ganymedes01.etfuturum.network.BlackHeartParticlesHandler;
import ganymedes01.etfuturum.network.BlackHeartParticlesMessage;
import ganymedes01.etfuturum.network.BlockEditorOpenHandler;
import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import ganymedes01.etfuturum.network.BlockEditorUpdateHandler;
import ganymedes01.etfuturum.network.BlockEditorUpdateMessage;
import ganymedes01.etfuturum.network.BoatMoveHandler;
import ganymedes01.etfuturum.network.BoatMoveMessage;
import ganymedes01.etfuturum.network.BundleSelectHandler;
import ganymedes01.etfuturum.network.BundleSelectMessage;
import ganymedes01.etfuturum.network.ChestBoatOpenInventoryHandler;
import ganymedes01.etfuturum.network.ChestBoatOpenInventoryMessage;
import ganymedes01.etfuturum.network.CombatRulesHandler;
import ganymedes01.etfuturum.network.CombatRulesMessage;
import ganymedes01.etfuturum.network.DeathPositionHandler;
import ganymedes01.etfuturum.network.DeathPositionMessage;
import ganymedes01.etfuturum.network.ElderGuardianCurseHandler;
import ganymedes01.etfuturum.network.ElderGuardianCurseMessage;
import ganymedes01.etfuturum.network.HangingSignOpenHandler;
import ganymedes01.etfuturum.network.HangingSignOpenMessage;
import ganymedes01.etfuturum.network.HangingSignUpdateHandler;
import ganymedes01.etfuturum.network.HangingSignUpdateMessage;
import ganymedes01.etfuturum.network.ItemCooldownHandler;
import ganymedes01.etfuturum.network.ItemCooldownMessage;
import ganymedes01.etfuturum.network.LecternHandler;
import ganymedes01.etfuturum.network.LecternMessage;
import ganymedes01.etfuturum.network.MerchantOffersHandler;
import ganymedes01.etfuturum.network.MerchantOffersMessage;
import ganymedes01.etfuturum.network.RaidBarHandler;
import ganymedes01.etfuturum.network.RaidBarMessage;
import ganymedes01.etfuturum.network.ShoulderParrotsHandler;
import ganymedes01.etfuturum.network.ShoulderParrotsMessage;
import ganymedes01.etfuturum.network.SmashHandler;
import ganymedes01.etfuturum.network.SmashMessage;
import ganymedes01.etfuturum.network.SonicBoomHandler;
import ganymedes01.etfuturum.network.SonicBoomMessage;
import ganymedes01.etfuturum.network.SpearHitHandler;
import ganymedes01.etfuturum.network.SpearHitMessage;
import ganymedes01.etfuturum.network.SpearJabHandler;
import ganymedes01.etfuturum.network.SpearJabMessage;
import ganymedes01.etfuturum.network.StartElytraFlyingHandler;
import ganymedes01.etfuturum.network.StartElytraFlyingMessage;
import ganymedes01.etfuturum.network.SpinAttackHandler;
import ganymedes01.etfuturum.network.SpinAttackMessage;
import ganymedes01.etfuturum.network.StuckStingersHandler;
import ganymedes01.etfuturum.network.StuckStingersMessage;
import ganymedes01.etfuturum.network.TotemHandler;
import ganymedes01.etfuturum.network.TotemMessage;
import ganymedes01.etfuturum.network.VibrationParticleHandler;
import ganymedes01.etfuturum.network.VibrationParticleMessage;
import ganymedes01.etfuturum.network.VillagerLookHandler;
import ganymedes01.etfuturum.network.VillagerLookMessage;
import ganymedes01.etfuturum.network.WindBurstHandler;
import ganymedes01.etfuturum.network.WindBurstMessage;
import ganymedes01.etfuturum.network.WoodSignOpenHandler;
import ganymedes01.etfuturum.network.WoodSignOpenMessage;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.potion.ModernPotion;
import ganymedes01.etfuturum.recipes.ModRecipes;
import ganymedes01.etfuturum.recipes.SmithingTableRecipes;
import ganymedes01.etfuturum.recipes.StonecutterRecipes;
import ganymedes01.etfuturum.shapes.BlockShapes;
import ganymedes01.etfuturum.shapes.BlockSupport;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.world.map.ModernMapColors;
import ganymedes01.etfuturum.world.EtFuturumLateWorldGenerator;
import ganymedes01.etfuturum.world.EtFuturumWorldGenerator;
import ganymedes01.etfuturum.world.GroupSpawner;
import ganymedes01.etfuturum.world.SurvivalSources;
import ganymedes01.etfuturum.world.end.biome.EndBiomeManager;
import ganymedes01.etfuturum.world.end.dimension.DimensionProviderEFREnd;
import ganymedes01.etfuturum.world.nether.biome.utils.NetherBiomeManager;
import ganymedes01.etfuturum.world.nether.dimension.DimensionProviderEFRNether;
import ganymedes01.etfuturum.world.nether.spawn.NetherSpawnLists;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiomeManager;
import ganymedes01.etfuturum.world.overworld.biome.OverworldSpawnLists;
import ganymedes01.etfuturum.world.structure.OceanMonument;
import makamys.mclib.core.MCLib;
import makamys.mclib.core.MCLibModules;
import makamys.mclib.ext.assetdirector.ADConfig;
import makamys.mclib.ext.assetdirector.AssetDirectorAPI;

import net.minecraft.block.Block;
import net.minecraft.block.Block.SoundType;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockHay;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLilyPad;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockOre;
import net.minecraft.block.BlockStem;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.commons.lang3.ArrayUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;


import static ganymedes01.etfuturum.lib.Reference.DISPLAY_NAME;
import static ganymedes01.etfuturum.lib.Reference.MOD_GROUP;
import static ganymedes01.etfuturum.lib.Reference.MOD_ID;

@Mod(
		modid = MOD_ID,
		name = DISPLAY_NAME,
		version = Tags.VERSION,
		dependencies = Reference.DEPENDENCIES

)

public class EtFuturum {

	@Instance(MOD_ID)
	public static EtFuturum instance;

	@SidedProxy(clientSide = MOD_GROUP + ".core.proxy.ClientProxy", serverSide = MOD_GROUP + ".core.proxy.CommonProxy")
	public static CommonProxy proxy;

	public static SimpleNetworkWrapper networkWrapper;

	public static CreativeTabs creativeTabItems = new CreativeTabs(MOD_ID + ".items") {
		@Override
		public Item getTabIconItem() {
			return  ModItems.RAW_ORE.isEnabled() ? ModItems.RAW_ORE.get()
					: ModItems.NETHERITE_SCRAP.isEnabled() ? ModItems.NETHERITE_SCRAP.get()
					: ModItems.PRISMARINE_SHARD.isEnabled() ? ModItems.PRISMARINE_SHARD.get()
					: Items.magma_cream;
		}

		@Override
		public void displayAllReleventItems(List<ItemStack> p_78018_1_) {
			for (byte i = 1; i <= 3; i++) {
				ItemStack firework = new ItemStack(Items.fireworks);
				NBTTagCompound nbt = new NBTTagCompound();
				NBTTagCompound nbt2 = new NBTTagCompound();
				nbt2.setByte("Flight", i);
				nbt.setTag("Fireworks", nbt2);
				firework.setTagCompound(nbt);
				p_78018_1_.add(firework);
			}
			for (int i : ModEntityList.eggIDs) {
				p_78018_1_.add(new ItemStack(Items.spawn_egg, 1, i));
			}
			super.displayAllReleventItems(p_78018_1_);
		}
	};

	public static CreativeTabs creativeTabBlocks = new CreativeTabs(MOD_ID + ".blocks") {
		@Override
		public Item getTabIconItem() {
			return ModBlocks.COPPER_BLOCK.isEnabled() ? ModBlocks.COPPER_BLOCK.getItem()
					: ModBlocks.CHERRY_LOG.isEnabled() ? ModBlocks.CHERRY_LOG.getItem()
					: ModBlocks.SMOKER.isEnabled() ? ModBlocks.SMOKER.getItem()
					: ModBlocks.CHORUS_FLOWER.isEnabled() ? ModBlocks.CHORUS_FLOWER.getItem()
					: Item.getItemFromBlock(Blocks.ender_chest);
		}

		@Override
		public void displayAllReleventItems(List<ItemStack> list) {
			list.add(new ItemStack(Blocks.mob_spawner));
			super.displayAllReleventItems(list);

			//Remove the sign items from the list; we'll add them back in a moment
			Iterator<ItemStack> iterator = list.iterator();
			while (iterator.hasNext()) {
				ItemStack stack = iterator.next();
				for (ModItems sign : ModItems.OLD_SIGN_ITEMS) {
					if (stack.getItem() == sign.get()) {
						iterator.remove();
					}
				}
			}

			//Add the sign items back but in a way so they are sorted by their block ID instead of their item ID.
			//This allows them to be in the correct place instead of always at the bottom of the block ID list, since item IDs are always above block IDs
			for (ModItems sign : ModItems.OLD_SIGN_ITEMS) {
				for (ItemStack stack : list) {
					if (Item.getIdFromItem(stack.getItem()) > Block.getIdFromBlock(((ItemWoodSign) sign.get()).getSignBlock())) {
						list.add(list.indexOf(stack), sign.newItemStack());
						break;
					}
				}
			}
		}
	};

	@EventHandler
	public void onConstruction(FMLConstructionEvent event) {
		if(Reference.SNAPSHOT_BUILD && !Reference.DEV_ENVIRONMENT) {
			Logger.info(MOD_ID + " is in snapshot mode. Disabling update checker... Other features may also be different.");
		}

		MCLib.init();

		ModernSoundEvents.Config config = new ModernSoundEvents.Config();

		getSounds(config);

		if (ConfigFunctions.enableNewTextures || ConfigFunctions.needsModernTextures() || ConfigBlocksItems.needsModernTextures || ConfigEntities.needsModernTextures) {
			config.addJar(Reference.MODERN_TEXTURES_VERSION);
		}

		if ((ConfigFunctions.enableSubtitles || ConfigFunctions.enableModernGuis) && event.getSide().isClient()) {
			ModernSubtitles.addFiles(config);
		}

		if (ConfigFunctions.enableModernGuis && event.getSide().isClient()) {
			ModernGuis.addFiles(config);
		}

		AssetDirectorAPI.register(config);
	}

	public static final String NETHER_FORTRESS = "netherFortress";
	private Field fortressWeightedField;

	/**
	 * Without Forge's support for it, the fortress has a list of its own.
	 */
	@SuppressWarnings("unchecked")
	private void fillFortressChests() {
		if (fortressWeightedField == null) {
			return;
		}
		try {
			Field contents = ChestGenHooks.class.getDeclaredField("contents");
			contents.setAccessible(true);
			List<WeightedRandomChestContent> loot = (List<WeightedRandomChestContent>) contents.get(ChestGenHooks.getInfo(NETHER_FORTRESS));
			if (!loot.isEmpty()) {
				fortressWeightedField.set(null, loot.toArray(new WeightedRandomChestContent[0]));
			}
		} catch (Exception e) {
			System.out.println("Failed to fill Nether fortress loot table:");
			e.printStackTrace();
		}
	}

	@EventHandler
	@SuppressWarnings("unchecked")
	public void preInit(FMLPreInitializationEvent event) {
		try {
			Field chestInfo = ChestGenHooks.class.getDeclaredField("chestInfo");
			chestInfo.setAccessible(true);
			if (!((HashMap<String, ChestGenHooks>) chestInfo.get(null)).containsKey(NETHER_FORTRESS)) {
				fortressWeightedField = Class.forName("net.minecraft.world.gen.structure.StructureNetherBridgePieces$Piece").getDeclaredField("field_111019_a");
				fortressWeightedField.setAccessible(true);
				((HashMap<String, ChestGenHooks>) chestInfo.get(null)).put(NETHER_FORTRESS, new ChestGenHooks(NETHER_FORTRESS, (WeightedRandomChestContent[]) fortressWeightedField.get(null), 2, 5));
			}
		} catch (Exception e) {
			System.out.println("Failed to get Nether fortress loot table:");
			e.printStackTrace();
		}

		for (ModBlocks block : ModBlocks.VALUES) {
			if (block.isEnabled() && block.get() instanceof IInitAction) {
				((IInitAction) block.get()).preInitAction();
			}
		}
		for (ModItems item : ModItems.VALUES) {
			if (item.isEnabled() && item.get() instanceof IInitAction) {
				((IInitAction) item.get()).preInitAction();
			}
		}

		ModBlocks.init();
		ModItems.init();
		ModernBlockProperties.init();
		ModernMapColors.load();
		if (ConfigFunctions.enableModernItemProperties) {
			ModernItemProperties.init();
		}
		NetherliciousMigration.preInit();
		if (ConfigBlocksItems.enableNewPaintings) {
			ModernPaintings.register();
		}
		ModEnchantments.init();
		ModPotions.init();
		ModernPotion.initIngredients();
		SpectatorMode.init();

		if (event.getSide() == Side.CLIENT) {

			if (ConfigFunctions.enableNewTextures || ConfigFunctions.enableLangReplacements) {
				BuiltInResourcePack.register("vanilla_overrides");
			}

			ModernBlockTexturesResourcePack.inject();

			GrayscaleWaterResourcePack.inject();

			DynamicSoundsResourcePack.inject();
		}

		NetherBiomeManager.init();
		OverworldBiomeManager.init();
		EndBiomeManager.init();

		if (ConfigFunctions.enableModernDyeColors) {
			ModernDyeColors.replaceVanillaColors();
		}

		GameRegistry.registerWorldGenerator(EtFuturumWorldGenerator.INSTANCE, 0);
		GameRegistry.registerWorldGenerator(EtFuturumLateWorldGenerator.INSTANCE, Integer.MAX_VALUE);
		GroupSpawner.register();

		OceanMonument.makeMap();

		NetworkRegistry.INSTANCE.registerGuiHandler(instance, proxy);
		networkWrapper = NetworkRegistry.INSTANCE.newSimpleChannel(MOD_ID);
		networkWrapper.registerMessage(BlackHeartParticlesHandler.class, BlackHeartParticlesMessage.class, 1, Side.CLIENT);
		networkWrapper.registerMessage(WoodSignOpenHandler.class, WoodSignOpenMessage.class, 3, Side.CLIENT);
		networkWrapper.registerMessage(BoatMoveHandler.class, BoatMoveMessage.class, 4, Side.SERVER);
		networkWrapper.registerMessage(ChestBoatOpenInventoryHandler.class, ChestBoatOpenInventoryMessage.class, 5, Side.SERVER);
		networkWrapper.registerMessage(StartElytraFlyingHandler.class, StartElytraFlyingMessage.class, 6, Side.SERVER);
		networkWrapper.registerMessage(AttackYawHandler.class, AttackYawMessage.class, 7, Side.CLIENT);
		networkWrapper.registerMessage(VibrationParticleHandler.class, VibrationParticleMessage.class, 8, Side.CLIENT);
		networkWrapper.registerMessage(HangingSignOpenHandler.class, HangingSignOpenMessage.class, 9, Side.CLIENT);
		networkWrapper.registerMessage(HangingSignUpdateHandler.class, HangingSignUpdateMessage.class, 10, Side.SERVER);
		networkWrapper.registerMessage(LecternHandler.class, LecternMessage.class, 11, Side.SERVER);
		networkWrapper.registerMessage(BlockEditorOpenHandler.class, BlockEditorOpenMessage.class, 12, Side.CLIENT);
		networkWrapper.registerMessage(BlockEditorUpdateHandler.class, BlockEditorUpdateMessage.class, 13, Side.SERVER);
		networkWrapper.registerMessage(TotemHandler.class, TotemMessage.class, 14, Side.CLIENT);
		networkWrapper.registerMessage(ShoulderParrotsHandler.class, ShoulderParrotsMessage.class, 15, Side.CLIENT);
		networkWrapper.registerMessage(SonicBoomHandler.class, SonicBoomMessage.class, 16, Side.CLIENT);
		networkWrapper.registerMessage(SpinAttackHandler.class, SpinAttackMessage.class, 20, Side.CLIENT);
		networkWrapper.registerMessage(ElderGuardianCurseHandler.class, ElderGuardianCurseMessage.class, 21, Side.CLIENT);
		networkWrapper.registerMessage(AnimalVariantHandler.class, AnimalVariantMessage.class, 40, Side.CLIENT);
		networkWrapper.registerMessage(WindBurstHandler.class, WindBurstMessage.class, 30, Side.CLIENT);
		networkWrapper.registerMessage(MerchantOffersHandler.class, MerchantOffersMessage.class, 60, Side.CLIENT);
		networkWrapper.registerMessage(VillagerLookHandler.class, VillagerLookMessage.class, 61, Side.CLIENT);
		networkWrapper.registerMessage(RaidBarHandler.class, RaidBarMessage.class, 62, Side.CLIENT);
		networkWrapper.registerMessage(DragonFightHandler.class, DragonFightMessage.class, 64, Side.CLIENT);
		networkWrapper.registerMessage(CombatRulesHandler.class, CombatRulesMessage.class, 63, Side.CLIENT);
		networkWrapper.registerMessage(SmashHandler.class, SmashMessage.class, 31, Side.CLIENT);
		networkWrapper.registerMessage(SpearJabHandler.class, SpearJabMessage.class, 41, Side.SERVER);
		networkWrapper.registerMessage(ItemCooldownHandler.class, ItemCooldownMessage.class, 43, Side.CLIENT);
		networkWrapper.registerMessage(BundleSelectHandler.class, BundleSelectMessage.class, 44, Side.SERVER);
		networkWrapper.registerMessage(DeathPositionHandler.class, DeathPositionMessage.class, 45, Side.CLIENT);
		networkWrapper.registerMessage(StopSoundHandler.class, StopSoundMessage.class, 46, Side.CLIENT);
		networkWrapper.registerMessage(PlayerPoseHandler.class, PlayerPoseMessage.class, 47, Side.CLIENT);
		networkWrapper.registerMessage(RecipeBookSyncHandler.class, RecipeBookSyncMessage.class, 48, Side.CLIENT);
		networkWrapper.registerMessage(RecipeBookSettingsHandler.class, RecipeBookSettingsMessage.class, 49, Side.SERVER);
		networkWrapper.registerMessage(PlaceRecipeHandler.class, PlaceRecipeMessage.class, 50, Side.SERVER);
		networkWrapper.registerMessage(GhostRecipeHandler.class, GhostRecipeMessage.class, 51, Side.CLIENT);
		networkWrapper.registerMessage(OffhandPacketHandler.class, OffhandPacketMessage.class, 52, Side.SERVER);
		networkWrapper.registerMessage(OffhandSwapHandler.class, OffhandSwapMessage.class, 53, Side.SERVER);
		networkWrapper.registerMessage(OffhandStackHandler.class, OffhandStackMessage.class, 54, Side.CLIENT);
		networkWrapper.registerMessage(OffhandActionHandler.class, OffhandActionMessage.class, 55, Side.CLIENT);
		networkWrapper.registerMessage(OffhandRulesHandler.class, OffhandRulesMessage.class, 56, Side.CLIENT);
		networkWrapper.registerMessage(DeathCauseHandler.class, DeathCauseMessage.class, 66, Side.CLIENT);
		networkWrapper.registerMessage(HealthScoresHandler.class, HealthScoresMessage.class, 67, Side.CLIENT);
		networkWrapper.registerMessage(SkinOptionsHandler.class, SkinOptionsMessage.class, 68, Side.SERVER);
		networkWrapper.registerMessage(StuckStingersHandler.class, StuckStingersMessage.class, 65, Side.CLIENT);
		networkWrapper.registerMessage(SpearHitHandler.class, SpearHitMessage.class, 42, Side.CLIENT);

		if (!Reference.SNAPSHOT_BUILD && !Reference.DEV_ENVIRONMENT) {
			MCLibModules.updateCheckAPI.submitModTask(MOD_ID, Reference.VERSION_NUMBER, Reference.VERSION_URL);
		}

		CompatMisc.runModHooksPreInit();

		if(ModsList.RPLE.isLoaded()) {
			CompatRPLEEventHandler.registerRPLECompat();
		}

        if (ConfigEntities.enableModernWither) {
            BlockDispenser.dispenseBehaviorRegistry.putObject(Items.skull, new DispenserBehaviourWitherSpawning());
        }
	}

	@EventHandler
	public void init(FMLInitializationEvent event) {
		for (ModBlocks block : ModBlocks.VALUES) {
			if (block.isEnabled() && block.get() instanceof IInitAction) {
				((IInitAction) block.get()).initAction();
			}
		}
		for (ModItems item : ModItems.VALUES) {
			if (item.isEnabled() && item.get() instanceof IInitAction) {
				((IInitAction) item.get()).initAction();
			}
		}

		if (ModsList.WAILA.isLoaded()) {
			CompatWaila.register();
		}
		if (ModsList.CHISEL.isLoaded()) {
			CompatChisel.register();
		}

		proxy.registerEvents();
		proxy.registerEntities();
		proxy.registerRenderers();

		CompatMisc.runModHooksInit();

		ModRecipes.init();
	}

	@EventHandler
	public void processIMCRequests(IMCEvent event) {
		for (IMCMessage message : event.getMessages()) {
			if (message.key.equals("register-brewing-fuel")) {
				NBTTagCompound nbt = message.getNBTValue();
				ItemStack stack = ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Fuel"));
				int brews = nbt.getInteger("Brews");
				BrewingFuelRegistry.registerFuel(stack, brews);
			}
		}
	}

	@EventHandler
	@SuppressWarnings("unchecked")
	public void postInit(FMLPostInitializationEvent event) {
		BlockShapes.init();
		if (ConfigFunctions.enableModernBlockPlacement) {
			BlockSupport.init();
		}
		if (ConfigFunctions.enableUpdatedFoodValues) {
			((ItemFood) Items.carrot).healAmount = 3;
			((ItemFood) Items.baked_potato).healAmount = 5;
		}

		if (ConfigMechanics.enableModernWeaponDamage) {
			WeaponDamage.apply(true);
		}
		if (ConfigMechanics.enableModernStrength) {
			ModPotions.updateStrength();
		}
		if (ConfigMechanics.enableVillagerJobs) {
			VillagerJob.init();
			VillagerTrades.init();
		}

		if (ConfigFunctions.enableUpdatedHarvestLevels) {
			Blocks.packed_ice.setHarvestLevel("pickaxe", 0);
			Blocks.ladder.setHarvestLevel("axe", 0);
			Blocks.melon_block.setHarvestLevel("axe", 0);
		}

		if (ConfigFunctions.enableFloatingTrapDoors) {
			BlockTrapDoor.disableValidation = true;
		}

		CompatMisc.runModHooksPostInit();

		Items.blaze_rod.setFull3D();
		Blocks.trapped_chest.setCreativeTab(CreativeTabs.tabRedstone);

		if (ConfigBlocksItems.enableOtherside) {
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.OTHERSIDE_RECORD.get(), 0, 1, 1, 1));
			ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.OTHERSIDE_RECORD.get(), 0, 1, 1, 1));
		}

		if (ConfigBlocksItems.enablePrecipice) {
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.PRECIPICE_RECORD.get(), 0, 1, 1, 1));
			ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.PRECIPICE_RECORD.get(), 0, 1, 1, 1));
		}

		if (ConfigBlocksItems.enableCreatorMusicBox) {
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.CREATOR_MUSIC_BOX_RECORD.get(), 0, 1, 1, 1));
			ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.CREATOR_MUSIC_BOX_RECORD.get(), 0, 1, 1, 1));
		}

		if (ConfigBlocksItems.enableCreator) {
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.CREATOR_RECORD.get(), 0, 1, 1, 1));
			ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.CREATOR_RECORD.get(), 0, 1, 1, 1));
		}

		if (ConfigBlocksItems.enableRelic) {
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.RELIC_RECORD.get(), 0, 1, 1, 1));
			ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.RELIC_RECORD.get(), 0, 1, 1, 1));
		}

		if (ConfigBlocksItems.enableBounce) {
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.BOUNCE_RECORD.get(), 0, 1, 1, 1));
			ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.BOUNCE_RECORD.get(), 0, 1, 1, 1));
		}

		if (ConfigBlocksItems.enableFlurry) {
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.FLURRY_RECORD.get(), 0, 1, 1, 1));
			ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.FLURRY_RECORD.get(), 0, 1, 1, 1));
		}

		if (ConfigBlocksItems.enable5) {
			ChestGenHooks.addItem(ChestGenHooks.STRONGHOLD_CORRIDOR, new WeightedRandomChestContent(ModItems.DISC_FRAGMENT_5.get(), 0, 1, 1, 1));
			ChestGenHooks.addItem(ChestGenHooks.DUNGEON_CHEST, new WeightedRandomChestContent(ModItems.DISC_FRAGMENT_5.get(), 0, 1, 1, 1));
		}

		if (ConfigBlocksItems.enablePigstep) {
			ChestGenHooks.addItem(NETHER_FORTRESS, new WeightedRandomChestContent(ModItems.PIGSTEP_RECORD.get(), 0, 1, 1, 5));
		}

		for (ModBlocks block : ModBlocks.VALUES) {
			if (block.isEnabled() && block.get() instanceof IInitAction) {
				((IInitAction) block.get()).postInitAction();
			}
		}
		for (ModItems item : ModItems.VALUES) {
			if (item.isEnabled() && item.get() instanceof IInitAction) {
				((IInitAction) item.get()).postInitAction();
			}
		}

		if (ConfigModCompat.elytraBaublesExpandedCompat > 0 && ModsList.BAUBLES_EXPANDED.isLoaded()) {
			CompatBaublesExpanded.postInit();
		}

		EtFuturumLootTables.init();
		SurvivalSources.initLoot();
		fillFortressChests();
		if (ConfigEntities.enablePiglins) {
			PiglinItems.init();
		}

		ModRecipes.postInit();
		DeepslateOreRegistry.init();
		StrippedLogRegistry.init();
		RawOreRegistry.init();
		SmithingTableRecipes.init();
		StonecutterRecipes.init();
		CompostingRegistry.init();
		BeePlantRegistry.init();
		PistonBehaviorRegistry.init();

		if (ModsList.TINKERS_CONSTRUCT.isLoaded()) {
			CompatTinkersConstruct.postInit();
		}
	}

	@EventHandler
	@SuppressWarnings("unchecked")
	public void onLoadComplete(FMLLoadCompleteEvent e) {
		ModPotions.checkConflicts();
		ForgeHooks.canToolHarvestBlock(Blocks.stone, 0, null); // Loads the harvest levels of the vanilla ores, which the deepslate ores copy below
		NetherliciousMigration.resolve();

		for (ModBlocks block : ModBlocks.VALUES) {
			if (block.isEnabled() && block.get() instanceof IInitAction) {
				((IInitAction) block.get()).onLoadAction();
			}
		}
		for (ModItems item : ModItems.VALUES) {
			if (item.isEnabled() && item.get() instanceof IInitAction) {
				((IInitAction) item.get()).onLoadAction();
			}
		}

		if (ConfigFunctions.enableModernDispensers) {
			ModernDispenserUses.registerAll();
		}

		if (ConfigEntities.enableSulfurCubes) {
			DispenserBehaviourSulfurCube.registerAll();
		}

		ConfigBase.postInit();
		StatsHandler.INSTANCE.register();

		OverworldBiomeManager.loadComplete();
		EtFuturumWorldGenerator.INSTANCE.postInit();
		WorldEventHandler.INSTANCE.postInit();

		if (ConfigSounds.newBlockSounds) {
			Blocks.jukebox.setStepSound(Block.soundTypeWood);
			Blocks.noteblock.setStepSound(Block.soundTypeWood);
			Blocks.heavy_weighted_pressure_plate.setStepSound(ModSounds.soundIron);
			Blocks.light_weighted_pressure_plate.setStepSound(Block.soundTypeMetal);
			Blocks.tripwire_hook.setStepSound(Block.soundTypeWood);
			Blocks.lever.setStepSound(Block.soundTypeStone);
			Blocks.powered_repeater.setStepSound(Block.soundTypeStone);
			Blocks.unpowered_repeater.setStepSound(Block.soundTypeStone);
			Blocks.powered_comparator.setStepSound(Block.soundTypeStone);
			Blocks.unpowered_comparator.setStepSound(Block.soundTypeStone);
			Blocks.sponge.setStepSound(ModSounds.soundSponge);
			Blocks.web.setStepSound(ModSounds.soundCobweb);
			Blocks.anvil.setStepSound(ModSounds.soundAnvil);
			Blocks.iron_block.setStepSound(ModSounds.soundIron);
			Blocks.iron_bars.setStepSound(ModSounds.soundIron);
			Blocks.iron_door.setStepSound(ModSounds.soundIron);
			Blocks.mob_spawner.setStepSound(ModSounds.soundSpawner);
			Blocks.ice.setStepSound(ModSounds.soundIce);
			Blocks.packed_ice.setStepSound(ModSounds.soundPackedIce);
			Blocks.end_portal_frame.setStepSound(Block.soundTypeGlass);
		}
		if (ConfigSounds.paintingItemFramePlacing) {
			Block block = GameRegistry.findBlock("torchLevers", "paintingDoor");
			if(block != null) {
				block.stepSound = ModSounds.soundPainting;
			}
		}
		if (ConfigBlocksItems.enableDyedBeds) {
			Blocks.bed.setStepSound(Block.soundTypeWood);
		}

		if (ConfigFunctions.enableHoeMining) {
			for (ModBlocks block : new ModBlocks[]{ModBlocks.SHROOMLIGHT, ModBlocks.SPONGE, ModBlocks.DRIED_KELP_BLOCK, ModBlocks.MOSS_BLOCK, ModBlocks.MOSS_CARPET,
					ModBlocks.PALE_MOSS_BLOCK, ModBlocks.PALE_MOSS_CARPET, ModBlocks.STRAW_BED}) {
				if (block.isEnabled()) {
					HoeRegistry.addToHoeArray(block.get());
				}
			}
		}

		if (ConfigFunctions.enableHoeMining) {
			HoeRegistry.addToHoeArray(Blocks.sponge);
		}

		//Block registry iterator
		for (Block block : (Iterable<Block>) Block.blockRegistry) {
			if (ConfigFunctions.enableHoeMining) {
				if (block instanceof BlockLeaves || block instanceof BlockHay || block instanceof BlockSponge || block instanceof BlockNetherWart
						|| block instanceof BlockSculk || block instanceof BlockSculkCatalyst || block instanceof BlockSculkVein
						|| block instanceof BlockSculkSensor || block instanceof BlockSculkShrieker) {
					HoeRegistry.addToHoeArray(block);
				}
			}

			if (ConfigSounds.newBlockSounds) {
				/*
				 * SOUNDS
				 */
				String blockID = Block.blockRegistry.getNameForObject(block).split(":")[1].toLowerCase();

				SoundType sound = getCustomStepSound(block, blockID);
				if (sound != null) {
					block.setStepSound(sound);
				}
			}
		}
		if (ConfigSounds.newBlockSounds) {
			setupMultiBlockSoundRegistry();
		}

		CompatMisc.runModHooksLoadComplete();

		DimensionProviderEFRNether.loadComplete();
		NetherSpawnLists.loadComplete();
		ModRecipes.loadComplete();
		proxy.loadComplete();

		DimensionProviderEFREnd.loadComplete();
	}

	private void setupMultiBlockSoundRegistry() {
		MultiBlockSoundRegistry.addBasic(Blocks.stone_slab, ModSounds.soundNetherBricks, 6, 14);
		MultiBlockSoundRegistry.addBasic(Blocks.double_stone_slab, ModSounds.soundNetherBricks, 6, 14);

		MultiBlockSoundRegistry.addBasic(ExternalContent.Blocks.TCON_MULTIBRICK.get(), ModSounds.soundNetherrack, 2);
		MultiBlockSoundRegistry.addBasic(ExternalContent.Blocks.TCON_MULTIBRICK.get(), ModSounds.soundBoneBlock, 9);
		MultiBlockSoundRegistry.addBasic(ExternalContent.Blocks.TCON_MULTIBRICK_FANCY.get(), ModSounds.soundNetherrack, 2);
		MultiBlockSoundRegistry.addBasic(ExternalContent.Blocks.TCON_MULTIBRICK_FANCY.get(), ModSounds.soundBoneBlock, 9);

		MultiBlockSoundRegistry.addBasic(ModBlocks.DEEPSLATE_BRICK_WALL.get(), ModSounds.soundDeepslateTiles, 1);
		MultiBlockSoundRegistry.addBasic(ModBlocks.DEEPSLATE_BRICKS.get(), ModSounds.soundDeepslateTiles, 2, 3);
		MultiBlockSoundRegistry.addBasic(ModBlocks.DEEPSLATE_BRICK_SLAB.get(), ModSounds.soundDeepslateTiles, 1, 9);

		MultiBlockSoundRegistry.addBasic(ModBlocks.DEEPSLATE_SLAB.get(), ModSounds.soundPolishedDeepslate, 1, 9);
		MultiBlockSoundRegistry.addBasic(ModBlocks.DOUBLE_DEEPSLATE_SLAB.get(), ModSounds.soundPolishedDeepslate, 1, 9);
		MultiBlockSoundRegistry.addBasic(ModBlocks.DEEPSLATE_WALL.get(), ModSounds.soundPolishedDeepslate, 1);

		MultiBlockSoundRegistry.addBasic(ModBlocks.AZALEA.get(), ModSounds.soundFloweringAzalea, 1, 9);

		MultiBlockSoundRegistry.addBasic(ModBlocks.TUFF.get(), ModSounds.soundPolishedTuff, 1);
		MultiBlockSoundRegistry.addBasic(ModBlocks.TUFF.get(), ModSounds.soundTuffBricks, 2, 4);
		MultiBlockSoundRegistry.addBasic(ModBlocks.TUFF_WALL.get(), ModSounds.soundPolishedTuff, 1);
		MultiBlockSoundRegistry.addBasic(ModBlocks.TUFF_WALL.get(), ModSounds.soundTuffBricks, 2);
		MultiBlockSoundRegistry.addBasic(ModBlocks.TUFF_SLAB.get(), ModSounds.soundPolishedTuff, 1, 9);
		MultiBlockSoundRegistry.addBasic(ModBlocks.TUFF_SLAB.get(), ModSounds.soundTuffBricks, 2, 10);
		MultiBlockSoundRegistry.addBasic(ModBlocks.DOUBLE_TUFF_SLAB.get(), ModSounds.soundPolishedTuff, 1, 9);
		MultiBlockSoundRegistry.addBasic(ModBlocks.DOUBLE_TUFF_SLAB.get(), ModSounds.soundTuffBricks, 2, 10);

		MultiBlockSoundRegistry.addBasic(ModBlocks.AMETHYST_CLUSTER_1.get(), ModSounds.soundAmethystBudSmall, 0, 1, 2, 3, 4, 5);
		MultiBlockSoundRegistry.addBasic(ModBlocks.AMETHYST_CLUSTER_2.get(), ModSounds.soundAmethystBudLrg, 0, 1, 2, 3, 4, 5);

		MultiBlockSoundRegistry.addBasic(ModBlocks.SPONGE.get(), ModSounds.soundWetSponge, 1);
		MultiBlockSoundRegistry.addBasic(Blocks.sponge, ModSounds.soundWetSponge, 1);

		MultiBlockSoundRegistry.addBasic(ModBlocks.SAPLING.get(), ModSounds.soundCherrySapling, 1, 9);
		MultiBlockSoundRegistry.addBasic(ModBlocks.LEAVES.get(), ModSounds.soundCherryLeaves, 1, 5, 9, 13);

		MultiBlockSoundRegistry.addBasic(ModBlocks.WOOD_PLANKS.get(), ModSounds.soundNetherWood, 0, 1);
		MultiBlockSoundRegistry.addBasic(ModBlocks.WOOD_PLANKS.get(), ModSounds.soundCherryWood, 3);
		MultiBlockSoundRegistry.addBasic(ModBlocks.WOOD_PLANKS.get(), ModSounds.soundBambooWood, 4);
		MultiBlockSoundRegistry.addBasic(ModBlocks.WOOD_FENCE.get(), ModSounds.soundNetherWood, 0, 1);
		MultiBlockSoundRegistry.addBasic(ModBlocks.WOOD_FENCE.get(), ModSounds.soundCherryWood, 3);
		MultiBlockSoundRegistry.addBasic(ModBlocks.WOOD_FENCE.get(), ModSounds.soundBambooWood, 4);

		MultiBlockSoundRegistry.addBasic(ModBlocks.WOOD_SLAB.get(), ModSounds.soundNetherWood, 0, 1, 8, 9);
		MultiBlockSoundRegistry.addBasic(ModBlocks.WOOD_SLAB.get(), ModSounds.soundCherryWood, 3, 11);
		MultiBlockSoundRegistry.addBasic(ModBlocks.WOOD_SLAB.get(), ModSounds.soundBambooWood, 4, 12);
		MultiBlockSoundRegistry.addBasic(ModBlocks.DOUBLE_WOOD_SLAB.get(), ModSounds.soundNetherWood, 0, 1, 8, 9);
		MultiBlockSoundRegistry.addBasic(ModBlocks.DOUBLE_WOOD_SLAB.get(), ModSounds.soundCherryWood, 3, 11);
		MultiBlockSoundRegistry.addBasic(ModBlocks.DOUBLE_WOOD_SLAB.get(), ModSounds.soundBambooWood, 4, 12);

		MultiBlockSoundRegistry.addBasic(ModBlocks.PACKED_MUD.get(), ModSounds.soundMudBricks, 1);

		if(ModsList.IRON_CHEST.isLoaded() && ModsList.IRON_CHEST.isVersionNewerOrEqual("6.0.78")) { // Version netherite chests were added in
			MultiBlockSoundRegistry.addBasic(ExternalContent.Blocks.IRON_CHEST.get(), ModSounds.soundNetherite, 8);
		}

		if (ExternalContent.Blocks.TCON_METAL.get() != null) {
			{
				BasicMultiBlockSound mbs = new BasicMultiBlockSound() {
					@Override
					public float getPitch(World world, int x, int y, int z, float pitch, MultiBlockSoundRegistry.BlockSoundType type) {
						if (type != MultiBlockSoundRegistry.BlockSoundType.WALK) {
							return pitch * .67F;
						}
						return 1;
					}
				};
				mbs.setTypes(ModSounds.soundCopper, 3);
				mbs.setTypes(ModSounds.soundCopper, 5);
				MultiBlockSoundRegistry.multiBlockSounds.put(ExternalContent.Blocks.TCON_METAL.get(), mbs);
			}
		}
	}

	/**
	 * As of 2.5.0, I removed some ItemBlocks that are just technical blocks (EG, lit EFR furnaces)
	 * We need to use this event since unregistering specifically an ItemBlock from a block makes Forge mistakenly think a save is corrupted.
	 * I add the EFR name check at the beginning just as a safety precaution.
	 * <p>
	 * Forge does some bad checks on if the item is an ItemBlock before letting you run ignoreItemBlock, leading to erroneous errors.
	 * It doesn't look much different than what I do above but their code rarely spits out "Cannot skip an ItemBlock that doesn't have a Block"
	 * Which makes no sense since if the block != null then we're skipping an ItemBlock that DOES have a block, if my block check != null then what else would it be?
	 * So their check must be wrong. Some of Forge's many registry finders are a little faulty at times.
	 * I already know we're running this on an item, and the only other requirement has a broken check.
	 * So I use reflection to force my way. It's rare for a save to actually throw an error, but just in case....
	 * They really should have just had an ITEMBLOCK mapping type to avoid all these hacky checks.
	 * <p>
	 * All this because Forge falsely declares a world corrupt if you remove an ItemBlock from an existing block.
	 * Gee, all that for removing ItemBlocks.
	 * I wrote this bad code to get around Forge's bad code, only to reveal EVEN MORE bad code in Forge I have to write even worse code to avoid.
	 */

	@EventHandler
	public void onMissingMapping(FMLMissingMappingsEvent e) {
		for (FMLMissingMappingsEvent.MissingMapping mapping : e.getAll()) {
			if (NetherliciousMigration.onMissingMapping(mapping)) {
				continue;
			}
			if (mapping.name.startsWith("etfuturum")) {
				if (Block.getBlockById(mapping.id) != null && mapping.type == GameRegistry.Type.ITEM) {
					mapping.ignore();
					ReflectionHelper.setPrivateValue(FMLMissingMappingsEvent.MissingMapping.class, mapping, FMLMissingMappingsEvent.Action.BLOCKONLY, "action");
				}
			}
			if (mapping.name.equals("etfuturum:glow_berries")) {
				mapping.ignore();
			}
		}
	}


	public SoundType getCustomStepSound(Block block, String namespace) {
		if (block.stepSound == Block.soundTypePiston || block.stepSound == Block.soundTypeStone) {
			if (namespace.contains("nether") && namespace.contains("brick")) {
				return ModSounds.soundNetherBricks;
			} else if (namespace.contains("netherrack") || namespace.contains("hellfish")) {
				return ModSounds.soundNetherrack;
			} else if (block == Blocks.quartz_ore || (namespace.contains("nether") && (block instanceof BlockOre || namespace.contains("ore")))) {
				return ModSounds.soundNetherOre;
			} else if (namespace.contains("deepslate")) {
				return namespace.contains("brick") ? ModSounds.soundDeepslateBricks : ModSounds.soundDeepslate;
			} else if (block instanceof BlockNetherWart || (namespace.contains("nether") && namespace.contains("wart"))) {
				return ModSounds.soundCropWarts;
			} else if (namespace.contains("bone") || namespace.contains("ivory")) {
				return ModSounds.soundBoneBlock;
			}
		}

		if (block.stepSound == Block.soundTypeGrass) {
			if (block instanceof BlockVine) {
				return ModSounds.soundVines;
			}

			if (block instanceof BlockLilyPad) {
				return ModSounds.soundLilyPad;
			}
		}

		if (block instanceof BlockStem) {
			return ModSounds.soundHardCrops;
		}

		if (block instanceof BlockCrops) {
			return ModSounds.soundCrops;
		}

		if (block.stepSound == Block.soundTypeSand && namespace.contains("soul") && namespace.contains("sand")) {
			return ModSounds.soundSoulSand;
		}

		if (block.stepSound == Block.soundTypeMetal && (namespace.contains("copper") || (namespace.contains("tin") && !namespace.contains("repeating")))) {
			return ModSounds.soundCopper;
		}

		if (block.getMaterial() == Material.iron && block instanceof BlockHopper) {
			return Block.soundTypeMetal;
		}

		return null;
	}

	@EventHandler
	public void serverAboutToStart(FMLServerAboutToStartEvent event) {
		NetherliciousMigration.checkBeforeWorldLoads();
		DimensionProviderEFRNether.serverAboutToStart();
		OverworldSpawnLists.serverAboutToStart();
		DimensionProviderEFREnd.serverAboutToStart();
	}

	@EventHandler
	public void serverStarting(FMLServerStartingEvent event) {
		if (ConfigFunctions.enableFillCommand) {
			event.registerServerCommand(new CommandFill());
		}
		if (ConfigFunctions.enableModernCommands) {
			ModernCommands.register(event);
		}
		if (CommandLocate.hasTargets()) {
			event.registerServerCommand(new CommandLocate());
		}
	}

	@EventHandler
	public void serverStarted(FMLServerStartedEvent event) {
		NetherSpawnLists.serverStarted();
	}

	@EventHandler
	public void serverStopped(FMLServerStoppedEvent event) {
		ServerEventHandler.INSTANCE.onServerStopped();
	}

	/**
	 * Utility for running string.contains() on a list of strings.
	 */
	public static boolean stringListContainsPhrase(Set<String> set, String string) {
		for (String stringInSet : set) {
			if (string.contains(stringInSet)) {
				return true;
			}
		}
		return false;
	}

	public static List<String> getOreStrings(ItemStack stack) {
		final List<String> list = new ArrayList<>();
		for (int oreID : OreDictionary.getOreIDs(stack)) {
			list.add(OreDictionary.getOreName(oreID));
		}
		return list;
	}

	public static boolean hasDictTag(Block block, String... tags) {
		return hasDictTag(new ItemStack(block), tags);
	}

	public static boolean hasDictTag(Item item, String... tags) {
		return hasDictTag(new ItemStack(item), tags);
	}

	public static boolean hasDictTag(ItemStack stack, String... tags) {
		for (String oreName : getOreStrings(stack)) {
			if (ArrayUtils.contains(tags, oreName)) {
				return true;
			}
		}
		return false;
	}

	public static boolean dictTagsStartWith(Block block, String stringToFind) {
		return dictTagsContain(new ItemStack(block), stringToFind);
	}

	public static boolean dictTagsStartWith(Item item, String stringToFind) {
		return dictTagsContain(new ItemStack(item), stringToFind);
	}

	public static boolean dictTagsStartWith(ItemStack stack, String stringToFind) {
		for (String oreName : getOreStrings(stack)) {
			if (oreName.startsWith(stringToFind)) {
				return true;
			}
		}
		return false;
	}

	public static boolean dictTagsContain(Block block, String stringToFind) {
		return dictTagsContain(new ItemStack(block), stringToFind);
	}

	public static boolean dictTagsContain(Item item, String stringToFind) {
		return dictTagsContain(new ItemStack(item), stringToFind);
	}

	public static boolean dictTagsContain(ItemStack stack, String stringToFind) {
		for (String oreName : getOreStrings(stack)) {
			if (oreName.contains(stringToFind)) {
				return true;
			}
		}
		return false;
	}

	public static PotionEffect getSuspiciousStewEffect(ItemStack stack) {

		if (stack == null)
			return null;

		Item item = stack.getItem();

		if (item == Item.getItemFromBlock(Blocks.red_flower)) {
			switch (stack.getItemDamage()) {
				default:
				case 0:
					return new PotionEffect(Potion.nightVision.id, 100, 0);
				case 1:
					return new PotionEffect(Potion.field_76443_y.id, 7, 0); // saturation
				case 2:
					return new PotionEffect(Potion.fireResistance.id, 60, 0);
				case 3:
					return new PotionEffect(Potion.blindness.id, 220, 0);
				case 4:
				case 5:
				case 6:
				case 7:
					return new PotionEffect(Potion.weakness.id, 140, 0);
				case 8:
					return new PotionEffect(Potion.regeneration.id, 140, 0);
			}
		}

		if (item == Item.getItemFromBlock(Blocks.yellow_flower)) {
			return new PotionEffect(Potion.field_76443_y.id, 7, 0); // saturation
		}

		if (item == Item.getItemFromBlock(ModBlocks.CORNFLOWER.get())) {
			return new PotionEffect(Potion.jump.id, 100, 0);
		}

		if (item == Item.getItemFromBlock(ModBlocks.LILY_OF_THE_VALLEY.get())) {
			return new PotionEffect(Potion.poison.id, 220, 0);
		}

		if (item == Item.getItemFromBlock(ModBlocks.WITHER_ROSE.get())) {
			return new PotionEffect(Potion.wither.id, 140, 0);
		}

		if (item == Item.getItemFromBlock(ModBlocks.GOLDEN_DANDELION.get())) {
			return new PotionEffect(Potion.field_76443_y.id, 7, 0); // saturation
		}

		if (item == Item.getItemFromBlock(ModBlocks.TORCHFLOWER.get())) {
			return new PotionEffect(Potion.nightVision.id, 100, 0);
		}

		if (item == Item.getItemFromBlock(ModBlocks.CLOSED_EYEBLOSSOM.get())) {
			return new PotionEffect(Potion.confusion.id, 140, 0);
		}

		if (item == Item.getItemFromBlock(ModBlocks.OPEN_EYEBLOSSOM.get())) {
			return new PotionEffect(Potion.blindness.id, 220, 0);
		}
		return null;
	}

	private static void getSounds(ModernSoundEvents.Config config) {
		String ver = Reference.MODERN_TEXTURES_VERSION;
		if (ConfigSounds.caveAmbience) {
			for (int i = DynamicSoundsResourcePack.FIRST_NEW_CAVE_SOUND; i <= DynamicSoundsResourcePack.LAST_NEW_CAVE_SOUND; i++) {
				config.addObject(ver, "minecraft/sounds/ambient/cave/cave" + i + ".ogg");
			}
		}
		if (ConfigSounds.modernVanillaSounds) {
			config.addFilesOf(ModernSoundEvents.REPLACEMENTS);
		}
		if (ConfigSounds.modernMusic) {
			config.addFilesOf(ModernSoundEvents.MUSIC);
		}
		if (ConfigSounds.biomeMusic) {
			config.addFilesOf(ModernSoundEvents.BIOME_MUSIC);
			config.addSoundEvent(ver, "music.end", "music");
			config.addSoundEvent(ver, "music.dragon", "music");
			config.addSoundEvent(ver, "music.credits", "music");
		}
		if (NetherliciousMigration.isActive()) {
			config.addFilesOf(ModernSoundEvents.NETHERLICIOUS_RECORDS);
		}

		config.addSoundEvent(ver, "weather.rain", "weather");
		config.addSoundEvent(ver, "weather.rain.above", "weather");
		config.addSoundEvent(ver, "weather.end_flash", "weather");

		config.addSoundEvent(ver, "music.nether.nether_wastes", "music");
		config.addSoundEvent(ver, "ambient.nether_wastes.additions", "ambient");
		config.addSoundEvent(ver, "ambient.nether_wastes.loop", "ambient");
		config.addSoundEvent(ver, "ambient.nether_wastes.mood", "ambient");

		config.addSoundEvent(ver, "music.nether.crimson_forest", "music");
		config.addSoundEvent(ver, "ambient.crimson_forest.additions", "ambient");
		config.addSoundEvent(ver, "ambient.crimson_forest.loop", "ambient");
		config.addSoundEvent(ver, "ambient.crimson_forest.mood", "ambient");

		config.addSoundEvent(ver, "music.nether.warped_forest", "music");
		config.addSoundEvent(ver, "ambient.warped_forest.additions", "ambient");
		config.addSoundEvent(ver, "ambient.warped_forest.loop", "ambient");
		config.addSoundEvent(ver, "ambient.warped_forest.mood", "ambient");

		config.addSoundEvent(ver, "music.nether.soul_sand_valley", "music");
		config.addSoundEvent(ver, "ambient.soul_sand_valley.additions", "ambient");
		config.addSoundEvent(ver, "ambient.soul_sand_valley.loop", "ambient");
		config.addSoundEvent(ver, "ambient.soul_sand_valley.mood", "ambient");

		config.addSoundEvent(ver, "music.nether.basalt_deltas", "music");
		config.addSoundEvent(ver, "ambient.basalt_deltas.additions", "ambient");
		config.addSoundEvent(ver, "ambient.basalt_deltas.loop", "ambient");
		config.addSoundEvent(ver, "ambient.basalt_deltas.mood", "ambient");

		config.addSoundEvent(ver, "music_disc.pigstep", "record");
		config.addSoundEvent(ver, "music_disc.otherside", "record");
		config.addSoundEvent(ver, "music_disc.precipice", "record");
		config.addSoundEvent(ver, "music_disc.creator_music_box", "record");
		config.addSoundEvent(ver, "music_disc.creator", "record");
		config.addSoundEvent(ver, "music_disc.tears", "record");
		config.addSoundEvent(ver, "music_disc.lava_chicken", "record");
		config.addSoundEvent(ver, "music_disc.5", "record");

		config.addSoundEvent(ver, "item.elytra.flying", "player");
		config.addSoundEvent(ver, "enchant.thorns.hit", "player");
		config.addSoundEvent(ver, "entity.boat.paddle_land", "player");
		config.addSoundEvent(ver, "entity.boat.paddle_water", "player");
		config.addSoundEvent(ver, "entity.rabbit.ambient", "neutral");
		config.addSoundEvent(ver, "entity.rabbit.jump", "neutral");
		config.addSoundEvent(ver, "entity.rabbit.attack", "neutral");
		config.addSoundEvent(ver, "entity.rabbit.hurt", "neutral");
		config.addSoundEvent(ver, "entity.rabbit.death", "neutral");
		config.addSoundEvent(ver, "entity.zombie_villager.ambient", "hostile");
		config.addSoundEvent(ver, "entity.zombie_villager.step", "hostile");
		config.addSoundEvent(ver, "entity.zombie_villager.hurt", "hostile");
		config.addSoundEvent(ver, "entity.zombie_villager.death", "hostile");
		config.addSoundEvent(ver, "entity.husk.ambient", "hostile");
		config.addSoundEvent(ver, "entity.husk.step", "hostile");
		config.addSoundEvent(ver, "entity.husk.hurt", "hostile");
		config.addSoundEvent(ver, "entity.husk.death", "hostile");
		config.addSoundEvent(ver, "entity.zombie.converted_to_drowned", "hostile");
		config.addSoundEvent(ver, "entity.husk.converted_to_zombie", "hostile");
		config.addSoundEvent(ver, "entity.stray.ambient", "hostile");
		config.addSoundEvent(ver, "entity.stray.step", "hostile");
		config.addSoundEvent(ver, "entity.stray.hurt", "hostile");
		config.addSoundEvent(ver, "entity.stray.death", "hostile");
		config.addSoundEvent(ver, "entity.skeleton.converted_to_stray", "hostile");
		config.addSoundEvent(ver, "entity.shulker_bullet.hurt", "hostile");
		config.addSoundEvent(ver, "entity.shulker_bullet.hit", "hostile");
		config.addSoundEvent(ver, "entity.shulker.ambient", "hostile");
		config.addSoundEvent(ver, "entity.shulker.open", "hostile");
		config.addSoundEvent(ver, "entity.shulker.close", "hostile");
		config.addSoundEvent(ver, "entity.shulker.shoot", "hostile");
		config.addSoundEvent(ver, "entity.shulker.hurt", "hostile");
		config.addSoundEvent(ver, "entity.shulker.hurt_closed", "hostile");
		config.addSoundEvent(ver, "entity.shulker.death", "hostile");
		config.addSoundEvent(ver, "entity.shulker.teleport", "hostile");
		config.addSoundEvent(ver, "entity.snow_golem.ambient", "neutral");
		config.addSoundEvent(ver, "entity.snow_golem.hurt", "neutral");
		config.addSoundEvent(ver, "entity.snow_golem.death", "neutral");
		config.addSoundEvent(ver, "entity.wither_skeleton.ambient", "hostile");
		config.addSoundEvent(ver, "entity.wither_skeleton.hurt", "hostile");
		config.addSoundEvent(ver, "entity.wither_skeleton.death", "hostile");
		config.addSoundEvent(ver, "entity.wither_skeleton.step", "hostile");
		config.addSoundEvent(ver, "entity.squid.ambient", "neutral");
		config.addSoundEvent(ver, "entity.squid.hurt", "neutral");
		config.addSoundEvent(ver, "entity.squid.death", "neutral");
		config.addSoundEvent(ver, "entity.squid.squirt", "neutral");
		config.addSoundEvent(ver, "entity.witch.ambient", "hostile");
		config.addSoundEvent(ver, "entity.witch.hurt", "hostile");
		config.addSoundEvent(ver, "entity.witch.death", "hostile");
		config.addSoundEvent(ver, "entity.witch.drink", "hostile");
		config.addSoundEvent(ver, "entity.item_frame.add_item", "player");
		config.addSoundEvent(ver, "entity.item_frame.break", "player");
		config.addSoundEvent(ver, "entity.item_frame.place", "player");
		config.addSoundEvent(ver, "entity.item_frame.remove_item", "player");
		config.addSoundEvent(ver, "entity.item_frame.rotate_item", "player");
		config.addSoundEvent(ver, "entity.painting.break", "player");
		config.addSoundEvent(ver, "entity.painting.place", "player");
		config.addSoundEvent(ver, "entity.ender_eye.death", "neutral");
		config.addSoundEvent(ver, "entity.ender_eye.launch", "neutral");
		config.addSoundEvent(ver, "entity.fishing_bobber.retrieve", "neutral");
		config.addSoundEvent(ver, "entity.fishing_bobber.throw", "neutral");
		config.addSoundEvent(ver, "entity.fishing_bobber.splash", "neutral");
		config.addSoundEvent(ver, "entity.horse.eat", "neutral");
		config.addSoundEvent(ver, "entity.cow.milk", "neutral");
		config.addSoundEvent(ver, "entity.mooshroom.milk", "neutral");
		config.addSoundEvent(ver, "entity.mooshroom.convert", "neutral");
		config.addSoundEvent(ver, "entity.bee.loop", "neutral");
		config.addSoundEvent(ver, "entity.bee.loop_aggressive", "neutral");
		config.addSoundEvent(ver, "entity.bee.hurt", "neutral");
		config.addSoundEvent(ver, "entity.bee.death", "neutral");
		config.addSoundEvent(ver, "entity.bee.pollinate", "neutral");
		config.addSoundEvent(ver, "entity.bee.sting", "neutral");
		config.addSoundEvent(ver, "entity.fox.eat", "neutral");
		config.addSoundEvent(ver, "entity.fox.aggro", "neutral");
		config.addSoundEvent(ver, "entity.fox.spit", "neutral");
		config.addSoundEvent(ver, "entity.fox.screech", "neutral");
		config.addSoundEvent(ver, "entity.fox.sleep", "neutral");
		config.addSoundEvent(ver, "entity.fox.ambient", "neutral");
		config.addSoundEvent(ver, "entity.fox.hurt", "neutral");
		config.addSoundEvent(ver, "entity.fox.death", "neutral");
		config.addSoundEvent(ver, "entity.fox.bite", "neutral");
		config.addSoundEvent(ver, "entity.fox.sniff", "neutral");


		config.addSoundEvent(ver, "entity.player.hurt_on_fire", "player");
		config.addSoundEvent(ver, "entity.player.hurt_drown", "player");
		config.addSoundEvent(ver, "entity.player.hurt_sweet_berry_bush", "player");
		config.addSoundEvent(ver, "entity.player.attack.crit", "player");
		config.addSoundEvent(ver, "entity.player.attack.knockback", "player");
		config.addSoundEvent(ver, "entity.player.attack.nodamage", "player");
		config.addSoundEvent(ver, "entity.player.attack.strong", "player");
		config.addSoundEvent(ver, "entity.player.attack.sweep", "player");
		config.addSoundEvent(ver, "entity.player.attack.weak", "player");
		config.addSoundEvent(ver, "entity.player.splash.high_speed", "player");

		config.addSoundEvent(ver, "item.axe.scrape", "player");
		config.addSoundEvent(ver, "item.axe.wax_off", "player");
		config.addSoundEvent(ver, "item.axe.strip", "player");
		config.addSoundEvent(ver, "item.hoe.till", "player");
		config.addSoundEvent(ver, "item.honeycomb.wax_on", "player");
		config.addSoundEvent(ver, "item.totem.use", "player");
		config.addSoundEvent(ver, "item.shovel.flatten", "player");
		config.addSoundEvent(ver, "item.chorus_fruit.teleport", "player");
		config.addSoundEvent(ver, "item.book.page_turn", "player");
		config.addSoundEvent(ver, "item.bucket.fill", "player");
		config.addSoundEvent(ver, "item.bucket.fill_lava", "player");
		config.addSoundEvent(ver, "item.bucket.empty", "player");
		config.addSoundEvent(ver, "item.bucket.empty_lava", "player");
		config.addSoundEvent(ver, "item.bottle.fill", "player");
		config.addSoundEvent(ver, "item.bottle.empty", "player");
		config.addSoundEvent(ver, "item.bone_meal.use", "player");
		config.addSoundEvent(ver, "item.honey_bottle.drink", "player");

		config.addSoundEvent(ver, "item.armor.equip_leather", "player");
		config.addSoundEvent(ver, "item.armor.equip_gold", "player");
		config.addSoundEvent(ver, "item.armor.equip_chain", "player");
		config.addSoundEvent(ver, "item.armor.equip_iron", "player");
		config.addSoundEvent(ver, "item.armor.equip_diamond", "player");
		config.addSoundEvent(ver, "item.armor.equip_netherite", "player");
		config.addSoundEvent(ver, "item.armor.equip_turtle", "player");
		config.addSoundEvent(ver, "item.armor.equip_generic", "player");
		config.addSoundEvent(ver, "item.armor.equip_elytra", "player");

		config.addSoundEvent(ver, "block.note_block.banjo", "record");
		config.addSoundEvent(ver, "block.note_block.bell", "record");
		config.addSoundEvent(ver, "block.note_block.bit", "record");
		config.addSoundEvent(ver, "block.note_block.chime", "record");
		config.addSoundEvent(ver, "block.note_block.cow_bell", "record");
		config.addSoundEvent(ver, "block.note_block.didgeridoo", "record");
		config.addSoundEvent(ver, "block.note_block.flute", "record");
		config.addSoundEvent(ver, "block.note_block.guitar", "record");
		config.addSoundEvent(ver, "block.note_block.harp", "record");
		config.addSoundEvent(ver, "block.note_block.iron_xylophone", "record");
		config.addSoundEvent(ver, "block.note_block.xylophone", "record");

		config.addSoundEvent(ver, "block.barrel.open", "block");
		config.addSoundEvent(ver, "block.barrel.close", "block");
		config.addSoundEvent(ver, "block.chorus_flower.grow", "block");
		config.addSoundEvent(ver, "block.chorus_flower.death", "block");
		config.addSoundEvent(ver, "block.end_portal.spawn", "ambient");
		config.addSoundEvent(ver, "block.end_portal_frame.fill", "block");
		config.addSoundEvent(ver, "block.shulker_box.open", "block");
		config.addSoundEvent(ver, "block.shulker_box.close", "block");
		config.addSoundEvent(ver, "block.sweet_berry_bush.pick_berries", "player");
		config.addSoundEvent(ver, "block.brewing_stand.brew", "block");
		config.addSoundEvent(ver, "block.furnace.fire_crackle", "block");
		config.addSoundEvent(ver, "block.blastfurnace.fire_crackle", "block");
		config.addSoundEvent(ver, "block.smoker.smoke", "block");
		config.addSoundEvent(ver, "block.chest.close", "block");
		config.addSoundEvent(ver, "block.ender_chest.open", "block");
		config.addSoundEvent(ver, "block.ender_chest.close", "block");
		config.addSoundEvent(ver, "block.composter.empty", "block");
		config.addSoundEvent(ver, "block.composter.fill", "block");
		config.addSoundEvent(ver, "block.composter.fill_success", "block");
		config.addSoundEvent(ver, "block.composter.ready", "block");
		config.addSoundEvent(ver, "block.amethyst_block.hit", "block");
		config.addSoundEvent(ver, "block.amethyst_block.chime", "block");
		config.addSoundEvent(ver, "block.amethyst_block.resonate", "block");
		config.addSoundEvent(ver, "block.smithing_table.use", "player");
		config.addSoundEvent(ver, "block.enchantment_table.use", "player");
		config.addSoundEvent(ver, "block.beacon.activate", "block");
		config.addSoundEvent(ver, "block.beacon.ambient", "block");
		config.addSoundEvent(ver, "block.beacon.deactivate", "block");
		config.addSoundEvent(ver, "block.beacon.power_select", "block");
		config.addSoundEvent(ver, "block.honey_block.slide", "neutral");
		config.addSoundEvent(ver, "block.beehive.drip", "block");
		config.addSoundEvent(ver, "block.beehive.enter", "neutral");
		config.addSoundEvent(ver, "block.beehive.exit", "neutral");
		config.addSoundEvent(ver, "block.beehive.work", "neutral");
		config.addSoundEvent(ver, "block.beehive.shear", "player");
		config.addSoundEvent(ver, "block.sponge.absorb", "block");
		config.addSoundEvent(ver, "block.copper_bulb.turn_on", "block");
		config.addSoundEvent(ver, "block.copper_bulb.turn_off", "block");
		config.addSoundEvent(ver, "block.sculk.spread", "block");
		config.addSoundEvent(ver, "block.sculk.charge", "block");
		config.addSoundEvent(ver, "block.sculk_catalyst.bloom", "block");
		config.addSoundEvent(ver, "block.sculk_sensor.clicking", "block");
		config.addSoundEvent(ver, "block.sculk_sensor.clicking_stop", "block");
		config.addSoundEvent(ver, "block.sculk_shrieker.shriek", "block");
		config.addSoundEvent(ver, "block.pointed_dripstone.land", "block");
		config.addSoundEvent(ver, "block.pointed_dripstone.drip_water", "block");
		config.addSoundEvent(ver, "block.pointed_dripstone.drip_lava", "block");
		config.addSoundEvent(ver, "block.pointed_dripstone.drip_water_into_cauldron", "block");
		config.addSoundEvent(ver, "block.pointed_dripstone.drip_lava_into_cauldron", "block");
		config.addSoundEvent(ver, "block.bubble_column.bubble_pop", "block");
		config.addSoundEvent(ver, "block.bubble_column.upwards_ambient", "block");
		config.addSoundEvent(ver, "block.bubble_column.upwards_inside", "neutral");
		config.addSoundEvent(ver, "block.bubble_column.whirlpool_ambient", "block");
		config.addSoundEvent(ver, "block.bubble_column.whirlpool_inside", "neutral");

		config.addSoundEvent(ver, "block.fence_gate.open", "block");
		config.addSoundEvent(ver, "block.fence_gate.close", "block");
		config.addSoundEvent(ver, "block.nether_wood_fence_gate.open", "block");
		config.addSoundEvent(ver, "block.nether_wood_fence_gate.close", "block");
		config.addSoundEvent(ver, "block.cherry_wood_fence_gate.open", "block");
		config.addSoundEvent(ver, "block.cherry_wood_fence_gate.close", "block");
		config.addSoundEvent(ver, "block.bamboo_wood_fence_gate.open", "block");
		config.addSoundEvent(ver, "block.bamboo_wood_fence_gate.close", "block");

		config.addSoundEvent(ver, "block.wooden_door.open", "block");
		config.addSoundEvent(ver, "block.wooden_door.close", "block");
		config.addSoundEvent(ver, "block.nether_wood_door.open", "block");
		config.addSoundEvent(ver, "block.nether_wood_door.close", "block");
		config.addSoundEvent(ver, "block.cherry_wood_door.open", "block");
		config.addSoundEvent(ver, "block.cherry_wood_door.close", "block");
		config.addSoundEvent(ver, "block.bamboo_wood_door.open", "block");
		config.addSoundEvent(ver, "block.bamboo_wood_door.close", "block");
		config.addSoundEvent(ver, "block.iron_door.open", "block");
		config.addSoundEvent(ver, "block.iron_door.close", "block");
		config.addSoundEvent(ver, "block.copper_door.open", "block");
		config.addSoundEvent(ver, "block.copper_door.close", "block");

		config.addSoundEvent(ver, "block.wooden_trapdoor.open", "block");
		config.addSoundEvent(ver, "block.wooden_trapdoor.close", "block");
		config.addSoundEvent(ver, "block.nether_wood_trapdoor.open", "block");
		config.addSoundEvent(ver, "block.nether_wood_trapdoor.close", "block");
		config.addSoundEvent(ver, "block.cherry_wood_trapdoor.open", "block");
		config.addSoundEvent(ver, "block.cherry_wood_trapdoor.close", "block");
		config.addSoundEvent(ver, "block.bamboo_wood_trapdoor.open", "block");
		config.addSoundEvent(ver, "block.bamboo_wood_trapdoor.close", "block");
		config.addSoundEvent(ver, "block.iron_trapdoor.open", "block");
		config.addSoundEvent(ver, "block.iron_trapdoor.close", "block");
		config.addSoundEvent(ver, "block.copper_trapdoor.open", "block");
		config.addSoundEvent(ver, "block.copper_trapdoor.close", "block");

		config.addSoundEvent(ver, "block.wooden_button.click_off", "block");
		config.addSoundEvent(ver, "block.wooden_button.click_on", "block");
		config.addSoundEvent(ver, "block.nether_wood_button.click_off", "block");
		config.addSoundEvent(ver, "block.nether_wood_button.click_on", "block");
		config.addSoundEvent(ver, "block.cherry_wood_button.click_off", "block");
		config.addSoundEvent(ver, "block.cherry_wood_button.click_on", "block");
		config.addSoundEvent(ver, "block.bamboo_wood_button.click_off", "block");
		config.addSoundEvent(ver, "block.bamboo_wood_button.click_on", "block");

		config.addSoundEvent(ver, "block.wooden_pressure_plate.click_off", "block");
		config.addSoundEvent(ver, "block.wooden_pressure_plate.click_on", "block");
		config.addSoundEvent(ver, "block.nether_wood_pressure_plate.click_off", "block");
		config.addSoundEvent(ver, "block.nether_wood_pressure_plate.click_on", "block");
		config.addSoundEvent(ver, "block.cherry_wood_pressure_plate.click_off", "block");
		config.addSoundEvent(ver, "block.cherry_wood_pressure_plate.click_on", "block");
		config.addSoundEvent(ver, "block.metal_pressure_plate.click_off", "block");
		config.addSoundEvent(ver, "block.metal_pressure_plate.click_on", "block");

		for (String sound : new String[]{"block.firefly_bush.idle", "block.dry_grass.ambient", "block.pale_hanging_moss.idle", "block.eyeblossom.open", "block.eyeblossom.open_long", "block.eyeblossom.close",
				"block.eyeblossom.close_long", "block.eyeblossom.idle", "block.big_dripleaf.tilt_down", "block.big_dripleaf.tilt_up"}) {
			config.addSoundEvent(ver, sound, "block");
		}

		for (String sound : new String[]{"block.bell.resonate", "block.bell.use", "block.cake.add_candle", "block.campfire.crackle", "block.candle.ambient", "block.candle.extinguish", "block.chiseled_bookshelf.insert",
				"block.chiseled_bookshelf.insert.enchanted", "block.chiseled_bookshelf.pickup", "block.chiseled_bookshelf.pickup.enchanted", "block.conduit.activate", "block.conduit.ambient",
				"block.conduit.ambient.short", "block.conduit.attack.target", "block.conduit.deactivate", "block.copper_chest.open",
				"block.copper_chest.close", "block.copper_chest_weathered.open", "block.copper_chest_weathered.close", "block.copper_chest_oxidized.open",
				"block.copper_chest_oxidized.close", "block.crafter.craft", "block.crafter.fail", "block.decorated_pot.insert", "block.decorated_pot.insert_fail",
				"block.decorated_pot.shatter", "block.grindstone.use", "block.respawn_anchor.ambient", "block.respawn_anchor.charge", "block.respawn_anchor.deplete",
				"block.respawn_anchor.set_spawn", "block.shelf.activate", "block.shelf.deactivate", "block.shelf.multi_swap", "block.shelf.single_swap", "block.shelf.place_item",
				"block.shelf.take_item", "block.sign.waxed_interact_fail", "entity.copper_golem_become_statue"}) {
			config.addSoundEvent(ver, sound, "block");
		}
		for (String sound : new String[]{"block.creaking_heart.idle", "block.dried_ghast.ambient", "block.dried_ghast.ambient_water", "block.dried_ghast.place_in_water",
				"block.dried_ghast.transition", "block.frogspawn.hatch", "block.sniffer_egg.crack", "block.sniffer_egg.hatch", "block.trial_spawner.ambient",
				"block.trial_spawner.ambient_ominous", "block.trial_spawner.close_shutter", "block.trial_spawner.detect_player", "block.trial_spawner.eject_item",
				"block.trial_spawner.ominous_activate", "block.trial_spawner.open_shutter", "block.trial_spawner.about_to_spawn_item",
				"block.trial_spawner.spawn_item", "block.trial_spawner.spawn_item_begin", "block.trial_spawner.spawn_mob", "block.vault.activate",
				"block.vault.ambient", "block.vault.close_shutter", "block.vault.deactivate", "block.vault.eject_item", "block.vault.insert_item",
				"block.vault.insert_item_fail", "block.vault.open_shutter", "block.vault.reject_rewarded_player", "entity.turtle.egg_break",
				"entity.turtle.egg_crack", "entity.turtle.egg_hatch"}) {
			config.addSoundEvent(ver, sound, "block");
		}
		for (String sound : new String[]{"item.book.put", "item.bucket.empty_powder_snow", "item.bucket.fill_powder_snow", "item.dye.use", "item.brush.brushing.generic",
				"item.brush.brushing.gravel", "item.brush.brushing.gravel.complete", "item.brush.brushing.sand", "item.brush.brushing.sand.complete", "item.ominous_bottle.dispose"}) {
			config.addSoundEvent(ver, sound, "player");
		}

		if (ConfigBlocksItems.enableCrossbow) {
			config.addModernSoundEvents("item.crossbow.hit", "item.crossbow.loading_end", "item.crossbow.loading_middle", "item.crossbow.loading_start", "item.crossbow.quick_charge_1",
					"item.crossbow.quick_charge_2", "item.crossbow.quick_charge_3", "item.crossbow.shoot");
		}
		if (ConfigEnchantsPotions.enableSoulSpeed) {
			config.addModernSoundEvents("particle.soul_escape");
		}
		// Not ModBlocks.END_GATEWAY.isEnabled(): this runs in construction, and ModBlocks looks up the blocks of
		// other mods (Witchery, Biomes O' Plenty) when it loads, before those mods have registered any.
		if (ConfigExperiments.endDimensionProvider) {
			config.addModernSoundEvents("block.end_gateway.spawn");
		}
		if (ConfigEnchantsPotions.enableTrialEffects) {
			config.addModernSoundEvents("entity.breeze.wind_burst");
		}
		if (ConfigMechanics.enableVillagerJobs) {
			config.addModernSoundEvents("entity.villager.work_armorer", "entity.villager.work_butcher", "entity.villager.work_cartographer", "entity.villager.work_cleric", "entity.villager.work_farmer",
					"entity.villager.work_fisherman", "entity.villager.work_fletcher", "entity.villager.work_leatherworker", "entity.villager.work_librarian", "entity.villager.work_mason",
					"entity.villager.work_shepherd", "entity.villager.work_toolsmith", "entity.villager.work_weaponsmith");
		}
		if (ConfigMechanics.enableRaids) {
			config.addModernSoundEvents("entity.evoker.celebrate", "entity.pillager.celebrate", "entity.ravager.celebrate", "entity.villager.celebrate", "entity.vindicator.celebrate",
					"entity.witch.celebrate", "event.mob_effect.raid_omen", "event.raid.horn");
		}
		if (ConfigBlocksItems.enableCushions) {
			config.addModernSoundEvents("entity.cushion.break", "entity.cushion.get_up", "entity.cushion.place", "entity.cushion.sit");
		}
		if (ConfigBlocksItems.enableGlowItemFrames && ConfigSounds.paintingItemFramePlacing) {
			config.addModernSoundEvents("entity.glow_item_frame.add_item", "entity.glow_item_frame.break", "entity.glow_item_frame.place", "entity.glow_item_frame.remove_item",
					"entity.glow_item_frame.rotate_item");
		}
		if (ConfigBlocksItems.enableTrident) {
			config.addModernSoundEvents("item.trident.hit", "item.trident.hit_ground", "item.trident.return", "item.trident.riptide_1", "item.trident.riptide_2", "item.trident.riptide_3",
					"item.trident.throw", "item.trident.thunder");
		}

		config.addSoundEvent(ver, "block.straw_bed.break_leave", "block");
		for (String sound : new String[]{"block.shelf_mushroom.bounce", "block.sulfur_spike.land", "block.icicle.land", "block.brittle_ice.crack", "block.ice_crystal.ambient", "block.potent_sulfur.noxious_gas",
				"block.potent_sulfur.geyser_eruption", "block.potent_sulfur.geyser_eruption_active", "block.potent_sulfur.geyser_continuous_eruption", "block.potent_sulfur.geyser_continuous_eruption_active"}) {
			config.addSoundEvent(ver, sound, "block");
		}
		config.addSoundEvent(ver, "item.golden_dandelion.use", "player");
		config.addSoundEvent(ver, "item.golden_dandelion.unuse", "player");

		//Automatically register block sounds for AssetDirector, but only if they contain the MC version (which means it needs to be registered here)
		//Then we remove the mc version prefix and register that sound.

		for (ModSounds.CustomSound sound : ModSounds.getSounds()) {
			addBlockSound(config, sound.getStepResourcePath(), "neutral");
			addBlockSound(config, sound.func_150496_b/*getPlaceSound*/(), "block");
			addBlockSound(config, sound.getBreakSound(), "block");
			addBlockSound(config, ModSounds.getHitSound(sound), "block");
			addBlockSound(config, ModSounds.getFallSound(sound), "neutral");
		}

		if (ConfigSounds.mobSoundVariants) {
			for (String cat : new String[]{"ambient", "death", "hiss", "hurt", "purr", "purreow"}) {
				config.addModernSoundEvents("entity.cat_royal." + cat);
			}
			for (String animal : new String[]{"ambient", "death", "hurt", "step"}) {
				config.addModernSoundEvents("entity.chicken_picky." + animal, "entity.cow_moody." + animal);
			}
			for (String pig : new String[]{"ambient", "death", "hurt"}) {
				config.addModernSoundEvents("entity.pig_big." + pig, "entity.pig_mini." + pig);
			}
			for (String wolf : new String[]{"angry", "big", "cute", "grumpy", "puglin", "sad"}) {
				for (String action : new String[]{"ambient", "death", "growl", "hurt", "pant", "whine"}) {
					config.addModernSoundEvents("entity.wolf_" + wolf + "." + action);
				}
			}
		}
		if (ConfigSounds.babyMobSounds) {
			for (String action : new String[]{"ambient", "death", "hiss", "hurt", "purr", "purreow"}) {
				config.addModernSoundEvents("entity.baby_cat." + action);
			}
			for (String action : new String[]{"ambient", "death", "growl", "hurt", "pant", "step", "whine"}) {
				config.addModernSoundEvents("entity.baby_wolf." + action);
			}
			for (String action : new String[]{"ambient", "death", "hurt", "step"}) {
				config.addModernSoundEvents("entity.baby_chicken." + action, "entity.baby_pig." + action);
			}
			for (String action : new String[]{"ambient", "angry", "breathe", "death", "eat", "hurt", "land", "step"}) {
				config.addModernSoundEvents("entity.baby_horse." + action);
			}
		}
		if (ConfigSounds.mobInteractionSounds) {
			for (String cat : new String[]{"cat", "cat_royal", "baby_cat"}) {
				config.addModernSoundEvents("entity." + cat + ".beg_for_food", "entity." + cat + ".eat");
			}
			config.addModernSoundEvents("entity.pig.eat", "entity.pig_big.eat", "entity.pig_mini.eat", "entity.baby_pig.eat", "entity.ocelot.ambient", "entity.ocelot.death", "entity.ocelot.hurt", "entity.cat.death",
					"entity.iron_golem.damage", "entity.zombie_horse.angry", "entity.skeleton_horse.ambient_water", "entity.skeleton_horse.gallop_water",
					"entity.skeleton_horse.jump_water", "entity.skeleton_horse.step_water", "entity.skeleton_horse.swim");
		}
		if (ConfigSounds.underwaterAmbience) {
			config.addModernSoundEvents("ambient.underwater.enter", "ambient.underwater.exit", "ambient.underwater.loop", "ambient.underwater.loop.additions",
					"ambient.underwater.loop.additions.rare", "ambient.underwater.loop.additions.ultra_rare", "entity.minecart.inside.underwater");
		}
		if (ConfigSounds.blockAmbience) {
			config.addModernSoundEvents("block.deadbush.idle", "block.ice.ambient", "block.poplar_leaves.ambient", "block.sand.idle");
		}
		if (ConfigBlocksItems.enableStonecutter) {
			config.addModernSoundEvents("ui.stonecutter.select_recipe", "ui.stonecutter.take_result");
		}
		if (ConfigBlocksItems.enableLoom) {
			config.addModernSoundEvents("ui.loom.select_pattern", "ui.loom.take_result");
		}
		if (ConfigBlocksItems.enableShield) {
			config.addModernSoundEvents("item.shield.block", "item.shield.break");
		}
		if (ConfigBlocksItems.enableBundles) {
			config.addModernSoundEvents("item.bundle.drop_contents", "item.bundle.insert", "item.bundle.insert_fail", "item.bundle.remove_one");
		}
		if (ConfigBlocksItems.enableSpyglass) {
			config.addModernSoundEvents("item.spyglass.stop_using", "item.spyglass.use");
		}
		if (ConfigBlocksItems.enableLodestoneCompass) {
			config.addModernSoundEvents("item.lodestone_compass.lock");
		}
		if (ConfigSounds.interfaceSounds || ConfigBlocksItems.enableCartographyTable) {
			config.addModernSoundEvents("ui.cartography_table.take_result");
		}
		if (ConfigSounds.interfaceSounds) {
			config.addModernSoundEvents("ui.hud.bubble_pop", "ui.toast.challenge_complete", "ui.toast.in", "ui.toast.out");
		}
		config.addModernSoundEvents("block.bamboo_wood_pressure_plate.click_off", "block.bamboo_wood_pressure_plate.click_on", "block.cave_vines.pick_berries", "block.chest.open",
				"block.hanging_sign.waxed_interact_fail", "block.note_block.imitate.creeper", "block.note_block.imitate.ender_dragon", "block.note_block.imitate.piglin",
				"block.note_block.imitate.skeleton", "block.note_block.imitate.wither_skeleton",
				"block.note_block.imitate.zombie", "block.note_block.trumpet", "block.note_block.trumpet_exposed", "block.note_block.trumpet_oxidized",
				"block.note_block.trumpet_weathered", "block.pumpkin.carve", "entity.armor_stand.break", "entity.armor_stand.fall", "entity.armor_stand.hit",
				"entity.armor_stand.place", "entity.donkey.eat", "entity.donkey.jump", "entity.iron_golem.repair", "entity.mooshroom.eat", "entity.mooshroom.shear", "entity.mooshroom.suspicious_milk", "entity.mule.chest", "entity.mule.eat", "entity.mule.jump", "entity.player.hurt_freeze",
				"entity.player.teleport", "entity.snow_golem.shear", "entity.witch.throw", "entity.zombie_horse.eat", "event.mob_effect.bad_omen", "event.mob_effect.trial_omen", "item.armor.equip_copper",
				"item.firecharge.use", "item.lead.break", "item.lead.tied", "item.lead.untied", "item.shears.snip", "item.horse_armor.unequip", "item.llama_carpet.unequip", "item.saddle.unequip", "music_disc.bounce", "music_disc.flurry", "music_disc.relic");

		if (ConfigEntities.enablePolarBears) {
			config.addModernSoundEvents("entity.polar_bear.ambient", "entity.polar_bear.ambient_baby", "entity.polar_bear.death", "entity.polar_bear.hurt",
					"entity.polar_bear.step", "entity.polar_bear.warning");
		}
		if (ConfigEntities.enablePandas) {
			config.addModernSoundEvents("entity.panda.aggressive_ambient", "entity.panda.ambient", "entity.panda.bite", "entity.panda.cant_breed", "entity.panda.death",
					"entity.panda.eat", "entity.panda.hurt", "entity.panda.pre_sneeze", "entity.panda.sneeze", "entity.panda.step", "entity.panda.worried_ambient");
		}
		if (ConfigEntities.enableGoats) {
			config.addModernSoundEvents("entity.goat.horn_break", "entity.goat.step");
			for (String goat : new String[]{"entity.goat.", "entity.goat.screaming."}) {
				for (String sound : new String[]{"ambient", "death", "eat", "hurt", "long_jump", "milk", "prepare_ram", "ram_impact"}) {
					config.addModernSoundEvents(goat + sound);
				}
			}
			for (int i = 0; i < 8; i++) {
				config.addModernSoundEvents("item.goat_horn.sound." + i);
			}
		}
		if (ConfigEntities.enableParrots) {
			config.addModernSoundEvents("entity.parrot.ambient", "entity.parrot.death", "entity.parrot.eat", "entity.parrot.fly", "entity.parrot.hurt", "entity.parrot.step");
			for (String mob : EntityParrot.IMITATED_MOBS) {
				config.addModernSoundEvents("entity.parrot.imitate." + mob);
			}
		}
		if (ConfigEntities.enableCats) {
			config.addModernSoundEvents("entity.cat.stray_ambient");
			if (ConfigSounds.mobSoundVariants) {
				config.addModernSoundEvents("entity.cat_royal.stray_ambient");
			}
			if (ConfigSounds.babyMobSounds) {
				config.addModernSoundEvents("entity.baby_cat.stray_ambient");
			}
		}
		if (ConfigEntities.hasLlamas) {
			config.addModernSoundEvents("entity.llama.ambient", "entity.llama.angry", "entity.llama.chest", "entity.llama.death", "entity.llama.eat",
					"entity.llama.hurt", "entity.llama.spit", "entity.llama.step", "entity.llama.swag");
		}
		if (ConfigEntities.enableCamels) {
			for (String sound : new String[]{"ambient", "dash", "dash_ready", "death", "eat", "hurt", "saddle", "sit", "stand", "step", "step_sand"}) {
				config.addModernSoundEvents("entity.camel." + sound, "entity.camel_husk." + sound);
			}
		}
		if (ConfigEntities.enableWanderingTraders) {
			for (String sound : new String[]{"ambient", "death", "disappeared", "drink_milk", "drink_potion", "hurt", "no", "reappeared", "trade", "yes"}) {
				config.addModernSoundEvents("entity.wandering_trader." + sound);
			}
		}
		if (ConfigEntities.enableTurtles) {
			config.addModernSoundEvents("entity.turtle.ambient_land", "entity.turtle.death", "entity.turtle.death_baby", "entity.turtle.hurt", "entity.turtle.hurt_baby",
					"entity.turtle.lay_egg", "entity.turtle.shamble", "entity.turtle.shamble_baby", "entity.turtle.swim");
		}
		if (ConfigEntities.enableFrogs) {
			config.addModernSoundEvents("entity.frog.ambient", "entity.frog.death", "entity.frog.eat", "entity.frog.hurt", "entity.frog.lay_spawn", "entity.frog.long_jump",
					"entity.frog.step", "entity.frog.tongue", "entity.tadpole.death", "entity.tadpole.flop", "entity.tadpole.grow_up", "entity.tadpole.hurt",
					"item.bucket.empty_tadpole", "item.bucket.fill_tadpole");
		}
		if (ConfigEntities.enableFish) {
			config.addModernSoundEvents("entity.fish.swim", "item.bucket.empty_fish", "item.bucket.fill_fish", "entity.cod.death", "entity.cod.flop", "entity.cod.hurt",
					"entity.salmon.death", "entity.salmon.flop", "entity.salmon.hurt", "entity.tropical_fish.death", "entity.tropical_fish.flop", "entity.tropical_fish.hurt",
					"entity.puffer_fish.blow_out", "entity.puffer_fish.blow_up", "entity.puffer_fish.death", "entity.puffer_fish.flop", "entity.puffer_fish.hurt",
					"entity.puffer_fish.sting");
		}
		if (ConfigEntities.enableGlowSquids) {
			config.addModernSoundEvents("entity.glow_squid.ambient", "entity.glow_squid.death", "entity.glow_squid.hurt", "entity.glow_squid.squirt", "item.glow_ink_sac.use",
					"item.ink_sac.use");
		}
		if (ConfigEntities.enableNautilus) {
			config.addModernSoundEvents("entity.nautilus.ambient", "entity.nautilus.ambient_land", "entity.nautilus.dash", "entity.nautilus.dash_land",
					"entity.nautilus.dash_ready", "entity.nautilus.dash_ready_land", "entity.nautilus.death", "entity.nautilus.death_land", "entity.nautilus.eat",
					"entity.nautilus.hurt", "entity.nautilus.hurt_land", "entity.nautilus.riding", "entity.nautilus.swim");
			config.addModernSoundEvents("entity.baby_nautilus.ambient", "entity.baby_nautilus.ambient_land", "entity.baby_nautilus.death",
					"entity.baby_nautilus.death_land", "entity.baby_nautilus.eat", "entity.baby_nautilus.hurt", "entity.baby_nautilus.hurt_land", "entity.baby_nautilus.swim");
			config.addModernSoundEvents("entity.zombie_nautilus.ambient", "entity.zombie_nautilus.ambient_land", "entity.zombie_nautilus.dash",
					"entity.zombie_nautilus.dash_land", "entity.zombie_nautilus.dash_ready", "entity.zombie_nautilus.dash_ready_land", "entity.zombie_nautilus.death",
					"entity.zombie_nautilus.death_land", "entity.zombie_nautilus.eat", "entity.zombie_nautilus.hurt", "entity.zombie_nautilus.hurt_land",
					"entity.zombie_nautilus.riding", "entity.zombie_nautilus.swim");
			config.addModernSoundEvents("item.armor.equip_nautilus", "item.armor.unequip_nautilus", "item.nautilus_saddle_equip",
					"item.nautilus_saddle_underwater_equip", "item.saddle.unequip");
		}
		if (ConfigEntities.enableDolphins) {
			config.addModernSoundEvents("entity.dolphin.ambient", "entity.dolphin.ambient_water", "entity.dolphin.attack", "entity.dolphin.death", "entity.dolphin.eat",
					"entity.dolphin.hurt", "entity.dolphin.jump", "entity.dolphin.play", "entity.dolphin.splash", "entity.dolphin.swim");
		}
		if (ConfigEntities.enableAxolotls) {
			config.addModernSoundEvents("entity.axolotl.attack", "entity.axolotl.death", "entity.axolotl.hurt", "entity.axolotl.idle_air", "entity.axolotl.idle_water",
					"entity.axolotl.splash", "entity.axolotl.swim", "item.bucket.fill_axolotl", "item.bucket.empty_axolotl");
		}
		if (ConfigEntities.enableAllays) {
			for (String sound : new String[]{"ambient_with_item", "ambient_without_item", "death", "hurt", "item_given", "item_taken", "item_thrown"}) {
				config.addModernSoundEvents("entity.allay." + sound);
			}
		}
		if (ConfigEntities.enableCopperGolems) {
			for (String sound : new String[]{"death", "hurt", "spin", "step"}) {
				config.addModernSoundEvents("entity.copper_golem." + sound, "entity.copper_golem_weathered." + sound, "entity.copper_golem_oxidized." + sound);
			}
			for (String sound : new String[]{"item_drop", "item_no_drop", "no_item_get", "no_item_no_get", "shear", "spawn"}) {
				config.addModernSoundEvents("entity.copper_golem." + sound);
			}
		}
		if (ConfigEntities.enableArmadillos) {
			for (String sound : new String[]{"ambient", "brush", "death", "eat", "hurt", "hurt_reduced", "land", "peek", "roll", "scute_drop", "step", "unroll_finish", "unroll_start"}) {
				config.addModernSoundEvents("entity.armadillo." + sound);
			}
			config.addModernSoundEvents("item.armor.equip_wolf", "item.armor.unequip_wolf", "item.wolf_armor.break", "item.wolf_armor.crack", "item.wolf_armor.damage",
					"item.wolf_armor.repair");
		}
		if (ConfigEntities.enableSniffers) {
			config.addModernSoundEvents("entity.sniffer.death", "entity.sniffer.digging", "entity.sniffer.digging_stop", "entity.sniffer.drop_seed", "entity.sniffer.eat",
					"entity.sniffer.happy", "entity.sniffer.hurt", "entity.sniffer.idle", "entity.sniffer.scenting", "entity.sniffer.searching",
					"entity.sniffer.sniffing", "entity.sniffer.step", "block.sniffer_egg.plop");
		}
		if (ConfigEntities.enableStriders) {
			config.addModernSoundEvents("entity.strider.ambient", "entity.strider.death", "entity.strider.eat", "entity.strider.happy", "entity.strider.hurt",
					"entity.strider.retreat", "entity.strider.saddle", "entity.strider.step", "entity.strider.step_lava", "item.saddle.unequip");
		}
		if (ConfigEntities.enableHoglins) {
			config.addModernSoundEvents("entity.hoglin.ambient", "entity.hoglin.angry", "entity.hoglin.attack", "entity.hoglin.death", "entity.hoglin.hurt",
					"entity.hoglin.retreat", "entity.hoglin.step");
			config.addModernSoundEvents("entity.hoglin.converted_to_zombified", "entity.zoglin.ambient", "entity.zoglin.angry", "entity.zoglin.attack",
					"entity.zoglin.death", "entity.zoglin.hurt", "entity.zoglin.step");
		}
		if (ConfigEntities.enablePiglins) {
			config.addModernSoundEvents("entity.piglin.admiring_item", "entity.piglin.ambient", "entity.piglin.angry", "entity.piglin.celebrate",
					"entity.piglin.converted_to_zombified", "entity.piglin.death", "entity.piglin.hurt", "entity.piglin.jealous", "entity.piglin.retreat", "entity.piglin.step");
			config.addModernSoundEvents("entity.piglin_brute.ambient", "entity.piglin_brute.angry", "entity.piglin_brute.converted_to_zombified", "entity.piglin_brute.death",
					"entity.piglin_brute.hurt", "entity.piglin_brute.step");
		}
		if (ConfigEntities.enableModernZombifiedPiglins) {
			config.addModernSoundEvents("entity.zombified_piglin.ambient", "entity.zombified_piglin.angry", "entity.zombified_piglin.death", "entity.zombified_piglin.hurt");
		}
		if (ConfigEntities.enableVindicators) {
			config.addModernSoundEvents("entity.vindicator.ambient", "entity.vindicator.death", "entity.vindicator.hurt");
		}
		if (ConfigEntities.enablePillagers) {
			config.addModernSoundEvents("entity.pillager.ambient", "entity.pillager.death", "entity.pillager.hurt");
		}
		if (ConfigEntities.enableRavagers) {
			config.addModernSoundEvents("entity.ravager.ambient", "entity.ravager.attack", "entity.ravager.death", "entity.ravager.hurt", "entity.ravager.roar", "entity.ravager.step", "entity.ravager.stunned");
		}
		if (ConfigEntities.enableHappyGhasts) {
			config.addModernSoundEvents("entity.happy_ghast.ambient", "entity.happy_ghast.death", "entity.happy_ghast.equip", "entity.happy_ghast.harness_goggles_down",
					"entity.happy_ghast.harness_goggles_up", "entity.happy_ghast.hurt", "entity.happy_ghast.unequip", "entity.ghastling.ambient",
					"entity.ghastling.death", "entity.ghastling.hurt", "entity.ghastling.spawn");
		}
		if (ConfigEntities.enableCreakings) {
			config.addModernSoundEvents("entity.creaking.activate", "entity.creaking.ambient", "entity.creaking.attack", "entity.creaking.deactivate", "entity.creaking.death",
					"entity.creaking.freeze", "entity.creaking.spawn", "entity.creaking.step", "entity.creaking.sway", "entity.creaking.twitch",
					"entity.creaking.unfreeze", "block.creaking_heart.hurt", "block.creaking_heart.spawn");
		}
		if (ConfigEntities.enableBogged) {
			config.addModernSoundEvents("entity.bogged.ambient", "entity.bogged.death", "entity.bogged.hurt", "entity.bogged.shear", "entity.bogged.step");
		}
		if (ConfigEntities.enableParched) {
			config.addModernSoundEvents("entity.parched.ambient", "entity.parched.death", "entity.parched.hurt", "entity.parched.step");
		}
		if (ConfigEntities.enableDrowned) {
			config.addModernSoundEvents("entity.drowned.ambient", "entity.drowned.ambient_water", "entity.drowned.converted_to_zombie", "entity.drowned.death",
					"entity.drowned.death_water", "entity.drowned.hurt", "entity.drowned.hurt_water", "entity.drowned.shoot", "entity.drowned.step", "entity.drowned.swim",
					"entity.zombie.destroy_egg");
		}
		if (ConfigEntities.enableFrostbites) {
			config.addModernSoundEvents("entity.frostbite.ambient", "entity.frostbite.converted_to_zombie", "entity.frostbite.death", "entity.frostbite.hurt", "entity.frostbite.step",
					"entity.frostbite.throw", "entity.ice_ball.break", "entity.ice_ball.throw", "entity.zombie.converted_to_frostbite", "event.mob_effect.freezing");
		}
		if (ConfigEntities.enableSulfurCubes) {
			config.addModernSoundEvents("entity.sulfur_cube.absorb", "entity.sulfur_cube.bounce", "entity.sulfur_cube.death", "entity.sulfur_cube.eject", "entity.sulfur_cube.hurt",
					"entity.sulfur_cube.jump", "entity.sulfur_cube.squish", "entity.small_sulfur_cube.death", "entity.small_sulfur_cube.eat", "entity.small_sulfur_cube.hurt",
					"entity.small_sulfur_cube.jump", "entity.small_sulfur_cube.squish", "item.bucket.fill_sulfur_cube", "item.bucket.empty_sulfur_cube",
					"entity.sulfur_cube.bouncy.hit", "entity.sulfur_cube.bouncy.push", "entity.sulfur_cube.explosive.hit", "entity.sulfur_cube.explosive.push",
					"entity.sulfur_cube.fast_flat.hit", "entity.sulfur_cube.fast_flat.push", "entity.sulfur_cube.fast_sliding.hit", "entity.sulfur_cube.fast_sliding.push",
					"entity.sulfur_cube.high_resistance.hit", "entity.sulfur_cube.high_resistance.push", "entity.sulfur_cube.hot.hit", "entity.sulfur_cube.hot.push",
					"entity.sulfur_cube.light.hit", "entity.sulfur_cube.light.push", "entity.sulfur_cube.regular.hit", "entity.sulfur_cube.regular.push",
					"entity.sulfur_cube.slow_bouncy.hit", "entity.sulfur_cube.slow_bouncy.push", "entity.sulfur_cube.slow_flat.hit", "entity.sulfur_cube.slow_flat.push",
					"entity.sulfur_cube.slow_sliding.hit", "entity.sulfur_cube.slow_sliding.push", "entity.sulfur_cube.sticky.hit", "entity.sulfur_cube.sticky.push");
		}
		if (ConfigEntities.enableGuardians) {
			config.addModernSoundEvents("entity.guardian.ambient", "entity.guardian.ambient_land", "entity.guardian.attack", "entity.guardian.death", "entity.guardian.death_land",
					"entity.guardian.flop", "entity.guardian.hurt", "entity.guardian.hurt_land");
			config.addModernSoundEvents("entity.elder_guardian.ambient", "entity.elder_guardian.ambient_land", "entity.elder_guardian.curse", "entity.elder_guardian.death",
					"entity.elder_guardian.death_land", "entity.elder_guardian.flop", "entity.elder_guardian.hurt", "entity.elder_guardian.hurt_land");
		}
		if (ConfigEntities.enablePhantoms) {
			config.addModernSoundEvents("entity.phantom.ambient", "entity.phantom.bite", "entity.phantom.death", "entity.phantom.flap", "entity.phantom.hurt", "entity.phantom.swoop");
		}
		if (ConfigEntities.enableEndermite) {
			config.addModernSoundEvents("entity.endermite.ambient", "entity.endermite.death", "entity.endermite.hurt", "entity.endermite.step");
		}
		if (ConfigEntities.enableWardens) {
			config.addModernSoundEvents("entity.warden.agitated", "entity.warden.ambient", "entity.warden.angry", "entity.warden.attack_impact", "entity.warden.death", "entity.warden.dig",
					"entity.warden.emerge", "entity.warden.heartbeat", "entity.warden.hurt", "entity.warden.listening", "entity.warden.listening_angry", "entity.warden.nearby_close",
					"entity.warden.nearby_closer", "entity.warden.nearby_closest", "entity.warden.roar", "entity.warden.sniff", "entity.warden.sonic_boom", "entity.warden.sonic_charge",
					"entity.warden.step", "entity.warden.tendril_clicks");
		}
		if (ConfigEntities.enableBreezes) {
			config.addModernSoundEvents("entity.breeze.charge", "entity.breeze.death", "entity.breeze.deflect", "entity.breeze.hurt", "entity.breeze.idle_air", "entity.breeze.idle_ground",
					"entity.breeze.inhale", "entity.breeze.jump", "entity.breeze.land", "entity.breeze.shoot", "entity.breeze.slide", "entity.breeze.whirl", "entity.breeze.wind_burst",
					"entity.wind_charge.throw");
		}
		if (ConfigEntities.enableBreezes || ConfigBlocksItems.enableMace) {
			config.addModernSoundEvents("entity.wind_charge.wind_burst");
		}
		if (ConfigBlocksItems.enableMace) {
			config.addModernSoundEvents("item.mace.smash_air", "item.mace.smash_ground", "item.mace.smash_ground_heavy");
		}
		if (ConfigBlocksItems.enableSpears) {
			config.addModernSoundEvents("item.spear.attack", "item.spear.hit", "item.spear.lunge_1", "item.spear.lunge_2", "item.spear.lunge_3", "item.spear.use",
					"item.spear_wood.attack", "item.spear_wood.hit", "item.spear_wood.use");
		}
		if (ConfigEntities.enableEvokers) {
			config.addModernSoundEvents("entity.evoker.ambient", "entity.evoker.cast_spell", "entity.evoker.death", "entity.evoker.hurt", "entity.evoker.prepare_attack",
					"entity.evoker.prepare_summon", "entity.evoker.prepare_wololo", "entity.evoker_fangs.attack");
			config.addModernSoundEvents("entity.vex.ambient", "entity.vex.charge", "entity.vex.death", "entity.vex.hurt");
		}
		if (ConfigEntities.enableIllusioners) {
			config.addModernSoundEvents("entity.illusioner.ambient", "entity.illusioner.cast_spell", "entity.illusioner.death", "entity.illusioner.hurt",
					"entity.illusioner.mirror_move", "entity.illusioner.prepare_blindness", "entity.illusioner.prepare_mirror");
		}
		if (ConfigEntities.enableDragonFireball) {
			config.addModernSoundEvents("entity.dragon_fireball.explode", "entity.ender_dragon.shoot", "item.bottle.fill_dragonbreath");
		}
		if (ConfigSounds.registerAllModernSounds) {
			config.addModernSoundEvents(ModernSoundEvents.getAll().toArray(new String[0]));
		}
	}

	private static void addBlockSound(ADConfig config, String sound, String category) {
		if (sound.startsWith(Reference.MCAssetVer + ":")) {
			config.addSoundEvent(Reference.MODERN_TEXTURES_VERSION, sound.substring(Reference.MCAssetVer.length() + 1), category);
		}
	}
}
