package ganymedes01.etfuturum.advancement;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.api.OverworldAPI;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.OminousBanner;
import ganymedes01.etfuturum.trim.TrimPattern;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.Achievement;
import net.minecraftforge.common.AchievementPage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;

import static ganymedes01.etfuturum.advancement.AdvancementFrame.CHALLENGE;
import static ganymedes01.etfuturum.advancement.AdvancementFrame.GOAL;
import static ganymedes01.etfuturum.advancement.AdvancementFrame.TASK;

/**
 * The pages Minecraft, Adventure and Husbandry of the advancements in newer versions, as achievements. One that needs something that is turned off
 * is left out, and those after it move to the one before it.
 */
public enum OverworldAdvancement {

	STORY_ROOT(null, () -> new ItemStack(Blocks.grass)),
	MINE_STONE(STORY_ROOT, () -> new ItemStack(Items.wooden_pickaxe)),
	UPGRADE_TOOLS(MINE_STONE, () -> new ItemStack(Items.stone_pickaxe)),
	SMELT_IRON(UPGRADE_TOOLS, () -> new ItemStack(Items.iron_ingot)),
	OBTAIN_ARMOR(SMELT_IRON, () -> new ItemStack(Items.iron_chestplate)),
	LAVA_BUCKET(SMELT_IRON, () -> new ItemStack(Items.lava_bucket)),
	IRON_TOOLS(SMELT_IRON, () -> new ItemStack(Items.iron_pickaxe)),
	DEFLECT_ARROW(OBTAIN_ARMOR, () -> item(ModItems.SHIELD)),
	FORM_OBSIDIAN(LAVA_BUCKET, () -> new ItemStack(Blocks.obsidian)),
	MINE_DIAMOND(IRON_TOOLS, () -> new ItemStack(Items.diamond)),
	ENTER_THE_NETHER(FORM_OBSIDIAN, () -> new ItemStack(Items.flint_and_steel)),
	SHINY_GEAR(MINE_DIAMOND, () -> new ItemStack(Items.diamond_chestplate)),
	ENCHANT_ITEM(MINE_DIAMOND, () -> new ItemStack(Items.enchanted_book)),
	CURE_ZOMBIE_VILLAGER(ENTER_THE_NETHER, GOAL, 0, () -> new ItemStack(Items.golden_apple)),
	FOLLOW_ENDER_EYE(ENTER_THE_NETHER, () -> new ItemStack(Items.ender_eye)),
	ENTER_THE_END(FOLLOW_ENDER_EYE, () -> new ItemStack(Blocks.end_stone)),

