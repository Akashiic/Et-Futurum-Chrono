package ganymedes01.etfuturum.world;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.core.utils.helpers.LootCategory;
import ganymedes01.etfuturum.items.ItemBannerPattern;
import ganymedes01.etfuturum.items.ItemPotterySherd;
import ganymedes01.etfuturum.items.ItemSmithingTemplate;
import ganymedes01.etfuturum.items.ItemSuspiciousStew;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.potion.ModernPotion;
import ganymedes01.etfuturum.trim.TrimPattern;
import ganymedes01.etfuturum.world.generate.structure.WorldGenShipwreck;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The loot of suspicious blocks, trial spawners and vaults. All of it is in categories of {@link ChestGenHooks}.
 */
public final class StructureLoot {

	private static final String ARCHAEOLOGY = "etfuturum:archaeology/";
	public static final String DESERT_PYRAMID = ARCHAEOLOGY + "desert_pyramid";
	public static final String DESERT_WELL = ARCHAEOLOGY + "desert_well";
	public static final String OCEAN_RUIN_COLD = ARCHAEOLOGY + "ocean_ruin_cold";
	public static final String OCEAN_RUIN_WARM = ARCHAEOLOGY + "ocean_ruin_warm";
	public static final String TRAIL_RUINS_COMMON = ARCHAEOLOGY + "trail_ruins_common";
	public static final String TRAIL_RUINS_RARE = ARCHAEOLOGY + "trail_ruins_rare";

	private static final String TRIAL_SPAWNER = "etfuturum:trial_spawner/";
	public static final String TRIAL_KEY = TRIAL_SPAWNER + "key";
	public static final String TRIAL_CONSUMABLES = TRIAL_SPAWNER + "consumables";
	public static final String OMINOUS_TRIAL_KEY = TRIAL_SPAWNER + "ominous_key";
	public static final String OMINOUS_TRIAL_CONSUMABLES = TRIAL_SPAWNER + "ominous_consumables";

	/** The items that fall on players and mobs near an ominous spawner. */
	public static final String OMINOUS_TRIAL_POTIONS = TRIAL_SPAWNER + "ominous_potions";
	public static final String OMINOUS_TRIAL_PROJECTILES = TRIAL_SPAWNER + "ominous_projectiles";

	private static final String VAULT = "etfuturum:vault/";
	private static final String VAULT_OMINOUS = "etfuturum:ominous_vault/";
	private static final String COMMON = "common";
	private static final String RARE = "rare";
	private static final String UNIQUE = "unique";

	private static final int RARE_CHANCE = 8;
	private static final int FIRST_ROLL_WEIGHT = 10;
	private static final int MAX_COMMON_ROLLS = 3;
	private static final float UNIQUE_CHANCE = 0.25F;
	private static final float OMINOUS_UNIQUE_CHANCE = 0.75F;
	private static final int SHIPWRECK_WEIGHT = 5;

	private StructureLoot() {
	}

	public static void init() {
		if (ConfigBlocksItems.enableSuspiciousBlocks) {
			initArchaeology();
		}
		if (ConfigBlocksItems.enableTrialChamberBlocks) {
			initTrialSpawner();
			initVault();
			initOminousVault();
		}
		if (ModItems.SMITHING_TEMPLATE.isEnabled()) {
			initChests();
		}
	}

	/**
	 * The chests have more rolls than the ones of new versions, so the weights only come close to the chances there.
	 */
	private static void initChests() {
		addChestTemplate(ChestGenHooks.PYRAMID_JUNGLE_CHEST, TrimPattern.WILD, 8);
		addChestTemplate(ChestGenHooks.PYRAMID_DESERT_CHEST, TrimPattern.DUNE, 3);
		addChestTemplate(EtFuturum.NETHER_FORTRESS, TrimPattern.RIB, 2);
		addChestTemplate(ChestGenHooks.STRONGHOLD_LIBRARY, TrimPattern.EYE, 40);
		addChestTemplate(ChestGenHooks.STRONGHOLD_CORRIDOR, TrimPattern.EYE, 4);
		addChestTemplate(WorldGenShipwreck.SHIPWRECK_TREASURE, TrimPattern.COAST, SHIPWRECK_WEIGHT);
		addChestTemplate(WorldGenShipwreck.SHIPWRECK_SUPPLY, TrimPattern.COAST, SHIPWRECK_WEIGHT);
	}

