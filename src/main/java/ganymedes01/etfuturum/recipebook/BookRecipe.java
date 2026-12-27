package ganymedes01.etfuturum.recipebook;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;

/**
 * A recipe in the form that the recipe book needs. The same recipe has the same id on the server and on the clients.
 */
public final class BookRecipe {

	public final long id;
	public final RecipeBookType type;
	public final ItemStack output;
	/** Of recipes with a shape. The others have 0. */
	public final int width;
	public final int height;
	/** What can be used in each slot, or null where it stays empty. */
	public final List<List<ItemStack>> ingredients;
	/** It is null for recipes of furnaces. */
	final IRecipe recipe;

	BookRecipe(RecipeBookType type, IRecipe recipe, ItemStack output, int width, int height, List<List<ItemStack>> ingredients) {
		this.type = type;
		this.recipe = recipe;
		this.output = output;
		this.width = width;
		this.height = height;
		this.ingredients = ingredients;
		long hash = mix(type.ordinal() * 31L + width * 7L + height);
		hash = mix(hash + getHash(output) + output.stackSize);
		for (List<ItemStack> ingredient : ingredients) {
			//What an ore dictionary name stands for can be in another order on the other side
			long sum = 0;
			if (ingredient != null) {
				for (ItemStack stack : ingredient) {
					sum += mix(getHash(stack));
				}
			}
			hash = mix(hash + sum);
		}
		id = hash;
	}

	private static long getHash(ItemStack stack) {
		return Item.itemRegistry.getNameForObject(stack.getItem()).hashCode() * 65537L + stack.getItemDamage();
	}

	private static long mix(long value) {
		value = (value ^ value >>> 30) * 0xBF58476D1CE4E5B9L;
		value = (value ^ value >>> 27) * 0x94D049BB133111EBL;
		return value ^ value >>> 31;
	}

	public boolean hasShape() {
		return width > 0;
	}

	public boolean fits(int gridWidth, int gridHeight) {
		return hasShape() ? width <= gridWidth && height <= gridHeight : ingredients.size() <= gridWidth * gridHeight;
	}

	/**
	 * @return Which slot of the grid each ingredient goes to. Small shapes go in the middle of the big grid.
	 */
	public int[] getGridSlots(int gridWidth, int gridHeight) {
		int[] slots = new int[ingredients.size()];
		int left = hasShape() && width < gridWidth / 2F ? (gridWidth - width) / 2 : 0;
		int top = hasShape() && height < gridHeight / 2F ? (gridHeight - height) / 2 : 0;
		for (int i = 0; i < slots.length; i++) {
			slots[i] = hasShape() ? (top + i / width) * gridWidth + left + i % width : i;
		}
		return slots;
	}

	public boolean accepts(int ingredient, int key) {
		Item item = ItemKeys.getItem(key);
		int damage = ItemKeys.getDamage(key);
		for (ItemStack stack : ingredients.get(ingredient)) {
			if (stack.getItem() == item && (stack.getItemDamage() == damage || stack.getItemDamage() == OreDictionary.WILDCARD_VALUE)) {
				return true;
			}
		}
		return false;
	}
}
