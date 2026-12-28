package ganymedes01.etfuturum.core.proxy;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.advancement.OverworldAdvancementHandler;
import ganymedes01.etfuturum.entities.PanicCauses;
import ganymedes01.etfuturum.items.BookCopies;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.EndAdvancement;
import ganymedes01.etfuturum.advancement.EndAdvancementHandler;
import ganymedes01.etfuturum.advancement.NetherAdvancement;
import ganymedes01.etfuturum.advancement.NetherAdvancementHandler;

import ganymedes01.etfuturum.client.gui.inventory.GuiAnvil;
import ganymedes01.etfuturum.client.gui.inventory.GuiBarrel;
import ganymedes01.etfuturum.client.gui.inventory.GuiBlastFurnace;
import ganymedes01.etfuturum.client.gui.inventory.GuiCartographyTable;
import ganymedes01.etfuturum.client.gui.inventory.GuiCrafter;
import ganymedes01.etfuturum.client.gui.inventory.GuiEnchantment;
import ganymedes01.etfuturum.client.gui.inventory.GuiGrindstone;
import ganymedes01.etfuturum.client.gui.inventory.GuiLectern;
import ganymedes01.etfuturum.client.gui.inventory.GuiLlama;
import ganymedes01.etfuturum.client.gui.inventory.GuiLoom;
import ganymedes01.etfuturum.client.gui.inventory.GuiNautilus;
import ganymedes01.etfuturum.client.gui.inventory.GuiNewBrewingStand;
import ganymedes01.etfuturum.client.gui.inventory.GuiShulkerBox;
import ganymedes01.etfuturum.client.gui.inventory.GuiSmithing;
import ganymedes01.etfuturum.client.gui.inventory.GuiSmithingTable;
import ganymedes01.etfuturum.client.gui.inventory.GuiSmoker;
import ganymedes01.etfuturum.client.gui.inventory.GuiStonecutter;
import ganymedes01.etfuturum.combat.AttackCooldown;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.configuration.configs.ConfigTweaks;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.core.handlers.EquipmentShearingHandler;
import ganymedes01.etfuturum.core.handlers.MagmaSpawnHandler;
import ganymedes01.etfuturum.core.handlers.AnimalVariantEvents;
import ganymedes01.etfuturum.core.handlers.DragonFireballHandler;
import ganymedes01.etfuturum.core.handlers.EntityEventHandler;
import ganymedes01.etfuturum.core.handlers.FallImpulseHandler;
import ganymedes01.etfuturum.core.handlers.MaceEventHandler;
import ganymedes01.etfuturum.core.handlers.FishSpawnHandler;
import ganymedes01.etfuturum.core.handlers.GoldenDandelionHandler;
import ganymedes01.etfuturum.core.handlers.MobSoundHandler;
import ganymedes01.etfuturum.core.handlers.NetherMobHandler;
import ganymedes01.etfuturum.core.handlers.BeeStingerHandler;
import ganymedes01.etfuturum.core.handlers.ParrotShoulderHandler;
import ganymedes01.etfuturum.core.handlers.PiglinEventHandler;
import ganymedes01.etfuturum.core.handlers.RaidEventHandler;
import ganymedes01.etfuturum.core.handlers.DeathCauseSender;
import ganymedes01.etfuturum.core.handlers.RecoveryCompassHandler;
import ganymedes01.etfuturum.core.handlers.RespawnEventHandler;
import ganymedes01.etfuturum.core.handlers.SculkEventHandler;
import ganymedes01.etfuturum.core.handlers.ModernToolUse;
import ganymedes01.etfuturum.core.handlers.ServerEventHandler;
import ganymedes01.etfuturum.core.handlers.SpawnGroupHandler;
import ganymedes01.etfuturum.core.handlers.ShieldEventHandler;
import ganymedes01.etfuturum.core.handlers.SweepAttackHandler;
import ganymedes01.etfuturum.core.handlers.TotemEventHandler;
import ganymedes01.etfuturum.core.handlers.TridentEventHandler;
import ganymedes01.etfuturum.core.handlers.EffectHandler;
import ganymedes01.etfuturum.core.handlers.UndeadHorseHandler;
import ganymedes01.etfuturum.core.handlers.WolfArmorHandler;
import ganymedes01.etfuturum.core.handlers.WorldEventHandler;
import ganymedes01.etfuturum.core.handlers.VillagerEventHandler;
import ganymedes01.etfuturum.core.handlers.ZombifiedPiglinEventHandler;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.core.utils.Utils;

import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import ganymedes01.etfuturum.entities.EntityAllay;
import ganymedes01.etfuturum.entities.EntityArmadillo;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import ganymedes01.etfuturum.entities.EntityAxolotl;
import ganymedes01.etfuturum.entities.EntityBee;
import ganymedes01.etfuturum.entities.EntityBlockDisplay;
import ganymedes01.etfuturum.entities.EntityBoostingFireworkRocket;
import ganymedes01.etfuturum.entities.EntityBogged;
import ganymedes01.etfuturum.entities.EntityBreeze;
import ganymedes01.etfuturum.entities.EntityBreezeWindCharge;
import ganymedes01.etfuturum.entities.EntityBrownMooshroom;
import ganymedes01.etfuturum.entities.EntityCamel;
import ganymedes01.etfuturum.entities.EntityCamelHusk;
import ganymedes01.etfuturum.entities.EntityCod;
import ganymedes01.etfuturum.entities.EntityCrossbowArrow;
import ganymedes01.etfuturum.entities.EntityCrossbowFirework;
import ganymedes01.etfuturum.entities.EntityCopperGolem;
import ganymedes01.etfuturum.entities.EntityCreaking;
import ganymedes01.etfuturum.entities.EntityDolphin;
import ganymedes01.etfuturum.entities.EntityDragonBreath;
import ganymedes01.etfuturum.entities.EntityDragonFireball;
import ganymedes01.etfuturum.entities.EntityDrowned;
import ganymedes01.etfuturum.entities.EntityElderGuardian;
import ganymedes01.etfuturum.entities.EntityEndermite;
import ganymedes01.etfuturum.entities.EntityFallingDripstone;
import ganymedes01.etfuturum.entities.EntityFox;
import ganymedes01.etfuturum.entities.EntityFrog;
import ganymedes01.etfuturum.entities.EntityFrostbite;
import ganymedes01.etfuturum.entities.EntityGuardian;
import ganymedes01.etfuturum.entities.EntityCushion;
import ganymedes01.etfuturum.entities.EntityGlowItemFrame;
import ganymedes01.etfuturum.entities.EntityGlowSquid;
import ganymedes01.etfuturum.entities.EntityHappyGhast;
import ganymedes01.etfuturum.entities.EntityHoglin;
import ganymedes01.etfuturum.entities.EntityHusk;
import ganymedes01.etfuturum.entities.EntityIceBall;
import ganymedes01.etfuturum.entities.EntityInteraction;
import ganymedes01.etfuturum.entities.EntityItemDisplay;
import ganymedes01.etfuturum.entities.EntityItemUninflammable;
import ganymedes01.etfuturum.entities.EntityLingeringEffect;
import ganymedes01.etfuturum.entities.EntityLingeringPotion;
import ganymedes01.etfuturum.entities.EntityMannequin;
import ganymedes01.etfuturum.entities.EntityMarker;
import ganymedes01.etfuturum.entities.EntityNautilus;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.entities.EntityNewBoatSeat;
import ganymedes01.etfuturum.entities.EntityNewBoatWithChest;
import ganymedes01.etfuturum.entities.EntityNewSnowGolem;
import ganymedes01.etfuturum.entities.EntityCat;
import ganymedes01.etfuturum.entities.EntityGoat;
import ganymedes01.etfuturum.entities.EntityLlama;
import ganymedes01.etfuturum.entities.EntityLlamaSpit;
import ganymedes01.etfuturum.entities.EntityOminousItemSpawner;
import ganymedes01.etfuturum.entities.EntityPanda;
import ganymedes01.etfuturum.entities.EntityParrot;
import ganymedes01.etfuturum.entities.EntityPhantom;
import ganymedes01.etfuturum.entities.EntityPiglin;
import ganymedes01.etfuturum.entities.EntityPiglinBrute;
import ganymedes01.etfuturum.entities.EntityPillager;
import ganymedes01.etfuturum.entities.EntityPlacedEndCrystal;
import ganymedes01.etfuturum.entities.EntityPolarBear;
import ganymedes01.etfuturum.entities.EntityPufferfish;
import ganymedes01.etfuturum.entities.EntityRabbit;
import ganymedes01.etfuturum.entities.EntityRavager;
import ganymedes01.etfuturum.entities.EntityRespawnedDragon;
import ganymedes01.etfuturum.entities.EntitySalmon;
import ganymedes01.etfuturum.entities.EntityShulker;
import ganymedes01.etfuturum.entities.EntityShulkerBullet;
import ganymedes01.etfuturum.entities.EntitySniffer;
import ganymedes01.etfuturum.entities.EntitySpectralArrow;
import ganymedes01.etfuturum.entities.EntityStray;
import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.entities.EntitySulfurCube;
import ganymedes01.etfuturum.entities.EntityTadpole;
import ganymedes01.etfuturum.entities.EntityTextDisplay;
import ganymedes01.etfuturum.entities.EntityThrownTrident;
import ganymedes01.etfuturum.entities.EntityTippedArrow;
import ganymedes01.etfuturum.entities.EntityTraderLlama;
import ganymedes01.etfuturum.entities.EntityTropicalFish;
import ganymedes01.etfuturum.entities.EntityTurtle;
import ganymedes01.etfuturum.entities.EntityEvoker;
import ganymedes01.etfuturum.entities.EntityEvokerFangs;
import ganymedes01.etfuturum.entities.EntityIllusioner;
import ganymedes01.etfuturum.entities.EntityMobSeat;
import ganymedes01.etfuturum.entities.EntityParched;
import ganymedes01.etfuturum.entities.EntityVariantEgg;
import ganymedes01.etfuturum.entities.EntityVex;
import ganymedes01.etfuturum.entities.EntityWarden;
import ganymedes01.etfuturum.entities.EntityWanderingTrader;
import ganymedes01.etfuturum.entities.EntityZoglin;
import ganymedes01.etfuturum.entities.EntityVindicator;
import ganymedes01.etfuturum.entities.EntityWindCharge;
import ganymedes01.etfuturum.entities.EntityZombieNautilus;
import ganymedes01.etfuturum.entities.EntityZombieVillager;
import ganymedes01.etfuturum.entities.ModEntityList;
import ganymedes01.etfuturum.entities.WaterSpawner;
import ganymedes01.etfuturum.entities.ai.EndermanBlocks;
import ganymedes01.etfuturum.gamerule.GameRuleEventHandler;
import ganymedes01.etfuturum.leash.LeashEventHandler;
import ganymedes01.etfuturum.inventory.ContainerAnvil;
import ganymedes01.etfuturum.inventory.ContainerBlastFurnace;
import ganymedes01.etfuturum.inventory.ContainerCartographyTable;
import ganymedes01.etfuturum.inventory.ContainerChestGeneric;
import ganymedes01.etfuturum.inventory.ContainerCrafter;
import ganymedes01.etfuturum.inventory.ContainerEnchantment;
import ganymedes01.etfuturum.inventory.ContainerGrindstone;
import ganymedes01.etfuturum.inventory.ContainerLlama;
import ganymedes01.etfuturum.inventory.ContainerLoom;
import ganymedes01.etfuturum.inventory.ContainerNautilus;
import ganymedes01.etfuturum.inventory.ContainerNewBrewingStand;
import ganymedes01.etfuturum.inventory.ContainerSmithing;
import ganymedes01.etfuturum.inventory.ContainerSmithingTable;
import ganymedes01.etfuturum.inventory.ContainerSmoker;
import ganymedes01.etfuturum.inventory.ContainerStonecutter;
import ganymedes01.etfuturum.lib.GUIIDs;
import ganymedes01.etfuturum.network.BundleSelectHandler;
import ganymedes01.etfuturum.offhand.OffhandServer;
import ganymedes01.etfuturum.pose.PlayerPoses;
import ganymedes01.etfuturum.spear.SpearCombat;
import ganymedes01.etfuturum.spectator.SpectatorMode;