	private static void addChestTemplate(String chest, TrimPattern pattern, int weight) {
		ChestGenHooks.addItem(chest, new WeightedRandomChestContent(ItemSmithingTemplate.newStack(pattern, 1), 1, 1, weight));
	}

	private static void addTemplates(String category, int weight, TrimPattern... patterns) {
		if (ModItems.SMITHING_TEMPLATE.isEnabled()) {
			for (TrimPattern pattern : patterns) {
				add(category, ItemSmithingTemplate.newStack(pattern, 1), 1, 1, weight);
			}
		}
	}

	private static void addBannerPattern(String category, int weight, ItemBannerPattern.Type type) {
		if (ModItems.BANNER_PATTERN.isEnabled()) {
			add(category, ModItems.BANNER_PATTERN.newItemStack(1, type.ordinal()), 1, 1, weight);
		}
	}

	private static void initArchaeology() {
		addSherds(DESERT_PYRAMID, "archer", "miner", "prize", "skull");
		add(DESERT_PYRAMID, 1, Items.diamond, Item.getItemFromBlock(Blocks.tnt), Items.gunpowder, Items.emerald);

		addSherds(DESERT_WELL, "arms_up", "arms_up", "brewer", "brewer");
		add(DESERT_WELL, 1, Items.brick, Items.emerald, Items.stick);
		if (ModItems.SUSPICIOUS_STEW.isEnabled()) {
			addContent(DESERT_WELL, new StewContent(1));
		}

		addSherds(OCEAN_RUIN_COLD, "blade", "explorer", "mourner", "plenty");
		addSherds(OCEAN_RUIN_WARM, "angler", "shelter", "snort");
		if (ModBlocks.SNIFFER_EGG.isEnabled()) {
			add(OCEAN_RUIN_WARM, ModBlocks.SNIFFER_EGG.newItemStack(), 1, 1, 1);
		}
		for (String ruin : new String[]{OCEAN_RUIN_COLD, OCEAN_RUIN_WARM}) {
			add(ruin, 1, Items.iron_axe);
			add(ruin, 2, Items.emerald, Items.wheat, Items.wooden_hoe, Items.coal, Items.gold_nugget);
		}

		addSherds(TRAIL_RUINS_RARE, "burn", "danger", "friend", "heart", "heartbreak", "howl", "sheaf");
		addTemplates(TRAIL_RUINS_RARE, 1, TrimPattern.WAYFINDER, TrimPattern.RAISER, TrimPattern.SHAPER, TrimPattern.HOST);
		add(TRAIL_RUINS_RARE, 1, ModItems.RELIC_RECORD);
		add(TRAIL_RUINS_COMMON, 2, Items.emerald, Items.wheat, Items.wooden_hoe, Item.getItemFromBlock(Blocks.clay), Items.brick);
		for (int dye : new int[]{11, 12, 14}) {
			add(TRAIL_RUINS_COMMON, new ItemStack(Items.dye, 1, dye), 1, 1, 2);
		}
		boolean newDyes = ModItems.DYE.isEnabled();
		add(TRAIL_RUINS_COMMON, newDyes ? ModItems.DYE.newItemStack(1, 0) : new ItemStack(Items.dye, 1, 15), 1, 1, 2); //White
		add(TRAIL_RUINS_COMMON, newDyes ? ModItems.DYE.newItemStack(1, 1) : new ItemStack(Items.dye, 1, 4), 1, 1, 2); //Blue
		if (ModBlocks.CANDLE.isEnabled()) {
			for (ModBlocks candle : new ModBlocks[]{ModBlocks.RED_CANDLE, ModBlocks.GREEN_CANDLE, ModBlocks.PURPLE_CANDLE, ModBlocks.BROWN_CANDLE}) {
				add(TRAIL_RUINS_COMMON, candle.newItemStack(), 1, 1, 2);
			}
		}
		for (int pane : new int[]{2, 6, 11, 3, 14, 4, 10}) {
			add(TRAIL_RUINS_COMMON, new ItemStack(Blocks.stained_glass_pane, 1, pane), 1, 1, 1);
		}
		if (ModBlocks.OAK_HANGING_SIGN.isEnabled()) {
			add(TRAIL_RUINS_COMMON, ModBlocks.SPRUCE_HANGING_SIGN.newItemStack(), 1, 1, 1);
			add(TRAIL_RUINS_COMMON, ModBlocks.OAK_HANGING_SIGN.newItemStack(), 1, 1, 1);
		}
		add(TRAIL_RUINS_COMMON, 1, Items.gold_nugget, Items.coal, Items.wheat_seeds, Item.getItemFromBlock(Blocks.deadbush), Items.flower_pot, Items.string, Items.lead);
		add(TRAIL_RUINS_COMMON, 1, ModItems.BEETROOT_SEEDS);
	}