	ADVENTURE_ROOT(null, () -> new ItemStack(Items.map)),
	AVOID_VIBRATION(ADVENTURE_ROOT, () -> block(ModBlocks.SCULK_SENSOR, 0)),
	BRUSH_ARMADILLO(ADVENTURE_ROOT, () -> ModItems.BRUSH.isEnabled() ? item(ModItems.ARMADILLO_SCUTE) : null),
	CRAFTERS_CRAFTING_CRAFTERS(ADVENTURE_ROOT, () -> block(ModBlocks.CRAFTER, 0)),
	FALL_FROM_WORLD_HEIGHT(ADVENTURE_ROOT, () -> new ItemStack(Items.water_bucket)),
	HEART_TRANSPLANTER(ADVENTURE_ROOT, () -> block(ModBlocks.CREAKING_HEART, 0)),
	HONEY_BLOCK_SLIDE(ADVENTURE_ROOT, () -> block(ModBlocks.HONEY_BLOCK, 0)),
	KILL_A_MOB(ADVENTURE_ROOT, () -> new ItemStack(Items.iron_sword)),
	LIGHTNING_ROD_WITH_VILLAGER_NO_FIRE(ADVENTURE_ROOT, () -> block(ModBlocks.LIGHTNING_ROD, 0)),
	MINECRAFT_TRIALS_EDITION(ADVENTURE_ROOT, () -> ModBlocks.TRIAL_SPAWNER.isEnabled() ? new ItemStack(ModBlocks.TUFF.isEnabled() ? ModBlocks.TUFF.get() : ModBlocks.TRIAL_SPAWNER.get()) : null),
	OL_BETSY(ADVENTURE_ROOT, () -> item(ModItems.CROSSBOW)),
	READ_POWER_OF_CHISELED_BOOKSHELF(ADVENTURE_ROOT, () -> block(ModBlocks.CHISELED_BOOKSHELF, 0)),
	SALVAGE_SHERD(ADVENTURE_ROOT, () -> ModItems.POTTERY_SHERD.isEnabled() ? item(ModItems.BRUSH) : null),
	SLEEP_IN_BED(ADVENTURE_ROOT, () -> new ItemStack(Items.bed)),
	SPYGLASS_AT_PARROT(ADVENTURE_ROOT, () -> ConfigEntities.enableParrots ? item(ModItems.SPYGLASS) : null),
	TRADE(ADVENTURE_ROOT, () -> new ItemStack(Items.emerald)),
	TRIM_WITH_ANY_ARMOR_PATTERN(ADVENTURE_ROOT, () -> template(TrimPattern.DUNE)),
	USE_LODESTONE(ADVENTURE_ROOT, () -> ModItems.LODESTONE_COMPASS.isEnabled() ? block(ModBlocks.LODESTONE, 0) : null),
	VOLUNTARY_EXILE(ADVENTURE_ROOT, TASK, true, 0, null, () -> ConfigEntities.enablePillagers ? OminousBanner.create() : null),
	KILL_ALL_MOBS(KILL_A_MOB, CHALLENGE, false, 100, AdvancementSteps.MONSTERS, () -> new ItemStack(Items.diamond_sword)),
	KILL_MOB_NEAR_SCULK_CATALYST(KILL_A_MOB, CHALLENGE, 0, () -> block(ModBlocks.SCULK_CATALYST, 0)),
	SHOOT_ARROW(KILL_A_MOB, () -> new ItemStack(Items.bow)),
	SPEAR_MANY_MOBS(KILL_A_MOB, GOAL, 0, () -> item(ModItems.IRON_SPEAR)),
	THROW_TRIDENT(KILL_A_MOB, () -> item(ModItems.TRIDENT)),
	TOTEM_OF_UNDYING(KILL_A_MOB, GOAL, 0, () -> item(ModItems.TOTEM_OF_UNDYING)),
	WHAT_GOES_AROUND_COMES_AROUND(KILL_A_MOB, () -> item(ModItems.ICE_BALL)),
	BULLSEYE(SHOOT_ARROW, CHALLENGE, 50, () -> block(ModBlocks.TARGET, 0)),
	SNIPER_DUEL(SHOOT_ARROW, CHALLENGE, 50, () -> new ItemStack(Items.arrow)),
	VERY_VERY_FRIGHTENING(THROW_TRIDENT, () -> item(ModItems.TRIDENT)),
	BLOWBACK(MINECRAFT_TRIALS_EDITION, CHALLENGE, 40, () -> item(ModItems.WIND_CHARGE)),
	LIGHTEN_UP(MINECRAFT_TRIALS_EDITION, () -> block(ModBlocks.COPPER_BULB, 0)),
	OVEROVERKILL(MINECRAFT_TRIALS_EDITION, CHALLENGE, 50, () -> item(ModItems.MACE)),
	UNDER_LOCK_AND_KEY(MINECRAFT_TRIALS_EDITION, () -> item(ModItems.TRIAL_KEY)),
	WHO_NEEDS_ROCKETS(MINECRAFT_TRIALS_EDITION, () -> item(ModItems.WIND_CHARGE)),
	REVAULTING(UNDER_LOCK_AND_KEY, GOAL, 0, () -> item(ModItems.OMINOUS_TRIAL_KEY)),
	ARBALISTIC(OL_BETSY, CHALLENGE, true, 85, null, () -> item(ModItems.CROSSBOW)),
	TWO_BIRDS_ONE_ARROW(OL_BETSY, CHALLENGE, 65, () -> ConfigEntities.enablePhantoms ? item(ModItems.CROSSBOW) : null),
	WHOS_THE_PILLAGER_NOW(OL_BETSY, () -> ConfigEntities.enablePillagers ? item(ModItems.CROSSBOW) : null),
	CRAFT_DECORATED_POT_USING_ONLY_SHERDS(SALVAGE_SHERD, () -> block(ModBlocks.DECORATED_POT, 0)),
	ADVENTURING_TIME(SLEEP_IN_BED, CHALLENGE, false, 500, AdvancementSteps.BIOMES, () -> new ItemStack(Items.diamond_boots)),
	PLAY_JUKEBOX_IN_MEADOWS(SLEEP_IN_BED, () -> OverworldAPI.getBiome("meadow") != null ? new ItemStack(Blocks.jukebox) : null),
	WALK_ON_POWDER_SNOW_WITH_LEATHER_BOOTS(SLEEP_IN_BED, () -> ModBlocks.POWDER_SNOW.isEnabled() ? new ItemStack(Items.leather_boots) : null),
	SPYGLASS_AT_GHAST(SPYGLASS_AT_PARROT, () -> item(ModItems.SPYGLASS)),
	SPYGLASS_AT_DRAGON(SPYGLASS_AT_GHAST, () -> item(ModItems.SPYGLASS)),
	SUMMON_IRON_GOLEM(TRADE, GOAL, 0, () -> new ItemStack(Blocks.pumpkin)),
	TRADE_AT_WORLD_HEIGHT(TRADE, () -> new ItemStack(Items.emerald)),
	TRIM_WITH_ALL_EXCLUSIVE_ARMOR_PATTERNS(TRIM_WITH_ANY_ARMOR_PATTERN, CHALLENGE, false, 150, AdvancementSteps.TRIMS, () -> template(TrimPattern.SILENCE)),
	HERO_OF_THE_VILLAGE(VOLUNTARY_EXILE, CHALLENGE, true, 100, null, () -> ConfigMechanics.enableRaids ? OminousBanner.create() : null),