import ganymedes01.etfuturum.recipebook.RecipeBookHandler;
import ganymedes01.etfuturum.tileentities.TileEntityBanner;
import ganymedes01.etfuturum.tileentities.TileEntityBarrel;
import ganymedes01.etfuturum.tileentities.TileEntityBeeHive;
import ganymedes01.etfuturum.tileentities.TileEntityBell;
import ganymedes01.etfuturum.tileentities.TileEntityBlastFurnace;
import ganymedes01.etfuturum.tileentities.TileEntityCalibratedSculkSensor;
import ganymedes01.etfuturum.tileentities.TileEntityCampfire;
import ganymedes01.etfuturum.tileentities.TileEntityCauldronPotion;
import ganymedes01.etfuturum.tileentities.TileEntityCaveVines;
import ganymedes01.etfuturum.tileentities.TileEntityChiseledBookshelf;
import ganymedes01.etfuturum.tileentities.TileEntityConduit;
import ganymedes01.etfuturum.tileentities.TileEntityCopperChest;
import ganymedes01.etfuturum.tileentities.TileEntityCopperGolemStatue;
import ganymedes01.etfuturum.tileentities.TileEntityCrafter;
import ganymedes01.etfuturum.tileentities.TileEntityCreakingHeart;
import ganymedes01.etfuturum.tileentities.TileEntityDecoratedPot;
import ganymedes01.etfuturum.tileentities.TileEntityDirectionalCommandBlock;
import ganymedes01.etfuturum.tileentities.TileEntityGateway;
import ganymedes01.etfuturum.tileentities.TileEntityGlowLichen;
import ganymedes01.etfuturum.tileentities.TileEntityHangingSign;
import ganymedes01.etfuturum.tileentities.TileEntityJigsaw;
import ganymedes01.etfuturum.tileentities.TileEntityLectern;
import ganymedes01.etfuturum.tileentities.TileEntityLightningRod;
import ganymedes01.etfuturum.tileentities.TileEntityMobHead;
import ganymedes01.etfuturum.tileentities.TileEntityNewBeacon;
import ganymedes01.etfuturum.tileentities.TileEntityNewBrewingStand;
import ganymedes01.etfuturum.tileentities.TileEntityPotentSulfur;
import ganymedes01.etfuturum.tileentities.TileEntitySculkCatalyst;
import ganymedes01.etfuturum.tileentities.TileEntitySculkSensor;
import ganymedes01.etfuturum.tileentities.TileEntitySculkShrieker;
import ganymedes01.etfuturum.tileentities.TileEntitySculkVein;
import ganymedes01.etfuturum.tileentities.TileEntityShelf;
import ganymedes01.etfuturum.tileentities.TileEntityShulkerBox;
import ganymedes01.etfuturum.tileentities.TileEntitySmoker;
import ganymedes01.etfuturum.tileentities.TileEntityStructureBlock;
import ganymedes01.etfuturum.tileentities.TileEntitySuspicious;
import ganymedes01.etfuturum.tileentities.TileEntityTestBlock;
import ganymedes01.etfuturum.tileentities.TileEntityTestInstance;
import ganymedes01.etfuturum.tileentities.TileEntityTrialSpawner;
import ganymedes01.etfuturum.tileentities.TileEntityVault;
import ganymedes01.etfuturum.tileentities.TileEntityWoodSign;
import ganymedes01.etfuturum.vibration.VibrationEventHandler;
import ganymedes01.etfuturum.world.CamelSpawner;
import ganymedes01.etfuturum.world.CatSpawner;
import ganymedes01.etfuturum.world.PatrolSpawner;
import ganymedes01.etfuturum.world.WanderingTraderSpawner;
import ganymedes01.etfuturum.world.PhantomSpawner;
import ganymedes01.etfuturum.world.SurvivalSources;
import ganymedes01.etfuturum.world.WardenSummoner;
import ganymedes01.etfuturum.world.nether.spawn.NetherSpawnHandler;
import ganymedes01.etfuturum.world.nether.spawn.NetherSpawnLists;
import ganymedes01.etfuturum.world.end.fight.EndFightHandler;
import ganymedes01.etfuturum.world.overworld.biome.OldBiomeSpawnLists;
import ganymedes01.etfuturum.world.portal.PortalEventHandler;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenSnow;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.MinecraftForge;
import org.apache.commons.lang3.ArrayUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class CommonProxy implements IGuiHandler {

	public void registerEvents() {
		MinecraftForge.EVENT_BUS.register(EntityEventHandler.INSTANCE);

		FMLCommonHandler.instance().bus().register(ServerEventHandler.INSTANCE);
		MinecraftForge.EVENT_BUS.register(ServerEventHandler.INSTANCE);
		if (ConfigFunctions.enableModernToolUse) {
			MinecraftForge.EVENT_BUS.register(new ModernToolUse());
		}

		MinecraftForge.EVENT_BUS.register(MobSoundHandler.INSTANCE);

		MinecraftForge.EVENT_BUS.register(NetherMobHandler.INSTANCE);

		FMLCommonHandler.instance().bus().register(WorldEventHandler.INSTANCE);
		if (ConfigFunctions.enableBookGenerations) {
			FMLCommonHandler.instance().bus().register(BookCopies.INSTANCE);
		}
		MinecraftForge.TERRAIN_GEN_BUS.register(WorldEventHandler.INSTANCE);

		if (ConfigMixins.enableSpectatorMode) {
			FMLCommonHandler.instance().bus().register(SpectatorMode.INSTANCE);
			MinecraftForge.EVENT_BUS.register(SpectatorMode.INSTANCE);
		}

		if (ModBlocks.SCULK_CATALYST.isEnabled()) {
			FMLCommonHandler.instance().bus().register(SculkEventHandler.INSTANCE);
			MinecraftForge.EVENT_BUS.register(SculkEventHandler.INSTANCE);
		}

		if (ModBlocks.SCULK_SENSOR.isEnabled() || ConfigEntities.enableWardens || ConfigEntities.enableAllays) {
			FMLCommonHandler.instance().bus().register(VibrationEventHandler.INSTANCE);
			MinecraftForge.EVENT_BUS.register(VibrationEventHandler.INSTANCE);
		}

		if (ModBlocks.GOLDEN_DANDELION.isEnabled()) {
			MinecraftForge.EVENT_BUS.register(GoldenDandelionHandler.INSTANCE);
		}

		if (ModBlocks.RESPAWN_ANCHOR.isEnabled() || ModBlocks.STRAW_BED.isEnabled()) {
			FMLCommonHandler.instance().bus().register(RespawnEventHandler.INSTANCE);
			MinecraftForge.EVENT_BUS.register(RespawnEventHandler.INSTANCE);
		}

		if (ModBlocks.MAGMA.isEnabled()) {
			MinecraftForge.EVENT_BUS.register(MagmaSpawnHandler.INSTANCE);
		}
		if (ConfigFunctions.enableModernAdvancements) {
			OverworldAdvancement.registerStory();
		}
		if (ConfigFunctions.enableNetherAdvancements) {
			NetherAdvancement.register();
			FMLCommonHandler.instance().bus().register(NetherAdvancementHandler.INSTANCE);
			MinecraftForge.EVENT_BUS.register(NetherAdvancementHandler.INSTANCE);
		}
		if (ConfigFunctions.enableEndAdvancements) {
			EndAdvancement.register();
			FMLCommonHandler.instance().bus().register(EndAdvancementHandler.INSTANCE);
			MinecraftForge.EVENT_BUS.register(EndAdvancementHandler.INSTANCE);
		}
		if (ConfigFunctions.enableModernAdvancements) {
			OverworldAdvancement.registerOthers();
			OverworldAdvancementHandler.INSTANCE.init();
			FMLCommonHandler.instance().bus().register(OverworldAdvancementHandler.INSTANCE);
			MinecraftForge.EVENT_BUS.register(OverworldAdvancementHandler.INSTANCE);
		}

		if (ModItems.TOTEM_OF_UNDYING.isEnabled()) {
			MinecraftForge.EVENT_BUS.register(TotemEventHandler.INSTANCE);
			FMLCommonHandler.instance().bus().register(TotemEventHandler.INSTANCE);
		}

		if (ModItems.TRIDENT.isEnabled()) {
			FMLCommonHandler.instance().bus().register(TridentEventHandler.INSTANCE);
			MinecraftForge.EVENT_BUS.register(TridentEventHandler.INSTANCE);
		}
		if (ModItems.MACE.isEnabled()) {
			MinecraftForge.EVENT_BUS.register(MaceEventHandler.INSTANCE);
		}
		if (ModItems.SHIELD.isEnabled()) {
			MinecraftForge.EVENT_BUS.register(ShieldEventHandler.INSTANCE);
		}
		if (ConfigFunctions.arePlayerPosesEnabled()) {
			MinecraftForge.EVENT_BUS.register(PlayerPoses.INSTANCE);
		}

		if (ConfigFunctions.enableModernLeads) {
			MinecraftForge.EVENT_BUS.register(LeashEventHandler.INSTANCE);
		}
		if (ConfigEntities.enableModernAnimals) {
			MinecraftForge.EVENT_BUS.register(PanicCauses.INSTANCE);
		}
		if (ConfigFunctions.enableEquipmentShearing) {
			MinecraftForge.EVENT_BUS.register(EquipmentShearingHandler.INSTANCE);
		}
		if (ConfigFunctions.enableModernGameRules) {
			MinecraftForge.EVENT_BUS.register(GameRuleEventHandler.INSTANCE);
			FMLCommonHandler.instance().bus().register(GameRuleEventHandler.INSTANCE);
		}
		if (ModItems.BUNDLE.isEnabled()) {
			FMLCommonHandler.instance().bus().register(BundleSelectHandler.EVENTS);
		}
		if (ConfigFunctions.enableRecipeBook) {
			FMLCommonHandler.instance().bus().register(RecipeBookHandler.INSTANCE);
		}
		MinecraftForge.EVENT_BUS.register(DeathCauseSender.INSTANCE);
		if (ModItems.RECOVERY_COMPASS.isEnabled()) {
			FMLCommonHandler.instance().bus().register(RecoveryCompassHandler.INSTANCE);
			MinecraftForge.EVENT_BUS.register(RecoveryCompassHandler.INSTANCE);
		}
		if (ConfigBlocksItems.enableSpears) {
			FMLCommonHandler.instance().bus().register(SpearCombat.INSTANCE);
			MinecraftForge.EVENT_BUS.register(SpearCombat.INSTANCE);
		}
		if (ConfigMechanics.enableAttackCooldown) {
			MinecraftForge.EVENT_BUS.register(AttackCooldown.INSTANCE);
		}
		FMLCommonHandler.instance().bus().register(AttackCooldown.INSTANCE);
		if (ConfigMechanics.enableOffhand) {
			FMLCommonHandler.instance().bus().register(OffhandServer.INSTANCE);
			MinecraftForge.EVENT_BUS.register(OffhandServer.INSTANCE);
		}
		if (ConfigMechanics.enableSweepAttack) {
			MinecraftForge.EVENT_BUS.register(SweepAttackHandler.INSTANCE);
		}
		if (ConfigEntities.enableBreezes || ModItems.MACE.isEnabled()) {
			MinecraftForge.EVENT_BUS.register(FallImpulseHandler.INSTANCE);
		}
		if (ConfigEntities.enableArmadillos) {
			MinecraftForge.EVENT_BUS.register(WolfArmorHandler.INSTANCE);
		}

		MinecraftForge.EVENT_BUS.register(AnimalVariantEvents.INSTANCE);
		MinecraftForge.EVENT_BUS.register(VillagerEventHandler.INSTANCE);
		MinecraftForge.EVENT_BUS.register(PortalEventHandler.INSTANCE);
		FMLCommonHandler.instance().bus().register(PortalEventHandler.INSTANCE);
		FMLCommonHandler.instance().bus().register(EndFightHandler.INSTANCE);
		MinecraftForge.EVENT_BUS.register(RaidEventHandler.INSTANCE);
		FMLCommonHandler.instance().bus().register(RaidEventHandler.INSTANCE);
		if (ConfigEntities.enableDragonFireball) {
			MinecraftForge.EVENT_BUS.register(DragonFireballHandler.INSTANCE);
		}

		if (ConfigEntities.enableBees) {
			FMLCommonHandler.instance().bus().register(BeeStingerHandler.INSTANCE);
			MinecraftForge.EVENT_BUS.register(BeeStingerHandler.INSTANCE);
		}

		if (ConfigEntities.enableParrots) {
			FMLCommonHandler.instance().bus().register(ParrotShoulderHandler.INSTANCE);
			MinecraftForge.EVENT_BUS.register(ParrotShoulderHandler.INSTANCE);
		}

		if (ConfigEntities.enablePiglins) {
			MinecraftForge.EVENT_BUS.register(PiglinEventHandler.INSTANCE);
			FMLCommonHandler.instance().bus().register(PiglinEventHandler.INSTANCE);
		}
		MinecraftForge.EVENT_BUS.register(ZombifiedPiglinEventHandler.INSTANCE);

		MinecraftForge.EVENT_BUS.register(SurvivalSources.INSTANCE);

		if (ModItems.DEBUGGING_TOOL.isEnabled()) {
			MinecraftForge.EVENT_BUS.register(ModItems.DEBUGGING_TOOL.get());
		}
	}

	public void registerEntities() {
		if (ModBlocks.BREWING_STAND.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityNewBrewingStand.class, Utils.getUnlocalisedName("brewing_stand"));
		}
		if (ModBlocks.BEACON.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityNewBeacon.class, Utils.getUnlocalisedName("beacon"));
		}
		if (ModBlocks.BARREL.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityBarrel.class, Utils.getUnlocalisedName("barrel"));
		}
		if (ModBlocks.SMOKER.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntitySmoker.class, Utils.getUnlocalisedName("smoker"));
		}
		if (ModBlocks.BLAST_FURNACE.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityBlastFurnace.class, Utils.getUnlocalisedName("blast_furnace"));
		}
		if (ConfigBlocksItems.enableVanillaSigns) {
			GameRegistry.registerTileEntity(TileEntityWoodSign.class, Utils.getUnlocalisedName("sign"));
		}
		if (ModBlocks.SCULK_CATALYST.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntitySculkCatalyst.class, Utils.getUnlocalisedName("sculk_catalyst"));
		}
		if (ModBlocks.SCULK_VEIN.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntitySculkVein.class, Utils.getUnlocalisedName("sculk_vein"));
		}
		if (ModBlocks.SCULK_SENSOR.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntitySculkSensor.class, Utils.getUnlocalisedName("sculk_sensor"));
		}
		if (ModBlocks.CALIBRATED_SCULK_SENSOR.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityCalibratedSculkSensor.class, Utils.getUnlocalisedName("calibrated_sculk_sensor"));
		}
		if (ModBlocks.SCULK_SHRIEKER.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntitySculkShrieker.class, Utils.getUnlocalisedName("sculk_shrieker"));
		}
		if (ModBlocks.LIGHTNING_ROD.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityLightningRod.class, Utils.getUnlocalisedName("lightning_rod"));
		}
		if (ModBlocks.END_GATEWAY.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityGateway.class, Utils.getUnlocalisedName("end_gateway"));
		}
		if (ModBlocks.SHULKER_BOX.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityShulkerBox.class, Utils.getUnlocalisedName("shulker_box"));
		}
		if (ModBlocks.POTION_CAULDRON.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityCauldronPotion.class, Utils.getUnlocalisedName("potion_cauldron"));
		}
		if (ModBlocks.BANNER.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityBanner.class, Utils.getUnlocalisedName("banner"));
		}
		if (ModBlocks.BEEHIVE.isEnabled() || ModBlocks.BEE_NEST.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityBeeHive.class, Utils.getUnlocalisedName("hive"));
		}
		
		if (ModBlocks.GLOW_LICHEN.isEnabled() || ModBlocks.RESIN_CLUMP.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityGlowLichen.class, Utils.getUnlocalisedName("glow_lichen"));
		}
		if (ModBlocks.POTENT_SULFUR.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityPotentSulfur.class, Utils.getUnlocalisedName("potent_sulfur"));
		}
		if (ModBlocks.CAVE_VINE.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityCaveVines.class, Utils.getUnlocalisedName("cave_vines"));
		}
		if (ConfigBlocksItems.enableHangingSigns) {
			GameRegistry.registerTileEntity(TileEntityHangingSign.class, Utils.getUnlocalisedName("hanging_sign"));
		}
		if (ConfigBlocksItems.enableShelves) {
			GameRegistry.registerTileEntity(TileEntityShelf.class, Utils.getUnlocalisedName("shelf"));
		}
		if (ModBlocks.BELL.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityBell.class, Utils.getUnlocalisedName("bell"));
		}
		if (ModBlocks.CAMPFIRE.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityCampfire.class, Utils.getUnlocalisedName("campfire"));
		}
		if (ModBlocks.CHISELED_BOOKSHELF.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityChiseledBookshelf.class, Utils.getUnlocalisedName("chiseled_bookshelf"));
		}
		if (ModBlocks.CRAFTER.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityCrafter.class, Utils.getUnlocalisedName("crafter"));
		}
		if (ModBlocks.DECORATED_POT.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityDecoratedPot.class, Utils.getUnlocalisedName("decorated_pot"));
		}
		if (ModBlocks.CONDUIT.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityConduit.class, Utils.getUnlocalisedName("conduit"));
		}
		if (ModBlocks.SUSPICIOUS_SAND.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntitySuspicious.class, Utils.getUnlocalisedName("suspicious"));
		}
		if (ModBlocks.CREAKING_HEART.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityCreakingHeart.class, Utils.getUnlocalisedName("creaking_heart"));
		}
		if (ModBlocks.TRIAL_SPAWNER.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityTrialSpawner.class, Utils.getUnlocalisedName("trial_spawner"));
		}
		if (ModBlocks.VAULT.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityVault.class, Utils.getUnlocalisedName("vault"));
		}
		if (ModBlocks.CHAIN_COMMAND_BLOCK.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityDirectionalCommandBlock.class, Utils.getUnlocalisedName("directional_command_block"));
		}
		if (ModBlocks.STRUCTURE_BLOCK.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityStructureBlock.class, Utils.getUnlocalisedName("structure_block"));
		}
		if (ModBlocks.JIGSAW.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityJigsaw.class, Utils.getUnlocalisedName("jigsaw"));
		}
		if (ModBlocks.TEST_BLOCK.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityTestBlock.class, Utils.getUnlocalisedName("test_block"));
		}
		if (ModBlocks.TEST_INSTANCE_BLOCK.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityTestInstance.class, Utils.getUnlocalisedName("test_instance_block"));
		}
		if (ConfigBlocksItems.enableMobHeads) {
			GameRegistry.registerTileEntity(TileEntityMobHead.class, Utils.getUnlocalisedName("mob_head"));
		}
		if (ModBlocks.LECTERN.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityLectern.class, Utils.getUnlocalisedName("lectern"));
		}
		if (ModBlocks.COPPER_GOLEM_STATUE.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityCopperGolemStatue.class, Utils.getUnlocalisedName("copper_golem_statue"));
		}
		if (ModBlocks.COPPER_CHEST.isEnabled()) {
			GameRegistry.registerTileEntity(TileEntityCopperChest.class, Utils.getUnlocalisedName("copper_chest"));
		}
		if (ConfigEntities.enableRabbit) {
			ModEntityList.registerEntity(EntityRabbit.class, "rabbit", 3, EtFuturum.instance, 80, 3, true, 0x995F40, 0x734831);

			EntityRegistry.addSpawn(EntityRabbit.class, 12, 2, 3, EnumCreatureType.creature, withoutDivineRPG(Arrays.stream(getDeserts())));
			EntityRegistry.addSpawn(EntityRabbit.class, 4, 2, 3, EnumCreatureType.creature, withoutDivineRPG(Arrays.stream(BiomeDictionary.getBiomesForType(Type.CONIFEROUS))));
			EntityRegistry.addSpawn(EntityRabbit.class, 10, 2, 3, EnumCreatureType.creature, withoutDivineRPG(getSnowyPlains().filter(biome -> !BiomeDictionary.isBiomeOfType(biome, Type.OCEAN))));
		}

		if (ConfigBlocksItems.enableArmourStand) {
			ModEntityList.registerEntity(EntityArmourStand.class, "wooden_armorstand", 0, EtFuturum.instance, 160, 1, true);
		}

		if (ConfigBlocksItems.enableGlowItemFrames) {
			ModEntityList.registerEntity(EntityGlowItemFrame.class, "glow_item_frame", 67, EtFuturum.instance, 160, Integer.MAX_VALUE, false);
		}

		if (ConfigBlocksItems.enableCushions) {
			ModEntityList.registerEntity(EntityCushion.class, "cushion", 68, EtFuturum.instance, 160, Integer.MAX_VALUE, false);
		}

		if (ConfigEntities.enableEndermite) {
			ModEntityList.registerEntity(EntityEndermite.class, "endermite", 1, EtFuturum.instance, 64, 1, true, 0x161616, 0x6E6E6E);
		}

		if (ConfigBlocksItems.enableTippedArrows) {
			ModEntityList.registerEntity(EntityTippedArrow.class, "tipped_arrow", 2, EtFuturum.instance, 64, 20, true);
		}
		if (ConfigBlocksItems.enableSpectralArrows) {
			ModEntityList.registerEntity(EntitySpectralArrow.class, "spectral_arrow", 66, EtFuturum.instance, 64, 20, true);
		}

		if (ConfigBlocksItems.enableCrossbow) {
			ModEntityList.registerEntity(EntityCrossbowArrow.class, "crossbow_arrow", 78, EtFuturum.instance, 64, 20, true);
			ModEntityList.registerEntity(EntityCrossbowFirework.class, "crossbow_firework", 79, EtFuturum.instance, 64, 10, true);
		}
		if (ConfigBlocksItems.enableTrident) {
			ModEntityList.registerEntity(EntityThrownTrident.class, "trident", 37, EtFuturum.instance, 64, 20, true);
		}

		if (FMLCommonHandler.instance().getSide() == Side.CLIENT && FMLClientHandler.instance().hasOptifine()) {
			if (!ConfigWorld.oldHuskSpawning) {
				Logger.warn("OptiFine detected, old husk spawn logic will be enabled since OptiFine is stupid and breaks the default behavior.");
				ConfigWorld.oldHuskSpawning = true;
			}
			if (!ConfigWorld.oldStraySpawning) {
				Logger.warn("OptiFine detected, old stray spawn logic will be enabled since OptiFine is stupid and breaks the default behavior.");
				ConfigWorld.oldStraySpawning = true;
			}
		}

		if (ConfigEntities.enableHusk) {
			ModEntityList.registerEntity(EntityHusk.class, "husk", 4, EtFuturum.instance, 80, 3, true, 0x777561, 0xE0D991);

			if (ConfigWorld.oldHuskSpawning) {
				List<BiomeGenBase> biomes = new ArrayList<>(Arrays.asList(BiomeDictionary.getBiomesForType(Type.SANDY)));
				biomes.retainAll(Arrays.asList(BiomeDictionary.getBiomesForType(Type.DRY)));
				biomes.retainAll(Arrays.asList(BiomeDictionary.getBiomesForType(Type.HOT)));

				BiomeGenBase[] biomeArray = (BiomeGenBase[]) ArrayUtils.addAll(new BiomeGenBase[]{}, biomes.toArray());
				//change spawn weights
				EntityRegistry.removeSpawn(EntityZombie.class, EnumCreatureType.monster, biomeArray);

				EntityRegistry.addSpawn(EntityZombie.class, 20, 4, 4, EnumCreatureType.monster, biomeArray);
				EntityRegistry.addSpawn(EntityHusk.class, 80, 4, 4, EnumCreatureType.monster, biomeArray);
			}
		}

		if (ConfigEntities.enableStray) {
			ModEntityList.registerEntity(EntityStray.class, "stray", 5, EtFuturum.instance, 80, 3, true, 0x617778, 0xE6EAEA);

			if (ConfigWorld.oldStraySpawning) {
				//change spawn weights
				EntityRegistry.removeSpawn(EntitySkeleton.class, EnumCreatureType.monster, BiomeDictionary.getBiomesForType(Type.SNOWY));

				EntityRegistry.addSpawn(EntitySkeleton.class, 20, 4, 4, EnumCreatureType.monster, BiomeDictionary.getBiomesForType(Type.SNOWY));
				EntityRegistry.addSpawn(EntityStray.class, 80, 4, 4, EnumCreatureType.monster, BiomeDictionary.getBiomesForType(Type.SNOWY));
			}
		}

		if (ConfigEntities.enableModernEndermen) {
			EndermanBlocks.registerCarriable();
		}

		if (ConfigBlocksItems.enableLingeringPotions) {
			ModEntityList.registerEntity(EntityLingeringPotion.class, "lingering_potion", 6, EtFuturum.instance, 64, 10, true);
			ModEntityList.registerEntity(EntityLingeringEffect.class, "lingering_effect", 7, EtFuturum.instance, 64, 1, true);
		}

		if (ConfigEntities.enableVillagerZombies)
			ModEntityList.registerEntity(EntityZombieVillager.class, "villager_zombie", 8, EtFuturum.instance, 80, 3, true, 0x00AFAF, 0x799C65);

		if (ConfigEntities.enableDragonRespawn) {
			ModEntityList.registerEntity(EntityPlacedEndCrystal.class, "end_crystal", 9, EtFuturum.instance, 256, Integer.MAX_VALUE, false);
			ModEntityList.registerEntity(EntityRespawnedDragon.class, "ender_dragon", 10, EtFuturum.instance, 160, 3, true);
		}

		if (ConfigEntities.enableShearableSnowGolems)
			ModEntityList.registerEntity(EntityNewSnowGolem.class, "snow_golem", 11, EtFuturum.instance, 80, 3, true);

		if (ConfigEntities.enableBrownMooshroom)
			ModEntityList.registerEntity(EntityBrownMooshroom.class, "brown_mooshroom", 12, EtFuturum.instance, 80, 3, true);

		ModEntityList.registerEntity(EntityItemUninflammable.class, "fireproof_item", 15, EtFuturum.instance, 64, 1, true);

		if (ConfigEntities.enableShulker) {
			ModEntityList.registerEntity(EntityShulker.class, "shulker", 16, EtFuturum.instance, 80, 1, false, 0x946794, 0x4D3852);
			ModEntityList.registerEntity(EntityShulkerBullet.class, "shulker_candy", 17, EtFuturum.instance, 64, 1, true);

			if (ConfigTweaks.shulkersSpawnAnywhere) {
				EntityRegistry.addSpawn(EntityShulker.class, 1, 1, 2, EnumCreatureType.monster, BiomeDictionary.getBiomesForType(Type.END));
			}
		}

		if (ModBlocks.POINTED_DRIPSTONE.isEnabled() || ModBlocks.SULFUR_SPIKE.isEnabled() || ModBlocks.ICICLE.isEnabled()) {
			ModEntityList.registerEntity(EntityFallingDripstone.class, "falling_dripstone", 18, EtFuturum.instance, 64, 1, true);
		}

		if (ConfigBlocksItems.enableNewBoats) {
			ModEntityList.registerEntity(EntityNewBoat.class, "new_boat", 13, EtFuturum.instance, 64, 1, true);
			ModEntityList.registerEntity(EntityNewBoatWithChest.class, "chest_boat", 19, EtFuturum.instance, 64, 1, true);
			ModEntityList.registerEntity(EntityNewBoatSeat.class, "new_boat_seat", 14, EtFuturum.instance, 64, 1, false);
		}

		if (ConfigMixins.enableElytra) {
			ModEntityList.registerEntity(EntityBoostingFireworkRocket.class, "boosting_firework_rocket", 20, EtFuturum.instance, 64, 1, true);
		}

		if (ConfigEntities.enableBees) {
			ModEntityList.registerEntity(EntityBee.class, "bee", 21, EtFuturum.instance, 80, 1, true, 0xEDC343, 0x43241B);
		}

		if (ConfigEntities.enableFoxes) {
			ModEntityList.registerEntity(EntityFox.class, "fox", 22, EtFuturum.instance, 64, 1, true, 0xD5B69F, 0xCC6920);
			EntityRegistry.addSpawn(EntityFox.class, 8, 2, 4, EnumCreatureType.creature, BiomeDictionary.getBiomesForType(Type.CONIFEROUS));
		}

		if (ConfigEntities.enablePolarBears) {
			ModEntityList.registerEntity(EntityPolarBear.class, "polar_bear", 40, EtFuturum.instance, 160, 3, true, 0xEEEEDE, 0xD5D6CD);
			EntityRegistry.addSpawn(EntityPolarBear.class, 1, 1, 2, EnumCreatureType.creature,
					Stream.concat(getSnowyPlains(), getIceSpikes()).distinct().toArray(BiomeGenBase[]::new));
		}

		if (ConfigEntities.enablePandas) {
			ModEntityList.registerEntity(EntityPanda.class, "panda", 41, EtFuturum.instance, 160, 3, true, 0xE7E7E7, 0x1B1B22);
			EntityRegistry.addSpawn(EntityPanda.class, 1, 1, 2, EnumCreatureType.creature,
					Arrays.stream(BiomeDictionary.getBiomesForType(Type.JUNGLE)).filter(biome -> biome != BiomeGenBase.jungleEdge).toArray(BiomeGenBase[]::new));
		}

		if (ConfigEntities.enableGoats) {
			ModEntityList.registerEntity(EntityGoat.class, "goat", 42, EtFuturum.instance, 160, 3, true, 0xA5947C, 0x55493E);
			BiomeGenBase[] mountains = Arrays.stream(BiomeDictionary.getBiomesForType(Type.MOUNTAIN)).filter(biome -> biome.temperature <= 0.5F
					&& !BiomeDictionary.isBiomeOfType(biome, Type.NETHER) && !BiomeDictionary.isBiomeOfType(biome, Type.END)).toArray(BiomeGenBase[]::new);
			EntityRegistry.addSpawn(EntityGoat.class, 5, 1, 3, EnumCreatureType.creature, mountains);
		}

		if (ConfigEntities.enableParrots) {
			ModEntityList.registerEntity(EntityParrot.class, "parrot", 43, EtFuturum.instance, 128, 3, true, 0x0DA70B, 0xFF0000);
			EntityRegistry.addSpawn(EntityParrot.class, 40, 1, 2, EnumCreatureType.creature,
					Arrays.stream(BiomeDictionary.getBiomesForType(Type.JUNGLE)).filter(biome -> biome != BiomeGenBase.jungleEdge).toArray(BiomeGenBase[]::new));
		}

		if (ConfigEntities.enableCats) {
			ModEntityList.registerEntity(EntityCat.class, "cat", 44, EtFuturum.instance, 128, 3, true, 0xEFC88E, 0x957256);
			FMLCommonHandler.instance().bus().register(CatSpawner.INSTANCE);
		}

		if (ConfigEntities.enableLlamas) {
			ModEntityList.registerEntity(EntityLlama.class, "llama", 47, EtFuturum.instance, 160, 3, true, 0xC09E7D, 0x995F40);
			EntityRegistry.addSpawn(EntityLlama.class, 5, 4, 6, EnumCreatureType.creature, withMutations(BiomeGenBase.extremeHills, BiomeGenBase.extremeHillsEdge, BiomeGenBase.extremeHillsPlus));
			EntityRegistry.addSpawn(EntityLlama.class, 8, 4, 4, EnumCreatureType.creature, withMutations(BiomeGenBase.savannaPlateau));
		}

		if (ConfigEntities.enableCamels) {
			ModEntityList.registerEntity(EntityCamel.class, "camel", 83, EtFuturum.instance, 160, 3, true, 0xFCC369, 0xCB9337);
			EntityRegistry.addSpawn(EntityCamel.class, 1, 1, 1, EnumCreatureType.creature, getDeserts());
			ModEntityList.registerEntity(EntityCamelHusk.class, "camel_husk", 84, EtFuturum.instance, 160, 3, true, 0x988457, 0x5F4A2E);
			FMLCommonHandler.instance().bus().register(CamelSpawner.INSTANCE);
		}

		if (ConfigEntities.enableDragonFireball) {
			ModEntityList.registerEntity(EntityDragonFireball.class, "dragon_fireball", 57, EtFuturum.instance, 160, 10, true);
			ModEntityList.registerEntity(EntityDragonBreath.class, "dragon_breath", 58, EtFuturum.instance, 160, 20, false);
		}

		if (ConfigEntities.enableChickenVariants) {
			ModEntityList.registerEntity(EntityVariantEgg.class, "variant_egg", 56, EtFuturum.instance, 64, 10, true);
		}

		if (ConfigEntities.enableWolfVariants) {
			EntityRegistry.addSpawn(EntityWolf.class, 8, 4, 8, EnumCreatureType.creature, withMutations(BiomeGenBase.savannaPlateau));
			EntityRegistry.addSpawn(EntityWolf.class, 8, 2, 4, EnumCreatureType.creature, withMutations(BiomeGenBase.jungleEdge));
			EntityRegistry.addSpawn(EntityWolf.class, 2, 4, 8, EnumCreatureType.creature, withMutations(BiomeGenBase.mesaPlateau_F));
		}

		EffectHandler.INSTANCE.register();

		if (ConfigEntities.enableSkeletonHorseTraps || ConfigEntities.enableZombieHorses) {
			UndeadHorseHandler.INSTANCE.register();
		}

		if (ConfigEntities.enableWanderingTraders) {
			ModEntityList.registerEntity(EntityTraderLlama.class, "trader_llama", 49, EtFuturum.instance, 160, 3, true, 0xEAA430, 0x456296);
			ModEntityList.registerEntity(EntityWanderingTrader.class, "wandering_trader", 55, EtFuturum.instance, 160, 3, true, 0x456296, 0xEAA430);
			MinecraftForge.EVENT_BUS.register(WanderingTraderSpawner.INSTANCE);
			FMLCommonHandler.instance().bus().register(WanderingTraderSpawner.INSTANCE);
		}

		if (ConfigEntities.hasLlamas) {
			ModEntityList.registerEntity(EntityLlamaSpit.class, "llama_spit", 48, EtFuturum.instance, 64, 10, true);
		}

		if (ConfigEntities.enableTurtles) {
			ModEntityList.registerEntity(EntityTurtle.class, "turtle", 23, EtFuturum.instance, 80, 3, true, 0xE7E7E7, 0x00AFAF);
			BiomeGenBase[] beaches = Arrays.stream(BiomeDictionary.getBiomesForType(Type.BEACH)).filter(biome -> biome.topBlock == Blocks.sand && !biome.getEnableSnow())
					.toArray(BiomeGenBase[]::new);
			if (beaches.length > 0) {
				EntityRegistry.addSpawn(EntityTurtle.class, 5, 2, 5, EnumCreatureType.creature, beaches);
			}
		}

		if (ConfigEntities.enableFrogs) {
			ModEntityList.registerEntity(EntityFrog.class, "frog", 24, EtFuturum.instance, 80, 3, true, 0xD07444, 0xFFC77C);
			ModEntityList.registerEntity(EntityTadpole.class, "tadpole", 25, EtFuturum.instance, 80, 3, true, 0x6D533D, 0x160A00);
			EntityRegistry.addSpawn(EntityFrog.class, 10, 2, 5, EnumCreatureType.creature, BiomeDictionary.getBiomesForType(Type.SWAMP));
		}

		if (ConfigEntities.enableFish) {
			ModEntityList.registerEntity(EntityCod.class, "cod", 30, EtFuturum.instance, 64, 3, true, 0xC1A76A, 0xE5C48B);
			ModEntityList.registerEntity(EntitySalmon.class, "salmon", 31, EtFuturum.instance, 64, 3, true, 0xA00F10, 0x0E8474);
			ModEntityList.registerEntity(EntityTropicalFish.class, "tropical_fish", 32, EtFuturum.instance, 64, 3, true, 0xEF6915, 0xFFF9EF);
			ModEntityList.registerEntity(EntityPufferfish.class, "pufferfish", 33, EtFuturum.instance, 64, 3, true, 0xF6B201, 0x37C3F2);
			FishSpawnHandler.INSTANCE.register();
		}

		if (ConfigEntities.enableGlowSquids) {
			ModEntityList.registerEntity(EntityGlowSquid.class, "glow_squid", 34, EtFuturum.instance, 80, 3, true, 0x095656, 0x85F1BC);
			WaterSpawner.register(EntityGlowSquid.class, EntityGlowSquid::new, 5, 4, 6, 0, 30, false, biome -> true);
		}

		if (ConfigEntities.enableDolphins) {
			ModEntityList.registerEntity(EntityDolphin.class, "dolphin", 35, EtFuturum.instance, 80, 3, true, 0x223B4D, 0xF9F9F9);
			WaterSpawner.register(EntityDolphin.class, EntityDolphin::new, 2, 1, 2, 50, 63, false, EntityDolphin::isHome);
		}

		if (ConfigEntities.enableNautilus) {
			ModEntityList.registerEntity(EntityNautilus.class, "nautilus", 81, EtFuturum.instance, 160, 3, true, 0xE8D8C0, 0xC8452E);
			WaterSpawner.register(EntityNautilus.class, EntityNautilus::new, 2, 1, 1, 38, 58, false, biome -> BiomeDictionary.isBiomeOfType(biome, Type.OCEAN));
			ModEntityList.registerEntity(EntityZombieNautilus.class, "zombie_nautilus", 82, EtFuturum.instance, 160, 3, true, 0x5B6B34, 0x2F3A1E);
		}

		if (ConfigEntities.enableAxolotls) {
			ModEntityList.registerEntity(EntityAxolotl.class, "axolotl", 36, EtFuturum.instance, 80, 3, true, 0xFBC1E3, 0xA62D74);
			WaterSpawner.register(EntityAxolotl.class, EntityAxolotl::new, 5, 4, 6, 0, 62, true, biome -> true);
		}

		if (ConfigEntities.enableAllays) {
			ModEntityList.registerEntity(EntityAllay.class, "allay", 86, EtFuturum.instance, 128, 3, true, 0x00DAFF, 0x00ADFF);
		}

		if (ConfigEntities.enableCopperGolems) {
			ModEntityList.registerEntity(EntityCopperGolem.class, "copper_golem", 87, EtFuturum.instance, 80, 3, true, 0xC15A36, 0xF7B28C);
		}

		if (ConfigEntities.enableArmadillos) {
			ModEntityList.registerEntity(EntityArmadillo.class, "armadillo", 85, EtFuturum.instance, 160, 3, true, 0xAD716D, 0x824848);
			EntityRegistry.addSpawn(EntityArmadillo.class, 10, 2, 3, EnumCreatureType.creature, BiomeDictionary.getBiomesForType(Type.SAVANNA));
			EntityRegistry.addSpawn(EntityArmadillo.class, 6, 1, 2, EnumCreatureType.creature, BiomeDictionary.getBiomesForType(Type.MESA));
		}

		if (ConfigEntities.enableSniffers) {
			ModEntityList.registerEntity(EntitySniffer.class, "sniffer", 26, EtFuturum.instance, 80, 3, true, 0x871E09, 0x25AB70);
		}

		if (ConfigEntities.enableHappyGhasts) {
			ModEntityList.registerEntity(EntityHappyGhast.class, "happy_ghast", 27, EtFuturum.instance, 128, 3, true, 0xF9F9F9, 0xB08A6B);
		}

		if (ConfigEntities.enableHappyGhasts || ConfigEntities.enableCamels) {
			ModEntityList.registerEntity(EntityMobSeat.class, "mob_seat", 28, EtFuturum.instance, 160, 3, false);
		}

		if (ConfigEntities.enableCreakings) {
			ModEntityList.registerEntity(EntityCreaking.class, "creaking", 29, EtFuturum.instance, 80, 3, true, 0x5F5F5F, 0xFC7812);
		}

		if (ConfigEntities.enableStriders) {
			ModEntityList.registerEntity(EntityStrider.class, "strider", 50, EtFuturum.instance, 160, 3, true, 0x9C3436, 0x4D494D);
		}

		if (ConfigEntities.enablePhantoms) {
			ModEntityList.registerEntity(EntityPhantom.class, "phantom", 60, EtFuturum.instance, 128, 3, true, 0x43518A, 0x88FF00);
			MinecraftForge.EVENT_BUS.register(PhantomSpawner.INSTANCE);
			FMLCommonHandler.instance().bus().register(PhantomSpawner.INSTANCE);
		}

		if (ConfigEntities.enableWardens) {
			ModEntityList.registerEntity(EntityWarden.class, "warden", 80, EtFuturum.instance, 128, 3, true, 0x0F4649, 0x39D6E0);
			if (ConfigEntities.enableWardenSummoning && ModBlocks.SCULK_SHRIEKER.isEnabled()) {
				MinecraftForge.EVENT_BUS.register(WardenSummoner.INSTANCE);
				FMLCommonHandler.instance().bus().register(WardenSummoner.INSTANCE);
			}
		}

		if (ConfigEntities.enableBreezes) {
			ModEntityList.registerEntity(EntityWindCharge.class, "wind_charge", 88, EtFuturum.instance, 64, 10, true);
			ModEntityList.registerEntity(EntityBreezeWindCharge.class, "breeze_wind_charge", 89, EtFuturum.instance, 64, 10, true);
			ModEntityList.registerEntity(EntityBreeze.class, "breeze", 90, EtFuturum.instance, 160, 3, true, 0xAF94DF, 0x9166DF);
			if (ModBlocks.TRIAL_SPAWNER.isEnabled()) {
				ModEntityList.registerEntity(EntityOminousItemSpawner.class, "ominous_item_spawner", 91, EtFuturum.instance, 128, 20, false);
			}
		}

		if (ConfigEntities.enableEvokers) {
			ModEntityList.registerEntity(EntityVex.class, "vex", 73, EtFuturum.instance, 128, 3, true, 0x7A90A4, 0xE8EDF1);
			ModEntityList.registerEntity(EntityEvokerFangs.class, "evoker_fangs", 74, EtFuturum.instance, 96, 20, false);
			ModEntityList.registerEntity(EntityEvoker.class, "evoker", 75, EtFuturum.instance, 80, 3, true, 0x959B9B, 0x1E1C1A);
		}

		if (ConfigEntities.enableIllusioners) {
			ModEntityList.registerEntity(EntityIllusioner.class, "illusioner", 76, EtFuturum.instance, 80, 3, true, 0x135A97, 0x9C9C9C);
		}

		if (ConfigEntities.enableParched) {
			ModEntityList.registerEntity(EntityParched.class, "parched", 62, EtFuturum.instance, 80, 3, true, 0xAA9F7E, 0xDCD0A3);
			EntityRegistry.addSpawn(EntityParched.class, 50, 4, 4, EnumCreatureType.monster, getDeserts());
		}

		if (ConfigEntities.enableBogged) {
			ModEntityList.registerEntity(EntityBogged.class, "bogged", 61, EtFuturum.instance, 80, 3, true, 0x8A9C72, 0x314D1B);
			EntityRegistry.addSpawn(EntityBogged.class, 30, 4, 4, EnumCreatureType.monster, BiomeDictionary.getBiomesForType(Type.SWAMP));
		}

		if (ConfigEntities.enableDrowned) {
			ModEntityList.registerEntity(EntityDrowned.class, "drowned", 38, EtFuturum.instance, 80, 3, true, 0x8FF1D7, 0x799C65);
			WaterSpawner.register(EntityDrowned.class, EntityDrowned::createNatural, 8, 1, 1, 0, 62, false, EntityDrowned::isHome, EntityDrowned::canSpawnNaturally);
		}

		if (ConfigEntities.enableFrostbites) {
			ModEntityList.registerEntity(EntityFrostbite.class, "frostbite", 63, EtFuturum.instance, 80, 3, true, 0x9EC4D8, 0x4F6F86);
			ModEntityList.registerEntity(EntityIceBall.class, "ice_ball", 64, EtFuturum.instance, 64, 10, true);
			EntityRegistry.addSpawn(EntityFrostbite.class, 10, 4, 4, EnumCreatureType.monster, BiomeGenBase.icePlains, BiomeGenBase.iceMountains);
			EntityRegistry.addSpawn(EntityFrostbite.class, 25, 4, 4, EnumCreatureType.monster,
					Stream.concat(Stream.of(BiomeGenBase.frozenRiver, BiomeGenBase.frozenOcean), getIceSpikes()).toArray(BiomeGenBase[]::new));
		}

		if (ConfigEntities.enableSulfurCubes) {
			ModEntityList.registerEntity(EntitySulfurCube.class, "sulfur_cube", 65, EtFuturum.instance, 160, 2, true, 0xD8C832, 0x8A7D16);
		}

		if (ConfigEntities.enableGuardians) {
			ModEntityList.registerEntity(EntityGuardian.class, "guardian", 45, EtFuturum.instance, 80, 3, true, 0x5A8272, 0xF17D30);
			ModEntityList.registerEntity(EntityElderGuardian.class, "elder_guardian", 46, EtFuturum.instance, 80, 3, true, 0xCECCBA, 0x747693);
		}

		if (ConfigEntities.enableHoglins) {
			ModEntityList.registerEntity(EntityHoglin.class, "hoglin", 51, EtFuturum.instance, 128, 3, true, 0xC66E55, 0x5F6464);
			ModEntityList.registerEntity(EntityZoglin.class, "zoglin", 52, EtFuturum.instance, 128, 3, true, 0xC66E55, 0xE6E6E6);
		}

		if (ConfigEntities.enablePiglins) {
			ModEntityList.registerEntity(EntityPiglin.class, "piglin", 53, EtFuturum.instance, 80, 3, true, 0x995F40, 0xF9F3A4);
			ModEntityList.registerEntity(EntityPiglinBrute.class, "piglin_brute", 54, EtFuturum.instance, 80, 3, true, 0x592A10, 0xF9F3A4);
		}

		if (ConfigEntities.enableVindicators) {
			ModEntityList.registerEntity(EntityVindicator.class, "vindicator", 70, EtFuturum.instance, 80, 3, true, 0x959B9B, 0x275E61);
		}

		if (ConfigEntities.enablePillagers) {
			ModEntityList.registerEntity(EntityPillager.class, "pillager", 71, EtFuturum.instance, 128, 3, true, 0x532F36, 0x959B9B);
			if (ConfigEntities.enablePatrols) {
				MinecraftForge.EVENT_BUS.register(PatrolSpawner.INSTANCE);
				FMLCommonHandler.instance().bus().register(PatrolSpawner.INSTANCE);
			}
		}

		if (ConfigEntities.enableRavagers) {
			ModEntityList.registerEntity(EntityRavager.class, "ravager", 72, EtFuturum.instance, 160, 3, true, 0x757470, 0x5B5049);
		}

		if (ConfigEntities.enableDisplayEntities) {
			ModEntityList.registerEntity(EntityBlockDisplay.class, "block_display", 92, EtFuturum.instance, 160, 60, false);
			ModEntityList.registerEntity(EntityItemDisplay.class, "item_display", 93, EtFuturum.instance, 160, 60, false);
			ModEntityList.registerEntity(EntityTextDisplay.class, "text_display", 94, EtFuturum.instance, 160, 60, false);
		}

		if (ConfigEntities.enableInteractionEntities) {
			ModEntityList.registerEntity(EntityInteraction.class, "interaction", 95, EtFuturum.instance, 160, 3, false);
		}

		if (ConfigEntities.enableMarkers) {
			ModEntityList.registerServerEntity(EntityMarker.class, "marker", 96);
		}

		if (ConfigEntities.enableMannequins) {
			ModEntityList.registerEntity(EntityMannequin.class, "mannequin", 97, EtFuturum.instance, 160, 3, true);
		}

		OldBiomeSpawnLists.init();
		NetherSpawnLists.register();
		MinecraftForge.EVENT_BUS.register(NetherSpawnHandler.INSTANCE);
		SpawnGroupHandler.register();
	}

	/**
	 * @return These biomes and their rare variants, as far as they exist
	 */
	private static BiomeGenBase[] getDeserts() {
		return Arrays.stream(BiomeDictionary.getBiomesForType(Type.SANDY)).filter(CamelSpawner::isDesert).toArray(BiomeGenBase[]::new);
	}

	/**
	 * They have no types of their own.
	 */
	private static Stream<BiomeGenBase> getIceSpikes() {
		return Stream.of(BiomeGenBase.getBiomeGenArray()).skip(BiomeGenBase.icePlains.biomeID + 128).limit(1).filter(BiomeGenSnow.class::isInstance);
	}

	private static Stream<BiomeGenBase> getSnowyPlains() {
		return Arrays.stream(BiomeDictionary.getBiomesForType(Type.SNOWY)).filter(biome -> !BiomeDictionary.isBiomeOfType(biome, Type.FOREST)
				&& !BiomeDictionary.isBiomeOfType(biome, Type.CONIFEROUS) && !BiomeDictionary.isBiomeOfType(biome, Type.BEACH) && !BiomeDictionary.isBiomeOfType(biome, Type.RIVER));
	}

	private static BiomeGenBase[] withoutDivineRPG(Stream<BiomeGenBase> biomes) {
		return biomes.filter(biome -> !biome.getClass().getName().toLowerCase(Locale.ROOT).contains("divinerpg")).toArray(BiomeGenBase[]::new);
	}

	private static BiomeGenBase[] withMutations(BiomeGenBase... biomes) {
		return Arrays.stream(biomes).flatMap(biome -> Stream.of(biome, BiomeGenBase.getBiomeGenArray()[biome.biomeID + 128])).filter(Objects::nonNull).toArray(BiomeGenBase[]::new);
	}

	@Override
	public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return switch (GUIIDs.getId(ID)) {
			case GUIIDs.ENCHANTING_TABLE -> new ContainerEnchantment(player.inventory, world, x, y, z);
			case GUIIDs.ANVIL -> new ContainerAnvil(player, world, x, y, z);
			case GUIIDs.BREWING_STAND -> world.getTileEntity(x, y, z) instanceof TileEntityNewBrewingStand stand ? new ContainerNewBrewingStand(player.inventory, stand) : null;
			case GUIIDs.BARREL -> world.getTileEntity(x, y, z) instanceof TileEntityBarrel barrel ? new ContainerChestGeneric(player.inventory, barrel, barrel.getRowSize(), barrel.getSizeInventory() != 27) : null;
			case GUIIDs.SMOKER -> world.getTileEntity(x, y, z) instanceof TileEntitySmoker smoker ? new ContainerSmoker(player.inventory, smoker) : null;
			case GUIIDs.BLAST_FURNACE -> world.getTileEntity(x, y, z) instanceof TileEntityBlastFurnace furnace ? new ContainerBlastFurnace(player.inventory, furnace) : null;
			case GUIIDs.SHULKER_BOX -> world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box ? new ContainerChestGeneric(player.inventory, box, box.getRowSize(), box.getSizeInventory() != 27) : null;
			case GUIIDs.SMITHING_TABLE -> ModItems.SMITHING_TEMPLATE.isEnabled() ? new ContainerSmithing(player.inventory, world, x, y, z) : new ContainerSmithingTable(player.inventory, world);
			case GUIIDs.GRINDSTONE -> new ContainerGrindstone(player.inventory, world, x, y, z);
			case GUIIDs.STONECUTTER -> new ContainerStonecutter(player.inventory, world, x, y, z);
			case GUIIDs.CARTOGRAPHY_TABLE -> new ContainerCartographyTable(player.inventory, world, x, y, z);
			case GUIIDs.LOOM -> new ContainerLoom(player.inventory, world, x, y, z);
			case GUIIDs.LLAMA -> world.getEntityByID(x) instanceof EntityLlama llama ? new ContainerLlama(player.inventory, llama, y) : null;
			case GUIIDs.NAUTILUS -> world.getEntityByID(x) instanceof EntityAbstractNautilus nautilus ? new ContainerNautilus(player.inventory, nautilus) : null;
			case GUIIDs.CRAFTER -> world.getTileEntity(x, y, z) instanceof TileEntityCrafter crafter ? new ContainerCrafter(player.inventory, crafter) : null;
			default -> null;
		};
	}

	@Override
	public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		return switch (GUIIDs.getId(ID)) {
			case GUIIDs.ENCHANTING_TABLE -> new GuiEnchantment(player.inventory, world, null);
			case GUIIDs.ANVIL -> new GuiAnvil(player, world, x, y, z);
			case GUIIDs.BREWING_STAND -> new GuiNewBrewingStand(player.inventory, getTileForGui(TileEntityNewBrewingStand.class, TileEntityNewBrewingStand::new, world, x, y, z));
			case GUIIDs.BARREL -> new GuiBarrel(player.inventory, getBarrelForGui(ID, world, x, y, z));
			case GUIIDs.SMOKER -> new GuiSmoker(player.inventory, getTileForGui(TileEntitySmoker.class, TileEntitySmoker::new, world, x, y, z));
			case GUIIDs.BLAST_FURNACE -> new GuiBlastFurnace(player.inventory, getTileForGui(TileEntityBlastFurnace.class, TileEntityBlastFurnace::new, world, x, y, z));
			case GUIIDs.SHULKER_BOX -> new GuiShulkerBox(player.inventory, getShulkerBoxForGui(ID, world, x, y, z));
			case GUIIDs.SMITHING_TABLE -> ModItems.SMITHING_TEMPLATE.isEnabled() ? new GuiSmithing(new ContainerSmithing(player.inventory, world, x, y, z)) : new GuiSmithingTable(new ContainerSmithingTable(player.inventory, world));
			case GUIIDs.GRINDSTONE -> new GuiGrindstone(new ContainerGrindstone(player.inventory, world, x, y, z));
			case GUIIDs.STONECUTTER -> new GuiStonecutter(new ContainerStonecutter(player.inventory, world, x, y, z));
			case GUIIDs.CARTOGRAPHY_TABLE -> new GuiCartographyTable(new ContainerCartographyTable(player.inventory, world, x, y, z));
			case GUIIDs.LOOM -> new GuiLoom(new ContainerLoom(player.inventory, world, x, y, z));
			case GUIIDs.LECTERN -> new GuiLectern(player, getTileForGui(TileEntityLectern.class, TileEntityLectern::new, world, x, y, z));
			case GUIIDs.LLAMA -> world.getEntityByID(x) instanceof EntityLlama llama ? new GuiLlama(new ContainerLlama(player.inventory, llama, y)) : new GuiLlama(new ContainerLlama(player.inventory, new EntityLlama(world), y));
			case GUIIDs.NAUTILUS -> world.getEntityByID(x) instanceof EntityAbstractNautilus nautilus ? new GuiNautilus(new ContainerNautilus(player.inventory, nautilus)) : new GuiNautilus(new ContainerNautilus(player.inventory, new EntityNautilus(world)));
			case GUIIDs.CRAFTER -> new GuiCrafter(new ContainerCrafter(player.inventory, getTileForGui(TileEntityCrafter.class, TileEntityCrafter::new, world, x, y, z)));
			default -> null;
		};
	}

	/**
	 * The server can open a block that the client doesn't have, when it changed in the same tick or its chunk isn't there
	 * yet. As vanilla does for its own blocks, the screen then shows one that is nowhere, since the server sends what is in it.
	 */
	private static <T extends TileEntity> T getTileForGui(Class<T> type, Supplier<T> fallback, World world, int x, int y, int z) {
		return getTileForGui(type, tile -> true, fallback, world, x, y, z);
	}

	private static TileEntityBarrel getBarrelForGui(int id, World world, int x, int y, int z) {
		TileEntityBarrel.BarrelType type = TileEntityBarrel.BarrelType.VALUES[GUIIDs.getType(id)];
		return getTileForGui(TileEntityBarrel.class, barrel -> barrel.type == type, () -> new TileEntityBarrel(type), world, x, y, z);
	}

	private static TileEntityShulkerBox getShulkerBoxForGui(int id, World world, int x, int y, int z) {
		TileEntityShulkerBox.ShulkerBoxType type = TileEntityShulkerBox.ShulkerBoxType.VALUES[GUIIDs.getType(id)];
		return getTileForGui(TileEntityShulkerBox.class, box -> box.type == type && box.chestContents != null, () -> {
			TileEntityShulkerBox box = new TileEntityShulkerBox();
			box.type = type;
			box.chestContents = new ItemStack[type.getSize()];
			return box;
		}, world, x, y, z);
	}

	private static <T extends TileEntity> T getTileForGui(Class<T> type, Predicate<T> isKnown, Supplier<T> fallback, World world, int x, int y, int z) {
		TileEntity tile = world.getTileEntity(x, y, z);
		if (type.isInstance(tile) && isKnown.test(type.cast(tile))) {
			return type.cast(tile);
		}
		T other = fallback.get();
		other.setWorldObj(world);
		other.xCoord = x;
		other.yCoord = y;
		other.zCoord = z;
		return other;
	}

	public void registerRenderers() {
	}

	/**
	 * When other mods are ready too.
	 */
	public void loadComplete() {
	}

	/**
	 * @return If this is the client and its player has the block in one of the hands
	 */
	public boolean isClientHolding(Block block) {
		return false;
	}

	/**
	 * A hand of the player of this client has done something for sure.
	 */
	public void markHandActed(EntityPlayer player) {
	}
}
