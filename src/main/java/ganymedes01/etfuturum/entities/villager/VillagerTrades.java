package ganymedes01.etfuturum.entities.villager;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.items.ItemSuspiciousStew;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.world.map.ExplorationMaps;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraft.village.MerchantRecipe;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * What villagers can trade at each level, read from a file.
 */
public final class VillagerTrades {

	private static final String FILE = "/assets/" + Reference.MOD_ID + "/villager_trades.txt";
	private static final int TRADES_PER_LEVEL = 2;
	/** How often trades of this version can be used at first. */
	private static final int VANILLA_USES = 7;
	private static final String MAP_OPTION = "shows=";
	private static final int MAP_ZOOM = 2;
	/** How far maps for sale search. */
	private static final int MAP_RADIUS = 100;
	private static final int MIN_ENCHANTING_LEVEL = 5;
	private static final int MAX_ENCHANTING_LEVEL = 19;
	/** The potions of this version, also the long and the strong ones. */
	private static final int[] POTIONS = {8193, 8194, 8195, 8196, 8197, 8198, 8200, 8201, 8202, 8204, 8205, 8206, 8225, 8226, 8228, 8229, 8233, 8236, 8257, 8258, 8259, 8260,
			8262, 8264, 8265, 8266, 8269, 8270};

	private static final Map<VillagerJob, List<Entry>> TRADES = new EnumMap<>(VillagerJob.class);

	private VillagerTrades() {
	}