	private static void initTrialSpawner() {
		add(TRIAL_KEY, ModItems.TRIAL_KEY.newItemStack(), 1, 1, 1);
		add(TRIAL_CONSUMABLES, new ItemStack(Items.cooked_chicken), 1, 1, 3);
		add(TRIAL_CONSUMABLES, new ItemStack(Items.bread), 1, 3, 3);
		add(TRIAL_CONSUMABLES, new ItemStack(Items.baked_potato), 1, 3, 2);
		add(TRIAL_CONSUMABLES, new ItemStack(Items.potionitem, 1, 8193), 1, 1, 1); //Regeneration
		add(TRIAL_CONSUMABLES, new ItemStack(Items.potionitem, 1, 8194), 1, 1, 1); //Swiftness

		add(OMINOUS_TRIAL_KEY, ModItems.OMINOUS_TRIAL_KEY.newItemStack(), 1, 1, 1);
		add(OMINOUS_TRIAL_CONSUMABLES, new ItemStack(Items.cooked_beef), 1, 2, 3);
		add(OMINOUS_TRIAL_CONSUMABLES, new ItemStack(Items.baked_potato), 2, 4, 3);
		add(OMINOUS_TRIAL_CONSUMABLES, new ItemStack(Items.golden_carrot), 1, 2, 2);
		add(OMINOUS_TRIAL_CONSUMABLES, new ItemStack(Items.potionitem, 1, 8193), 1, 1, 1); //Regeneration
		add(OMINOUS_TRIAL_CONSUMABLES, new ItemStack(Items.potionitem, 1, 8201), 1, 1, 1); //Strength

		if (ModItems.LINGERING_POTION.isEnabled()) {
			add(OMINOUS_TRIAL_POTIONS, ModItems.LINGERING_POTION.newItemStack(1, 8201), 1, 1, 1); //Strength
			add(OMINOUS_TRIAL_POTIONS, ModItems.LINGERING_POTION.newItemStack(1, 8194), 1, 1, 1); //Swiftness
			if (ModPotions.slowFalling != null) {
				add(OMINOUS_TRIAL_POTIONS, ModItems.LINGERING_POTION.newItemStack(1, 8199), 1, 1, 1); //Slow falling
			}
			for (ModernPotion potion : new ModernPotion[]{ModernPotion.WIND_CHARGED, ModernPotion.OOZING, ModernPotion.WEAVING, ModernPotion.INFESTED}) {
				if (potion.isEnabled()) {
					add(OMINOUS_TRIAL_POTIONS, ModItems.LINGERING_POTION.newItemStack(1, potion.getMetadata(false)), 1, 1, 1);
				}
			}
		}
		add(OMINOUS_TRIAL_PROJECTILES, new ItemStack(Items.arrow), 1, 1, 1);
		if (ModItems.TIPPED_ARROW.isEnabled()) {
			add(OMINOUS_TRIAL_PROJECTILES, ModItems.TIPPED_ARROW.newItemStack(1, 8196), 1, 1, 1); //Poison
			add(OMINOUS_TRIAL_PROJECTILES, getStrongSlownessArrow(), 1, 1, 1);
		}
		add(OMINOUS_TRIAL_PROJECTILES, new ItemStack(Items.fire_charge), 1, 3, 1);
		if (ModItems.WIND_CHARGE.isEnabled()) {
			add(OMINOUS_TRIAL_PROJECTILES, ModItems.WIND_CHARGE.newItemStack(), 1, 3, 1);
		}
	}

