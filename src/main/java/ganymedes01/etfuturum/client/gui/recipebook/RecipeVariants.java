package ganymedes01.etfuturum.client.gui.recipebook;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.recipebook.BookRecipe;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * All the recipes of a group with their ingredients, to choose one.
 */
final class RecipeVariants {

	private static final int BORDER = 4;
	private static final int CELL = 25;
	private static final int BUTTON_SIZE = 24;
	private static final int MAX_IN_SMALL_ROWS = 16;
	private static final float INGREDIENT_SCALE = 0.375F;
	private static final int INGREDIENT_DISTANCE = 7;

	private final List<RecipeGroup.Entry> entries;
	private final boolean isFurnace;
	private final int columns;
	private final int x;
	private final int y;
	private final int width;
	private final int height;

	/**
	 * @param x The position of the group in the book.
	 * @param centerX The middle of the book, which it does not get too far from.
	 */
	RecipeVariants(RecipeGroup group, boolean onlyCraftable, boolean isFurnace, int x, int y, int centerX, int centerY) {
		entries = new ArrayList<>(group.craftable);
		if (!onlyCraftable) {
			for (RecipeGroup.Entry entry : group.visible) {
				if (!entry.isCraftable) {
					entries.add(entry);
				}
			}
		}
		this.isFurnace = isFurnace;
		columns = entries.size() <= MAX_IN_SMALL_ROWS ? 4 : 5;
		int inRow = Math.min(entries.size(), columns);
		int rows = (entries.size() + columns - 1) / columns;
		int tooFarRight = x + inRow * CELL - centerX - 50;
		if (tooFarRight > 0) {
			x -= tooFarRight / CELL * CELL;
		}
		int tooFarDown = y + rows * CELL - centerY - 50;
		if (tooFarDown > 0) {
			y -= (tooFarDown + CELL - 1) / CELL * CELL;
		}
		int tooFarUp = centerY - 100 - y;
		if (tooFarUp > 0) {
			y += tooFarUp / CELL * CELL;
		}
		this.x = x;
		this.y = y;
		width = inRow * CELL + BORDER * 2;
		height = rows * CELL + BORDER * 2;
	}

	private int getButtonX(int index) {
		return x + BORDER + index % columns * CELL;
	}

	private int getButtonY(int index) {
		return y + BORDER + 1 + index / columns * CELL;
	}

	private int getIndexAt(int mouseX, int mouseY) {
		for (int i = 0; i < entries.size(); i++) {
			if (mouseX >= getButtonX(i) && mouseX < getButtonX(i) + BUTTON_SIZE && mouseY >= getButtonY(i) && mouseY < getButtonY(i) + BUTTON_SIZE) {
				return i;
			}
		}
		return -1;
	}

	boolean contains(int mouseX, int mouseY) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

	BookRecipe getRecipeAt(int mouseX, int mouseY) {
		int index = getIndexAt(mouseX, mouseY);
		return index < 0 ? null : entries.get(index).recipe;
	}

	boolean isCraftable(BookRecipe recipe) {
		for (RecipeGroup.Entry entry : entries) {
			if (entry.recipe == recipe) {
				return entry.isCraftable;
			}
		}
		return false;
	}

	void draw(int mouseX, int mouseY, int swapIndex) {
		GuiSprites.drawNineSlice("recipe_book/overlay_recipe", x, y, width, height, 32, 32, BORDER);
		int hovered = getIndexAt(mouseX, mouseY);
		for (int i = 0; i < entries.size(); i++) {
			RecipeGroup.Entry entry = entries.get(i);
			String sprite = (isFurnace ? "recipe_book/furnace_overlay" : "recipe_book/crafting_overlay") + (entry.isCraftable ? "" : "_disabled");
			GuiSprites.draw(i == hovered ? sprite + "_highlighted" : sprite, getButtonX(i), getButtonY(i), BUTTON_SIZE, BUTTON_SIZE);
			drawIngredients(entry.recipe, getButtonX(i) + 2, getButtonY(i) + 2, swapIndex);
		}
	}

	private void drawIngredients(BookRecipe recipe, int left, int top, int swapIndex) {
		int[] slots = recipe.getGridSlots(3, 3);
		for (int i = 0; i < slots.length; i++) {
			List<ItemStack> ingredient = recipe.ingredients.get(i);
			if (ingredient == null) {
				continue;
			}
			//Furnaces have only one, in the middle
			int column = isFurnace ? 1 : slots[i] % 3;
			int row = isFurnace ? 1 : slots[i] / 3;
			List<ItemStack> examples = ClientRecipeBook.getExamples(ingredient);
			GL11.glPushMatrix();
			GL11.glTranslatef(left + 3 + column * INGREDIENT_DISTANCE, top + 3 + row * INGREDIENT_DISTANCE, 0F);
			GL11.glScalef(INGREDIENT_SCALE, INGREDIENT_SCALE, INGREDIENT_SCALE);
			GL11.glTranslatef(-8F, -8F, 0F);
			BookItems.draw(examples.get(swapIndex % examples.size()), 0, 0);
			GL11.glPopMatrix();
		}
	}
}
