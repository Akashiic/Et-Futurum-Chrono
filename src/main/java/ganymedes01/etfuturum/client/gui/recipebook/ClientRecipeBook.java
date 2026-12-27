package ganymedes01.etfuturum.client.gui.recipebook;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.network.RecipeBookSettingsMessage;
import ganymedes01.etfuturum.network.RecipeBookSyncMessage;
import ganymedes01.etfuturum.recipebook.AvailableItems;
import ganymedes01.etfuturum.recipebook.BookRecipe;
import ganymedes01.etfuturum.recipebook.ItemKeys;
import ganymedes01.etfuturum.recipebook.KnownItems;
import ganymedes01.etfuturum.recipebook.RecipeBook;
import ganymedes01.etfuturum.recipebook.RecipeBookType;
import ganymedes01.etfuturum.recipebook.RecipeGrid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What the player knows about the recipes, as the server told it.
 */
public final class ClientRecipeBook {

	/** Things that exist in many kinds of wood share a button. */
	private static final Set<String> GROUPS = new HashSet<>(Arrays.asList("plankWood", "slabWood", "stairWood", "doorWood", "trapdoorWood", "fenceWood",
			"fenceGateWood", "buttonWood", "pressurePlateWood"));

	private static final KnownItems ITEMS = new KnownItems();
	/** The connection that the known items belong to. In other servers there is no book until they say that they have it. */
	private static NetHandlerPlayClient connection;
	private static boolean showsEverything;
	private static int settings;

	private static RecipeBook recipes;
	private static final Map<RecipeBookType, List<RecipeGroup>> GROUPS_BY_TYPE = new EnumMap<>(RecipeBookType.class);
	private static final Map<BookRecipe, RecipeGroup.Entry> ENTRIES = new IdentityHashMap<>();
	private static final Map<List<ItemStack>, List<ItemStack>> EXAMPLES = new IdentityHashMap<>();
	/** It changes when recipes are unlocked. */
	private static int version;

	private ClientRecipeBook() {
	}

	public static void receive(RecipeBookSyncMessage message) {
		if (message.isFirst) {
			ITEMS.clear();
			connection = Minecraft.getMinecraft().getNetHandler();
			showsEverything = message.showsEverything;
			settings = message.settings;
			recipes = null;
			for (int key : message.items) {
				ITEMS.add(key);
			}
			return;
		}
		update();
		List<BookRecipe> unlocked = new ArrayList<>();
		for (int key : message.items) {
			ITEMS.add(key);
			for (BookRecipe recipe : recipes.getRecipesWith(ItemKeys.getItem(key))) {
				RecipeGroup.Entry entry = ENTRIES.get(recipe);
				if (!entry.isKnown && ITEMS.unlocks(recipe)) {
					entry.isKnown = true;
					entry.isNew = true;
					unlocked.add(recipe);
				}
			}
		}
		if (!unlocked.isEmpty()) {
			version++;
			RecipeToast.INSTANCE.show(unlocked);
		}
	}

	static boolean isAvailable() {
		return ModernGuis.areActive() && connection != null && connection == Minecraft.getMinecraft().getNetHandler();
	}

	/**
	 * @return A number that is another one after the recipes or what the player knows about them have changed.
	 */
	static int update() {
		RecipeBook book = RecipeBook.get();
		if (book != recipes) {
			recipes = book;
			createGroups();
			version++;
		}
		return version;
	}

	private static void createGroups() {
		GROUPS_BY_TYPE.clear();
		ENTRIES.clear();
		EXAMPLES.clear();
		Map<Object, RecipeGroup> groups = new HashMap<>();
		for (RecipeBookType type : RecipeBookType.VALUES) {
			GROUPS_BY_TYPE.put(type, new ArrayList<>());
		}
		for (BookRecipe recipe : recipes.getRecipes()) {
			RecipeCategory category = RecipeCategory.of(recipe);
			RecipeGroup group = groups.computeIfAbsent(getGroupKey(recipe, category), key -> {
				RecipeGroup created = new RecipeGroup(category);
				GROUPS_BY_TYPE.get(recipe.type).add(created);
				return created;
			});
			RecipeGroup.Entry entry = new RecipeGroup.Entry(recipe);
			entry.isKnown = showsEverything || ITEMS.unlocks(recipe);
			group.entries.add(entry);
			ENTRIES.put(recipe, entry);
		}
	}

	private static Object getGroupKey(BookRecipe recipe, RecipeCategory category) {
		ItemStack output = recipe.output;
		if (recipe.type == RecipeBookType.CRAFTING) {
			for (int id : OreDictionary.getOreIDs(output)) {
				String name = OreDictionary.getOreName(id);
				if (GROUPS.contains(name)) {
					return Arrays.asList(name, category);
				}
			}
		}
		return Arrays.asList(recipe.type, output.getItem(), output.getItemDamage(), output.getTagCompound(), category);
	}

	static List<RecipeGroup> getGroups(RecipeBookType type) {
		return GROUPS_BY_TYPE.get(type);
	}

	static BookRecipe getRecipe(long id) {
		update();
		return recipes.getRecipe(id);
	}

	/**
	 * Finds what can be made now.
	 */
	static void updateCraftable(AvailableItems available, RecipeGrid grid) {
		for (RecipeGroup.Entry entry : ENTRIES.values()) {
			entry.isCraftable = false;
		}
		for (int i = 0; i < available.size(); i++) {
			for (BookRecipe recipe : recipes.getRecipesWith(ItemKeys.getItem(available.getKey(i)))) {
				RecipeGroup.Entry entry = ENTRIES.get(recipe);
				if (entry.isKnown && !entry.isCraftable && grid.fits(recipe)) {
					entry.isCraftable = available.choose(recipe, 1) != null;
				}
			}
		}
		for (RecipeGroup group : GROUPS_BY_TYPE.get(grid.type)) {
			group.update(grid);
		}
	}

	/**
	 * @return What an ingredient can be, with all the kinds of the items for which any kind is good.
	 */
	static List<ItemStack> getExamples(List<ItemStack> ingredient) {
		return EXAMPLES.computeIfAbsent(ingredient, ClientRecipeBook::createExamples);
	}

	private static List<ItemStack> createExamples(List<ItemStack> ingredient) {
		List<ItemStack> examples = new ArrayList<>();
		for (ItemStack stack : ingredient) {
			if (stack.getItemDamage() != OreDictionary.WILDCARD_VALUE) {
				examples.add(stack);
				continue;
			}
			List<ItemStack> kinds = new ArrayList<>();
			if (stack.getHasSubtypes()) {
				Item item = stack.getItem();
				try {
					item.getSubItems(item, CreativeTabs.tabAllSearch, kinds);
				} catch (RuntimeException e) {
					kinds.clear();
				}
				kinds.removeAll(Collections.singleton(null));
			}
			if (kinds.isEmpty()) {
				kinds.add(new ItemStack(stack.getItem()));
			}
			examples.addAll(kinds);
		}
		return examples;
	}

	static boolean isOpen(RecipeBookType type) {
		return (settings & type.getOpenFlag()) != 0;
	}

	static boolean isFiltering(RecipeBookType type) {
		return (settings & type.getFilterFlag()) != 0;
	}

	static void toggleOpen(RecipeBookType type) {
		toggle(type.getOpenFlag());
	}

	static void toggleFilter(RecipeBookType type) {
		toggle(type.getFilterFlag());
	}

	private static void toggle(int flag) {
		settings ^= flag;
		EtFuturum.networkWrapper.sendToServer(new RecipeBookSettingsMessage(settings));
	}
}