	/**
	 * Potions of this strength don't exist in this version.
	 */
	private static ItemStack getStrongSlownessArrow() {
		ItemStack arrow = ModItems.TIPPED_ARROW.newItemStack(1, 8234);
		NBTTagList effects = new NBTTagList();
		effects.appendTag(new PotionEffect(Potion.moveSlowdown.id, 50, 3).writeCustomPotionEffectToNBT(new NBTTagCompound()));
		arrow.setTagInfo("CustomPotionEffects", effects);
		return arrow;
	}

	private static void initVault() {
		String common = VAULT + COMMON;
		add(common, new ItemStack(Items.arrow), 2, 8, 4);
		if (ModItems.TIPPED_ARROW.isEnabled()) {
			add(common, ModItems.TIPPED_ARROW.newItemStack(1, 8196), 2, 8, 4); //Poison
		}
		add(common, new ItemStack(Items.emerald), 2, 4, 4);
		add(common, new ItemStack(Items.iron_ingot), 1, 4, 3);
		if (ModItems.WIND_CHARGE.isEnabled()) {
			add(common, ModItems.WIND_CHARGE.newItemStack(), 1, 3, 3);
			add(common, ModItems.WIND_CHARGE.newItemStack(), 4, 12, 1);
		}
		if (ModItems.HONEY_BOTTLE.isEnabled()) {
			add(common, ModItems.HONEY_BOTTLE.newItemStack(), 1, 2, 3);
		}
		for (int level = 0; level < 2; level++) {
			add(common, ModItems.OMINOUS_BOTTLE.newItemStack(1, level), 1, 1, 1);
		}
		add(common, new ItemStack(Items.diamond), 1, 2, 1);

		String rare = VAULT + RARE;
		add(rare, new ItemStack(Items.emerald), 2, 4, 3);
		if (ModItems.SHIELD.isEnabled()) {
			addContent(rare, new DamagedContent(ModItems.SHIELD.get(), 0.5F, 1.0F, 3));
		}
		addEnchanted(rare, Items.bow, 5, 15, 3);
		if (ModItems.CROSSBOW.isEnabled()) {
			addEnchanted(rare, ModItems.CROSSBOW.get(), 5, 20, 2);
		}
		addEnchanted(rare, Items.iron_axe, 0, 10, 2);
		addEnchanted(rare, Items.iron_chestplate, 0, 10, 2);
		add(rare, new ItemStack(Items.golden_carrot), 1, 2, 2);
		addBook(rare, 2, Enchantment.sharpness, Enchantment.baneOfArthropods, Enchantment.efficiency, Enchantment.fortune, Enchantment.silkTouch, Enchantment.featherFalling);
		addBook(rare, 2, ModEnchantments.riptide, ModEnchantments.loyalty, ModEnchantments.channeling, ModEnchantments.impaling, ModEnchantments.mending);
		addEnchanted(rare, Items.diamond_chestplate, 5, 15, 1);
		addEnchanted(rare, Items.diamond_axe, 5, 15, 1);

		String unique = VAULT + UNIQUE;
		add(unique, new ItemStack(Items.golden_apple), 1, 1, 4);
		add(unique, 2, ModItems.PRECIPICE_RECORD);
		addTemplates(unique, 3, TrimPattern.BOLT);
		addBannerPattern(unique, 2, ItemBannerPattern.Type.GUSTER);
		add(unique, 1, ModItems.TRIDENT);
	}

