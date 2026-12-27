package ganymedes01.etfuturum.client.gui.recipebook;

import ganymedes01.etfuturum.recipebook.BookRecipe;
import ganymedes01.etfuturum.recipebook.RecipeGrid;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The recipes that share one button of the book.
 */
final class RecipeGroup {

	final RecipeCategory category;
	final List<Entry> entries = new ArrayList<>();
	/** The ones that are known and fit in the grid of the open screen, and the ones of them that can be made now. */
	final List<Entry> visible = new ArrayList<>();
	final List<Entry> craftable = new ArrayList<>();
	private String searchText;

	RecipeGroup(RecipeCategory category) {
		this.category = category;
	}

	void update(RecipeGrid grid) {
		visible.clear();
		craftable.clear();
		for (Entry entry : entries) {
			if (entry.isKnown && grid.fits(entry.recipe)) {
				visible.add(entry);
				if (entry.isCraftable) {
					craftable.add(entry);
				}
			}
		}
	}

	boolean matches(String search) {
		if (searchText == null) {
			StringBuilder text = new StringBuilder();
			for (Entry entry : entries) {
				ItemStack output = entry.recipe.output;
				String name;
				try {
					name = EnumChatFormatting.getTextWithoutFormattingCodes(output.getDisplayName());
				} catch (RuntimeException e) {
					name = "";
				}
				name = name + '\n' + Item.itemRegistry.getNameForObject(output.getItem()) + '\n';
				if (text.indexOf(name) < 0) {
					text.append(name);
				}
			}
			searchText = text.toString().toLowerCase(Locale.ROOT);
		}
		return searchText.contains(search);
	}

	static final class Entry {

		final BookRecipe recipe;
		boolean isKnown;
		boolean isCraftable;
		/** It was unlocked in this session, and the player has not seen it in the book yet. */
		boolean isNew;

		Entry(BookRecipe recipe) {
			this.recipe = recipe;
		}
	}
}
