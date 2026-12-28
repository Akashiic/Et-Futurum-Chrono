package ganymedes01.etfuturum.client.gui.creative;

import com.google.common.collect.Sets;
import cpw.mods.fml.common.registry.GameData;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.items.ModernPaintings;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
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
import java.util.Collections;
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
	private static final int MAX_FLIGHT = 3;

	private static List<Entry> entries;

	private final Map<ModernCreativeTab, List<ItemStack>> tabs = new EnumMap<>(ModernCreativeTab.class);
	private final Map<Item, List<ItemStack>> variants = new HashMap<>();
	/** The items and metadata that already have a tab */
	private final Set<Long> placed = Sets.newHashSet();

	public CreativeTabItems() {
		for (ModernCreativeTab tab : ModernCreativeTab.values()) {
			tabs.put(tab, new ArrayList<>());
		}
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
		Item item = GameData.getItemRegistry().getObject(entry.id);
		if (item == null) {
			return;
		}
		List<ItemStack> tab = tabs.get(entry.tab);
		if (entry.tab == ModernCreativeTab.OPERATOR) {
			//They have no tab, so that nobody finds them if this one is turned off
			addOperatorItem(item, entry, tab);
			return;
		}
		if (item instanceof ItemFirework) {
			addFireworks(item, tab);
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
	 * The items that are only in the old tabs, which are from other mods or don't exist in newer versions, and all the spawn eggs.
	 */
	private void addOtherItems() {
		List<ItemStack> eggs = new ArrayList<>();
		for (Object object : Item.itemRegistry) {
			Item item = (Item) object;
			if (item == null || item.getCreativeTab() == null) {
				continue;
			}
			if (isSpawnEgg(item)) {
				eggs.addAll(getVariants(item));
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
		Collections.sort(eggs, Comparator.comparing(ItemStack::getDisplayName));
		tabs.get(ModernCreativeTab.SPAWN_EGGS).addAll(eggs);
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
		for (Enchantment enchantment : Enchantment.enchantmentsList) {
			if (enchantment != null && enchantment.type != null) {
				ItemStack book = Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(enchantment, enchantment.getMaxLevel()));
				tabs.get(ModernCreativeTab.INGREDIENTS).add(book);
			}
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

	private static ModernCreativeTab getByName(String name) {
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

		private Entry(ModernCreativeTab tab, String line) {
			this.tab = tab;
			String[] parts = line.split(" ");
			id = parts[0];
			if (parts[1].equals("*")) {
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