	/**
	 * Once all items exist.
	 */
	public static void init() {
		TRADES.clear();
		List<Entry> trades = null;
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(VillagerTrades.class.getResourceAsStream(FILE), StandardCharsets.UTF_8))) {
			for (String line = reader.readLine(); line != null; line = reader.readLine()) {
				line = line.trim();
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				if (line.startsWith("[")) {
					trades = new ArrayList<>();
					TRADES.put(VillagerJob.byName(line.substring(1, line.length() - 1)), trades);
				} else {
					Entry.read(line, trades);
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException("Can't read " + FILE, e);
		}
	}

	/**
	 * @return What a villager offers in addition when it reaches a level
	 */
	public static List<MerchantRecipe> create(VillagerJob job, int level, String biome, EntityVillager villager) {
		Random random = villager.getRNG();
		List<Entry> choice = new ArrayList<>();
		for (Entry entry : TRADES.getOrDefault(job, new ArrayList<>())) {
			if (entry.level == level && (entry.biomes == null || entry.biomes.contains(biome))) {
				choice.add(entry);
			}
		}
		List<MerchantRecipe> offers = new ArrayList<>();
		while (offers.size() < TRADES_PER_LEVEL && !choice.isEmpty()) {
			MerchantRecipe offer = choice.remove(random.nextInt(choice.size())).create(villager);
			if (offer != null) {
				offers.add(offer);
			}
		}
		return offers;
	}

	private static final class Entry {

		private int level;
		private ItemStack wanted;
		private ItemStack alsoWanted;
		private ItemStack sold;
		private int uses;
		private int experience;
		private float discount = VillagerOffer.LOW_DISCOUNT;
		private String modifier = "";
		private Set<String> biomes;

		private static void read(String line, List<Entry> trades) {
			String[] parts = line.split(" *[:>|] *");
			String[] wanted = parts[1].split(" \\+ ");
			String[] options = parts[3].split(" ");
			List<String> colors = Arrays.asList("");
			for (String option : options) {
				if (option.startsWith("colors=")) {
					String names = option.substring(option.indexOf('=') + 1);
					colors = names.equals("all") ? TradeItems.COLORS : Arrays.asList(names.split(","));
				}
			}
			for (String color : colors) {
				Entry entry = new Entry();
				entry.level = Integer.parseInt(parts[0]);
				entry.wanted = readItem(wanted[0], color);
				entry.alsoWanted = wanted.length > 1 ? readItem(wanted[1], color) : null;
				entry.sold = options[options.length - 1].startsWith(MAP_OPTION) ? createMap(parts[2], options[options.length - 1]) : readItem(parts[2], color);
				entry.uses = Integer.parseInt(options[0]);
				entry.experience = Integer.parseInt(options[1]);
				for (int i = 2; i < options.length; i++) {
					entry.readOption(options[i]);
				}
				if (entry.wanted != null && entry.sold != null && (entry.alsoWanted != null || wanted.length == 1)) {
					trades.add(entry);
				}
			}
		}

		private void readOption(String option) {
			String value = option.substring(option.indexOf('=') + 1);
			if (option.startsWith("in=")) {
				biomes = new HashSet<>(Arrays.asList(value.split(",")));
			} else if (option.startsWith("discount=")) {
				discount = Float.parseFloat(value);
			} else if (!option.startsWith("colors=") && !option.startsWith(MAP_OPTION)) {
				modifier = option;
			}
		}

		private static ItemStack createMap(String name, String option) {
			return ConfigBlocksItems.enableExplorationMaps
					? ExplorationMaps.create(name, "#minecraft:on_" + name + "s", option.substring(MAP_OPTION.length()), MAP_ZOOM, MAP_RADIUS, true, null) : null;
		}

		private static ItemStack readItem(String text, String color) {
			int space = text.indexOf(' ');
			String name = text.substring(space + 1);
			ItemStack stack = name.startsWith("*_") ? TradeItems.findColored(color, name.substring(2)) : TradeItems.find(name);
			if (stack != null && space > 0) {
				stack.stackSize = Integer.parseInt(text.substring(0, space));
			}
			return stack;
		}

		/**
		 * @return null if this one can't be made
		 */
		private MerchantRecipe create(EntityVillager villager) {
			Random random = villager.getRNG();
			ItemStack price = wanted.copy();
			ItemStack result = ExplorationMaps.isUnlocated(sold) ? ExplorationMaps.locate(sold, villager.worldObj, villager) : sold.copy();
			if (result == null) {
				return null;
			}
			switch (modifier) {
				case "enchanted" -> {
					int enchantingLevel = MIN_ENCHANTING_LEVEL + random.nextInt(MAX_ENCHANTING_LEVEL - MIN_ENCHANTING_LEVEL + 1);
					result = EnchantmentHelper.addRandomEnchantment(random, result, enchantingLevel);
					if (!result.isItemEnchanted()) {
						return null;
					}
					price.stackSize += enchantingLevel;
				}
				case "random_book" -> {
					EnchantmentData enchantment = chooseEnchantment(random);
					if (enchantment == null) {
						return null;
					}
					result = Items.enchanted_book.getEnchantedItemStack(enchantment);
					int cost = 2 + random.nextInt(5 + enchantment.enchantmentLevel * 10) + 3 * enchantment.enchantmentLevel;
					price.stackSize += isTreasure(enchantment.enchantmentobj) ? cost * 2 : cost;
				}
				case "random_effect" -> addStewEffect(result, random);
				case "random_potion" -> result.setItemDamage(POTIONS[random.nextInt(POTIONS.length)]);
				case "random_dyes" -> dye(result, random);
				default -> {
				}
			}
			price.stackSize = MathHelper.clamp_int(price.stackSize, 1, price.getMaxStackSize());
			MerchantRecipe offer = new MerchantRecipe(price, alsoWanted == null ? null : alsoWanted.copy(), result);
			offer.func_82783_a/*increaseMaxTradeUses*/(uses - VANILLA_USES);
			((VillagerOffer) offer).etfuturum$init(experience, discount, true);
			return offer;
		}
	}

	private static EnchantmentData chooseEnchantment(Random random) {
		List<Enchantment> enchantments = new ArrayList<>();
		for (Enchantment enchantment : Enchantment.enchantmentsBookList) {
			if (enchantment != ModEnchantments.swiftSneak && enchantment != ModEnchantments.windBurst) {
				enchantments.add(enchantment);
			}
		}
		if (enchantments.isEmpty()) {
			return null;
		}
		Enchantment enchantment = enchantments.get(random.nextInt(enchantments.size()));
		return new EnchantmentData(enchantment, MathHelper.getRandomIntegerInRange(random, enchantment.getMinLevel(), enchantment.getMaxLevel()));
	}

	private static boolean isTreasure(Enchantment enchantment) {
		return enchantment == ModEnchantments.mending || enchantment == ModEnchantments.frostWalker;
	}

	private static void addStewEffect(ItemStack stew, Random random) {
		int[][] effects = {{Potion.nightVision.id, 100}, {Potion.jump.id, 160}, {Potion.weakness.id, 140}, {Potion.blindness.id, 120}, {Potion.poison.id, 280},
				{Potion.field_76443_y/*saturation*/.id, 7}};
		int[] effect = effects[random.nextInt(effects.length)];
		if (stew.getItem() != ModItems.SUSPICIOUS_STEW.get()) {
			return;
		}
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setByte(ItemSuspiciousStew.stewEffect, (byte) effect[0]);
		nbt.setInteger(ItemSuspiciousStew.stewEffectDuration, effect[1]);
		NBTTagList list = new NBTTagList();
		list.appendTag(nbt);
		stew.setTagInfo(ItemSuspiciousStew.effectsList, list);
	}

	/**
	 * Mixes one to three colors.
	 */
	private static void dye(ItemStack stack, Random random) {
		if (!(stack.getItem() instanceof ItemArmor armor) || armor.getArmorMaterial() != ItemArmor.ArmorMaterial.CLOTH) {
			return;
		}
		int dyes = 1 + (random.nextFloat() < 0.75F ? 1 : 0) + (random.nextFloat() < 0.75F ? 1 : 0);
		float[] sum = new float[3];
		float brightness = 0;
		for (int i = 0; i < dyes; i++) {
			float[] dye = EntitySheep.fleeceColorTable[random.nextInt(EntitySheep.fleeceColorTable.length)];
			for (int channel = 0; channel < sum.length; channel++) {
				sum[channel] += dye[channel] / dyes;
			}
			brightness += Math.max(dye[0], Math.max(dye[1], dye[2])) / dyes;
		}
		float scale = brightness / Math.max(sum[0], Math.max(sum[1], sum[2])) * 255;
		armor.func_82813_b/*setColor*/(stack, (int) (sum[0] * scale) << 16 | (int) (sum[1] * scale) << 8 | (int) (sum[2] * scale));
	}
}
