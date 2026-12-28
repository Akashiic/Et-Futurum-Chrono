package ganymedes01.etfuturum.client.gui.creative;

import com.google.common.collect.Sets;
import cpw.mods.fml.common.registry.GameData;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.ModernSpawnEggs;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.entities.OminousBanner;
import ganymedes01.etfuturum.items.ItemMobSpawnEgg;
import ganymedes01.etfuturum.items.ItemSuspiciousStew;
import ganymedes01.etfuturum.items.ModernPaintings;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.EntityList;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFirework;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Which items are in each {@link ModernCreativeTab}.
 */
public final class CreativeTabItems {

	private static final String FILE = "/assets/etfuturum/creative_tabs.txt";
	private static final String SPAWN_EGG = "spawn_egg";
	private static final String OMINOUS = "ominous";
	private static final String NO_TAB = "none";
	private static final int MAX_FLIGHT = 3;

	private static List<Entry> entries;

	private final Map<ModernCreativeTab, List<ItemStack>> tabs = new EnumMap<>(ModernCreativeTab.class);
	private final Map<Item, List<ItemStack>> variants = new HashMap<>();
	/** The items and metadata that already have a tab */
	private final Set<Long> placed = Sets.newHashSet();
	private final Map<String, ItemStack> eggs = new HashMap<>();
	private final List<ItemStack> otherEggs = new ArrayList<>();

	public CreativeTabItems() {
		for (ModernCreativeTab tab : ModernCreativeTab.values()) {
			tabs.put(tab, new ArrayList<>());
		}
		findSpawnEggs();
		for (Entry entry : getEntries()) {
			addEntry(entry);
		}
		addOtherItems();
		addEnchantedBooks();
	}

	public List<ItemStack> get(ModernCreativeTab tab) {
		return tabs.get(tab);
	}

	/**
	 * The tabs that have this item, to show them when it is found in the search.
	 */
	public List<ModernCreativeTab> getTabs(ItemStack stack) {
		List<ModernCreativeTab> found = new ArrayList<>();
		for (Map.Entry<ModernCreativeTab, List<ItemStack>> tab : tabs.entrySet()) {
			for (ItemStack other : tab.getValue()) {
				//The book of each level is not on the list, only the last one
				if (other.isItemEqual(stack) && (ItemStack.areItemStackTagsEqual(other, stack) || stack.getItem() == Items.enchanted_book)) {
					found.add(tab.getKey());
					break;
				}
			}
		}
		return found;
	}

	private void addEntry(Entry entry) {
		if (entry.tab == ModernCreativeTab.SPAWN_EGGS && entry.id.equals(SPAWN_EGG)) {
			ItemStack egg = eggs.get(entry.type);
			if (egg != null) {
				tabs.get(entry.tab).add(egg);
			}
			return;
		}
		Item item = GameData.getItemRegistry().getObject(entry.id);
		if (item == null) {
			return;
		}
		if (entry.tab == null) {
			placed.add((long) Item.getIdFromItem(item) << 32 | entry.minMetadata);
			return;
		}
		List<ItemStack> tab = tabs.get(entry.tab);
		if (entry.tab == ModernCreativeTab.OPERATOR) {
			//They have no tab, so that nobody finds them if this one is turned off
			addOperatorItem(item, entry, tab);
			return;
		}
		if (OMINOUS.equals(entry.type)) {
			ItemStack banner = OminousBanner.create();
			if (banner != null) {
				tab.add(banner);
			}
			return;
		}
		if (item instanceof ItemFirework) {
			addFireworks(item, tab);
		} else if (item instanceof ItemSuspiciousStew) {
			tab.addAll(ModRecipes.getSuspiciousStews());
			return;
		} else if (item.getCreativeTab() == null) {
			if (entry.id.startsWith("minecraft:")) {
				tab.add(new ItemStack(item, 1, entry.minMetadata));
			}
			return;
		}
		for (ItemStack stack : getVariants(item)) {
			int metadata = stack.getItemDamage();
			if (metadata >= entry.minMetadata && metadata <= entry.maxMetadata) {
				tab.add(stack.copy());
				placed.add(getKey(stack));
			}
		}
	}

