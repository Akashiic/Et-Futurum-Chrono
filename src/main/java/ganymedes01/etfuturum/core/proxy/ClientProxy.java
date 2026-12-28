package ganymedes01.etfuturum.core.proxy;

import ganymedes01.etfuturum.client.options.AutosaveIndicator;
import ganymedes01.etfuturum.client.options.ModernOptions;
import ganymedes01.etfuturum.client.options.ReducedDebugInfo;
import ganymedes01.etfuturum.client.chat.ChatQueue;
import ganymedes01.etfuturum.client.gui.toast.NowPlayingToast;
import ganymedes01.etfuturum.client.hud.ActionBarMessages;
import ganymedes01.etfuturum.client.ModernBlockTexturesResourcePack;
import ganymedes01.etfuturum.client.PlayerPushing;
import ganymedes01.etfuturum.api.OffhandAPI;
import ganymedes01.etfuturum.client.offhand.OffhandClient;
import ganymedes01.etfuturum.client.offhand.OffhandGui;
import ganymedes01.etfuturum.client.offhand.OffhandHud;
import ganymedes01.etfuturum.client.offhand.OffhandKey;
import ganymedes01.etfuturum.client.offhand.OffhandRefill;
import ganymedes01.etfuturum.client.renderer.entity.BeeStingerRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ModernHorseRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ModernPaintingRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ModernSheepRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ModernOcelotRenderer;
import ganymedes01.etfuturum.client.renderer.entity.MooshroomRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ModernVillagerRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ModernZombieRenderer;
import ganymedes01.etfuturum.client.gui.creative.OperatorTab;
import ganymedes01.etfuturum.client.gui.advancements.AdvancementsKey;
import ganymedes01.etfuturum.client.gui.creative.SavedHotbarKeys;
import ganymedes01.etfuturum.client.gui.creative.SavedHotbarTab;
import ganymedes01.etfuturum.client.renderer.item.BlockEntityItemRenderer;
import ganymedes01.etfuturum.client.renderer.item.ItemBundleRenderer;
import ganymedes01.etfuturum.client.renderer.item.ItemShieldRenderer;
import ganymedes01.etfuturum.client.renderer.item.ItemSpyglassRenderer;
import ganymedes01.etfuturum.client.renderer.item.SpyglassView;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.monster.EntityZombie;
import ganymedes01.etfuturum.client.gui.EffectIcons;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.ScreenReplacer;
import ganymedes01.etfuturum.client.gui.modern.SystemToast;
import ganymedes01.etfuturum.client.gui.recipebook.RecipeBookGui;
import ganymedes01.etfuturum.client.gui.toast.Toasts;
import ganymedes01.etfuturum.client.particle.PowderSnowParticles;
import ganymedes01.etfuturum.client.renderer.entity.ModernBatRenderer;
import net.minecraft.entity.passive.EntityBat;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.api.event.GlowLichenHighlightEvent;
import ganymedes01.etfuturum.client.CamelRidingHandler;
import ganymedes01.etfuturum.client.DarknessFog;
import ganymedes01.etfuturum.client.DimensionFog;
import ganymedes01.etfuturum.client.DrowningZombieShaker;
import ganymedes01.etfuturum.client.DryFoliageColors;
import ganymedes01.etfuturum.client.TotemAnimation;
import ganymedes01.etfuturum.client.gui.NautilusDashBar;
import ganymedes01.etfuturum.client.combat.AttackIndicator;
import ganymedes01.etfuturum.client.combat.AttackIndicatorOption;
import ganymedes01.etfuturum.client.combat.CombatRules;
import ganymedes01.etfuturum.client.combat.WeaponTooltip;
import ganymedes01.etfuturum.client.skins.ClientSkinOptions;
import ganymedes01.etfuturum.client.tooltip.ModernTooltip;
import ganymedes01.etfuturum.client.gui.RaidBars;
import ganymedes01.etfuturum.client.model.ModelShulker;

