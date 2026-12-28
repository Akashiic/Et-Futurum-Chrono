package ganymedes01.etfuturum.configuration.configs;

import ganymedes01.etfuturum.configuration.ConfigBase;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ConfigEntities extends ConfigBase {

	public static String frogspawnMob;
	public static String turtleEggMob;
	public static String snifferEggMob;
	public static String driedGhastMob;
	public static boolean enableStray;
	public static boolean enableEndermite;
	public static boolean enableVillagerZombies;
    public static boolean enableModernWither;
	public static boolean enableVillagerTurnsIntoWitch;
	public static boolean enableHusk;
	public static boolean enableShulker;
	public static boolean enableBrownMooshroom;
	public static boolean enableBabyGrowthBoost;
	public static boolean enableRabbit;
	public static boolean enableDragonRespawn;
	public static boolean enableDragonFireball;
	public static boolean enableDragonFireballAttack;
	public static boolean enableNetherEndermen;
	public static boolean enableShearableSnowGolems;
	public static boolean enableBees;
	public static boolean enablePolarBears;
	public static boolean enablePandas;
	public static boolean enableGoats;
	public static boolean enableParrots;
	public static boolean enableCats;
	public static boolean enableLlamas;
	public static boolean enableCamels;
	public static boolean enableWanderingTraders;
	public static boolean enableSquidInk;
	public static boolean enableModernBats;
	public static boolean enableModernHorses;
	public static boolean enableModernBabies;
	public static boolean enableModernMobSizes;
	public static boolean enableModernZombies;
	public static boolean enableModernCreepers;
	public static boolean enableModernSpiders;
	public static boolean enableModernSilverfish;
	public static boolean enableModernSlimes;
	public static boolean enableModernWitches;
	public static boolean enableModernIronGolems;
	public static boolean enableModernWolves;
	public static boolean enableModernAnimals;
	public static boolean enableModernSnowGolems;
	public static boolean enableModernBatSpawns;
	public static boolean enableWaterAvoidingMobs;
	public static boolean enableModernIdling;
	public static boolean enableModernSpawnGroups;
	public static boolean enableModernSpawners;
	public static boolean enableModernWalking;
	public static boolean enableModernDismounting;
	public static boolean enableModernLooting;
	public static boolean enableModernMeleeAttacks;
	public static boolean enableModernMobEquipment;
	public static boolean enableModernSight;
	public static boolean enableModernPushing;
	public static boolean enableModernTagsAndEggs;
	public static boolean enableModernMobTasks;
	public static boolean enableModernTargeting;
	public static boolean enableModernSpawnLists;
	public static boolean enableModernLocalDifficulty;
	public static boolean enableModernVillagers;
	public static boolean enableFoxes;
	public static boolean enableTurtles;
	public static boolean enableFrogs;
	public static boolean enableFish;
	public static int maxFish;
	public static boolean enableGlowSquids;
	public static boolean enableBabySquids;
	public static boolean enableDisplayEntities;
	public static boolean enableDolphins;
	public static boolean enableInteractionEntities;
	public static boolean enableMannequins;
	public static boolean enableMarkers;
	public static boolean enableNautilus;
	public static boolean enableAxolotls;
	public static boolean enableAllays;
	public static boolean enableArmadillos;
	public static boolean enableCopperGolems;
	public static Set<String> copperGolemChests;
	public static boolean enableSniffers;
	public static boolean enableHappyGhasts;
	public static boolean enableCreakings;
	public static boolean enableStriders;
	public static int striderSpawnWeight;
	public static boolean enablePhantoms;
	public static boolean enableWardens;
	public static boolean enableWardenSummoning;
	public static boolean enableBreezes;
	public static boolean enableEvokers;
	public static boolean enableIllusioners;
	public static boolean enableBogged;
	public static boolean enableParched;
	public static boolean enableModernSkeletonAI;
	public static boolean enableModernWitherSkeletons;
	public static boolean enableModernEndermen;
	public static boolean endermenKeepBlocks;
	public static boolean enableModernGhasts;
	public static boolean enableModernBlazes;
	public static boolean enableModernMagmaCubes;
	public static boolean enableSkeletonHorseTraps;
	public static boolean enableZombieHorses;
	public static boolean modernRidingHeights;
	public static boolean enableModernImmunities;
	public static boolean enableModernDespawning;
	public static boolean enableModernMobSwimming;
	public static boolean enableDrowned;
	public static boolean enableFrostbites;
	public static boolean enableSulfurCubes;
	public static boolean enableGuardians;
	public static boolean enableHoglins;
	public static int hoglinSpawnWeight;
	public static int hoglinWastesSpawnWeight;
	public static boolean enablePiglins;
	public static int piglinSpawnWeight;
	public static boolean enableModernZombifiedPiglins;
	public static int piglinWastesSpawnWeight;
	public static int maxModdedNetherSpawns;
	public static String[] moddedNetherSpawnWeights;
	public static boolean enableZombifiedPiglinLook;
	public static boolean enableVindicators;
	public static boolean enablePillagers;
	public static boolean enablePatrols;
	public static boolean enableRavagers;
	/** If there is any mob that villagers have to run from. */
	public static boolean hasRaiders;
	/** Also if only the llamas of wandering traders exist. */
	public static boolean hasLlamas;
	public static boolean enableCowVariants;
	public static boolean enablePigVariants;
	public static boolean enableChickenVariants;
	public static boolean enableWolfVariants;
	public static boolean needsModernTextures;

	static final String catHostile = "hostile";
	static final String catNeutral = "neutral";
	static final String catPassive = "passive";
	static final String catPlayer = "player";
	static final String catMisc = "misc";

	public ConfigEntities(File file) {
		super(file);
		setCategoryComment(catHostile, "Hostile entities.");
		setCategoryComment(catNeutral, "Neutral entities.");
		setCategoryComment(catPassive, "Passive entities.");
		setCategoryComment(catPlayer, "These settings effect the player directly.");
		setCategoryComment(catMisc, "Entity settings that don't fit into any other category.");

		configCats.add(getCategory(catHostile));
		configCats.add(getCategory(catNeutral));
		configCats.add(getCategory(catPassive));
		configCats.add(getCategory(catMisc));
		configCats.add(getCategory(catPlayer));
	}

	@Override
	protected void syncConfigOptions() {
		enableHoglins = getBoolean("enableHoglins", catHostile, true, "Also enables zoglins, which hoglins turn into outside of the Nether. Hoglins attack players and drop porkchops and leather. They stay away from warped fungi, Nether portals and respawn anchors, and are bred with crimson fungus.");
		hoglinSpawnWeight = getInt("hoglinSpawnWeight", catHostile, 9, 0, 1000, "How often hoglins spawn in crimson forests, compared to the other monsters there. That is the one of this mod (see enableNewNether in world.cfg), and any other Nether biome that has \"crimson forest\" in its name. 0 = they don't spawn there.");
		hoglinWastesSpawnWeight = getInt("hoglinWastesSpawnWeight", catHostile, 3, 0, 1000, "How often hoglins spawn in the normal Nether if there are no crimson forests. For comparison, zombie pigmen have 100 and ghasts have 50. 0 = they don't spawn there, use that if the Nether is too dangerous with them.");
		enablePiglins = getBoolean("enablePiglins", catHostile, true, "Also enables piglin brutes, which only come from spawn eggs, spawners and commands. Piglins attack players who don't wear gold armor or who take their gold, give items for gold ingots, hunt hoglins and are afraid of soul fire. Outside of the Nether, they turn into zombie pigmen. They only fight with swords if crossbows are disabled.");
		piglinSpawnWeight = getInt("piglinSpawnWeight", catHostile, 5, 0, 1000, "How often piglins spawn in crimson forests, compared to the other monsters there. Which biomes those are is explained at hoglinSpawnWeight. 0 = they don't spawn there.");
		enableModernZombifiedPiglins = getBoolean("enableModernZombifiedPiglins", catHostile, true, "Zombie pigmen behave like the zombified piglins of newer versions. Only those near one that was hurt or sees its enemy get angry, not all of them within 32 blocks. They are slower, calm down after they have lost their enemy or when the player dies, walk through lava, some have a golden spear, and they have their own sounds and drops. Portals only create them while a player is within 128 blocks. See also the game rules universalAnger and forgiveDeadPlayers.\nModified Classes: net.minecraft.entity.monster.EntityPigZombie net.minecraft.block.BlockPortal");
		piglinWastesSpawnWeight = getInt("piglinWastesSpawnWeight", catHostile, 15, 0, 1000, "How often piglins spawn in the normal Nether. For comparison, zombie pigmen have 100 and ghasts have 50. 0 = they don't spawn there.");
		maxModdedNetherSpawns = getInt("maxModdedNetherSpawns", catHostile, 26, 0, 100, "How many percent of the spawns in each Nether biome can be mobs of other mods, if another mod like VitaGenesis generates the new Nether. Without a limit there would be almost nothing else in the forests. Those that a mod adds to the normal Nether spawn in all of its biomes. 0 = only the mobs of newer versions, 100 = no limit.");
		moddedNetherSpawnWeights = getStringList("moddedNetherSpawnWeights", catHostile, new String[0], "Changes how common mobs of other mods are among each other in the new Nether, see maxModdedNetherSpawns. One mob per line, with its name as in the command /summon or its class, for example Thaumcraft.Firebat=5. 0 = it doesn't spawn there.");
		enableZombifiedPiglinLook = getBoolean("enableZombifiedPiglinLook", catHostile, true, "Zombie pigmen look like the zombified piglins of newer versions. Only changes how they are drawn.");

		//passive
		enableRabbit = getBoolean("enableRabbits", catPassive, true, "The killer bunny only comes from commands and spawners, as an etfuturum.rabbit with the data {RabbitType:99}.");
		enableBrownMooshroom = getBoolean("enableBrownMooshroom", catPassive, true, "Brown mooshroom variant, the red mooshrooms turn into then when they are hit by lightning.");
		String variants = ", also for their babies. New ones look like the place where they spawn or like one of their parents, those that are already in a world stay normal. Animals of other mods don't change.";
		enableCowVariants = getBoolean("enableCowVariants", catPassive, true, "Warm, cold and normal cows with the models of newer versions" + variants);
		enablePigVariants = getBoolean("enablePigVariants", catPassive, true, "Warm, cold and normal pigs with the models of newer versions" + variants);
		enableChickenVariants = getBoolean("enableChickenVariants", catPassive, true, "Warm, cold and normal chickens with the models of newer versions" + variants + " Warm ones lay brown eggs and cold ones lay blue eggs, whose chicks look like them.");
		enableWolfVariants = getBoolean("enableWolfVariants", catNeutral, true, "Wolves have one of nine furs" + variants + " They also spawn on savanna plateaus, at the edges of jungles and in the forests of mesas.");
		enableFoxes = getBoolean("enableFoxes", catPassive, true, "");
		enableTurtles = getBoolean("enableTurtles", catPassive, true, "Also enables turtle scutes and turtle shells. They spawn on beaches, eat seagrass and lay turtle eggs, so those blocks have to be enabled as well for that.");
		enableFrogs = getBoolean("enableFrogs", catPassive, true, "Also enables tadpoles and the bucket of tadpole. Frogs spawn in swamps, lay frogspawn, and magma cubes drop a froglight when a frog eats them, so those blocks have to be enabled as well for that.");
		enableFish = getBoolean("enableFish", catPassive, true, "Cod that swim in oceans, salmon that swim in cold oceans and rivers, tropical fish that are more common in warm oceans, pufferfish that poison what comes near, and buckets to carry them.");
		enableGlowSquids = getBoolean("enableGlowSquids", catPassive, true, "Also enables the glow ink sac, which makes the text of hanging signs glow. They spawn in dark water below y = 30.");
		enableBabySquids = getBoolean("enableBabySquids", catPassive, true, "Some squids spawn as babies, and spawn eggs create them when they are used on squids.\nModified Classes: net.minecraft.entity.passive.EntitySquid");
		enableDolphins = getBoolean("enableDolphins", catNeutral, true, "Dolphins live in oceans that are not cold, and make players who swim near them faster.");
		enableNautilus = getBoolean("enableNautilus", catNeutral, true, "Nautiluses live in oceans, and half of the drowned there that have a trident ride on zombie nautiluses. Also enables their armor. They are tamed with pufferfish and let their rider keep their breath under water. With a saddle they can be steered, and dash with the jump key.");
		enableAxolotls = getBoolean("enableAxolotls", catPassive, true, "They spawn in underground water with clay below it, like in lush caves. They are bred with buckets of tropical fish, or with tropical fish if the fish of this mod are disabled.");
		enableAllays = getBoolean("enableAllays", catPassive, true, "They collect more of the item that a player gives them, bring it to that player or to a note block they have heard, and dance to records, which is when an amethyst shard duplicates them. Newer versions only have them in structures, so they don't spawn by themselves.");
		enableArmadillos = getBoolean("enableArmadillos", catPassive, true, "Also enables armadillo scutes and wolf armor. They live in savannas and mesas, roll up when they are scared, and scare spiders. Scutes fall off now and then, or are brushed off, for which enableSuspiciousBlocks in blocksitems.cfg has to be enabled as well.\nModified Classes: net.minecraft.entity.monster.EntitySpider net.minecraft.client.renderer.entity.RenderWolf");
		enableCopperGolems = getBoolean("enableCopperGolems", catPassive, true, "They bring items from copper chests to other chests, and oxidize to a statue unless they are waxed. A carved pumpkin on a block of copper builds one and turns the block into a copper chest, for which enableCopper in blocksitems.cfg has to be enabled. An axe turns a statue that is not oxidized back into a golem.\nModified Classes: net.minecraft.block.BlockPumpkin");
		copperGolemChests = new HashSet<>(Arrays.asList(getStringList("copperGolemChests", catPassive, new String[]{"IronChest:BlockIronChest"}, "Blocks with an inventory that copper golems also put items into (namespaced:id). Chests that are made like the normal ones don't need this.")));
		enableSniffers = getBoolean("enableSniffers", catPassive, true, "They hatch from sniffer eggs, and dig up torchflower seeds and pitcher pods.");
		enableHappyGhasts = getBoolean("enableHappyGhasts", catPassive, true, "Also enables the harnesses. They hatch from dried ghasts in water, and carry up to four players once they are grown up.");
		enableParrots = getBoolean("enableParrots", catPassive, true, "They live in jungles, are tamed with seeds, imitate monsters and sit on the shoulders of their owner. Parrots that sit on a player stay in the data of the player while this is off.");

		enableCats = getBoolean("enableCats", catPassive, true, "Cats appear in villages and witch huts, in eleven colours. They are tamed with fish, bring gifts to owners who sleep and scare creepers and phantoms. Wild ocelots start to trust who feeds them instead of turning into a cat. Cats that were tamed before stay as they are.\nModified Classes: net.minecraft.entity.passive.EntityOcelot");

		enableLlamas = getBoolean("enableLlamas", catNeutral, true, "They live in the hills and on savanna plateaus. Ride them until they are tamed, then they carry chests and wear carpets. The ones that are not on a lead follow the one that is. They spit at whoever hurts them, and wolves are afraid of them.");

		enableCamels = getBoolean("enableCamels", catPassive, true, "They live in deserts, and one appears in each desert village. With a saddle they carry two players out of reach of most monsters, walk over fences and dash instead of jumping. They are bred with cactus. Also enables camel husks, on which some husks of the desert ride, together with a parched if that is enabled.");

		enableWanderingTraders = getBoolean("enableWanderingTraders", catPassive, true, "Now and then they come to a player with two llamas, stay for two days, and trade things from far away. Use the gamerule doTraderSpawning to turn that off for a world.");

		enableStriders = getBoolean("enableStriders", catPassive, true, "Also enables the warped fungus on a stick. Striders walk on the lava of the Nether, and can be ridden with a saddle. They eat warped fungus, so enableWarpedBlocks in blocksitems.cfg has to be enabled as well for that.");
		striderSpawnWeight = getInt("striderSpawnWeight", catPassive, 60, 0, 1000, "How often striders spawn on the lava of Nether biomes, compared to other animals there. There are never more of them than of the animals in other dimensions. 0 = they don't spawn by themselves.");

		//neutral
		enableBees = getBoolean("enableBees", catNeutral, true, "");
		enablePolarBears = getBoolean("enablePolarBears", catNeutral, true, "They live in snowy plains and on frozen oceans, protect their cubs and hunt foxes.");
		enablePandas = getBoolean("enablePandas", catNeutral, true, "They live in jungles, mostly where bamboo grows. They eat bamboo and only breed near it, so it has to be enabled as well for that.");
		enableGoats = getBoolean("enableGoats", catNeutral, true, "Also enables goat horns. Goats live in the mountains, jump far and ram what stands still near them. They lose a horn when they hit stone or a tree.");

		frogspawnMob = getString("frogspawnMob", catMisc, "etfuturum.tadpole", "The name of the mob that comes out of frogspawn, as in the command /summon. If it is empty or the mob doesn't exist, nothing hatches.");
		turtleEggMob = getString("turtleEggMob", catMisc, "etfuturum.turtle", "The name of the mob that comes out of turtle eggs, as in the command /summon. If it is empty or the mob doesn't exist, nothing hatches.");
		snifferEggMob = getString("snifferEggMob", catMisc, "etfuturum.sniffer", "The name of the mob that comes out of sniffer eggs, as in the command /summon. If it is empty or the mob doesn't exist, nothing hatches.");
		driedGhastMob = getString("driedGhastMob", catMisc, "etfuturum.happy_ghast", "The name of the mob that comes out of a dried ghast in water, as in the command /summon. If it is empty or the mob doesn't exist, nothing hatches.");

		//hostile
		enableEndermite = getBoolean("enableEndermite", catHostile, true, "Rarely left behind by players who teleport with ender pearls. Endermen attack them.");
		enableHusk = getBoolean("enableHusks", catHostile, true, "Desert zombie variant");
		enableCreakings = getBoolean("enableCreakings", catHostile, true, "Creaking hearts spawn them at night, they only move while nobody looks at them.");
		enablePhantoms = getBoolean("enablePhantoms", catHostile, true, "Also enables phantom membranes and the potion of slow falling. They spawn at night above players who have not slept for three days, unless the gamerule doInsomnia is false.");
		enableWardens = getBoolean("enableWardens", catHostile, true, "Also enables the darkness effect. Blind mobs that hunt by vibrations and smell, hit very hard and dig themselves in if nothing disturbs them for a minute. They only come if a sculk shrieker summons them (see enableWardenSummoning).");
		enableWardenSummoning = getBoolean("enableWardenSummoning", catHostile, true, "Sculk shriekers that can summon warn players three times and then summon a warden, unless the gamerule doWardenSpawning is false. Requires enableWardens and enableSculk. Shriekers that players place or that catalysts grow never can. Others need metadata 2 or the NBT tag can_summon, for example /setblock ~ ~ ~ etfuturum:sculk_shrieker 2");
		enableBreezes = getBoolean("enableBreezes", catHostile, true, "Also enables breeze rods, wind charges and the items that ominous trial spawners drop on players and mobs. Mobs that jump far, shoot wind and turn away projectiles. They only come from trial spawners, spawn eggs, other spawners and commands.");
		enableEvokers = getBoolean("enableEvokers", catHostile, true, "Also enables vexes and evoker fangs. Illagers that only live in structures, so without a mod that generates those they need a spawn egg, a spawner or a command.");
		enableIllusioners = getBoolean("enableIllusioners", catHostile, true, "Illagers with a bow that turn invisible and show images of themselves. Newer versions don't spawn them either, only spawn eggs, spawners and commands do.");
		enableBogged = getBoolean("enableBogged", catHostile, true, "Skeletons with mushrooms and poisonous arrows, which spawn in swamps");
		enableParched = getBoolean("enableParched", catHostile, true, "The skeletons of the desert. They spawn on the surface, don't burn in the sun, and their arrows give weakness.");
		enableModernSkeletonAI = getBoolean("enableModernSkeletonAI", catHostile, true, "Skeletons, strays, bogged and parched walk sideways and back away while they shoot. They always draw their bow fully, so from nearby they hit harder but less often. They attack iron golems and run away from wolves. Skeletons of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntitySkeleton");
		enableModernWitherSkeletons = getBoolean("enableModernWitherSkeletons", catHostile, true, "Wither skeletons attack piglins, looting makes their skulls more likely than before, and their size changes a little.\nModified Classes: net.minecraft.entity.monster.EntitySkeleton");
		enableModernEndermen = getBoolean("enableModernEndermen", catHostile, true, "Endermen freeze while the player that they attack looks at them, stay angry for a while, can't be hit by anything that flies, drop the block that they carry, and only take blocks that they can reach. They also take blocks of newer versions, like nylium. Endermen of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntityEnderman");
		endermenKeepBlocks = getBoolean("endermenKeepBlocks", catHostile, true, "Endermen that carry a block don't despawn, and don't count for the limit of monsters. Turn it off if too many of them gather in a world. Needs enableModernEndermen.");
		enableModernGhasts = getBoolean("enableModernGhasts", catHostile, true, "Ghasts only notice players at about their own height, but follow them until they have lost sight of them, aim exactly and are not as loud. Ghasts of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntityGhast");
		enableModernBlazes = getBoolean("enableModernBlazes", catHostile, true, "Blazes notice players from up to 48 blocks away, call others when they are hurt, and wander around. Blazes of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntityBlaze");
		enableModernZombies = getBoolean("enableModernZombies", catHostile, true, "Zombies attack iron golems and small turtles, trample turtle eggs, only break doors in hard difficulty, also those of other wood, call help of their own kind and burn in the sun when they are small. Those of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntityZombie");
		enableModernCreepers = getBoolean("enableModernCreepers", catHostile, true, "Fire charges light creepers too, and creepers don't attack goats.\nModified Classes: net.minecraft.entity.monster.EntityCreeper");
		enableModernSpiders = getBoolean("enableModernSpiders", catHostile, true, "Spiders and cave spiders find their way around obstacles, need to see their target, attack iron golems, and fight back in daylight. Those of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntitySpider");
		enableModernSilverfish = getBoolean("enableModernSilverfish", catHostile, true, "Silverfish find their way around obstacles, need to see their target, hide in stone less often and only if the game rule mobGriefing allows it, and also hide in deepslate. Those of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntitySilverfish");
		enableModernSlimes = getBoolean("enableModernSlimes", catHostile, true, "Slimes hop around in the same direction for a while, get faster with their size, need to see their target, attack iron golems, and are larger more often on higher difficulties. Those of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntitySlime");
		enableModernWitches = getBoolean("enableModernWitches", catHostile, true, "Witches always drop redstone, throw potions less far from nearby, and drink against fire after it has hurt them. Those of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntityWitch");
		enableModernMagmaCubes = getBoolean("enableModernMagmaCubes", catHostile, true, "Magma cubes swim in lava, get faster with their size, attack iron golems, and are larger more often on higher difficulties. Those of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntityMagmaCube");
		enableSkeletonHorseTraps = getBoolean("enableSkeletonHorseTraps", catHostile, true, "In thunderstorms, lightning rarely leaves a skeleton horse behind. When a player comes close, it turns into four of them with armed skeletons on them. Without their riders the horses are tame. Uses the skeleton horses that this version already has.");
		enableZombieHorses = getBoolean("enableZombieHorses", catHostile, true, "Some zombies of plains and savannas ride on a zombie horse. Without its rider it can be tamed like a horse, likes red mushrooms, can wear armor and burns in the sun without it. Uses the zombie horses that this version already has.");
		enableDrowned = getBoolean("enableDrowned", catHostile, true, "Zombies that live in oceans and rivers, some of them throw tridents. Zombies sink in water and turn into them if they stay under it for a while.");
		enableFrostbites = getBoolean("enableFrostbites", catHostile, true, "Also enables ice balls and the potion of freezing. Zombies of snowy plains and frozen rivers and oceans, their hits freeze and some of them throw ice balls. Zombies turn into them in powder snow.");
		enableSulfurCubes = getBoolean("enableSulfurCubes", catHostile, true, "Cubes that hop around and absorb a block, then players can push and hit them like a ball. How they move depends on the block. They are harmless and also live in peaceful worlds. They only spawn from spawn eggs, spawners, commands and in the sulfur caves of other mods, by the name etfuturum.sulfur_cube.");
		enableGuardians = getBoolean("enableGuardians", catHostile, true, "Fish that shoot with a beam, and their elders. They live in ocean monuments: new ones have three elder guardians, and guardians spawn in the water of old and new ones.");
		enableVindicators = getBoolean("enableVindicators", catHostile, true, "Illagers that attack players, villagers and iron golems with an axe. They don't spawn by themselves, only from spawn eggs, spawners, commands and structures of other mods.");
		enablePillagers = getBoolean("enablePillagers", catHostile, true, "Illagers that shoot with a crossbow. Without enableCrossbow in blocksitems.cfg they fight with their hands. They only spawn in patrols (see enablePatrols), from spawn eggs, spawners, commands and in structures of other mods.");
		enablePatrols = getBoolean("enablePatrols", catHostile, true, "After the first five days of a world, a patrol of pillagers sometimes appears by day near a player who is not in a village. Its captain has an ominous banner, and drops an ominous bottle if trial chamber blocks are enabled. Can be turned off for a world with the gamerule doPatrolSpawning. Needs enablePillagers.");
		enableRavagers = getBoolean("enableRavagers", catHostile, true, "Beasts that illagers ride. If the gamerule mobGriefing is on, they break leaves and crops in their way. They don't spawn by themselves, only from spawn eggs, spawners, commands and structures of other mods.");
		enableStray = getBoolean("enableStrays", catHostile, true, "Tundra skeleton variant");
		enableShulker = getBoolean("enableShulker", catHostile, true, "Shell-lurking mobs from the End.");
		enableVillagerZombies = getBoolean("enableZombieVillager", catHostile, true, "");
        enableModernWither = getBoolean("enableModernWither", catHostile, true, "Introduces the modern behavior of the wither on spawning. Its middle head also attacks players who didn't hit it, and it ignores armor stands.\nModified Classes: net.minecraft.block.BlockSkull, net.minecraft.entity.boss.EntityWither");

		//function
		maxFish = getInt("maxFish", catMisc, 20, 0, 200, "How many fish there can be around a player before no more of them spawn, they do not count for the limit of squids. 0 = Fish do not spawn on their own.");
		enableShearableSnowGolems = getBoolean("enableShearableSnowGolems", catMisc, true, "");
		enableBabyGrowthBoost = getBoolean("enableBabyGrowthBoost", catMisc, true, "");
		enableVillagerTurnsIntoWitch = getBoolean("enableVillagerTurnsIntoWitch", catMisc, true, "Villagers turn into Witches when struck by lightning");
		enableDragonRespawn = getBoolean("enableDragonRespawn", catMisc, true, "End crystals, four of which on the podium in the End summon the dragon again. See also enableDragonFight in mechanics.cfg.");
		enableDragonFireball = getBoolean("enableDragonFireball", catMisc, true, "The fireballs of the Ender dragon, as /summon etfuturum.dragon_fireball. They leave a cloud that hurts, and that fills glass bottles with dragon breath if enableLingeringPotions in blocksitems.cfg is on.");
		enableDragonFireballAttack = enableDragonFireball && getBoolean("enableDragonFireballAttack", catMisc, false, "Ender dragons shoot their fireballs at players, like in newer versions. Makes the fight harder. Requires enableDragonFireball.");
		enableNetherEndermen = getBoolean("enableNetherEndermen", catMisc, true, "Allow endermen to rarely spawn in the Nether");
		enableModernBats = getBoolean("enableModernBats", catMisc, true, "Bats look and move like in newer versions. Only for their looks.");
		enableModernHorses = getBoolean("enableModernHorses", catMisc, true, "Horses, donkeys, mules and undead horses look and move like in newer versions. Only for their looks.");
		enableModernBabies = getBoolean("enableModernBabies", catMisc, true, "Small sheep, mooshrooms, ocelots, bees, villagers, zombies, husks and zombie villagers have their own models like in newer versions. Only for their looks.");
		enableModernMobSizes = getBoolean("enableModernMobSizes", catMisc, true, "Zombies, skeletons, creepers, villagers, cows, golems, slimes and other mobs of this version have the size and eye height that they have in newer versions. For example, a cow is a bit taller and an iron golem fits under a ceiling of 3 blocks more easily. Foals don't grow until they are adults, so they can walk on their own. Those of other mods don't change.\nModified Classes: net.minecraft.entity.passive.EntityHorse");
		enableModernMeleeAttacks = getBoolean("enableModernMeleeAttacks", catMisc, true, "Monsters, wolves and golems that fight with their body hit once per second and need to see their target. Before, they hit again as soon as the target could be hurt, twice per second. Mobs of other mods don't change.\nModified Classes: net.minecraft.entity.ai.EntityAIAttackOnCollide");
		enableModernMobEquipment = getBoolean("enableModernMobEquipment", catMisc, true, "Monsters can spawn with copper armor, compare all weapons and armor before they take one from the ground, like less damaged and enchanted ones more, and leave items that were just thrown for a moment. Mobs of other mods don't change.\nModified Classes: net.minecraft.entity.EntityLiving");
		enableModernLocalDifficulty = getBoolean("enableModernLocalDifficulty", catMisc, true, "The chance of monsters to have armor, enchantments and other abilities depends on the difficulty, the age of the world, the time that players spent in the area and the moon in the same way as in newer versions. There are none in easy difficulty.\nModified Classes: net.minecraft.world.World");
		enableModernIronGolems = getBoolean("enableModernIronGolems", catMisc, true, "Iron golems can't be pushed back, climb full blocks, stay angry at players for a while and are repaired with iron ingots. Those of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntityIronGolem");
		enableModernWolves = getBoolean("enableModernWolves", catMisc, true, "Tamed wolves have 40 health and take full damage, wild ones hit as hard as tamed ones, stay angry for a while and hunt rabbits, foxes, baby turtles and skeletons more often. They eat fish, and their food heals twice as much. Those of other mods don't change.\nModified Classes: net.minecraft.entity.passive.EntityWolf");
		enableModernSight = getBoolean("enableModernSight", catMisc, true, "Tall grass, flowers, crops and other blocks without collision no longer hide anyone from mobs.\nModified Classes: net.minecraft.entity.EntityLivingBase");
		enableModernTagsAndEggs = getBoolean("enableModernTagsAndEggs", catMisc, true, "Name tags are used on villagers, horses and other mobs instead of trading with them or getting on them, and spawn eggs make babies of all mobs that have them, like zombies and piglins, but only if the egg is for exactly that mob. Mobs of other mods don't change.\nModified Classes: net.minecraft.entity.EntityLiving");
		enableModernPushing = getBoolean("enableModernPushing", catMisc, true, "Players and mobs only push others that they touch, not from a small distance. Those that carry a rider or are on a ladder aren't pushed, and vexes push nobody. Mobs of other mods don't change.\nModified Classes: net.minecraft.entity.Entity, net.minecraft.entity.EntityLivingBase");
		enableModernMobTasks = getBoolean("enableModernMobTasks", catMisc, true, "Spiders and wolves leap less far but more often, witches and snow golems shoot sooner and from farther away, and burning skeletons only look for shade if they aren't fighting and wear no helmet. Pets that sit don't join the fights of their owner. Giants stand still. Mobs of other mods don't change.\nModified Classes: net.minecraft.entity.ai.EntityAIArrowAttack, net.minecraft.entity.ai.EntityAIFleeSun, net.minecraft.entity.ai.EntityAILeapAtTarget, net.minecraft.entity.ai.EntityAIOwnerHurtByTarget, net.minecraft.entity.ai.EntityAIOwnerHurtTarget, net.minecraft.entity.ai.EntityAIRestrictSun, net.minecraft.entity.ai.EntityAIRunAroundLikeCrazy, net.minecraft.entity.monster.EntityGiantZombie");
		enableModernTargeting = getBoolean("enableModernTargeting", catMisc, true, "Mobs notice targets far above and below them, not only up to 4 blocks. They notice those that sneak, are invisible or wear the head of that mob only from nearer, forget attackers that they haven't seen for 15 seconds, and animals don't run away from players in creative mode. Snow golems and withers attack creepers too. Mobs of other mods don't change.\nModified Classes: net.minecraft.entity.ai.EntityAIAvoidEntity, net.minecraft.entity.ai.EntityAIHurtByTarget, net.minecraft.entity.ai.EntityAINearestAttackableTarget, net.minecraft.entity.EntityLiving");
		enableModernAnimals = getBoolean("enableModernAnimals", catMisc, true, "Sheep have the colors of their biome, foals inherit the values of their parents like in newer versions, horses eat carrots instead of bread and follow golden food, calves can't be milked, squids flee, ocelots hunt more often, and burning animals run to water. Those of other mods don't change.\nModified Classes: net.minecraft.entity.ai.EntityAIPanic, net.minecraft.entity.ai.EntityAITempt, net.minecraft.entity.passive.EntityCow, net.minecraft.entity.passive.EntityHorse, net.minecraft.entity.passive.EntityMooshroom, net.minecraft.entity.passive.EntityOcelot, net.minecraft.entity.passive.EntityPig, net.minecraft.entity.passive.EntitySheep, net.minecraft.entity.passive.EntitySquid");
		enableModernSnowGolems = getBoolean("enableModernSnowGolems", catMisc, true, "Snow golems leave snow in all biomes where they don't melt, but not if the game rule mobGriefing is off. Those of other mods don't change.\nModified Classes: net.minecraft.entity.monster.EntitySnowman");
		enableModernBatSpawns = getBoolean("enableModernBatSpawns", catMisc, true, "Bats spawn in dark caves at any height, also above sea level, but only on stone, granite, diorite, andesite, tuff and deepslate.\nModified Classes: net.minecraft.entity.passive.EntityBat");
		enableWaterAvoidingMobs = getBoolean("enableWaterAvoidingMobs", catMisc, true, "Mobs that walk around without a goal stay on land. Those of other mods don't change.\nModified Classes: net.minecraft.entity.ai.EntityAIWander, net.minecraft.entity.ai.RandomPositionGenerator");
		enableModernIdling = getBoolean("enableModernIdling", catMisc, true, "Mobs without a goal walk around three times as often as in 1.7.10, and look around more. Sheep eat grass three times as often. Those of other mods don't change.\nModified Classes: net.minecraft.entity.ai.EntityAIWander net.minecraft.entity.ai.EntityAIWatchClosest net.minecraft.entity.ai.EntityAILookIdle net.minecraft.entity.ai.EntityAIEatGrass net.minecraft.entity.ai.EntityAILookAtVillager");
		enableModernWalking = getBoolean("enableModernWalking", catMisc, true, "Mobs find their way like in newer versions: around fire, lava, cactus, berry bushes and magma blocks, through water if it is shorter, and diagonally. They also turn faster, and only jump where they can't step up. Those of other mods don't change.\nModified Classes: net.minecraft.pathfinding.PathFinder net.minecraft.pathfinding.PathNavigate net.minecraft.entity.ai.EntityMoveHelper");
		enableModernDismounting = getBoolean("enableModernDismounting", catMisc, true, "Who gets off a boat, minecart or mob lands beside it where there is room, on the side they look at for boats. Those of other mods don't change.\nModified Classes: net.minecraft.entity.Entity net.minecraft.entity.EntityLivingBase");
		enableModernSpawnLists = getBoolean("enableModernSpawnLists", catMisc, true, "The biomes of vanilla have the mobs of newer versions, also their rare variants. Squids only spawn in rivers and oceans, badlands have farm animals, and rabbits live in deserts, taigas, flower forests and snowy plains. Rabbits also spawn on sand and snow, wolves and foxes on snow, podzol and coarse dirt, and mooshrooms on mycelium. Doesn't change biomes and mobs of other mods.\nModified Classes: net.minecraft.entity.passive.EntityAnimal");
		enableModernSpawnGroups = getBoolean("enableModernSpawnGroups", catMisc, true, "Mobs spawn in groups as big as in newer versions, so witches come alone instead of up to twelve, and don't leave the biome or structure where they can spawn. They also spawn on snow layers, where nothing did in 1.7.10, and between tall grass and other plants. The size of the groups of mobs of other mods doesn't change.\nModified Classes: net.minecraft.world.SpawnerAnimals");
		enableModernSpawners = getBoolean("enableModernSpawners", catMisc, true, "Mob spawners put mobs evenly around them, instead of further to the north and west, and only stop for six mobs that are as near as new ones can appear, instead of twice as far away. Mobs of other mods don't change.\nModified Classes: net.minecraft.tileentity.MobSpawnerBaseLogic");
		enableModernLooting = getBoolean("enableModernLooting", catMisc, true, "Looting gives more chicken and spider eyes and makes rare drops, like wither skeleton skulls, more likely. Zombie horses always drop rotten flesh. Experience drops together with the items. Mobs of other mods don't change.\nModified Classes: net.minecraft.entity.EntityLivingBase net.minecraft.entity.monster.EntityBlaze net.minecraft.entity.monster.EntitySkeleton net.minecraft.entity.monster.EntitySpider net.minecraft.entity.passive.EntityChicken net.minecraft.entity.passive.EntityHorse");
		enableModernVillagers = getBoolean("enableModernVillagers", catMisc, true, "Villagers and zombie villagers look like in newer versions, with clothes for their biome and profession. Those with a profession of another mod keep their look. Only for their looks.");
		enableSquidInk = getBoolean("enableSquidInk", catMisc, true, "Squids squirt a cloud of black ink when they are attacked.\nModified Classes: net.minecraft.entity.passive.EntitySquid");

		enableDisplayEntities = getBoolean("enableDisplayEntities", catMisc, true, "Block, item and text displays for map makers and other mods, only by commands.");
		enableInteractionEntities = getBoolean("enableInteractionEntities", catMisc, true, "Invisible boxes that remember who hit or used them, for map makers and other mods, only by commands.");
		enableMarkers = getBoolean("enableMarkers", catMisc, true, "Places with data for map makers and other mods, only by commands. Clients never know about them.");
		enableMannequins = getBoolean("enableMannequins", catMisc, true, "Things that look like players, for map makers and other mods, only by commands.");
		enableModernImmunities = getBoolean("enableModernImmunities", catMisc, true, "Undead mobs don't drown, withers and wither skeletons don't wither, and nautiluses can't be poisoned. Those of other mods don't change.\nModified Classes: net.minecraft.entity.EntityLivingBase");
		enableModernMobSwimming = getBoolean("enableModernMobSwimming", catMisc, true, "Mobs swim half as fast and sink slower in water, and skeleton horses walk on the ground of it without losing their speed. Mobs that can't swim jump out of it when they walk against a block. Those of other mods don't change.\nModified Classes: net.minecraft.entity.EntityLivingBase, net.minecraft.pathfinding.PathNavigate");
		enableModernDespawning = getBoolean("enableModernDespawning", catMisc, true, "Mobs that ride something or have a lead don't despawn, and villagers can't have a lead. Those of other mods don't change.\nModified Classes: net.minecraft.entity.EntityLiving");
		modernRidingHeights = getBoolean("modernRidingHeights", catMisc, true, "Players and mobs sit as high on animals, spiders, minecarts and other mobs as in newer versions. Those of other mods don't change.\nModified Classes: net.minecraft.entity.Entity net.minecraft.entity.passive.EntityChicken net.minecraft.entity.passive.EntityHorse");
		hasLlamas = enableLlamas || enableWanderingTraders;
		hasRaiders = enableVindicators || enablePillagers || enableRavagers || enableEvokers || enableIllusioners;
		needsModernTextures = enableMannequins || enableModernBats || enableModernHorses || enableModernBabies || enableModernVillagers || enableFoxes || enableRabbit || enableCowVariants || enablePigVariants || enableChickenVariants || enableCopperGolems || enableAllays || enableArmadillos || enableCats || hasLlamas || enableParrots || enableGoats || enablePandas || enablePolarBears || enableTurtles || enableFrogs || enableFish || enableAxolotls || enableDolphins || enableNautilus || enableGlowSquids || enableBabySquids || enableSniffers || enableHappyGhasts || enableCreakings || enableStriders || enableHoglins || enablePiglins || enableZombifiedPiglinLook || enablePhantoms || enableWardens || enableBreezes || enableEndermite || enableBogged || enableDrowned || enableSulfurCubes || enableFrostbites || enableGuardians || enableStray || enableHusk || hasRaiders || enableCamels || enableParched || enableWolfVariants || enableDragonFireball;
	}

}