	private static void addOperatorItem(Item item, Entry entry, List<ItemStack> tab) {
		if (item == Items.painting) {
			if (ConfigBlocksItems.enableNewPaintings) {
				tab.addAll(ModernPaintings.createOperatorItems());
			}
		} else {
			tab.add(new ItemStack(item, 1, entry.minMetadata));
		}
	}

	private static void addFireworks(Item item, List<ItemStack> tab) {
		for (byte flight = 1; flight <= MAX_FLIGHT; flight++) {
			ItemStack stack = new ItemStack(item);
			NBTTagCompound fireworks = new NBTTagCompound();
			fireworks.setByte("Flight", flight);
			stack.setTagCompound(new NBTTagCompound());
			stack.getTagCompound().setTag("Fireworks", fireworks);
			tab.add(stack);
		}
	}

	private List<ItemStack> getVariants(Item item) {
		List<ItemStack> stacks = variants.get(item);
		if (stacks == null) {
			stacks = new ArrayList<>();
			for (CreativeTabs tab : Sets.newLinkedHashSet(Arrays.asList(item.getCreativeTabs()))) {
				if (tab != null) {
					addVariants(item, tab, stacks);
				}
			}
			CreativeItemOrder.sort(item, stacks);
			variants.put(item, stacks);
		}
		return stacks;
	}

	private static void addVariants(Item item, CreativeTabs tab, List<ItemStack> stacks) {
		List<ItemStack> added = new ArrayList<>();
		item.getSubItems(item, tab, added);
		for (ItemStack stack : added) {
			if (stack != null && stack.getItem() != null) {
				stacks.add(stack);
			}
		}
	}

	/**
	 * Newer versions show no egg of the ender dragon and the wither, and have none of the illusioner.
	 */
	private void findSpawnEggs() {
		for (Object object : Item.itemRegistry) {
			Item item = (Item) object;
			if (item == null || item.getCreativeTab() == null || !isSpawnEgg(item)) {
				continue;
			}
			for (ItemStack egg : getVariants(item)) {
				String mob = null;
				if (item == Items.spawn_egg) {
					mob = ModernSpawnEggs.getMob(egg.getItemDamage());
				} else if (item instanceof ItemMobSpawnEgg) {
					mob = ItemMobSpawnEgg.getMob(egg);
				}
				if (mob != null) {
					eggs.put(mob, egg);
				} else if (item != Items.spawn_egg || !String.valueOf(EntityList.getStringFromID(egg.getItemDamage())).startsWith(Reference.MOD_ID + ".")) {
					otherEggs.add(egg);
				}
			}
		}
		otherEggs.sort(Comparator.comparing(ItemStack::getDisplayName));
	}

	/**
	 * The items that are only in the old tabs, which are from other mods or don't exist in newer versions.
	 */
	private void addOtherItems() {
		for (Object object : Item.itemRegistry) {
			Item item = (Item) object;
			if (item == null || item.getCreativeTab() == null || isSpawnEgg(item)) {
				continue;
			}
			for (CreativeTabs oldTab : item.getCreativeTabs()) {
				ModernCreativeTab tab = getTabFor(oldTab, item);
				if (tab == null) {
					continue;
				}
				List<ItemStack> stacks = new ArrayList<>();
				addVariants(item, oldTab, stacks);
				for (ItemStack stack : stacks) {
					if (!placed.contains(getKey(stack))) {
						tabs.get(tab).add(stack);
					}
				}
			}
		}
		tabs.get(ModernCreativeTab.SPAWN_EGGS).addAll(otherEggs);
	}

