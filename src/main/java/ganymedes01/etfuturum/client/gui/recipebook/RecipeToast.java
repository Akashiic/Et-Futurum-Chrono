package ganymedes01.etfuturum.client.gui.recipebook;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.toast.Toast;
import ganymedes01.etfuturum.client.gui.toast.Toasts;
import ganymedes01.etfuturum.recipebook.BookRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * Tells the player about new recipes in the corner of the screen.
 */
public final class RecipeToast implements Toast {

	public static final RecipeToast INSTANCE = new RecipeToast();

	private final List<BookRecipe> recipes = new ArrayList<>();
	/** New recipes make it stay for longer */
	private boolean hasChanged;
	private long lastChange;

	private RecipeToast() {
	}

	void show(List<BookRecipe> unlocked) {
		if (!Toasts.INSTANCE.isShown(this)) {
			recipes.clear();
			Toasts.INSTANCE.add(this);
		}
		recipes.addAll(unlocked);
		hasChanged = true;
	}

	@Override
	public boolean isDone(long visibleTime) {
		if (hasChanged) {
			hasChanged = false;
			lastChange = visibleTime;
		}
		return visibleTime - lastChange >= Toast.getDisplayTime();
	}

	@Override
	public void draw(Minecraft mc, long visibleTime) {
		GuiSprites.draw("toast/recipe", 0, 0, WIDTH, HEIGHT);
		mc.fontRenderer.drawString(I18n.format("recipe.toast.title"), 30, 7, 0xFF500050);
		mc.fontRenderer.drawString(I18n.format("recipe.toast.description"), 30, 18, 0xFF000000);
		double timeForEach = Math.max(1D, (double) Toast.getDisplayTime() / recipes.size());
		BookRecipe recipe = recipes.get((int) (visibleTime / timeForEach % recipes.size()));
		GL11.glPushMatrix();
		GL11.glScalef(0.6F, 0.6F, 1F);
		BookItems.draw(getStation(recipe), 3, 3);
		GL11.glPopMatrix();
		BookItems.draw(recipe.output, 8, 8);
	}

	private static ItemStack getStation(BookRecipe recipe) {
		switch (recipe.type) {
			case FURNACE:
				return new ItemStack(Blocks.furnace);
			case BLAST_FURNACE:
				return ModBlocks.BLAST_FURNACE.newItemStack();
			case SMOKER:
				return ModBlocks.SMOKER.newItemStack();
			default:
				return new ItemStack(Blocks.crafting_table);
		}
	}
}
