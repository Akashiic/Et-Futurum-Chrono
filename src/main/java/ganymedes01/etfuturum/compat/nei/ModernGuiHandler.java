package ganymedes01.etfuturum.compat.nei;

import codechicken.nei.api.INEIGuiAdapter;
import ganymedes01.etfuturum.client.gui.modern.EffectsPanel;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.inventory.GuiContainer;

/**
 * Keeps the items of NEI away from the recipe book and from the effects at the right side of the inventory.
 */
public class ModernGuiHandler extends INEIGuiAdapter {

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
}
