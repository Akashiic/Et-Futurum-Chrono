package ganymedes01.etfuturum.mixinplugin;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;
import ganymedes01.etfuturum.Tags;
import ganymedes01.etfuturum.compat.CompatLwjgl3ify;
import ganymedes01.etfuturum.compat.backhand.BackhandShim;
import ganymedes01.etfuturum.compat.netherlicious.MigrationMode;
import ganymedes01.etfuturum.configuration.ConfigBase;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.configuration.configs.ConfigModCompat;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.configuration.configs.ConfigTweaks;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.launchwrapper.Launch;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static ganymedes01.etfuturum.lib.Reference.MOD_ID;

@IFMLLoadingPlugin.Name("EtFuturumEarlyMixins")
@IFMLLoadingPlugin.MCVersion("1.7.10")
public class EtFuturumEarlyMixins implements IFMLLoadingPlugin, IEarlyMixinLoader {

	public static final MixinEnvironment.Side side = MixinEnvironment.getCurrentEnvironment().getSide();

	static {
		//Kunftig had the attack cooldown before this mod. Versions from then would weaken every attack a second time.
		System.setProperty("kunftig.combat.disable", "true");
	}

	public void initConfigs() {
		final String configDir = "config" + File.separator + MOD_ID;

//	  File from before Et Futurum Requiem (Not in a subdirectory)
		File olderFile = new File(Launch.minecraftHome, "config" + File.separator + "etfuturum.cfg");
//	  File from before Et Futurum Requiem 2.2.2
		File oldFile = new File(Launch.minecraftHome, configDir + File.separator + "etfuturum.cfg");

		oldFile.getParentFile().mkdirs();
		if (olderFile.exists()) {
			try {
				Files.copy(olderFile.toPath(), oldFile.toPath());
			} catch (Exception e) {
				e.printStackTrace();
			}
			olderFile.delete();
			Reference.launchConfigWarning = true;
		}

		if (oldFile.exists()) {
			Reference.launchConfigWarning = true;
		}

		ConfigBase.initializeConfigs();

//	  if(oldFile.exists()) {
//		  ConfigBase.loadBaseConfig(oldFile);
//	  }

		CompatLwjgl3ify.doLwjgl3ifyCompat();
	}

	/**
	 * Without loading a class, that would be too early.
	 */
	private static boolean isCraftBukkit() {
		return Launch.classLoader.getResource("org/bukkit/craftbukkit/v1_7_R4/CraftTravelAgent.class") != null;
	}

	private static boolean isAngelica() {
		return Launch.classLoader.getResource("com/gtnewhorizons/angelica/mixins/Mixins.class") != null;
	}

	@Override
	public String getMixinConfig() {
		return "mixins." + MOD_ID + ".early.json";
	}

	@Override
	public List<String> getMixins(Set<String> loadedCoreMods) {

		initConfigs();
		if (ConfigFunctions.enableModernCamera && ConfigFunctions.enableModernFirstPersonHand && ConfigFunctions.enableLowerSneaking) {
			//Kunftig had the camera and the hand before this mod. With both, the camera would be too low when sneaking.
			System.setProperty("kunftig.firstPerson.disable", "true");
		}

		List<String> mixins = new ArrayList<>();

		if (ConfigModCompat.netherliciousMigration == MigrationMode.CONVERT) {
			mixins.add("netherlicious.MixinItemStack");
			mixins.add("netherlicious.MixinTileEntity");
			mixins.add("netherlicious.MixinEntityList");
		}

		mixins.add("netherwood.MixinBlockStaticLiquid");
		mixins.add("structures.MapGenBaseAccessor");

		if (ConfigFunctions.enableNetherAdvancements) {
			mixins.add("advancements.MixinTileEntityBeacon");
		}
		if (ConfigFunctions.enableNetherAdvancements || ConfigFunctions.enableEndAdvancements || ConfigFunctions.enableModernAdvancements) {
			mixins.add("advancements.MixinStatisticsFile");
		}
		if (ConfigFunctions.enableModernAdvancements) {
			mixins.add("advancements.MixinEntityAIMate");
			mixins.add("advancements.MixinEntityFishHook");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("advancements.client.MixinGuiAchievement");
			}
		}

		if (ConfigMixins.endPortalFix) {
			mixins.add("endportal.MixinBlockEndPortal");
		}