	HUSBANDRY_ROOT(null, () -> new ItemStack(Blocks.hay_block)),
	ALLAY_DELIVER_ITEM_TO_PLAYER(HUSBANDRY_ROOT, TASK, true, 0, null, () -> ConfigEntities.enableAllays ? new ItemStack(Items.cookie) : null),
	BREED_AN_ANIMAL(HUSBANDRY_ROOT, () -> new ItemStack(Items.wheat)),
	FISHY_BUSINESS(HUSBANDRY_ROOT, () -> new ItemStack(Items.fishing_rod)),
	MAKE_A_SIGN_GLOW(HUSBANDRY_ROOT, () -> ConfigFunctions.enableModernSigns ? item(ModItems.GLOW_INK_SAC) : null),
	OBTAIN_SNIFFER_EGG(HUSBANDRY_ROOT, TASK, true, 0, null, () -> block(ModBlocks.SNIFFER_EGG, 0)),
	PLACE_DRIED_GHAST_IN_WATER(HUSBANDRY_ROOT, () -> block(ModBlocks.DRIED_GHAST, 0)),
	PLANT_SEED(HUSBANDRY_ROOT, () -> new ItemStack(Items.wheat)),
	RIDE_A_BOAT_WITH_A_GOAT(HUSBANDRY_ROOT, () -> ConfigEntities.enableGoats && ConfigBlocksItems.enableNewBoats ? new ItemStack(Items.boat) : null),
	SAFELY_HARVEST_HONEY(HUSBANDRY_ROOT, () -> ConfigEntities.enableBees ? item(ModItems.HONEY_BOTTLE) : null),
	SILK_TOUCH_NEST(HUSBANDRY_ROOT, () -> block(ModBlocks.BEE_NEST, 0)),
	TADPOLE_IN_A_BUCKET(HUSBANDRY_ROOT, () -> item(ModItems.TADPOLE_BUCKET)),
	TAME_AN_ANIMAL(HUSBANDRY_ROOT, () -> new ItemStack(Items.lead)),
	UH_OH(HUSBANDRY_ROOT, () -> ConfigEntities.enableSulfurCubes ? new ItemStack(Blocks.tnt) : null),
	ALLAY_DELIVER_CAKE_TO_NOTE_BLOCK(ALLAY_DELIVER_ITEM_TO_PLAYER, TASK, true, 0, null, () -> ConfigEntities.enableAllays ? new ItemStack(Blocks.noteblock) : null),
	BRED_ALL_ANIMALS(BREED_AN_ANIMAL, CHALLENGE, false, 100, AdvancementSteps.ANIMALS, () -> new ItemStack(Items.golden_carrot)),
	TACTICAL_FISHING(FISHY_BUSINESS, () -> item(ModItems.PUFFERFISH_BUCKET)),
	AXOLOTL_IN_A_BUCKET(TACTICAL_FISHING, () -> item(ModItems.AXOLOTL_BUCKET)),
	KILL_AXOLOTL_TARGET(AXOLOTL_IN_A_BUCKET, () -> ConfigEntities.enableAxolotls ? item(ModItems.TROPICAL_FISH_BUCKET) : null),
	FEED_SNIFFLET(OBTAIN_SNIFFER_EGG, TASK, true, 0, null, () -> ConfigEntities.enableSniffers ? item(ModItems.TORCHFLOWER_SEEDS) : null),
	PLANT_ANY_SNIFFER_SEED(FEED_SNIFFLET, TASK, true, 0, null, () -> item(ModItems.PITCHER_POD)),
	BALANCED_DIET(PLANT_SEED, CHALLENGE, false, 100, AdvancementSteps.FOODS, () -> new ItemStack(Items.apple)),
	OBTAIN_NETHERITE_HOE(PLANT_SEED, CHALLENGE, 100, () -> item(ModItems.NETHERITE_HOE)),
	WAX_ON(SAFELY_HARVEST_HONEY, () -> item(ModItems.HONEYCOMB)),
	WAX_OFF(WAX_ON, () -> ModItems.HONEYCOMB.isEnabled() ? new ItemStack(Items.stone_axe) : null),
	LEASH_ALL_FROG_VARIANTS(TADPOLE_IN_A_BUCKET, TASK, false, 0, AdvancementSteps.FROGS, () -> ConfigEntities.enableFrogs ? new ItemStack(Items.lead) : null),
	FROGLIGHTS(LEASH_ALL_FROG_VARIANTS, CHALLENGE, 0, () -> block(ModBlocks.FROGLIGHT, 1)),
	COMPLETE_CATALOGUE(TAME_AN_ANIMAL, CHALLENGE, false, 50, AdvancementSteps.CATS, () -> ConfigEntities.enableCats ? new ItemStack(Items.fish, 1, ItemFishFood.FishType.COD.func_150976_a/*getMeta*/()) : null),
	REMOVE_WOLF_ARMOR(TAME_AN_ANIMAL, () -> ModItems.WOLF_ARMOR.isEnabled() ? new ItemStack(Items.shears) : null),
	REPAIR_WOLF_ARMOR(TAME_AN_ANIMAL, () -> item(ModItems.WOLF_ARMOR)),
	WHOLE_PACK(TAME_AN_ANIMAL, CHALLENGE, false, 50, AdvancementSteps.WOLVES, () -> ConfigEntities.enableWolfVariants ? new ItemStack(Items.bone) : null);