import ganymedes01.etfuturum.client.renderer.ArmorTrimRenderer;
import ganymedes01.etfuturum.client.renderer.ModernGlint;
import ganymedes01.etfuturum.client.renderer.TintedTextures;
import ganymedes01.etfuturum.client.renderer.entity.ModernShadows;
import ganymedes01.etfuturum.client.particle.BlockParticles;
import ganymedes01.etfuturum.client.renderer.block.ModernBeds;
import ganymedes01.etfuturum.client.renderer.block.BlockAmethystClusterRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockAzaleaRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockBambooRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockBarrelRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockBubbleColumnRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockChainRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockChestRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockChorusFlowerRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockChorusPlantRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockColoredWaterCauldronRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockComposterRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockDoorRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockDoubleCubeRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockEmissiveLayerRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockEndRodRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockExtendedCrossedSquaresRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockGlazedTerracottaRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockGlowLichenRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockHangingPropaguleRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockLanternRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockLavaCauldronRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockPowderSnowCauldronRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockLightningRodRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockLoomRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockMangroveRootsRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockNewFenceRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockObserverRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockPointedDripstoneRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockQuadModelRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockSculkSensorRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockSculkShriekerRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockStonecutterRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockTrapDoorRenderer;
import ganymedes01.etfuturum.client.renderer.block.BlockWaterPlantRenderer;
import ganymedes01.etfuturum.client.renderer.GlowOutlineRenderer;
import ganymedes01.etfuturum.client.renderer.entity.AllayRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ArmadilloRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ArmourStandRenderer;
import ganymedes01.etfuturum.client.renderer.entity.AxolotlRenderer;
import ganymedes01.etfuturum.client.renderer.entity.BeeRenderer;
import ganymedes01.etfuturum.client.renderer.entity.BlockDisplayRenderer;
import ganymedes01.etfuturum.client.renderer.entity.BoggedRenderer;
import ganymedes01.etfuturum.client.renderer.entity.BreezeRenderer;
import ganymedes01.etfuturum.client.renderer.entity.BrownMooshroomRenderer;
import ganymedes01.etfuturum.client.renderer.entity.CamelHuskRenderer;
import ganymedes01.etfuturum.client.renderer.entity.CamelRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ChestBoatRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ChickenVariantRenderer;
import ganymedes01.etfuturum.client.renderer.entity.CodRenderer;
import ganymedes01.etfuturum.client.renderer.entity.CopperGolemRenderer;
import ganymedes01.etfuturum.client.renderer.entity.CowVariantRenderer;
import ganymedes01.etfuturum.client.renderer.entity.CreakingRenderer;
import ganymedes01.etfuturum.client.renderer.entity.DolphinRenderer;
import ganymedes01.etfuturum.client.renderer.entity.DragonFireballRenderer;
import ganymedes01.etfuturum.client.renderer.entity.DrownedRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ElderGuardianRenderer;
import ganymedes01.etfuturum.client.renderer.entity.EndermiteRenderer;
import ganymedes01.etfuturum.client.renderer.entity.FallingDripstoneRenderer;
import ganymedes01.etfuturum.client.renderer.entity.FoxRenderer;
import ganymedes01.etfuturum.client.renderer.entity.FrogRenderer;
import ganymedes01.etfuturum.client.renderer.entity.FrostbiteRenderer;
import ganymedes01.etfuturum.client.renderer.entity.GuardianRenderer;
import ganymedes01.etfuturum.client.renderer.entity.CushionRenderer;
import ganymedes01.etfuturum.client.renderer.entity.GlowItemFrameRenderer;
import ganymedes01.etfuturum.client.renderer.entity.GlowSquidRenderer;
import ganymedes01.etfuturum.client.renderer.entity.HappyGhastRenderer;
import ganymedes01.etfuturum.client.renderer.entity.HoglinRenderer;
import ganymedes01.etfuturum.client.renderer.entity.InvisibleRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ItemDisplayEntityRenderer;
import ganymedes01.etfuturum.client.renderer.entity.MannequinRenderer;
import ganymedes01.etfuturum.client.renderer.entity.NautilusRenderer;
import ganymedes01.etfuturum.client.renderer.entity.OminousItemSpawnerRenderer;
import ganymedes01.etfuturum.client.renderer.entity.PigVariantRenderer;
import ganymedes01.etfuturum.client.renderer.entity.PiglinRenderer;
import ganymedes01.etfuturum.client.renderer.entity.HuskRenderer;
import ganymedes01.etfuturum.client.renderer.entity.IllagerRenderer;
import ganymedes01.etfuturum.client.renderer.entity.LingeringEffectRenderer;
import ganymedes01.etfuturum.client.renderer.entity.LingeringPotionRenderer;
import ganymedes01.etfuturum.client.renderer.entity.NewBoatRenderer;
import ganymedes01.etfuturum.client.renderer.entity.NewSnowGolemRenderer;
import ganymedes01.etfuturum.client.renderer.entity.CatRenderer;
import ganymedes01.etfuturum.client.renderer.entity.GoatRenderer;
import ganymedes01.etfuturum.client.renderer.entity.LlamaRenderer;
import ganymedes01.etfuturum.client.renderer.entity.LlamaSpitRenderer;
import ganymedes01.etfuturum.client.renderer.entity.PandaRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ParrotRenderer;
import ganymedes01.etfuturum.client.renderer.entity.PhantomRenderer;
import ganymedes01.etfuturum.client.renderer.entity.RavagerRenderer;
import ganymedes01.etfuturum.client.renderer.entity.PlacedEndCrystalRenderer;
import ganymedes01.etfuturum.client.renderer.entity.PolarBearRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ShoulderParrotRenderer;
import ganymedes01.etfuturum.client.renderer.entity.PufferfishRenderer;
import ganymedes01.etfuturum.client.renderer.entity.RabbitRenderer;
import ganymedes01.etfuturum.client.renderer.entity.SalmonRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ShulkerBulletRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ShulkerRenderer;
import ganymedes01.etfuturum.client.renderer.entity.SnifferRenderer;
import ganymedes01.etfuturum.client.renderer.entity.SquidRenderer;
import ganymedes01.etfuturum.client.renderer.entity.SpectralArrowRenderer;
import ganymedes01.etfuturum.client.renderer.entity.SpinAttackRenderer;
import ganymedes01.etfuturum.client.renderer.entity.StrayRenderer;
import ganymedes01.etfuturum.client.renderer.entity.StriderRenderer;
import ganymedes01.etfuturum.client.renderer.entity.SulfurCubeRenderer;
import ganymedes01.etfuturum.client.renderer.entity.TadpoleRenderer;
import ganymedes01.etfuturum.client.renderer.entity.TechnobladeCrownRenderer;
import ganymedes01.etfuturum.client.renderer.entity.TextDisplayRenderer;
import ganymedes01.etfuturum.client.renderer.entity.TridentRenderer;
import ganymedes01.etfuturum.client.renderer.entity.TropicalFishRenderer;
import ganymedes01.etfuturum.client.renderer.entity.TurtleRenderer;
import ganymedes01.etfuturum.client.renderer.entity.EvokerFangsRenderer;
import ganymedes01.etfuturum.client.renderer.entity.IllusionerRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ParchedRenderer;
import ganymedes01.etfuturum.client.renderer.entity.VexRenderer;
import ganymedes01.etfuturum.client.renderer.entity.WanderingTraderRenderer;
import ganymedes01.etfuturum.client.renderer.entity.VillagerZombieRenderer;
import ganymedes01.etfuturum.client.renderer.entity.WardenRenderer;
import ganymedes01.etfuturum.client.renderer.entity.VariantEggRenderer;
import ganymedes01.etfuturum.client.renderer.entity.WindChargeRenderer;
import ganymedes01.etfuturum.client.renderer.entity.WolfVariantRenderer;
import ganymedes01.etfuturum.client.renderer.entity.ZombieNautilusRenderer;
import ganymedes01.etfuturum.client.renderer.item.Item3DBedRenderer;
import ganymedes01.etfuturum.client.renderer.item.ItemBowRenderer;
import ganymedes01.etfuturum.client.renderer.item.ItemCrossbowRenderer;
import ganymedes01.etfuturum.client.renderer.item.ItemMaceRenderer;
import ganymedes01.etfuturum.client.renderer.item.ItemMobHeadRenderer;
import ganymedes01.etfuturum.client.renderer.item.ItemSkullRenderer;
import ganymedes01.etfuturum.client.renderer.item.ItemSpearRenderer;
import ganymedes01.etfuturum.client.renderer.item.ItemTridentRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityBannerRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityBellRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityCampfireRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityConduitRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityCopperChestRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.ModernEndPortalRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityDecoratedPotRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityFancySkullRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityGatewayRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityHangingSignRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityLecternRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityMobHeadRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityNewBeaconRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityShelfRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityShulkerBoxRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityStructureAreaRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntitySuspiciousRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityTrialSpawnerRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityVaultRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityWoodSignRenderer;
import ganymedes01.etfuturum.client.skins.NewRenderPlayer;
import ganymedes01.etfuturum.client.skins.NewSkinManager;
import ganymedes01.etfuturum.client.subtitle.GuiSubtitles;
import ganymedes01.etfuturum.compat.CompatDashboard;
import ganymedes01.etfuturum.compat.CompatFutura3D;
import ganymedes01.etfuturum.compat.CompatConnectedTextures;
import ganymedes01.etfuturum.compat.CompatKunftig;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.core.handlers.ClientEventHandler;

