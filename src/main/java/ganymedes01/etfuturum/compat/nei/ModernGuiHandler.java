package ganymedes01.etfuturum.compat.nei;

import codechicken.nei.api.API;
import codechicken.nei.api.INEIGuiAdapter;
import codechicken.nei.guihook.IContainerDrawHandler;
import codechicken.nei.recipe.DefaultOverlayHandler;
import ganymedes01.etfuturum.client.gui.modern.EffectsPanel;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.inventory.Slot;

/**
 * Keeps the items of NEI away from the recipe book and from the effects at the right side of the inventory.
 */
public class ModernGuiHandler extends INEIGuiAdapter implements IContainerDrawHandler {

	/** Where NEI has the first slot in the picture of a recipe. */
	private static final int RECIPE_X = 25;
	private static final int RECIPE_Y = 6;

	private static int gridX;
	private static int gridY;

	/**
	 * Tells NEI where the grid of the inventory is, so that it can move the ingredients of a recipe to it.
	 */
	public static void setInventoryGrid(Slot first) {
		if (first.xDisplayPosition == gridX && first.yDisplayPosition == gridY) {
			return;
		}
		gridX = first.xDisplayPosition;
		gridY = first.yDisplayPosition;
		int x = gridX - RECIPE_X;
		int y = gridY - RECIPE_Y;
		API.registerGuiOverlay(GuiInventory.class, "crafting2x2", x, y);
		API.setGuiOffset(GuiInventory.class, x, y);
		API.registerGuiOverlayHandler(GuiInventory.class, new DefaultOverlayHandler(x, y), "crafting2x2");
	}

	@Override
	public boolean hideItemPanelSlot(GuiContainer gui, int x, int y, int width, int height) {
		if (!ModernGuis.areActive()) {
			return false;
		}
		RecipeBookGui book = RecipeBookGui.get(gui);
		if (book != null && book.intersects(x, y, width, height)) {
			return true;
		}
		return EffectsPanel.intersects(gui, x, y, width, height);
	}

	@Override
	public void onPreDraw(GuiContainer gui) {
		RecipeBookGui book = RecipeBookGui.get(gui);
		if (book != null) {
			book.keepWindowInPlace();
		}
	}

	@Override
	public void renderObjects(GuiContainer gui, int mouseX, int mouseY) {
	}

	@Override
	public void postRenderObjects(GuiContainer gui, int mouseX, int mouseY) {
	}

	@Override
	public void renderSlotUnderlay(GuiContainer gui, Slot slot) {
	}

	@Override
	public void renderSlotOverlay(GuiContainer gui, Slot slot) {
	}
}