		if (ConfigBlocksItems.enableNewBoats) {
			mixins.add("boatstat.MixinEntityPlayer");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("boatcamera.client.MixinEntity");
			}
		}

		if (ConfigBlocksItems.enableNewPaintings) {
			mixins.add("paintings.MixinEntityPainting");
			mixins.add("paintings.MixinItemHangingEntity");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("paintings.client.MixinItemHangingEntity");
				mixins.add("paintings.client.MixinRenderPainting");
			}
		}

		if (ConfigBlocksItems.enableNewCommandBlocks) {
			mixins.add("commandblock.MixinBlockCommandBlock");
			mixins.add("commandblock.MixinEntityMinecartCommandBlock");
			mixins.add("commandblock.MixinTileEntityCommandBlock");
		}

		if (ConfigMixins.flowerPotFixes) {
			mixins.add("flowerpotfix.MixinBlockFlowerPot");
		}

		if (ConfigMixins.fenceWallConnectFix) {
			mixins.add("fencewallconnect.MixinBlockWall");
			mixins.add("fencewallconnect.MixinBlockFence");
		}

		mixins.add("scoreboard.MixinServerScoreboard");

		if (ConfigMixins.stepHeightFix) {
			mixins.add("stepfix.MixinEntity");
		}

		if (ConfigMixins.enableSpectatorMode) {
			mixins.add("spectator.MixinGameType");
			mixins.add("spectator.MixinEntity");
			mixins.add("spectator.MixinWorld");
			mixins.add("spectator.MixinWorldServer");
			mixins.add("spectator.MixinEntityPlayer");
			mixins.add("spectator.MixinNetHandlerPlayServer");
			mixins.add("spectator.MixinInventoryPlayer");
			mixins.add("spectator.MixinContainerChest");
			mixins.add("spectator.MixinSlot");
			mixins.add("spectator.MixinCommandGameMode");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("spectator.client.MixinEntityRenderer");
				mixins.add("spectator.client.MixinEntityPlayer");
				mixins.add("spectator.client.MixinWorldRenderer");
			}
		}

		if (ConfigMixins.avoidDroppingItemsWhenClosing) {
			mixins.add("closedrops.MixinEntityPlayerMP");
		}

		if (ConfigExperiments.enableSculk || ConfigEntities.enableWardens) {
			mixins.add("vibrations.MixinEntity");
			mixins.add("vibrations.MixinEntityAIEatGrass");
			mixins.add("vibrations.MixinEntityDragon");
			mixins.add("vibrations.MixinEntityFireworkRocket");
			mixins.add("vibrations.MixinEntityHorse");
			mixins.add("vibrations.MixinEntityItemFrame");
			mixins.add("vibrations.MixinEntityLivingBase");
			mixins.add("vibrations.MixinEntityPlayer");
			mixins.add("vibrations.MixinEntitySnowman");
			mixins.add("vibrations.MixinEntityWitch");
			mixins.add("vibrations.MixinItemBucket");
			mixins.add("vibrations.MixinProjectile");
			mixins.add("vibrations.MixinVehicle");
		}

		mixins.add("effectmotion.MixinEntityLivingBase");

		if (ConfigMixins.enableElytra) {
			mixins.add("backlytra.MixinEntityPlayer");
			mixins.add("backlytra.MixinEntityLivingBase");
			mixins.add("backlytra.MixinNetHandlerPlayServer");
			mixins.add("backlytra.MixinEntityTrackerEntry");
			if (loadedCoreMods.stream().anyMatch(name -> name.contains("thaumcraft"))) {
				mixins.add("backlytra.thaumcraft.MixinEventHandlerEntity");
			}
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("backlytra.client.MixinAbstractClientPlayer");
				mixins.add("backlytra.client.MixinEntityPlayerSP");
				mixins.add("backlytra.client.MixinRenderPlayer");
				mixins.add("backlytra.client.MixinRenderBiped");
				mixins.add("backlytra.client.MixinModelBiped");
				mixins.add("backlytra.client.MixinEntityRenderer");
			}
		}

		if (ConfigMixins.enableDoWeatherCycle) {
			mixins.add("doweathercycle.MixinCommandHandler");
			mixins.add("doweathercycle.MixinWorldInfo");
		}

		if (ConfigMixins.enableRandomTickSpeed) {
			mixins.add("randomtickspeed.MixinWorldServer");
			mixins.add("randomtickspeed.MixinGameRules");
		}

		if ((ConfigWorld.endFlashes || ConfigWorld.modernEndAmbientColor || ConfigWorld.modernBlockLightTint)
				&& side == MixinEnvironment.Side.CLIENT) {
			mixins.add("endflashes.client.MixinEntityRenderer");
		}

		if (ConfigWorld.endFlashes && side == MixinEnvironment.Side.CLIENT) {
			mixins.add("endflashes.client.MixinRenderGlobal");
		}

		if (ConfigWorld.modernLightmapGamma && side == MixinEnvironment.Side.CLIENT) {
			mixins.add("modernlightmap.client.MixinEntityRenderer");
		}

		if ((ConfigWorld.modernBlockLightTint || ConfigWorld.modernNightVision)
				&& side == MixinEnvironment.Side.CLIENT) {
			mixins.add("modernblocklight.client.MixinEntityRenderer");
		}

		if (ConfigMixins.creativeFlightSpeedModifier > 1 || ConfigTweaks.creativeFlightVerticalModifier > 1) {
			mixins.add("flyspeed.MixinEntityPlayer");
		}

		if (ConfigMixins.bouncyBeds || ConfigBlocksItems.enableSlimeBlock || ConfigBlocksItems.enableShelfMushroom) {
			mixins.add("bounce.MixinEntity");
		}

		if (ConfigFunctions.enableModernItemUse) {
			mixins.add("blockuse.MixinItem");
			mixins.add("blockuse.MixinBlockCake");
			mixins.add("blockuse.MixinBlockFlowerPot");
			mixins.add("blockuse.MixinBlockNote");
			mixins.add("blockuse.MixinBlockTNT");
			mixins.add("blockuse.MixinFireItems");
			if (ConfigBlocksItems.enableNewBoats && ConfigBlocksItems.replaceOldBoats) {
				mixins.add("blockuse.MixinItemBoat");
			}
		}

		if (ConfigFunctions.enableModernFire) {
			mixins.add("fire.MixinBlockFire");
			mixins.add("fire.MixinBlockStaticLiquid");
		}

		if (ConfigFunctions.enableModernEntityReach) {
			mixins.add("reach.MixinNetHandlerPlayServer");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("reach.client.MixinEntityRenderer");
			}
		}

		if (ConfigFunctions.enableModernPickBlock) {
			mixins.add("pickblock.MixinBlock");
			mixins.add("pickblock.MixinEntity");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("pickblock.client.MixinForgeHooks");
			}
		}

		if (ConfigFunctions.enableModernItemFrames) {
			mixins.add("itemframes.MixinBlockRedstoneComparator");
			mixins.add("itemframes.MixinEntityItemFrame");
			mixins.add("itemframes.MixinItemHangingEntity");
			mixins.add("itemframes.MixinMapData");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("itemframes.client.MixinRenderItemFrame");
			}
		}

		if (ConfigFunctions.enableModernToolUse) {
			mixins.add("tooluse.MixinBlockDragonEgg");
			mixins.add("tooluse.MixinItemEnderPearl");
			mixins.add("tooluse.MixinBlockRedstoneOre");
		}

		if (ConfigFunctions.enableModernBlockProperties) {
			mixins.add("blockuse.MixinBlockOre");
			mixins.add("suffocation.MixinEntity");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("suffocation.client.MixinEntityPlayerSP");
				mixins.add("suffocation.client.MixinItemRenderer");
			}
		}

		if (ConfigFunctions.enableModernCauldrons) {
			mixins.add("cauldrons.MixinBlockCauldron");
			mixins.add("cauldrons.MixinWorldServer");
		}

		if (ConfigFunctions.enableModernTooltips && side == MixinEnvironment.Side.CLIENT) {
			mixins.add("tooltips.client.MixinItemEnchantedBook");
			mixins.add("tooltips.client.MixinItemPotion");
			mixins.add("tooltips.client.MixinItemStack");
		}

		if (ConfigFunctions.enableModernArmor) {
			mixins.add("modernarmor.MixinArmorProperties");
			if (isCraftBukkit()) {
				mixins.add("modernarmor.MixinArmorPropertiesWithBukkit");
				mixins.add("modernarmor.MixinEntityLivingBaseWithBukkit");
			}
			mixins.add("modernarmor.MixinEnchantmentHelper");
			mixins.add("modernarmor.MixinEntityLivingBase");
		}

		if (ConfigFunctions.enableModernKnockback) {
			mixins.add("knockback.MixinEntityArrow");
			mixins.add("knockback.MixinEntityLivingBase");
			mixins.add("knockback.MixinEntityMob");
			mixins.add("knockback.MixinEntityPlayer");
		}

		if (ConfigFunctions.enableModernExplosions) {
			mixins.add("explosions.MixinExplosion");
			mixins.add("explosions.MixinTntHeight");
			mixins.add("explosions.MixinTntMinecartHeight");
			mixins.add("explosions.MixinEntityLargeFireball");
			mixins.add("explosions.MixinEntitySmallFireball");
			mixins.add("explosions.MixinEntityLivingBase");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("explosions.client.MixinExplosion");
			}
		}

		if (ConfigFunctions.enableModernFishing) {
			mixins.add("fishing.MixinEntityFishHook");
		}

		if (ConfigFunctions.enableModernBeacons) {
			mixins.add("beacon.MixinTileEntityBeacon");
		}

		if (ConfigFunctions.enableModernFurnaces) {
			mixins.add("furnaces.MixinTileEntityFurnace");
			mixins.add("furnaces.MixinSlotFurnace");
			mixins.add("furnaces.MixinContainerFurnace");
			mixins.add("furnaces.MixinBlockFurnace");
		}

		if (ConfigFunctions.enableModernChests) {
			mixins.add("chests.MixinBlockChest");
			mixins.add("chests.MixinBlockEnderChest");
		}

		if (ConfigFunctions.enableModernHoppers) {
			mixins.add("hoppers.MixinTileEntityHopper");
			mixins.add("hoppers.MixinEntityMinecartHopper");
		}

		if (ConfigFunctions.enableModernFalls) {
			mixins.add("falls.MixinEntityLivingBase");
			mixins.add("falls.MixinBlockFarmland");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("falls.client.MixinWorldClient");
			}
		}

		if (ConfigFunctions.enableModernEntityPhysics) {
			mixins.add("entityphysics.MixinEntity");
			mixins.add("entityphysics.MixinEntityLivingBase");
			mixins.add("entityphysics.MixinEntityThrowable");
			mixins.add("entityphysics.MixinEntityPlayerMP");
			mixins.add("entityphysics.MixinNetHandlerPlayServer");
			mixins.add("entityphysics.MixinEntityArrow");
			mixins.add("entityphysics.MixinEntityFireball");
			mixins.add("entityphysics.MixinEntityFireworkRocket");
			mixins.add("entityphysics.MixinItemFirework");
			mixins.add("entityphysics.MixinEntityXPOrb");
			mixins.add("entityphysics.MixinEntityItem");
			mixins.add("entityphysics.MixinEntityTNTPrimed");
			mixins.add("entityphysics.MixinEntityMinecart");
			mixins.add("entityphysics.MixinEntityMinecartFurnace");
			mixins.add("entityphysics.MixinBlockSoulSand");
		}

		if (ConfigFunctions.enableModernDispensers) {
			mixins.add("dispensers.MixinBehaviorProjectileDispense");
			mixins.add("dispensers.MixinFireChargeDispense");
		}

		if (ConfigFunctions.enableBookGenerations) {
			mixins.add("bookcopies.MixinRecipeBookCloning");
		}

		if (ConfigFunctions.enableModernSleeping) {
			mixins.add("sleeping.MixinEntityPlayer");
		}

		if (ConfigFunctions.modernExperienceLevels) {
			mixins.add("experience.MixinEntityPlayer");
		}

		if (ConfigFunctions.enableModernPlantDrops) {
			mixins.add("plants.MixinBlockCrops_Drops");
		}

		if (ConfigFunctions.enableModernPlants) {
			mixins.add("plants.MixinBlockBush");
			mixins.add("plants.MixinBlockCactus");
			mixins.add("plants.MixinBlockCocoa");
			mixins.add("plants.MixinBlockCrops");
			mixins.add("plants.MixinBlockGrass");
			mixins.add("plants.MixinBlockLeaves");
			mixins.add("plants.MixinBlockMushroom");
			mixins.add("plants.MixinBlockSapling");
			mixins.add("plants.MixinBlockStem");
			mixins.add("plants.MixinBlocksWithGrass");
			mixins.add("plants.MixinItemSeeds");
			mixins.add("plants.MixinWorldGenBigMushroom");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("plants.client.MixinBlockStem");
			}
		}

		if (ConfigFunctions.enableModernJukebox) {
			mixins.add("jukebox.MixinBlockJukebox");
			mixins.add("jukebox.MixinContainerChest");
			mixins.add("jukebox.MixinTileEntityHopper");
			mixins.add("jukebox.MixinTileEntityJukebox");
		}

		if (ConfigFunctions.enableModernRedstone) {
			mixins.add("redstone.MixinBlock");
			mixins.add("redstone.MixinBlockCake");
			mixins.add("redstone.MixinBlockDoor");
			mixins.add("redstone.MixinBlockRedstoneComparator");
			mixins.add("redstone.MixinBlockRedstoneWire");
			mixins.add("redstone.MixinBlockRedstoneTorch");
			mixins.add("redstone.MixinWorld");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("redstone.client.MixinRenderBlocks");
			}
		}

		if (ConfigFunctions.enableModernBlockPlacement) {
			mixins.add("placement.MixinBlock");
			mixins.add("placement.MixinBlockBasePressurePlate");
			mixins.add("placement.MixinBlockDeadBush");
			mixins.add("placement.MixinBlockDoublePlant");
			mixins.add("placement.MixinBlockDynamicLiquid");
			mixins.add("placement.MixinBlockFence");
			mixins.add("placement.MixinBlockFenceGate");
			mixins.add("placement.MixinBlockFlowerPot");
			mixins.add("placement.MixinBlockLilyPad");
			mixins.add("placement.MixinBlockPane");
			mixins.add("placement.MixinBlockPumpkin");
			mixins.add("placement.MixinBlockRailBase");
			mixins.add("placement.MixinBlockRedstoneDiode");
			mixins.add("placement.MixinBlockRedstoneWire");
			mixins.add("placement.MixinBlockSnow");
			mixins.add("placement.MixinBlockVine");
			mixins.add("placement.MixinBlockWall");
			mixins.add("placement.MixinBlocksOnWalls");
			mixins.add("placement.MixinBlocksFacingPlayers");
			mixins.add("placement.MixinBlockTripWire");
			mixins.add("placement.MixinBlockTripWireHook");
			mixins.add("placement.MixinItemBed");
			mixins.add("placement.MixinItemBlock");
			mixins.add("placement.MixinItemDoor");
			mixins.add("placement.MixinItemLilyPad");
			mixins.add("placement.MixinItemRedstone");
			mixins.add("placement.MixinItemReed");
			mixins.add("placement.MixinItemSign");
			mixins.add("placement.MixinItemSkull");
			mixins.add("placement.MixinRail");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("placement.client.MixinBlockTripWire");
				mixins.add("placement.client.MixinRenderBlocks");
			}
		}

		if (ConfigFunctions.enableModernBlockShapes) {
			mixins.add("blockshapes.MixinBlock");
			mixins.add("blockshapes.MixinBlocksWithCollision");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("blockshapes.client.MixinRenderGlobal");
				mixins.add("blockshapes.client.MixinRenderBlocks");
			}
		}

		if (ConfigMixins.bouncyBeds) {
			mixins.add("bouncybeds.MixinBlockBed");
		}

		if (ConfigMixins.newHurtSounds) {
			mixins.add("sounds.MixinEntityPlayer");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("sounds.client.MixinEntityClientPlayerMP");
			}
		}

		if (ConfigMixins.newMobSounds) {
			mixins.add("sounds.MixinEntitySnowman");
			mixins.add("sounds.MixinEntitySkeleton");
			mixins.add("sounds.MixinEntitySquid");
			mixins.add("sounds.MixinEntityWitch");
		}

		if (ConfigEntities.enableCats) {
			mixins.add("cats.MixinEntityOcelot");
		}

		if (ConfigEntities.enableInteractionEntities) {
			mixins.add("interactions.MixinNetHandlerPlayServer");
		}

		if (ConfigEntities.enableBabySquids) {
			mixins.add("babysquids.MixinEntitySquid");
		}

		if (ConfigEntities.enableSquidInk) {
			mixins.add("squidink.MixinEntitySquid");
		}

		if ((ConfigEntities.enableSquidInk || ConfigEntities.enableModernAnimals) && side == MixinEnvironment.Side.CLIENT) {
			mixins.add("squidink.client.MixinEntitySquid");
		}

		if (ConfigEntities.enableModernZombifiedPiglins) {
			mixins.add("zombifiedpiglins.MixinEntityPigZombie");
			mixins.add("zombifiedpiglins.MixinBlockPortal");
		}

		mixins.add("mobsizes.MixinEntityLivingBase");
		if (ConfigEntities.enableModernMobSizes) {
			mixins.add("mobsizes.MixinEntityHorse");
		}
		mixins.add("doorpaths.MixinPathFinder");

		if (ConfigEntities.enableModernSight) {
			mixins.add("mobsight.MixinEntityLivingBase");
		}

		if (ConfigEntities.enableModernDismounting) {
			mixins.add(isCraftBukkit() ? "dismounting.MixinEntity_CraftBukkit" : "dismounting.MixinEntity");
			mixins.add("dismounting.MixinEntityLivingBase");
		}

		if (ConfigEntities.enableModernMobEquipment) {
			mixins.add("mobequipment.MixinEntityLiving");
		}

		if (ConfigEntities.enableModernTagsAndEggs) {
			mixins.add("tagsandeggs.MixinEggInteraction");
			mixins.add("tagsandeggs.MixinEntityLiving");
		}

		if (ConfigEntities.enableModernPushing) {
			mixins.add("pushing.MixinEntity");
			mixins.add("pushing.MixinEntityLivingBase");
		}

		if (ConfigEntities.enableModernMobTasks) {
			mixins.add("mobtasks.EntityAISitAccessor");
			mixins.add("mobtasks.MixinEntityAIArrowAttack");
			mixins.add("mobtasks.MixinEntityAIFleeSun");
			mixins.add("mobtasks.MixinEntityAILeapAtTarget");
			mixins.add("mobtasks.MixinEntityAIRestrictSun");
			mixins.add("mobtasks.MixinEntityAIRunAroundLikeCrazy");
			mixins.add("mobtasks.MixinEntityGiantZombie");
			mixins.add("mobtasks.MixinOwnerTargetTasks");
		}

		if (ConfigEntities.enableModernTargeting) {
			mixins.add("targeting.MixinEntityAIAvoidEntity");
			mixins.add("targeting.MixinEntityAIHurtByTarget");
			mixins.add("targeting.MixinEntityAINearestAttackableTarget");
			mixins.add("targeting.MixinEntityLiving");
		}

		if (ConfigEntities.enableModernMeleeAttacks) {
			mixins.add("melee.MixinEntityAIAttackOnCollide");
		}

		if (ConfigEntities.enableModernLocalDifficulty) {
			mixins.add("localdifficulty.MixinWorld");
		}

		if (ConfigEntities.enableModernZombies) {
			mixins.add("zombies.MixinEntityZombie");
		}

		if (ConfigEntities.enableModernCreepers) {
			mixins.add("creepers.MixinEntityCreeper");
		}

		if (ConfigEntities.enableModernSpiders) {
			mixins.add("spiders.MixinEntitySpider");
		}

		if (ConfigEntities.enableModernSilverfish) {
			mixins.add("silverfish.MixinEntitySilverfish");
		}

		if (ConfigEntities.enableModernWitches) {
			mixins.add("witches.MixinEntityWitch");
		}

		if (ConfigEntities.enableModernIronGolems) {
			mixins.add("irongolems.MixinEntityIronGolem");
		}

		if (ConfigEntities.enableModernWolves) {
			mixins.add("wolves.MixinEntityWolf");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("wolves.client.MixinEntityWolf");
			}
		}

		if (ConfigEntities.enableModernAnimals) {
			mixins.add("animals.MixinEntityAIFollowOwner");
			mixins.add("animals.MixinEntityAIPanic");
			mixins.add("animals.MixinEntityAgeable");
			mixins.add("animals.MixinEntityAITempt");
			mixins.add("animals.MixinEntityChicken");
			mixins.add("animals.MixinEntityCreature");
			mixins.add("animals.MixinEntityCow");
			mixins.add("animals.MixinEntityHorse");
			mixins.add("animals.MixinEntityMooshroom");
			mixins.add("animals.MixinEntityOcelot");
			mixins.add("animals.MixinEntityPig");
			mixins.add("animals.MixinEntitySheep");
			mixins.add("animals.MixinItemDye");
			mixins.add("animals.MixinEntitySquid");
		}

		if (ConfigEntities.enableModernSnowGolems) {
			mixins.add("snowgolems.MixinEntitySnowman");
		}

		if (ConfigEntities.enableModernBatSpawns) {
			mixins.add("bats.MixinEntityBat");
		}

		if (ConfigEntities.enableWaterAvoidingMobs) {
			mixins.add("wandering.MixinEntityAIWander");
			mixins.add("wandering.MixinRandomPositionGenerator");
		}

		if (ConfigEntities.enableModernLooting) {
			mixins.add("loot.MixinEntityLivingBase");
			mixins.add(isCraftBukkit() ? "loot.MixinEntityLivingBase_ExperienceWithBukkit" : "loot.MixinEntityLivingBase_Experience");
			mixins.add("loot.MixinLootingDrops");
			mixins.add("loot.MixinEntityChicken");
			mixins.add("loot.MixinEntitySpider");
			mixins.add("loot.MixinEntityHorse");
		}

		if (ConfigFunctions.enableModernUndeadArms) {
			mixins.add("undeadarms.MixinEntityMob");
		}

		if (ConfigEntities.enableModernSpawnGroups) {
			mixins.add("modernspawns.MixinSpawnerAnimals");
		}

		if (ConfigBlocksItems.enableSweetBerryBushes) {
			mixins.add("berrybush.MixinEntity");
		}

		if (ConfigEntities.enableModernSpawners) {
			mixins.add("modernspawns.MixinMobSpawnerBaseLogic");
		}

		if (ConfigEntities.enableModernIdling) {
			mixins.add("idling.MixinEntityAIWander");
			mixins.add("idling.MixinEntityAIWatchClosest");
			mixins.add("idling.MixinEntityAILookIdle");
			mixins.add("idling.MixinEntityAIEatGrass");
			mixins.add("idling.MixinEntityAILookAtVillager");
		}

		if (ConfigEntities.enableModernWalking) {
			mixins.add("walking.MixinEntityLivingBase");
			mixins.add("walking.MixinPathFinder");
			mixins.add("walking.MixinPathNavigate");
			mixins.add("walking.MixinEntityMoveHelper");
		}

		if (ConfigEntities.enableModernSkeletonAI) {
			mixins.add("skeletons.MixinEntitySkeleton");
		}

		if (ConfigEntities.enableModernWitherSkeletons) {
			mixins.add("skeletons.MixinEntitySkeleton_WitherSize");
		}

		// Blocks with an id above 255 would change into other ones, no matter which mod makes endermen take them
		mixins.add("endermen.MixinEntityEnderman_CarriedBlock");
		if (ConfigEntities.enableModernEndermen) {
			mixins.add("endermen.MixinEntityEnderman_AI");
		}

		if (ConfigEntities.enableModernGhasts) {
			mixins.add("ghasts.MixinEntityGhast");
		}

		if (ConfigEntities.enableModernBlazes) {
			mixins.add("blazes.MixinEntityBlaze");
		}

		if (ConfigEntities.enableModernSlimes || ConfigEntities.enableModernMagmaCubes) {
			mixins.add("slimes.MixinEntitySlime");
		}

		if (ConfigEntities.enableModernMagmaCubes) {
			mixins.add("magmacubes.MixinEntityMagmaCube");
		}

		if (ConfigBlocksItems.enableCartographyTable) {
			mixins.add("cartography.MixinMapData");
			mixins.add("cartography.MixinItemMap");
		}

		mixins.add("containernames.MixinEntityMinecartContainer");

		if (ConfigFunctions.enableShiftClickIntoCraftingTable) {
			mixins.add("craftingtable.MixinContainerWorkbench");
		}

		if (ConfigFunctions.enableModernMapColors) {
			mixins.add("maps.MixinEntityPlayerMPColumns");
			mixins.add("maps.MixinItemMapColors");
			mixins.add("maps.MixinMapInfo");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("maps.client.MixinMapItemRendererLight");
				mixins.add("maps.client.MixinMapItemRendererInstance");
			}
		}

		if (ConfigBlocksItems.enableExplorationMaps) {
			mixins.add("maps.MixinEntityPlayerMP");
			mixins.add("maps.MixinItemEmptyMap");
			mixins.add("maps.MixinItemMapBase");
			mixins.add("maps.MixinMapData");
			mixins.add("maps.MixinRecipesMapCloning");
			mixins.add("maps.MixinRecipesMapExtending");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("maps.client.MixinItemMapBase");
				mixins.add("maps.client.MixinMapData");
				mixins.add("maps.client.MixinMapItemRenderer");
			}
		}

		if (ConfigEnchantsPotions.enableDepthStrider) {
			mixins.add("depthstrider.MixinEntityLivingBase");
		}

		if (ConfigEnchantsPotions.enableSoulSpeed) {
			mixins.add("soulspeed.MixinBlockSoulSand");
		}

		if (ConfigEnchantsPotions.enableBindingCurse) {
			mixins.add("curses.MixinSlot");
		}

		if (ConfigEnchantsPotions.enableBindingCurse || ConfigEnchantsPotions.enableVanishingCurse) {
			mixins.add("curses.MixinItemEnchantedBook");
		}

		if (ConfigEnchantsPotions.enableTrialEffects) {
			mixins.add("weaving.MixinEntity");
			mixins.add("weaving.MixinEntityCreeper");
		}

		if (ConfigEnchantsPotions.enableLuck && !ConfigFunctions.enableModernFishing) {
			mixins.add("luck.MixinEntityFishHook");
		}

		if (ConfigEnchantsPotions.enableTrialEffects || ConfigEnchantsPotions.enableTurtleMaster || ConfigEnchantsPotions.enableLuck || ConfigEnchantsPotions.modernBrewing) {
			mixins.add("modernpotions.MixinPotionHelper");
			mixins.add("modernpotions.MixinItemPotion");
		}

		mixins.add("potionids.MixinS1DPacketEntityEffect");
		mixins.add("potionids.MixinS1EPacketRemoveEntityEffect");

		if (ConfigEnchantsPotions.modernBrewing) {
			mixins.add("modernpotions.MixinEntityPotion");
		}

		if (ConfigFunctions.enableModernHunger) {
			mixins.add("hunger.MixinDamageSource");
			mixins.add("hunger.MixinEntityPlayer");
			mixins.add("hunger.MixinPotion");
			//AppleCore replaces that code, for mods that change how hunger works
			if (loadedCoreMods.stream().noneMatch(name -> name.contains("applecore"))) {
				mixins.add("hunger.MixinFoodStats");
			}
		}

		if (ConfigFunctions.enableModernFoodEffects) {
			mixins.add("foodeffects.MixinItemAppleGold");
			mixins.add("foodeffects.MixinItemFishFood");
		}

		if (ConfigEnchantsPotions.enableMending || ConfigEnchantsPotions.enableFrostWalker || ConfigEnchantsPotions.enableBindingCurse || ConfigEnchantsPotions.enableVanishingCurse) {
			mixins.add("enchantments.MixinWeightedRandomFishable");
		}

		if (ConfigEnchantsPotions.modernEnchantmentRules) {
			mixins.add("enchantments.MixinEnchantmentHelper");
			mixins.add("enchantments.MixinEnchantmentLootBonus");
			mixins.add("enchantments.MixinEnchantmentUntouching");
			mixins.add("enchantments.MixinEnumEnchantmentType");
			mixins.add("enchantments.MixinItemHoe");
			mixins.add("enchantments.MixinItemSword");
			mixins.add("enchantments.MixinItemTool");
		}

		if (ConfigEnchantsPotions.modernEffectColors) {
			mixins.add("effectparticles.MixinEntityLivingBase");
		}

		if (ConfigEnchantsPotions.modernEffectStacking) {
			mixins.add("effectstacking.MixinPotionEffect");
			mixins.add("effectstacking.PotionEffectAccessor");
			mixins.add("effectstacking.MixinEntityLivingBase");
			mixins.add("effectstacking.EntityLivingBaseAccessor");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("effectstacking.client.MixinNetHandlerPlayClient");
			}
		}

		if (ConfigFunctions.enableModernAirSupply) {
			mixins.add("airsupply.MixinEntityLivingBase");
		}

		if (ConfigEntities.enableModernMobSwimming) {
			mixins.add("mobswimming.MixinEntityLivingBase");
			mixins.add("mobswimming.PathNavigateAccessor");
		}
		if (ConfigEntities.enableModernSpawnLists) {
			mixins.add("spawnground.MixinEntityAnimal");
		}

		mixins.add("headturn.MixinEntityBodyHelper");
		mixins.add("headturn.MixinEntityLookHelper");

		if (ConfigEntities.enableModernDespawning) {
			mixins.add("despawning.MixinEntityLiving");
		}

		if (ConfigEntities.enableModernImmunities) {
			mixins.add("immunities.MixinEntityLivingBase");
		}

		if (ConfigEntities.modernRidingHeights) {
			mixins.add("ridingheights.MixinEntity");
			mixins.add("ridingheights.MixinEntityChicken");
			mixins.add("ridingheights.MixinEntityHorse");
		}

		if (ConfigSounds.mobInteractionSounds) {
			mixins.add("sounds.MixinEntityAnimal");
			mixins.add("sounds.MixinEntityHorse");
			mixins.add("sounds.MixinEntityOcelot");
		}

		if (ConfigSounds.armorEquip) {
			mixins.add("sounds.MixinEntityLivingBase");
		}

		if (ConfigSounds.leashSounds) {
			mixins.add("sounds.MixinEntityLiving");
		}

		if (ConfigSounds.noteBlockNotes) {
			mixins.add("sounds.MixinTileEntityNote");
		}

		if (ConfigSounds.interfaceSounds) {
			mixins.add("sounds.MixinItemEmptyMap");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("sounds.client.MixinGuiAchievement");
			}
		}

		if (ConfigMixins.floorCeilingButtons) {
			mixins.add("floorceilbutton.MixinBlockButton");
		}

		if (ConfigMixins.newEnderEyeSounds) {
			mixins.add("sounds.MixinItemEnderEye");
			mixins.add("sounds.MixinEntityEnderEye");
		}

		if (ConfigMixins.newEnchantingSounds) {
			mixins.add("sounds.MixinContainerEnchantment");
		}

		if (ConfigMixins.newFishingRodSounds) {
			mixins.add("sounds.MixinItemFishingRod");
		}

		if (ConfigMixins.newBeaconSounds) {
			mixins.add("sounds.MixinTileEntityBeacon");
		}

		if (ConfigMixins.hoeTilling) {
			mixins.add("sounds.MixinItemHoe");
		}

		if (ConfigMixins.enableObservers) {
			mixins.add("observer.MixinWorld");
			mixins.add("observer.MixinWorldServer");
			mixins.add("observer.MixinChunk");
		}

		if (ConfigMixins.arrowFallingFix) {
			mixins.add("fallingarrowfix.MixinEntityArrow");
		}

		if (ConfigMixins.blockHopperInteraction) {
			mixins.add("blockinventories.MixinTileEntityHopper");
		}

		if (ConfigMixins.collidedThrowableFix) {
			mixins.add("projectilecollidefix.MixinEntityThrowable");
		}

		if (ConfigMixins.postTreeGenEvent && ConfigEntities.enableBees) {
			mixins.add("posttreegen.MixinWorldGenAbstractTree");
		}

		if (ConfigMixins.ladderTrapdoors) {
			mixins.add("laddertrapdoors.MixinBlockLadder");
			mixins.add("laddertrapdoors.MixinBlockTrapdoor");
		}

		if (ConfigMixins.betterPistons) {
			mixins.add("backinslime.MixinBlockPistonBase");
			mixins.add("backinslime.MixinTileEntityPiston");
		}

		if (ConfigMixins.soulFire) {
			mixins.add("soulfire.MixinBlockFire");
			if(loadedCoreMods.stream().anyMatch(name -> name.contains("rple"))) { //RPLE compat
				mixins.add("soulfire.MixinBlockFireRPLE");
			}
			mixins.add("soulfire.MixinEntity");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("soulfire.MixinRenderBlocks");
			}
		}

		if (ConfigMixins.hideSingleLevelEnchants) {
			mixins.add("singlelevel.MixinEnchantment");
		}

		mixins.add("stats.MixinEntityItem");
		mixins.add("stats.MixinStatisticsFile");
		mixins.add("stats.MixinStatList");

		if (ConfigMixins.fireproofItems) {
			mixins.add("uninflammableitem.MixinEntityItem");
		}

        if (ConfigMixins.enableJumpClimbing)
        {
            mixins.add("isLadderFix.MixinEntityLivingBase");
        }

		if (ConfigMixins.adjustedLiquidPhysics && !ConfigFunctions.enableModernEntityPhysics) {
			mixins.add("liquidphysics.MixinEntity");
			mixins.add("liquidphysics.MixinWorld");
			mixins.add("liquidphysics.MixinBlockLiquid");
		}

		if (ConfigMixins.liquidItemFloat && !ConfigFunctions.enableModernEntityPhysics) {
			mixins.add("liquidphysics.MixinEntityItem");
		}

		if (ConfigMixins.riddenHorsesInWater) {
			mixins.add("horsewater.MixinEntityHorse");
		}

		if (false) { //Does not work for some reason, investigate in 2.6.1
			mixins.add("darkspawns.MixinEntityMob");
		}

		if (ConfigBlocksItems.enableShield || ConfigBlocksItems.enableBundles) {
			mixins.add("itemuse.MixinEntityPlayer");
		}

		if (ConfigMechanics.enableModernPortals) {
			mixins.add("portal.MixinBlockPortal");
			mixins.add("portal.MixinEntity");
			mixins.add("portal.MixinEntityPlayerMP");
			mixins.add(isCraftBukkit() ? "portal.MixinTeleporter_CraftBukkit" : "portal.MixinTeleporter");
		}

		if (ConfigFunctions.enableModernGameRules) {
			mixins.add("gamerules.MixinBlockDynamicLiquid");
			mixins.add("gamerules.MixinBlockPortal");
			mixins.add("gamerules.MixinBlockTNT");
			mixins.add("gamerules.MixinBlockVine");
			mixins.add("gamerules.MixinCommandBase");
			mixins.add("gamerules.MixinEntityLivingBase");
			mixins.add("gamerules.MixinEntityPlayerMP");
			mixins.add("gamerules.MixinExplosion");
			mixins.add("gamerules.MixinMobSpawnerBaseLogic");
			mixins.add("gamerules.MixinWorldServer");
		}

		if (ConfigFunctions.enableModernCommands) {
			mixins.add("commands.MixinCommandBase");
		}

		if (ConfigFunctions.arePlayerPosesEnabled()) {
			mixins.add("pose.MixinEntityPlayer");
			mixins.add("pose.MixinEntity");
			if (ConfigFunctions.enableSwimming) {
				mixins.add("pose.MixinEntityLivingBase");
			}
		}

		if (ConfigFunctions.enableModernStepHeight) {
			mixins.add("playermovement.MixinEntity");
			mixins.add("playermovement.MixinEntityPlayer");
		}

		if (ConfigFunctions.enableModernItemProperties) {
			mixins.add("itemrarity.MixinItemStack");
		}

		if (ConfigFunctions.enableLangReplacements) {
			mixins.add("spawneggs.MixinItemMonsterPlacer_Name");
			mixins.add("modernpotions.MixinItemPotion_Name");
			mixins.add("goldenapple.MixinItemAppleGold");
		}

		if (ConfigFunctions.enableItemCooldowns) {
			mixins.add("itemcooldown.MixinItemEnderPearl");
		}

		if (ConfigFunctions.enableArmorSwap) {
			mixins.add("armorswap.MixinItemArmor");
		}

		if (ConfigFunctions.enableModernLeads) {
			mixins.add("leads.MixinEntityLiving");
			mixins.add("leads.MixinEntityCreature");
			mixins.add("leads.MixinEntityTrackerEntry");
			mixins.add("leads.MixinItemLead");
		}

		mixins.add("books.MixinItemWritableBook");
		if (isCraftBukkit()) {
			mixins.add("books.MixinCraftMetaBook");
		}

		if (ConfigFunctions.enableModernSigns) {
			mixins.add("signs.MixinTileEntitySign");
			mixins.add("signs.MixinBlockSign");
		}

		if (ConfigBlocksItems.enableBundles) {
			mixins.add("bundles.MixinContainer");
		}

		if (ConfigMixins.lostTargetFix) {
			mixins.add("losttarget.MixinEntityAIAttackOnCollide");
		}

		if (ConfigMixins.newConnectionFix) {
			mixins.add("earlyconnection.MixinNetworkSystem");
		}

		mixins.add("glowing.PotionAccessor");
		if (ConfigBlocksItems.enableSpectralArrows) {
			mixins.add("glowing.EntityFlagInvoker");
		}

		if (ConfigBlocksItems.enableHorseArmors) {
			mixins.add("horsearmor.MixinEntityHorse");
		}

		if (ConfigBlocksItems.enableMace || ConfigBlocksItems.enableSpears) {
			mixins.add("mace.MixinEnchantment");
		}

		if (ConfigBlocksItems.enableSpears) {
			mixins.add("spear.MixinEntityLivingBase");
			mixins.add("spear.MixinEntityZombie");
		}

		if (ConfigMechanics.enableModernStrength) {
			mixins.add("combat.MixinPotionAttackDamage");
		}

		if (ConfigMechanics.enableModernWeaponDamage) {
			mixins.add("combat.MixinEnchantmentDamage");
		}

		if (ConfigMechanics.enableModernDifficultyDamage) {
			mixins.add("difficulty.MixinEntityDamageSource");
			mixins.add("difficulty.MixinEntityPlayer");
		}

		if (ConfigMechanics.enableModernThorns) {
			mixins.add("combat.MixinEnchantmentThorns");
		}

		if (ConfigMechanics.enableSweepAttack) {
			mixins.add("combat.MixinEntityPlayer");
		}

		if (ConfigMechanics.enableAttackCooldown) {
			mixins.add("attackcooldown.MixinEntityPlayer");
			mixins.add("attackcooldown.MixinNetHandlerPlayServer");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("attackcooldown.client.MixinItemRenderer");
				mixins.add("attackcooldown.client.MixinMinecraft");
				mixins.add("attackcooldown.client.MixinPlayerControllerMP");
			}
		}

		if (ConfigMechanics.enableOffhand) {
			mixins.add("offhand.MixinContainer");
			mixins.add("offhand.MixinContainerPlayer");
			mixins.add("offhand.MixinEntityAIBeg");
			mixins.add("offhand.MixinEntityAITempt");
			mixins.add("offhand.MixinEntityFishHook");
			mixins.add("offhand.MixinEntityLivingBase");
			mixins.add("offhand.MixinEntityPlayer");
			if (ConfigMechanics.backhandCompat && BackhandShim.install()) {
				mixins.add("offhand.MixinEntityPlayer_Backhand");
			}
			mixins.add("offhand.MixinInventoryPlayer");
			mixins.add("offhand.MixinItemInWorldManager");
			mixins.add("offhand.MixinNetHandlerPlayServer");
			mixins.add("offhand.S2FPacketSetSlotAccessor");
			mixins.add("offhand.S30PacketWindowItemsAccessor");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("offhand.client.EntityPlayerAccessor");
				mixins.add("offhand.client.ItemRendererAccessor");
				mixins.add("offhand.client.MixinEntityOtherPlayerMP");
				mixins.add("offhand.client.MixinEntityPlayer");
				mixins.add("offhand.client.MixinEntityRenderer");
				mixins.add("offhand.client.MixinGuiContainer");
				mixins.add("offhand.client.MixinGuiContainerCreative");
				mixins.add("offhand.client.MixinGuiInventory");
				mixins.add("offhand.client.MixinItemRenderer");
				mixins.add("offhand.client.MixinMinecraft");
				mixins.add("offhand.client.MixinModelBiped");
				mixins.add("offhand.client.MixinNetHandlerPlayClient");
				mixins.add("offhand.client.MixinNetworkManager");
				mixins.add("offhand.client.MixinRenderBlocks");
				mixins.add("offhand.client.MixinRenderFish");
				mixins.add("offhand.client.MixinRenderPlayer");
			}
		} else {
			mixins.add("offhand.MixinInventoryPlayer_Disabled");
		}

		if (ConfigMechanics.enableVillagerJobs) {
			mixins.add("villagers.MixinEntityPlayerMP");
			mixins.add("villagers.MixinEntityVillager");
			mixins.add("villagers.MixinMerchantRecipe");
			if (ConfigMechanics.enableVillagerRoutine) {
				mixins.add("villagers.MixinVillage");
				mixins.add("villagers.MixinVillageSiege");
				if (side == MixinEnvironment.Side.CLIENT) {
					mixins.add("villagers.client.MixinEntityVillager");
				}
			}
		}

		if (ConfigMechanics.enableDragonPhases) {
			mixins.add("dragon.MixinEntityDragon");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("dragon.client.MixinModelDragon");
			}
		}
		if (ConfigMechanics.enableDragonFight) {
			mixins.add("dragon.MixinEntityDragon_Blocks");
			mixins.add("dragon.MixinEntityEnderCrystal");
		}
		if (ConfigMechanics.showCreditsOnce) {
			mixins.add("endportal.MixinEntityPlayerMP");
		}

		if (side == MixinEnvironment.Side.CLIENT) {
			mixins.add("moderngui.client.GuiTextFieldAccessor");
			mixins.add("books.client.MixinGuiScreenBook_NextPageButton");
			mixins.add("sounds.client.MixinMultiVersionDefaultResourcePack");

			if (ConfigMixins.dustUnderFallingBlocks) {
				mixins.add("blockfallingparticles.client.MixinBlockFalling");
			}

			if (ConfigMixins.adjustedAttenuation) {
				mixins.add("sounds.client.MixinSoundManager_Attenuation");
			}

			if (ConfigSounds.blockAmbience) {
				mixins.add("sounds.client.MixinBlock");
			}

			if (ConfigSounds.biomeMusic) {
				mixins.add("sounds.client.MixinMusicTicker");
				mixins.add("sounds.client.MixinGuiWinGame");
			}

			mixins.add("particlelimit.client.MixinEffectRenderer");

			if (ConfigMixins.boundedBlockBreakingParticles) {
				mixins.add("boundedparticles.client.MixinEffectRenderer");
				mixins.add("boundedparticles.client.MixinEntityDiggingFX");
			}

			if (ConfigMixins.furnaceCrackle) {
				mixins.add("sounds.client.MixinBlockFurnace");
			}

			if (ConfigBlocksItems.enableCrossbow) {
				mixins.add("crossbow.client.MixinModelBiped");
			}

			if (ConfigBlocksItems.enableTrident) {
				mixins.add("trident.client.MixinModelBiped");
				mixins.add("trident.client.MixinRenderPlayer");
			}

			mixins.add("itemoverlay.client.MixinRenderItem");

			if (ConfigFunctions.enableModernCamera) {
				mixins.add("camera.client.MixinEntityRenderer");
			}

			mixins.add("hand.client.MixinItemRenderer_Arm");
			if (ConfigFunctions.enableModernFirstPersonHand) {
				mixins.add("hand.client.MixinItemRenderer");
				mixins.add("hand.client.MixinPlayerControllerMP");
				mixins.add("hand.client.MixinRenderFish");
				mixins.add("hand.client.MixinRenderFish_Line");
			}

			if (ConfigBlocksItems.enableShield || ConfigBlocksItems.enableBundles) {
				mixins.add("itemuse.client.MixinItemRenderer");
			}

			if (ConfigFunctions.arePlayerPosesEnabled()) {
				mixins.add("pose.client.MixinEntityPlayerSP");
				mixins.add("pose.client.MixinEntityRenderer");
				mixins.add("pose.client.MixinRenderPlayer");
				mixins.add("pose.client.MixinModelBiped");
			}

			if (ConfigFunctions.enableModernSneakingLook) {
				mixins.add("sneakpose.client.MixinModelBiped");
				mixins.add("sneakpose.client.MixinRenderPlayer");
			}

			if (ConfigFunctions.enableModernUndeadArms) {
				mixins.add("undeadarms.client.MixinModelSkeleton");
				mixins.add("undeadarms.client.MixinModelZombie");
			}

			if (ConfigFunctions.enableModernDefaultSkins) {
				mixins.add("skins.client.MixinAbstractClientPlayer");
			}

			if (ConfigFunctions.enableModernHeldItemPose) {
				mixins.add("itempose.client.MixinRenderBiped");
				mixins.add("itempose.client.MixinRenderPlayer");
			}

			if (ConfigFunctions.enableModernPlayerTurning) {
				mixins.add("playermovement.client.MixinEntityLivingBase");
				mixins.add("playermovement.client.MixinEntityOtherPlayerMP");
			}

			if (ConfigFunctions.enableModernLeads) {
				mixins.add("leads.client.MixinRenderLiving");
			}

			if (ConfigFunctions.enableModernSigns) {
				mixins.add("signs.client.MixinTileEntitySignRenderer");
			}

			if (ConfigBlocksItems.enableShield) {
				mixins.add("shield.client.MixinModelBiped");
			}

			if (ConfigBlocksItems.enableBundles) {
				mixins.add("bundles.client.MixinGuiScreen");
				mixins.add("bundles.client.MixinGuiContainer");
				mixins.add("bundles.client.MixinEntityClientPlayerMP");
			}

			if (ConfigBlocksItems.enableSpyglass) {
				mixins.add("spyglass.client.MixinEntityRenderer");
				mixins.add("spyglass.client.MixinModelBiped");
			}

			if (ConfigBlocksItems.enableSpears) {
				mixins.add("spear.client.MixinMinecraft");
				mixins.add("spear.client.MixinEntityPlayer");
				mixins.add("spear.client.MixinEntityPlayerSP");
				mixins.add("spear.client.MixinItemRenderer");
				mixins.add("spear.client.MixinModelBiped");
				mixins.add("spear.client.MixinModelZombie");
			}

			if (ConfigBlocksItems.enableHorseArmors) {
				mixins.add("horsearmor.client.MixinEntityHorse");
			}

			if (ConfigBlocksItems.enableSmithingTable && ConfigBlocksItems.enableSmithingTemplates) {
				mixins.add("armortrims.client.MixinRendererLivingEntity");
				mixins.add("armortrims.client.MixinRenderItem");
			}

			if (ConfigEnchantsPotions.enableSwiftSneak) {
				mixins.add("swiftsneak.client.MixinMovementInputFromOptions");
			}

			if (ConfigEnchantsPotions.enableTrialEffects || ConfigEnchantsPotions.enableTurtleMaster || ConfigEnchantsPotions.enableLuck || ConfigEnchantsPotions.modernBrewing) {
				mixins.add("modernpotions.client.MixinItemPotion");
			}

			if (ConfigMixins.flowerPotFixes) {
				mixins.add("flowerpotfix.client.MixinRenderBlocks");
			}

			if (ConfigFunctions.enableFallingLeaves) {
				mixins.add("fallingleaves.client.MixinBlockLeaves");
			}

			if (ConfigFunctions.enableSavedHotbars || ConfigFunctions.enableModernGuis) {
				mixins.add("keys.client.MixinKeyBinding");
			}

			mixins.add("containernames.client.MixinNetHandlerPlayClient");

			if (ConfigFunctions.enableModernGuis) {
				mixins.add("modernoptions.client.MixinEntity");
				mixins.add("modernoptions.client.MixinEntityLightningBolt");
				mixins.add("modernoptions.client.MixinEntityClientPlayerMP");
				mixins.add("modernoptions.client.MixinEntityPlayerSP");
				mixins.add("modernoptions.client.MixinEntityRenderer");
				mixins.add("modernoptions.client.MixinGuiIngame");
				mixins.add("modernoptions.client.MixinGuiIngameForge");
				mixins.add("modernoptions.client.MixinGuiScreen");
				mixins.add("modernoptions.client.MixinKeyBinding");
				mixins.add("modernoptions.client.MixinMinecraft");
				mixins.add("modernoptions.client.MixinMinecraftServer");
				mixins.add("modernoptions.client.MixinRender");
				mixins.add("modernoptions.client.MixinRendererLivingEntity");
				mixins.add("modernoptions.client.MixinSoundManager");
				mixins.add("moderngui.client.MixinGuiButton");
				mixins.add("moderngui.client.MixinGuiSliders");
				mixins.add("moderngui.client.MixinGuiTextField");
				mixins.add("moderngui.client.MixinGuiChat");
				mixins.add("moderngui.client.MixinEntityRenderer_HiddenHud");
				mixins.add("moderngui.client.MixinGuiScreenBook");
				mixins.add("moderngui.client.MixinNetHandlerPlayClient");
				mixins.add("moderngui.client.MixinGuiScreen");
				mixins.add("moderngui.client.MixinGuiSlot");
				mixins.add("moderngui.client.MixinGuiScrollingList");
				mixins.add("moderngui.client.MixinGuiMainMenu");
				mixins.add("moderngui.client.MixinGuiIngameForge");
				if (ConfigFunctions.enableModernHud) {
					mixins.add("hud.client.MixinGuiIngameForge");
					mixins.add("hud.client.MixinGuiIngame");
				}
				mixins.add("moderngui.client.MixinGuiContainer_Highlight");
				mixins.add("moderngui.client.MixinGuiContainer_Effects");
				mixins.add("moderngui.client.MixinInventoryEffectRenderer");
				mixins.add("moderngui.client.MixinGuiInventory");
				mixins.add("moderngui.client.MixinGuiScreenHorseInventory");
				mixins.add("moderngui.client.MixinGuiContainerCreative");
				mixins.add("moderngui.client.MixinGuiAchievement");
				mixins.add("moderngui.client.MixinGuiRepair");
				mixins.add("moderngui.client.MixinGuiCrafting");
				mixins.add("moderngui.client.MixinCenteredTitle");
				mixins.add("moderngui.client.MixinGuiBeacon");
				mixins.add("moderngui.client.MixinGuiBeacon_Button");
				mixins.add("moderngui.client.MixinRenderItem_DurabilityBar");
				mixins.add("moderngui.client.MixinGuiIngameMenu");
				mixins.add("moderngui.client.GuiScreenButtonsAccessor");
				mixins.add("moderngui.client.GuiSelectWorldAccessor");
				mixins.add("moderngui.client.MixinGuiCreateWorld");
				mixins.add("moderngui.client.MixinGuiMultiplayer");
				mixins.add("moderngui.client.MixinServerListEntryNormal");
				mixins.add("moderngui.client.MixinServerListEntryNormal_Pinger");
				mixins.add("moderngui.client.MixinServerListEntryLanDetected");
				mixins.add("moderngui.client.MixinServerListEntryLanScan");
				mixins.add("moderngui.client.MixinGuiScreenAddServer");
				mixins.add("moderngui.client.MixinGuiScreenServerList");
				mixins.add("moderngui.client.MixinGuiYesNo");
				mixins.add("moderngui.client.MixinGuiConfirmOpenLink");
				mixins.add("moderngui.client.MixinGuiDisconnected");
				mixins.add("moderngui.client.MixinGuiConnecting");
				if (ConfigFunctions.enableModernCreativeTabs) {
					mixins.add("moderngui.client.MixinGuiContainerCreative_Tabs");
				}
				mixins.add("moderngui.client.MixinGuiOptions");
				mixins.add("moderngui.client.MixinGuiScreenOptionsSounds");
				mixins.add("moderngui.client.MixinGuiControls");
				mixins.add("moderngui.client.MixinKeyBinding_Categories");
				mixins.add("moderngui.client.MixinGameSettings_KeyNames");
				mixins.add("moderngui.client.MixinGuiKeyBindingList");
				mixins.add("moderngui.client.MixinGuiKeyBindingList_KeyEntry");
				mixins.add("moderngui.client.MixinGuiKeyBindingList_CategoryEntry");
				mixins.add("moderngui.client.GuiEditSignAccessor");
				mixins.add("moderngui.client.GuiChatAccessor");
				mixins.add("moderngui.client.MixinChatLine");
				mixins.add("moderngui.client.MixinGuiNewChat");
				mixins.add("moderngui.client.MixinIntegratedServer");
				mixins.add("moderngui.client.NetworkSystemAccessor");
				mixins.add("moderngui.client.WorldInfoAccessor");
				mixins.add("moderngui.client.MixinGuiGameOver");
				if (ConfigFunctions.enableRecipeBook) {
					mixins.add("recipebook.client.GuiContainerAccessor");
					mixins.add("recipebook.client.GuiScreenAccessor");
					mixins.add("recipebook.client.MixinGuiContainer");
					mixins.add("recipebook.client.MixinGuiScreen");
				}
			}

			if (ConfigFunctions.enableModernDyeColors) {
				mixins.add("dyecolors.client.MixinRenderSheep");
			}

			if (ConfigFunctions.enableNewTextures) {
				mixins.add("biomecolors.client.MixinBiomeGenBase_Colors");
				mixins.add("biomecolors.client.MixinBlockDoublePlant");
				mixins.add("biomecolors.client.MixinBlockReed");
				mixins.add("biomecolors.client.MixinBlockTallGrass");
				mixins.add("biomecolors.client.MixinBlockVine");
				mixins.add("biomecolors.client.MixinForgeHooksClient_Sky");
				if (!isAngelica()) { //It has an option for this
					mixins.add("biomecolors.client.MixinBlockGrass_Blend");
					mixins.add("biomecolors.client.MixinBlockLeaves_Blend");
					mixins.add("biomecolors.client.MixinBlockLiquid_Blend");
				}
				mixins.add("spawneggs.client.MixinItemMonsterPlacer");
				mixins.add("blockmodels.client.MixinItemLilyPad");
				mixins.add("blockmodels.client.MixinItemRenderer");
				mixins.add("blockmodels.client.MixinRenderBlocks");
				mixins.add("blockmodels.client.MixinRenderBlocks_Variants");
				mixins.add("blockmodels.client.MixinRenderHelper");
				mixins.add("blockmodels.client.MixinRenderBiped_Head");
				mixins.add("blockmodels.client.MixinRenderItem");
				mixins.add("blockmodels.client.MixinRenderPlayer_Head");
				mixins.add("moblayers.client.MixinGlowingEyes");
				mixins.add("moblayers.client.MixinModelBiped");
				mixins.add("moblayers.client.MixinModelBlaze");
				mixins.add("moblayers.client.MixinModelCreeper");
				mixins.add("moblayers.client.MixinModelSpider");
				mixins.add("moblayers.client.MixinModelWitch");
				mixins.add("moblayers.client.MixinModelWolf");
				mixins.add("moblayers.client.MixinRenderWither");
				mixins.add("moblayers.client.MixinRendererLivingEntity");
				mixins.add("moblayers.client.MixinRenderArrow");
				mixins.add("moblayers.client.MixinRenderEnderCrystal");
				mixins.add("moblayers.client.MixinRenderFireball");
				mixins.add("moblayers.client.MixinRenderSnowball");
				mixins.add("moblayers.client.MixinRenderXPOrb");
				mixins.add("moblayers.client.MixinRenderEnderman");
				mixins.add("moblayers.client.MixinRenderIronGolem");
				mixins.add("moblayers.client.MixinRenderSheep");
				mixins.add("moblayers.client.MixinRenderWolf");
				mixins.add("moblayers.client.MixinRenderBiped");
				mixins.add("moblayers.client.MixinRenderPlayer");
				mixins.add("moblayers.client.MixinRenderMinecart");
				mixins.add("moblayers.client.MixinRenderDragon");
				mixins.add("moblayers.client.MixinRender_Shadow");
				mixins.add("moblayers.client.RenderAccessor");
				mixins.add("dripparticles.client.MixinEntityDropParticleFX");
				mixins.add("font.client.MixinFontRenderer");
				mixins.add("glint.client.MixinItemPotion");
				mixins.add("glint.client.MixinItemRenderer");
				mixins.add("glint.client.MixinRenderItem");
				mixins.add("glint.client.MixinRendererLivingEntity");
				mixins.add("blocktextures.client.MixinBlockJukebox");
				mixins.add("blocktextures.client.MixinBlockQuartz");
				if (ConfigBlocksItems.enableNewCommandBlocks) {
					mixins.add("commandblock.client.MixinBlockCommandBlock");
				}
				if (ConfigFunctions.enableNewTexturesInMods) {
					mixins.add("oldtextures.client.MixinTextureAtlasSprite");
					mixins.add("oldtextures.client.MixinTextureMap");
				}
			}

			if (ConfigMixins.colorGrassBlockItemSides) {
				mixins.add("coloredgrassitem.client.MixinRenderBlocks");
			}

			if (ConfigMixins.worldSaveThumbnails) {
				mixins.add("worldthumbnail.client.MixinGuiSelectWorld");
				mixins.add("worldthumbnail.client.MixinGuiSelectWorldList");
			}

			if (ConfigMixins.modernLoadingScreen) {
				mixins.add("worldthumbnail.client.MixinLoadingScreenRenderer");
				mixins.add("worldthumbnail.client.MixinGuiDownloadTerrain");
				mixins.add("worldthumbnail.client.MixinMinecraft_LoadingBridge");
				mixins.add("worldthumbnail.client.MixinNetHandlerPlayClient_Loading");
				mixins.add("worldthumbnail.MixinMinecraftServer");
				mixins.add("worldthumbnail.MixinChunkProviderServer");
			}
		}

		mixins.add("moderngui.MixinNetHandlerPlayServer");

		if (ConfigMixins.thinPanes) {
			mixins.add("thinpanes.MixinBlockPane");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("thinpanes.MixinRenderBlocks");
			}
		}

		if (ConfigMixins.enablePlayersSleepingPecentageGamerule) {
			mixins.add("playerssleepingpercentage.MixinWorldServer");
		}

		if (ConfigExperiments.enableLightningRod || ConfigFunctions.enableModernLightning) {
			mixins.add("lightning.MixinWorldServer");
		}

		if (ConfigFunctions.enableModernLightning) {
			mixins.add(isCraftBukkit() ? "lightning.MixinEntity_CraftBukkit" : "lightning.MixinEntity");
		}

		if (ConfigFunctions.enableModernDeathMessages) {
			mixins.add("deathmessages.MixinDamageSource");
			mixins.add("deathmessages.MixinBlockBed");
			mixins.add("deathmessages.MixinCombatTracker");
			mixins.add("deathmessages.MixinEntityWitherSkull");
		}

		if (ConfigWorld.enableNewOverworldBiomes) {
			mixins.add("overworldbiomes.MixinBiomeGenBase");
			mixins.add("overworldbiomes.MixinEntitySlime");
			mixins.add("overworldbiomes.MixinEntityHorse");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("overworldbiomes.client.MixinWorld");
			}
		}

		if (ConfigEntities.enableCopperGolems) {
			mixins.add("coppergolems.MixinBlockPumpkin");
		}

		if (ConfigEntities.enableArmadillos) {
			mixins.add("armadillos.MixinEntitySpider");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("armadillos.client.MixinRenderWolf");
			}
		}

		if (ConfigEntities.enableFoxes) {
			mixins.add("foxes.MixinEntityLivingBase");
			if (!ConfigEntities.enableModernWolves) {
				mixins.add("foxes.MixinEntityWolf");
			}
		}

        if (ConfigEntities.enableModernWither) {
            mixins.add("wither.MixinBlockSkull_OnPlacingWitherSkull");
            mixins.add("wither.MixinEntityWither");
            mixins.add("wither.MixinEntityWitherSkull");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("wither.client.MixinRenderWither");
			}
        }

		if (side == MixinEnvironment.Side.CLIENT) {
			mixins.add("shaders.client.MixinIdMap");
		}

		return mixins;
	}

	@Override
	public String[] getASMTransformerClass() {
		return null;
	}

	@Override
	public String getModContainerClass() {
		return null;
	}

	@Override
	public String getSetupClass() {
		return null;
	}

	@Override
	public void injectData(Map<String, Object> data) {

	}

	@Override
	public String getAccessTransformerClass() {
		return null;
	}
}