import ganymedes01.etfuturum.entities.EntityAllay;
import ganymedes01.etfuturum.entities.EntityArmadillo;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import ganymedes01.etfuturum.entities.EntityAxolotl;
import ganymedes01.etfuturum.entities.EntityBee;
import ganymedes01.etfuturum.entities.EntityBlockDisplay;
import ganymedes01.etfuturum.entities.EntityBogged;
import ganymedes01.etfuturum.entities.EntityBreeze;
import ganymedes01.etfuturum.entities.EntityBreezeWindCharge;
import ganymedes01.etfuturum.entities.EntityBrownMooshroom;
import ganymedes01.etfuturum.entities.EntityCamel;
import ganymedes01.etfuturum.entities.EntityCamelHusk;
import ganymedes01.etfuturum.entities.EntityCod;
import ganymedes01.etfuturum.entities.EntityCopperGolem;
import ganymedes01.etfuturum.entities.EntityCreaking;
import ganymedes01.etfuturum.entities.EntityCrossbowArrow;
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
import ganymedes01.etfuturum.entities.EntityLingeringEffect;
import ganymedes01.etfuturum.entities.EntityLingeringPotion;
import ganymedes01.etfuturum.entities.EntityMannequin;
import ganymedes01.etfuturum.entities.EntityNautilus;
import ganymedes01.etfuturum.entities.EntityNewBoat;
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
import ganymedes01.etfuturum.entities.EntityTropicalFish;
import ganymedes01.etfuturum.entities.EntityTurtle;
import ganymedes01.etfuturum.entities.EntityEvoker;
import ganymedes01.etfuturum.entities.EntityEvokerFangs;
import ganymedes01.etfuturum.entities.EntityIllusioner;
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
import ganymedes01.etfuturum.gamerule.NewWorldRules;
import ganymedes01.etfuturum.items.ItemSpear;
import ganymedes01.etfuturum.lib.RenderIDs;
import ganymedes01.etfuturum.spectator.SpectatorModeClient;

import ganymedes01.etfuturum.tileentities.TileEntityBanner;
import ganymedes01.etfuturum.tileentities.TileEntityBell;
import ganymedes01.etfuturum.tileentities.TileEntityCampfire;
import ganymedes01.etfuturum.tileentities.TileEntityConduit;
import ganymedes01.etfuturum.tileentities.TileEntityCopperChest;
import ganymedes01.etfuturum.tileentities.TileEntityDecoratedPot;
import ganymedes01.etfuturum.tileentities.TileEntityGateway;
import ganymedes01.etfuturum.tileentities.TileEntityHangingSign;
import ganymedes01.etfuturum.tileentities.TileEntityLectern;
import ganymedes01.etfuturum.tileentities.TileEntityMobHead;
import ganymedes01.etfuturum.tileentities.TileEntityNewBeacon;
import ganymedes01.etfuturum.tileentities.TileEntityShelf;
import ganymedes01.etfuturum.tileentities.TileEntityShulkerBox;
import ganymedes01.etfuturum.tileentities.TileEntityStructureBlock;
import ganymedes01.etfuturum.tileentities.TileEntitySuspicious;
import ganymedes01.etfuturum.tileentities.TileEntityTestInstance;
import ganymedes01.etfuturum.tileentities.TileEntityTrialSpawner;
import ganymedes01.etfuturum.tileentities.TileEntityVault;
import ganymedes01.etfuturum.tileentities.TileEntityWoodSign;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import java.io.File;

public class ClientProxy extends CommonProxy {