	private static final OverworldAdvancement[] VALUES = values();
	private static final String DATA_TAG = "etfuturumAdvancements";
	private static final int SPACING = 2;

	private final OverworldAdvancement parent;
	private final OverworldAdvancement root;
	private final AdvancementFrame frame;
	private final boolean isHidden;
	private final int experience;
	/** Null if it has only one step */
	private final AdvancementSteps steps;
	private final Supplier<ItemStack> icon;
	/** Null if it is turned off */
	private AdvancementAchievement achievement;

	OverworldAdvancement(OverworldAdvancement parent, Supplier<ItemStack> icon) {
		this(parent, TASK, 0, icon);
	}

	OverworldAdvancement(OverworldAdvancement parent, AdvancementFrame frame, int experience, Supplier<ItemStack> icon) {
		this(parent, frame, false, experience, null, icon);
	}

	OverworldAdvancement(OverworldAdvancement parent, AdvancementFrame frame, boolean isHidden, int experience, AdvancementSteps steps, Supplier<ItemStack> icon) {
		this.parent = parent;
		this.root = parent == null ? this : parent.root;
		this.frame = frame;
		this.isHidden = isHidden;
		this.experience = experience;
		this.steps = steps;
		this.icon = icon;
	}

	private static ItemStack block(ModBlocks block, int meta) {
		return block.isEnabled() ? block.newItemStack(1, meta) : null;
	}

	private static ItemStack item(ModItems item) {
		return item.isEnabled() ? item.newItemStack() : null;
	}

	private static ItemStack template(TrimPattern pattern) {
		return ModItems.SMITHING_TEMPLATE.isEnabled() ? ModItems.SMITHING_TEMPLATE.newItemStack(1, pattern.ordinal() + 1) : null;
	}