	private static void initOminousVault() {
		String common = VAULT_OMINOUS + COMMON;
		add(common, new ItemStack(Items.emerald), 4, 10, 15);
		if (ModItems.WIND_CHARGE.isEnabled()) {
			add(common, ModItems.WIND_CHARGE.newItemStack(), 8, 12, 12);
		}
		if (ModItems.TIPPED_ARROW.isEnabled()) {
			add(common, getStrongSlownessArrow(), 4, 12, 9);
		}
		add(common, new ItemStack(Items.diamond), 2, 3, 6);
		for (int level = 2; level < 5; level++) {
			add(common, ModItems.OMINOUS_BOTTLE.newItemStack(1, level), 1, 1, 1);
		}

		String rare = VAULT_OMINOUS + RARE;
		add(rare, new ItemStack(Blocks.emerald_block), 1, 1, 5);
		add(rare, new ItemStack(Blocks.iron_block), 1, 1, 4);
		if (ModItems.CROSSBOW.isEnabled()) {
			addEnchanted(rare, ModItems.CROSSBOW.get(), 5, 20, 4);
		}
		add(rare, new ItemStack(Items.golden_apple), 1, 1, 3);
		addEnchanted(rare, Items.diamond_axe, 10, 20, 3);
		addEnchanted(rare, Items.diamond_chestplate, 10, 20, 3);
		addBook(rare, 2, Enchantment.knockback, Enchantment.punch, Enchantment.smite, Enchantment.looting, ModEnchantments.multishot);
		addBook(rare, 2, ModEnchantments.breach, ModEnchantments.density);
		if (ModEnchantments.windBurst != null) {
			addContent(rare, new BookContent(Collections.singletonList(ModEnchantments.windBurst), 1, 2));
		}
		add(rare, new ItemStack(Blocks.diamond_block), 1, 1, 1);

		String unique = VAULT_OMINOUS + UNIQUE;
		add(unique, new ItemStack(Items.golden_apple, 1, 1), 1, 1, 3);
		add(unique, 1, ModItems.CREATOR_RECORD);
		addTemplates(unique, 3, TrimPattern.FLOW);
		addBannerPattern(unique, 2, ItemBannerPattern.Type.FLOW);
		if (ModBlocks.HEAVY_CORE.isEnabled()) {
			add(unique, ModBlocks.HEAVY_CORE.newItemStack(), 1, 1, 1);
		}
	}

	private static String getVault(boolean ominous) {
		return ominous ? VAULT_OMINOUS : VAULT;
	}

	/**
	 * @return What a player gets from a vault
	 */
	public static List<ItemStack> rollVault(boolean ominous, Random random) {
		String vault = getVault(ominous);
		List<ItemStack> result = new ArrayList<>(LootCategory.roll(vault + (random.nextInt(FIRST_ROLL_WEIGHT) < RARE_CHANCE ? RARE : COMMON), random));
		for (int i = random.nextInt(MAX_COMMON_ROLLS); i >= 0; i--) {
			result.addAll(LootCategory.roll(vault + COMMON, random));
		}
		if (random.nextFloat() < (ominous ? OMINOUS_UNIQUE_CHANCE : UNIQUE_CHANCE)) {
			result.addAll(LootCategory.roll(vault + UNIQUE, random));
		}
		return result;
	}

	private static void addSherds(String category, String... patterns) {
		if (ModItems.POTTERY_SHERD.isEnabled()) {
			for (String pattern : patterns) {
				add(category, ItemPotterySherd.getItem(pattern), 1, 1, 1);
			}
		}
	}

	private static void add(String category, int weight, Item... items) {
		for (Item item : items) {
			add(category, new ItemStack(item), 1, 1, weight);
		}
	}

	private static void add(String category, int weight, ModItems item) {
		if (item.isEnabled()) {
			add(category, item.newItemStack(), 1, 1, weight);
		}
	}

	private static void addEnchanted(String category, Item item, int minLevel, int maxLevel, int weight) {
		addContent(category, new EnchantedContent(item, minLevel, maxLevel, weight));
	}

	/**
	 * @param enchantments Of which the book has one, null for those that are disabled
	 */
	private static void addBook(String category, int weight, Enchantment... enchantments) {
		List<Enchantment> enabled = new ArrayList<>();
		for (Enchantment enchantment : enchantments) {
			if (enchantment != null) {
				enabled.add(enchantment);
			}
		}
		if (!enabled.isEmpty()) {
			addContent(category, new BookContent(enabled, Integer.MAX_VALUE, weight));
		}
	}

	private static void add(String category, ItemStack stack, int min, int max, int weight) {
		addContent(category, new WeightedRandomChestContent(stack, min, max, weight));
	}