	public static boolean isRenderingInventoryPlayer = false;

	@Override
	public void registerEvents() {
		super.registerEvents();
		FMLCommonHandler.instance().bus().register(ClientEventHandler.INSTANCE);
		MinecraftForge.EVENT_BUS.register(ClientEventHandler.INSTANCE);
		if (ConfigMixins.enableSpectatorMode) {
			FMLCommonHandler.instance().bus().register(SpectatorModeClient.INSTANCE);
			MinecraftForge.EVENT_BUS.register(SpectatorModeClient.INSTANCE);
		}

		ModernOptions.load();
		if (ConfigFunctions.enableModernGuis) {
			AutosaveIndicator.register();
			ChatQueue.register();
			ReducedDebugInfo.register();
			ClientSkinOptions.register();
			FMLCommonHandler.instance().bus().register(new NowPlayingToast());
		}
		if (ConfigFunctions.enableSubtitles || ConfigFunctions.enableModernGuis) {
			GuiSubtitles.INSTANCE = new GuiSubtitles(FMLClientHandler.instance().getClient());
			MinecraftForge.EVENT_BUS.register(GuiSubtitles.INSTANCE);
			if (ModsList.DASHBOARD.isLoaded()) {
				CompatDashboard.register();
			}
		}
		
		if (ModItems.TOTEM_OF_UNDYING.isEnabled()) {
			FMLCommonHandler.instance().bus().register(TotemAnimation.INSTANCE);
			MinecraftForge.EVENT_BUS.register(TotemAnimation.INSTANCE);
		}
		if (ConfigFunctions.enablePlayerPushing) {
			FMLCommonHandler.instance().bus().register(PlayerPushing.INSTANCE);
		}
		if (ConfigFunctions.enableModernHud) {
			MinecraftForge.EVENT_BUS.register(new ActionBarMessages());
		}
		if (ModItems.SHIELD.isEnabled() && ModsList.FUTURA_3D.isLoaded()) {
			CompatFutura3D.register();
		}
		MinecraftForge.EVENT_BUS.register(new GlowLichenHighlightEvent());
		MinecraftForge.EVENT_BUS.register(DimensionFog.INSTANCE);
		if (ConfigEntities.enableWardens) {
			FMLCommonHandler.instance().bus().register(DarknessFog.INSTANCE);
			MinecraftForge.EVENT_BUS.register(DarknessFog.INSTANCE);
		}
		if (ConfigBlocksItems.enableSpectralArrows && ConfigFunctions.enableGlowingOutline) {
			FMLCommonHandler.instance().bus().register(GlowOutlineRenderer.INSTANCE);
			MinecraftForge.EVENT_BUS.register(GlowOutlineRenderer.INSTANCE);
		}
		if (ConfigFunctions.enableEffectIcons) {
			MinecraftForge.EVENT_BUS.register(EffectIcons.INSTANCE);
		}
		if (ModBlocks.POWDER_SNOW.isEnabled()) {
			MinecraftForge.EVENT_BUS.register(new PowderSnowParticles());
		}
		if (ConfigEntities.enableBees) {
			MinecraftForge.EVENT_BUS.register(new BeeStingerRenderer());
		}
		if (ConfigEntities.enableParrots) {
			MinecraftForge.EVENT_BUS.register(new ShoulderParrotRenderer());
		}
	}