	/**
	 * Has to be called once, after all blocks, items and mobs are registered.
	 *
	 * @param root The first one of the page
	 */
	private static void registerPage(OverworldAdvancement root, String title) {
		List<OverworldAdvancement> page = new ArrayList<>();
		ItemStack[] icons = new ItemStack[VALUES.length];
		for (OverworldAdvancement advancement : VALUES) {
			if (advancement.root == root) {
				icons[advancement.ordinal()] = advancement.icon.get();
				if (icons[advancement.ordinal()] != null) {
					page.add(advancement);
				}
			}
		}
		int[] rows = new int[VALUES.length];
		place(root, page, icons, rows, 0);
		List<Achievement> achievements = new ArrayList<>();
		for (OverworldAdvancement advancement : page) {
			OverworldAdvancement parent = advancement.getParent(icons);
			int column = 0;
			for (OverworldAdvancement before = parent; before != null; before = before.getParent(icons)) {
				column += SPACING;
			}
			advancement.achievement = new AdvancementAchievement(root.getPageName() + "." + advancement.getName(), column, (rows[advancement.ordinal()] - rows[root.ordinal()]) * SPACING,
					icons[advancement.ordinal()], parent == null ? null : parent.achievement, advancement.frame, advancement.isHidden, advancement.steps != null, advancement.experience);
			achievements.add(advancement.achievement.achievement);
		}
		AchievementPage.registerAchievementPage(new AchievementPage(title, achievements.toArray(new Achievement[0])));
	}

	/**
	 * The screen of newer versions finds better places by itself, this is for the one of 1.7.10.
	 *
	 * @return The next free row
	 */
	private static int place(OverworldAdvancement advancement, List<OverworldAdvancement> page, ItemStack[] icons, int[] rows, int row) {
		int first = row;
		for (OverworldAdvancement child : page) {
			if (child.getParent(icons) == advancement) {
				row = place(child, page, icons, rows, row);
			}
		}
		rows[advancement.ordinal()] = (first + Math.max(first, row - 1)) / 2;
		return Math.max(first + 1, row);
	}

	private OverworldAdvancement getParent(ItemStack[] icons) {
		OverworldAdvancement before = parent;
		while (before != null && icons[before.ordinal()] == null) {
			before = before.parent;
		}
		return before;
	}

	public static void registerStory() {
		registerPage(STORY_ROOT, "Story");
	}

	public static void registerOthers() {
		registerPage(ADVENTURE_ROOT, "Adventure");
		registerPage(HUSBANDRY_ROOT, "Husbandry");
	}

	private String getPageName() {
		return root.name().substring(0, root.name().indexOf('_')).toLowerCase(Locale.ROOT);
	}

	/**
	 * @return The name in newer versions, without the page
	 */
	public String getName() {
		return parent == null ? "root" : name().toLowerCase(Locale.ROOT);
	}

	/**
	 * @return Null if there is none with this name, or if it is the first one of a page
	 */
	public static OverworldAdvancement byName(String name) {
		for (OverworldAdvancement advancement : VALUES) {
			if (advancement.parent != null && advancement.getName().equals(name)) {
				return advancement;
			}
		}
		return null;
	}

	/**
	 * @return If the player could still get it
	 */
	public boolean isMissing(EntityPlayerMP player) {
		return achievement != null && achievement.isMissing(player);
	}

	/**
	 * Does nothing on the client, for fake players and if the player already has it.
	 */
	public void award(EntityPlayer player) {
		if (achievement != null) {
			achievement.award(player);
		}
	}

	/**
	 * Does one step of those that have more than one.
	 *
	 * @param step Its name in newer versions. Nothing happens if it is null or not one of them.
	 */
	public void advance(EntityPlayer player, String step) {
		if (step == null || !(player instanceof EntityPlayerMP playerMP) || !isMissing(playerMP)) {
			return;
		}
		Set<String> names = steps.get();
		if (!names.contains(step)) {
			return;
		}
		NBTTagCompound done = AdvancementData.get(player, DATA_TAG, getName());
		if (done.getBoolean(step)) {
			return;
		}
		done.setBoolean(step, true);
		updateSteps(player, names, done);
	}

	static void updateSteps(EntityPlayerMP player) {
		for (OverworldAdvancement advancement : VALUES) {
			if (advancement.steps != null && advancement.isMissing(player)) {
				advancement.updateSteps(player, advancement.steps.get(), AdvancementData.get(player, DATA_TAG, advancement.getName()));
			}
		}
	}

	private void updateSteps(EntityPlayer player, Set<String> names, NBTTagCompound done) {
		if (names.isEmpty()) {
			return;
		}
		int count = 0;
		for (String name : names) {
			if (done.getBoolean(name)) {
				count++;
			}
		}
		achievement.setProgress(player, count, names.size());
	}
}
