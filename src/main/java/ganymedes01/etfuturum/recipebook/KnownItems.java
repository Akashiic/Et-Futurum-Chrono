package ganymedes01.etfuturum.recipebook;

import gnu.trove.iterator.TIntIterator;
import gnu.trove.set.hash.TIntHashSet;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraftforge.oredict.OreDictionary;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The items that a player has had. They unlock the recipes that need them, so that the recipes themselves don't have to be saved.
 */
public final class KnownItems {

	private static final String STICKS = "stickWood";

	private final TIntHashSet keys = new TIntHashSet();
	private final TIntHashSet itemIds = new TIntHashSet();

	public boolean add(int key) {
		itemIds.add(ItemKeys.getItemId(key));
		return keys.add(key);
	}

	public void clear() {
		keys.clear();
		itemIds.clear();
	}

	public boolean isEmpty() {
		return keys.isEmpty();
	}

	public int[] toArray() {
		return keys.toArray();
	}

	private boolean contains(ItemStack stack) {
		if (stack.getItemDamage() == OreDictionary.WILDCARD_VALUE || !stack.getHasSubtypes()) {
			return itemIds.contains(Item.getIdFromItem(stack.getItem()));
		}
		return keys.contains(ItemKeys.get(stack));
	}

	/**
	 * One known ingredient is enough. Sticks only count for what is made of nothing else, or else they would unlock all the tools.
	 */
	public boolean unlocks(BookRecipe recipe) {
		boolean knowsSticks = false;
		for (List<ItemStack> ingredient : recipe.ingredients) {
			if (ingredient != null && containsAny(ingredient)) {
				if (!isStick(ingredient.get(0))) {
					return true;
				}
				knowsSticks = true;
			}
		}
		if (knowsSticks) {
			for (List<ItemStack> ingredient : recipe.ingredients) {
				if (ingredient != null && !isStick(ingredient.get(0))) {
					return false;
				}
			}
		}
		return knowsSticks;
	}

	private boolean containsAny(List<ItemStack> stacks) {
		for (ItemStack stack : stacks) {
			if (contains(stack)) {
				return true;
			}
		}
		return false;
	}

	private static boolean isStick(ItemStack stack) {
		int sticks = OreDictionary.getOreID(STICKS);
		for (int id : OreDictionary.getOreIDs(stack)) {
			if (id == sticks) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Saves the names of the items, because their numbers can change.
	 */
	NBTTagCompound write() {
		Map<String, TIntHashSet> damages = new HashMap<>();
		for (TIntIterator iterator = keys.iterator(); iterator.hasNext(); ) {
			int key = iterator.next();
			String name = Item.itemRegistry.getNameForObject(ItemKeys.getItem(key));
			if (name != null) {
				damages.computeIfAbsent(name, item -> new TIntHashSet()).add(ItemKeys.getDamage(key));
			}
		}
		NBTTagCompound tag = new NBTTagCompound();
		damages.forEach((name, values) -> tag.setTag(name, new NBTTagIntArray(values.toArray())));
		return tag;
	}

	void read(NBTTagCompound tag) {
		clear();
		for (Object name : tag.func_150296_c()) {
			Item item = (Item) Item.itemRegistry.getObject(name);
			if (item != null) {
				for (int damage : tag.getIntArray((String) name)) {
					add(ItemKeys.get(item, damage));
				}
			}
		}
	}
}