	@Override
	public void registerRenderers() {
		registerItemRenderers();
		registerBlockRenderers();
		registerEntityRenderers();
		CompatConnectedTextures.register();
		if (ConfigFunctions.enableModernCamera) {
			CompatKunftig.disableCamera();
		}
		if (ConfigFunctions.enableModernFirstPersonHand) {
			CompatKunftig.disableHand();
		}
		IReloadableResourceManager resourceManager = (IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager();
		resourceManager.registerReloadListener(new DryFoliageColors());
		resourceManager.registerReloadListener(TintedTextures.INSTANCE);
		resourceManager.registerReloadListener(new ModernGlint.Loader());
		resourceManager.registerReloadListener(ModernPaintingRenderer.INSTANCE);
		if (ConfigFunctions.enableModernGuis) {
			resourceManager.registerReloadListener(ModernGuis.INSTANCE);
			FMLCommonHandler.instance().bus().register(ModernGuis.INSTANCE);
			FMLCommonHandler.instance().bus().register(Toasts.INSTANCE);
			MinecraftForge.EVENT_BUS.register(new ScreenReplacer());
			MinecraftForge.EVENT_BUS.register(new NewWorldRules());
			FMLCommonHandler.instance().bus().register(SystemToast.INSTANCE);
			if (ConfigFunctions.enableRecipeBook) {
				MinecraftForge.EVENT_BUS.register(RecipeBookGui.EVENTS);
			}
		}
		if (ModItems.SMITHING_TEMPLATE.isEnabled()) {
			resourceManager.registerReloadListener(new ArmorTrimRenderer());
		}
	}

	private void registerItemRenderers() {
		MinecraftForgeClient.registerItemRenderer(Items.skull, new ItemSkullRenderer());
		MinecraftForgeClient.registerItemRenderer(Items.bow, new ItemBowRenderer());
		if (ModItems.CROSSBOW.isEnabled()) {
			MinecraftForgeClient.registerItemRenderer(ModItems.CROSSBOW.get(), new ItemCrossbowRenderer());
		}
		if (ModItems.SHIELD.isEnabled()) {
			MinecraftForgeClient.registerItemRenderer(ModItems.SHIELD.get(), new ItemShieldRenderer());
		}
		if (ModItems.BUNDLE.isEnabled()) {
			MinecraftForgeClient.registerItemRenderer(ModItems.BUNDLE.get(), new ItemBundleRenderer());
		}
		if (ModItems.SPYGLASS.isEnabled()) {
			MinecraftForgeClient.registerItemRenderer(ModItems.SPYGLASS.get(), new ItemSpyglassRenderer());
			MinecraftForge.EVENT_BUS.register(SpyglassView.INSTANCE);
			FMLCommonHandler.instance().bus().register(SpyglassView.INSTANCE);
		}
		if (ModItems.MACE.isEnabled()) {
			MinecraftForgeClient.registerItemRenderer(ModItems.MACE.get(), new ItemMaceRenderer());
		}
		for (ModItems item : ModItems.values()) {
			if (item.isEnabled() && item.get() instanceof ItemSpear) {
				MinecraftForgeClient.registerItemRenderer(item.get(), new ItemSpearRenderer());
			}
		}
		if (ModItems.TRIDENT.isEnabled()) {
			MinecraftForgeClient.registerItemRenderer(ModItems.TRIDENT.get(), new ItemTridentRenderer());
			MinecraftForge.EVENT_BUS.register(SpinAttackRenderer.INSTANCE);
		}
		if (ConfigMixins.boundedBlockBreakingParticles) {
			BlockParticles.load();
			MinecraftForge.EVENT_BUS.register(new BlockParticles.Textures());
		}
		if (ConfigFunctions.enableNewTextures) {
			ModernBeds.load();
			MinecraftForge.EVENT_BUS.register(new ModernBeds.Textures());
		}
		if (ConfigFunctions.inventoryBedModels) {
			MinecraftForgeClient.registerItemRenderer(Items.bed, new Item3DBedRenderer((BlockBed) Blocks.bed));
			for (ModBlocks bed : ModBlocks.BEDS) {
				if (bed.isEnabled()) {
					MinecraftForgeClient.registerItemRenderer(bed.getItem(), new Item3DBedRenderer((BlockBed) bed.get()));
				}
			}
		}
	}

	private void registerBlockRenderers() {
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityWoodSign.class, new TileEntityWoodSignRenderer());
		TileEntityBannerRenderer bannerRenderer = new TileEntityBannerRenderer();
		registerTileEntityItemRenderer(TileEntityBanner.class, bannerRenderer, BlockEntityItemRenderer.banner(bannerRenderer::renderItem), ModBlocks.BANNER);
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySkull.class, new TileEntityFancySkullRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityNewBeacon.class, new TileEntityNewBeaconRenderer());
		TileEntityShulkerBoxRenderer shulkerBoxRenderer = new TileEntityShulkerBoxRenderer(new ModelShulker());
		registerTileEntityItemRenderer(TileEntityShulkerBox.class, shulkerBoxRenderer, BlockEntityItemRenderer.box(shulkerBoxRenderer::renderItem, 1), ModBlocks.SHULKER_BOX);
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityGateway.class, new TileEntityGatewayRenderer());
		if (ConfigFunctions.enableNewTextures) {
			ClientRegistry.bindTileEntitySpecialRenderer(TileEntityEndPortal.class, new ModernEndPortalRenderer());
		}
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHangingSign.class, new TileEntityHangingSignRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityShelf.class, new TileEntityShelfRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBell.class, new TileEntityBellRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCampfire.class, new TileEntityCampfireRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLectern.class, new TileEntityLecternRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySuspicious.class, new TileEntitySuspiciousRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTrialSpawner.class, new TileEntityTrialSpawnerRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityVault.class, new TileEntityVaultRenderer());
		TileEntityStructureAreaRenderer structureRenderer = new TileEntityStructureAreaRenderer();
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityStructureBlock.class, structureRenderer);
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTestInstance.class, structureRenderer);
		TileEntityDecoratedPotRenderer potRenderer = new TileEntityDecoratedPotRenderer();
		registerTileEntityItemRenderer(TileEntityDecoratedPot.class, potRenderer, BlockEntityItemRenderer.decoratedPot(potRenderer::renderItem), ModBlocks.DECORATED_POT);
		TileEntityConduitRenderer conduitRenderer = new TileEntityConduitRenderer();
		registerTileEntityItemRenderer(TileEntityConduit.class, conduitRenderer, BlockEntityItemRenderer.conduit(conduitRenderer::renderItem), ModBlocks.CONDUIT);
		registerMobHeadRenderer();
		TileEntityCopperChestRenderer copperChestRenderer = new TileEntityCopperChestRenderer();
		registerTileEntityItemRenderer(TileEntityCopperChest.class, copperChestRenderer, BlockEntityItemRenderer.box(copperChestRenderer::renderItem, 0.875F), ModBlocks.COPPER_CHEST_STAGES);

		RenderingRegistry.registerBlockHandler(new BlockExtendedCrossedSquaresRenderer());
		RenderingRegistry.registerBlockHandler(new BlockNewFenceRenderer());
		RenderingRegistry.registerBlockHandler(new BlockTrapDoorRenderer(RenderIDs.TRAPDOOR));
		RenderingRegistry.registerBlockHandler(new BlockDoorRenderer(RenderIDs.DOOR));
		RenderingRegistry.registerBlockHandler(new BlockDoubleCubeRenderer(13, RenderIDs.SLIME_BLOCK));
		RenderingRegistry.registerBlockHandler(new BlockEndRodRenderer(RenderIDs.END_ROD));
		RenderingRegistry.registerBlockHandler(new BlockChorusFlowerRenderer(RenderIDs.CHORUS_FLOWER));
		RenderingRegistry.registerBlockHandler(new BlockChorusPlantRenderer(RenderIDs.CHORUS_PLANT));
		RenderingRegistry.registerBlockHandler(new BlockLanternRenderer(RenderIDs.LANTERN));
		RenderingRegistry.registerBlockHandler(new BlockBarrelRenderer(RenderIDs.BARREL));
		RenderingRegistry.registerBlockHandler(new BlockGlazedTerracottaRenderer(RenderIDs.GLAZED_TERRACOTTA));
		RenderingRegistry.registerBlockHandler(new BlockLavaCauldronRenderer(RenderIDs.LAVA_CAULDRON));
		RenderingRegistry.registerBlockHandler(new BlockPowderSnowCauldronRenderer(RenderIDs.POWDER_SNOW_CAULDRON));
		RenderingRegistry.registerBlockHandler(new BlockStonecutterRenderer(RenderIDs.STONECUTTER));
		RenderingRegistry.registerBlockHandler(new BlockComposterRenderer(RenderIDs.COMPOSTER));
		RenderingRegistry.registerBlockHandler(new BlockLoomRenderer(RenderIDs.LOOM));
		RenderingRegistry.registerBlockHandler(new BlockAmethystClusterRenderer(RenderIDs.AMETHYST_CLUSTER));
		RenderingRegistry.registerBlockHandler(new BlockPointedDripstoneRenderer(RenderIDs.POINTED_DRIPSTONE));
		RenderingRegistry.registerBlockHandler(new BlockColoredWaterCauldronRenderer(RenderIDs.COLORED_CAULDRON));
		RenderingRegistry.registerBlockHandler(new BlockChestRenderer());
		RenderingRegistry.registerBlockHandler(new BlockObserverRenderer(RenderIDs.OBSERVER));
		RenderingRegistry.registerBlockHandler(new BlockDoubleCubeRenderer(15, RenderIDs.HONEY_BLOCK));
		RenderingRegistry.registerBlockHandler(new BlockChainRenderer(RenderIDs.CHAIN));
		RenderingRegistry.registerBlockHandler(new BlockAzaleaRenderer(RenderIDs.AZALEA));
		RenderingRegistry.registerBlockHandler(new BlockMangroveRootsRenderer(RenderIDs.MANGROVE_ROOTS));
		RenderingRegistry.registerBlockHandler(new BlockBambooRenderer(RenderIDs.BAMBOO));
		RenderingRegistry.registerBlockHandler(new BlockBubbleColumnRenderer(RenderIDs.BUBBLE_COLUMN));
		RenderingRegistry.registerBlockHandler(new BlockGlowLichenRenderer(RenderIDs.GLOW_LICHEN).set2DInventory());
		RenderingRegistry.registerBlockHandler(new BlockSculkSensorRenderer(RenderIDs.SCULK_SENSOR));
		RenderingRegistry.registerBlockHandler(new BlockSculkShriekerRenderer(RenderIDs.SCULK_SHRIEKER));
		RenderingRegistry.registerBlockHandler(new BlockEmissiveLayerRenderer(RenderIDs.EMISSIVE_DOUBLE_LAYER));
		RenderingRegistry.registerBlockHandler(new BlockLightningRodRenderer(RenderIDs.LIGHTNING_ROD));
		RenderingRegistry.registerBlockHandler(new BlockHangingPropaguleRenderer(RenderIDs.HANGING_PROPAGULE));
		RenderingRegistry.registerBlockHandler(new BlockQuadModelRenderer(RenderIDs.QUAD_MODEL));
		RenderingRegistry.registerBlockHandler(new BlockQuadModelRenderer(RenderIDs.QUAD_MODEL_2D_ITEM).set2DInventory());
		RenderingRegistry.registerBlockHandler(new BlockWaterPlantRenderer(RenderIDs.WATER_PLANT));
	}

	@Override
	public void loadComplete() {
		ModernBlockTexturesResourcePack.loadComplete();
		if (ConfigFunctions.enableModernTooltips) {
			MinecraftForge.EVENT_BUS.register(ModernTooltip.INSTANCE);
		}
		boolean hasModernTabs = ConfigFunctions.enableModernGuis && ConfigFunctions.enableModernCreativeTabs;
		if (ConfigFunctions.enableSavedHotbars) {
			KeyBinding.resetKeyBindingArrayAndHash();
			if (hasModernTabs) {
				SavedHotbarTab.register();
			}
		}
		if (hasModernTabs && ConfigFunctions.operatorItemsTab) {
			OperatorTab.register();
		}
	}

	private static void registerMobHeadRenderer() {
		TileEntityMobHeadRenderer renderer = new TileEntityMobHeadRenderer();
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMobHead.class, renderer);
		if (ModBlocks.DRAGON_HEAD.isEnabled()) {
			MinecraftForgeClient.registerItemRenderer(ModBlocks.DRAGON_HEAD.getItem(), new ItemMobHeadRenderer(renderer, true));
		}
		if (ModBlocks.PIGLIN_HEAD.isEnabled()) {
			MinecraftForgeClient.registerItemRenderer(ModBlocks.PIGLIN_HEAD.getItem(), new ItemMobHeadRenderer(renderer, false));
		}
	}

	/**
	 * For renderers that render the tile entity and also the items of its blocks.
	 */
	private static void registerTileEntityItemRenderer(Class<? extends TileEntity> tile, TileEntitySpecialRenderer renderer, IItemRenderer itemRenderer, ModBlocks... blocks) {
		ClientRegistry.bindTileEntitySpecialRenderer(tile, renderer);
		for (ModBlocks block : blocks) {
			if (block.isEnabled()) {
				MinecraftForgeClient.registerItemRenderer(block.getItem(), itemRenderer);
			}
		}
	}

	private void registerEntityRenderers() {
		if (ConfigFunctions.enableNewTextures) {
			ModernShadows.apply();
		}
		RenderingRegistry.registerEntityRenderingHandler(EntityArmourStand.class, new ArmourStandRenderer());
		if (ConfigBlocksItems.enableGlowItemFrames) {
			GlowItemFrameRenderer frameRenderer = new GlowItemFrameRenderer();
			RenderingRegistry.registerEntityRenderingHandler(EntityGlowItemFrame.class, frameRenderer);
			MinecraftForge.EVENT_BUS.register(frameRenderer);
		}
		if (ConfigBlocksItems.enableCushions) {
			RenderingRegistry.registerEntityRenderingHandler(EntityCushion.class, new CushionRenderer());
		}
		RenderingRegistry.registerEntityRenderingHandler(EntityEndermite.class, new EndermiteRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityRabbit.class, new RabbitRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityHusk.class, new HuskRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityStray.class, new StrayRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityLingeringPotion.class, new LingeringPotionRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityLingeringEffect.class, new LingeringEffectRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityZombieVillager.class, new VillagerZombieRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityPlacedEndCrystal.class, new PlacedEndCrystalRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityBrownMooshroom.class, new BrownMooshroomRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityNewBoat.class, new NewBoatRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityNewBoatWithChest.class, new ChestBoatRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityShulker.class, new ShulkerRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityShulkerBullet.class, new ShulkerBulletRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityBee.class, new BeeRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityNewSnowGolem.class, new NewSnowGolemRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityFox.class, new FoxRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityPolarBear.class, new PolarBearRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityPanda.class, new PandaRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityGoat.class, new GoatRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityParrot.class, new ParrotRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityCat.class, new CatRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityLlama.class, new LlamaRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityLlamaSpit.class, new LlamaSpitRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityWanderingTrader.class, new WanderingTraderRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityTurtle.class, new TurtleRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityFrog.class, new FrogRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityTadpole.class, new TadpoleRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityCod.class, new CodRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntitySalmon.class, new SalmonRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityTropicalFish.class, new TropicalFishRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityPufferfish.class, new PufferfishRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityGlowSquid.class, new GlowSquidRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityDolphin.class, new DolphinRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityNautilus.class, new NautilusRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityZombieNautilus.class, new ZombieNautilusRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityAxolotl.class, new AxolotlRenderer());
		if (ConfigEntities.enableBabySquids) {
			RenderingRegistry.registerEntityRenderingHandler(EntitySquid.class, new SquidRenderer());
		}
		if (ConfigEntities.enableModernBats) {
			RenderingRegistry.registerEntityRenderingHandler(EntityBat.class, new ModernBatRenderer());
		}
		if (ConfigEntities.enableModernHorses) {
			RenderingRegistry.registerEntityRenderingHandler(EntityHorse.class, new ModernHorseRenderer());
		}
		if (ConfigEntities.enableModernBabies) {
			RenderingRegistry.registerEntityRenderingHandler(EntitySheep.class, new ModernSheepRenderer());
			RenderingRegistry.registerEntityRenderingHandler(EntityOcelot.class, new ModernOcelotRenderer());
			RenderingRegistry.registerEntityRenderingHandler(EntityMooshroom.class, new MooshroomRenderer("red"));
		}
		if (ConfigEntities.enableModernBabies || ConfigEntities.enableModernVillagers) {
			RenderingRegistry.registerEntityRenderingHandler(EntityVillager.class, new ModernVillagerRenderer());
			RenderingRegistry.registerEntityRenderingHandler(EntityZombie.class, new ModernZombieRenderer());
		}
		RenderingRegistry.registerEntityRenderingHandler(EntityAllay.class, new AllayRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityCopperGolem.class, new CopperGolemRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityArmadillo.class, new ArmadilloRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntitySniffer.class, new SnifferRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityStrider.class, new StriderRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityHoglin.class, new HoglinRenderer<EntityHoglin>("hoglin"));
		RenderingRegistry.registerEntityRenderingHandler(EntityZoglin.class, new HoglinRenderer<EntityZoglin>("zoglin"));
		RenderingRegistry.registerEntityRenderingHandler(EntityPiglin.class, new PiglinRenderer("piglin_adult", "piglin_baby"));
		RenderingRegistry.registerEntityRenderingHandler(EntityPiglinBrute.class, new PiglinRenderer("piglin_brute", null));
		if (ConfigEntities.enableZombifiedPiglinLook) {
			RenderingRegistry.registerEntityRenderingHandler(EntityPigZombie.class, new PiglinRenderer("zombified_piglin_adult", "zombified_piglin_baby"));
		}
		RenderingRegistry.registerEntityRenderingHandler(EntityCamel.class, new CamelRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityCamelHusk.class, new CamelHuskRenderer());
		if (ConfigEntities.enableCamels) {
			CamelRidingHandler ridingHandler = new CamelRidingHandler();
			MinecraftForge.EVENT_BUS.register(ridingHandler);
			FMLCommonHandler.instance().bus().register(ridingHandler);
		}
		RenderingRegistry.registerEntityRenderingHandler(EntityHappyGhast.class, new HappyGhastRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityCreaking.class, new CreakingRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntitySpectralArrow.class, new SpectralArrowRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityCrossbowArrow.class, new SpectralArrowRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityThrownTrident.class, new TridentRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityPhantom.class, new PhantomRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityWarden.class, new WardenRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityBreeze.class, new BreezeRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityOminousItemSpawner.class, new OminousItemSpawnerRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityWindCharge.class, new WindChargeRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityBreezeWindCharge.class, new WindChargeRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityVindicator.class, new IllagerRenderer<EntityVindicator>("vindicator"));
		RenderingRegistry.registerEntityRenderingHandler(EntityPillager.class, new IllagerRenderer<EntityPillager>("pillager"));
		RenderingRegistry.registerEntityRenderingHandler(EntityRavager.class, new RavagerRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityVex.class, new VexRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityEvoker.class, new IllagerRenderer<EntityEvoker>("evoker"));
		RenderingRegistry.registerEntityRenderingHandler(EntityEvokerFangs.class, new EvokerFangsRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityIllusioner.class, new IllusionerRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityParched.class, new ParchedRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityBogged.class, new BoggedRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityDrowned.class, new DrownedRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityFrostbite.class, new FrostbiteRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntitySulfurCube.class, new SulfurCubeRenderer());
		if (ConfigEntities.enableFrostbites) {
			RenderingRegistry.registerEntityRenderingHandler(EntityIceBall.class, new RenderSnowball(ModItems.ICE_BALL.get()));
		}
		if (ConfigEntities.enableDrowned || ConfigEntities.enableFrostbites) {
			MinecraftForge.EVENT_BUS.register(new DrowningZombieShaker());
		}

		if (ConfigEntities.enableNautilus) {
			MinecraftForge.EVENT_BUS.register(NautilusDashBar.INSTANCE);
		}
		FMLCommonHandler.instance().bus().register(CombatRules.INSTANCE);
		if (ConfigMechanics.enableAttackCooldown) {
			FMLCommonHandler.instance().bus().register(AttackIndicator.INSTANCE);
			MinecraftForge.EVENT_BUS.register(AttackIndicator.INSTANCE);
			MinecraftForge.EVENT_BUS.register(AttackIndicatorOption.INSTANCE);
			MinecraftForge.EVENT_BUS.register(WeaponTooltip.INSTANCE);
		}
		if (ConfigFunctions.enableModernGuis) {
			AdvancementsKey.INSTANCE.register();
			FMLCommonHandler.instance().bus().register(AdvancementsKey.INSTANCE);
		}
		if (ConfigFunctions.enableSavedHotbars) {
			SavedHotbarKeys.INSTANCE.register();
			FMLCommonHandler.instance().bus().register(SavedHotbarKeys.INSTANCE);
		}
		if (ConfigMechanics.enableOffhand) {
			OffhandKey.INSTANCE.register();
			FMLCommonHandler.instance().bus().register(OffhandKey.INSTANCE);
			MinecraftForge.EVENT_BUS.register(OffhandHud.INSTANCE);
			MinecraftForge.EVENT_BUS.register(OffhandGui.INSTANCE);
			if (Loader.isModLoaded("inventorytweaks") && OffhandRefill.INSTANCE.find()) {
				FMLCommonHandler.instance().bus().register(OffhandRefill.INSTANCE);
			}
		}
		if (ConfigMechanics.enableRaids) {
			MinecraftForge.EVENT_BUS.register(RaidBars.INSTANCE);
		}

		RenderingRegistry.registerEntityRenderingHandler(EntityGuardian.class, new GuardianRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityElderGuardian.class, new ElderGuardianRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityPig.class, ConfigEntities.enablePigVariants ? new PigVariantRenderer() : new TechnobladeCrownRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityDragonFireball.class, new DragonFireballRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityDragonBreath.class, new LingeringEffectRenderer());
		if (ConfigEntities.enableWolfVariants) {
			RenderingRegistry.registerEntityRenderingHandler(EntityWolf.class, new WolfVariantRenderer());
		}
		if (ConfigEntities.enableCowVariants) {
			RenderingRegistry.registerEntityRenderingHandler(EntityCow.class, new CowVariantRenderer());
		}
		if (ConfigEntities.enableChickenVariants) {
			RenderingRegistry.registerEntityRenderingHandler(EntityChicken.class, new ChickenVariantRenderer());
			RenderingRegistry.registerEntityRenderingHandler(EntityVariantEgg.class, new VariantEggRenderer());
		}

		RenderingRegistry.registerEntityRenderingHandler(EntityBlockDisplay.class, new BlockDisplayRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityItemDisplay.class, new ItemDisplayEntityRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityTextDisplay.class, new TextDisplayRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityInteraction.class, new InvisibleRenderer());
		RenderingRegistry.registerEntityRenderingHandler(EntityMannequin.class, new MannequinRenderer());

		RenderingRegistry.registerEntityRenderingHandler(EntityFallingDripstone.class, new FallingDripstoneRenderer());

		if (ConfigFunctions.enablePlayerSkinOverlay) {
			TextureManager texManager = Minecraft.getMinecraft().renderEngine;
			File skinFolder = new File(Minecraft.getMinecraft().fileAssets, "skins");
			MinecraftSessionService sessionService = Minecraft.getMinecraft().func_152347_ac(); // getSessionService
			Minecraft.getMinecraft().field_152350_aA/*skinManager*/ = new NewSkinManager(Minecraft.getMinecraft().func_152342_ad()/*getSkinManager*/, texManager, skinFolder, sessionService);

			RenderManager.instance.entityRenderMap.put(EntityPlayer.class, new NewRenderPlayer());
		}
	}

	@Override
	public boolean isClientHolding(Block block) {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (player == null) {
			return false;
		}
		ItemStack stack = player.getHeldItem();
		ItemStack offhand = OffhandAPI.getOffhandItem(player);
		return stack != null && Block.getBlockFromItem(stack.getItem()) == block || offhand != null && Block.getBlockFromItem(offhand.getItem()) == block;
	}

	@Override
	public void markHandActed(EntityPlayer player) {
		if (player == Minecraft.getMinecraft().thePlayer) {
			OffhandClient.setActed(true);
		}
	}
}