	private static void addContent(String category, WeightedRandomChestContent content) {
		ChestGenHooks loot = ChestGenHooks.getInfo(category);
		loot.setMin(1);
		loot.setMax(1);
		loot.addItem(content);
	}

	/**
	 * An item that is enchanted like in an enchanting table.
	 */
	private static class EnchantedContent extends WeightedRandomChestContent {

		private final int minLevel;
		private final int maxLevel;

		private EnchantedContent(Item item, int minLevel, int maxLevel, int weight) {
			super(new ItemStack(item), 1, 1, weight);
			this.minLevel = minLevel;
			this.maxLevel = maxLevel;
		}

		@Override
		protected ItemStack[] generateChestContent(Random random, IInventory inventory) {
			ItemStack[] stacks = super.generateChestContent(random, inventory);
			for (int i = 0; i < stacks.length; i++) {
				stacks[i] = LootEnchanter.enchant(stacks[i], MathHelper.getRandomIntegerInRange(random, minLevel, maxLevel), random);
			}
			return stacks;
		}
	}

	/**
	 * A book with a random level of one of some enchantments.
	 */
	private static class BookContent extends WeightedRandomChestContent {

		private final List<Enchantment> enchantments;
		private final int maxLevel;

		private BookContent(List<Enchantment> enchantments, int maxLevel, int weight) {
			//Forge gives entries for enchanted books a random enchantment
			super(new ItemStack(Items.book), 1, 1, weight);
			this.enchantments = enchantments;
			this.maxLevel = maxLevel;
		}

		@Override
		protected ItemStack[] generateChestContent(Random random, IInventory inventory) {
			Enchantment enchantment = enchantments.get(random.nextInt(enchantments.size()));
			int level = 1 + random.nextInt(Math.min(maxLevel, enchantment.getMaxLevel()));
			return new ItemStack[]{Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(enchantment, level))};
		}
	}

	/**
	 * An item that was used before.
	 */
	private static class DamagedContent extends WeightedRandomChestContent {

		private final float minLeft;
		private final float maxLeft;

		private DamagedContent(Item item, float minLeft, float maxLeft, int weight) {
			super(new ItemStack(item), 1, 1, weight);
			this.minLeft = minLeft;
			this.maxLeft = maxLeft;
		}

		@Override
		protected ItemStack[] generateChestContent(Random random, IInventory inventory) {
			ItemStack[] stacks = super.generateChestContent(random, inventory);
			for (ItemStack stack : stacks) {
				float left = minLeft + random.nextFloat() * (maxLeft - minLeft);
				stack.setItemDamage((int) ((1.0F - left) * stack.getMaxDamage()));
			}
			return stacks;
		}
	}

	/**
	 * A suspicious stew with one of the effects that archaeologists find.
	 */
	private static class StewContent extends WeightedRandomChestContent {

		private static final Potion[] EFFECTS = {Potion.nightVision, Potion.jump, Potion.weakness, Potion.blindness, Potion.poison, Potion.field_76443_y/*saturation*/};
		/** The shortest and the longest time of each in seconds. */
		private static final int[][] SECONDS = {{7, 10}, {7, 10}, {6, 8}, {5, 7}, {10, 20}, {7, 10}};

		private StewContent(int weight) {
			super(ModItems.SUSPICIOUS_STEW.newItemStack(), 1, 1, weight);
		}

		@Override
		protected ItemStack[] generateChestContent(Random random, IInventory inventory) {
			ItemStack[] stacks = super.generateChestContent(random, inventory);
			for (ItemStack stack : stacks) {
				int i = random.nextInt(EFFECTS.length);
				NBTTagCompound effect = new NBTTagCompound();
				effect.setByte(ItemSuspiciousStew.stewEffect, (byte) EFFECTS[i].id);
				effect.setInteger(ItemSuspiciousStew.stewEffectDuration, 20 * MathHelper.getRandomIntegerInRange(random, SECONDS[i][0], SECONDS[i][1]));
				NBTTagList effects = new NBTTagList();
				effects.appendTag(effect);
				stack.setTagInfo(ItemSuspiciousStew.effectsList, effects);
			}
			return stacks;
		}
	}
}