	private static boolean isSpawnEgg(Item item) {
		String id = GameData.getItemRegistry().getNameForObject(item);
		return item instanceof ItemMonsterPlacer || id != null && id.endsWith(SPAWN_EGG);
	}

	private static ModernCreativeTab getTabFor(CreativeTabs oldTab, Item item) {
		if (oldTab == CreativeTabs.tabBlock) {
			return ModernCreativeTab.BUILDING_BLOCKS;
		} else if (oldTab == CreativeTabs.tabDecorations) {
			return ModernCreativeTab.FUNCTIONAL_BLOCKS;
		} else if (oldTab == CreativeTabs.tabRedstone) {
			return ModernCreativeTab.REDSTONE_BLOCKS;
		} else if (oldTab == CreativeTabs.tabTransport || oldTab == CreativeTabs.tabTools) {
			return ModernCreativeTab.TOOLS;
		} else if (oldTab == CreativeTabs.tabCombat) {
			return ModernCreativeTab.COMBAT;
		} else if (oldTab == CreativeTabs.tabFood) {
			return ModernCreativeTab.FOOD_AND_DRINKS;
		} else if (oldTab == CreativeTabs.tabBrewing || oldTab == CreativeTabs.tabMaterials || oldTab == CreativeTabs.tabMisc) {
			return item instanceof ItemPotion || item instanceof ItemFood ? ModernCreativeTab.FOOD_AND_DRINKS : ModernCreativeTab.INGREDIENTS;
		}
		return null;
	}

	private void addEnchantedBooks() {
		for (Enchantment enchantment : CreativeItemOrder.getEnchantments()) {
			ItemStack book = Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(enchantment, enchantment.getMaxLevel()));
			tabs.get(ModernCreativeTab.INGREDIENTS).add(book);
		}
	}

	private static long getKey(ItemStack stack) {
		return (long) Item.getIdFromItem(stack.getItem()) << 32 | stack.getItemDamage() & 0xFFFFFFFFL;
	}

	private static List<Entry> getEntries() {
		if (entries == null) {
			entries = new ArrayList<>();
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(EtFuturum.class.getResourceAsStream(FILE), StandardCharsets.UTF_8))) {
				ModernCreativeTab tab = null;
				for (String line = reader.readLine(); line != null; line = reader.readLine()) {
					if (line.startsWith("[")) {
						tab = getByName(line.substring(1, line.length() - 1));
					} else if (!line.isEmpty() && !line.startsWith("#")) {
						entries.add(new Entry(tab, line));
					}
				}
			} catch (IOException e) {
				throw new IllegalStateException("Can't read " + FILE, e);
			}
		}
		return entries;
	}

	/**
	 * @return Null for the items that are in no tab
	 */
	private static ModernCreativeTab getByName(String name) {
		if (name.equals(NO_TAB)) {
			return null;
		}
		for (ModernCreativeTab tab : ModernCreativeTab.values()) {
			if (tab.name.equals(name)) {
				return tab;
			}
		}
		throw new IllegalArgumentException("There is no creative tab " + name);
	}

	private static class Entry {

		private final ModernCreativeTab tab;
		private final String id;
		private final int minMetadata;
		private final int maxMetadata;
		/** Instead of the metadata, for the mob of a spawn egg and the banner of raids, or null */
		private final String type;

		private Entry(ModernCreativeTab tab, String line) {
			this.tab = tab;
			String[] parts = line.split(" ");
			id = parts[0];
			type = Character.isLetter(parts[1].charAt(0)) ? parts[1] : null;
			if (type != null) {
				minMetadata = 0;
				maxMetadata = 0;
			} else if (parts[1].equals("*")) {
				minMetadata = 0;
				maxMetadata = Integer.MAX_VALUE;
			} else {
				String[] range = parts[1].split("-");
				minMetadata = Integer.parseInt(range[0]);
				maxMetadata = Integer.parseInt(range[range.length - 1]);
			}
		}
	}
}
