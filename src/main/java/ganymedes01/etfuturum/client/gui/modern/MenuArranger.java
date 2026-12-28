package ganymedes01.etfuturum.client.gui.modern;

import ganymedes01.etfuturum.client.gui.options.OptionsScreens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import java.util.List;

/**
 * Moves the buttons of the first menus to where newer versions have them. The buttons of other mods that are in line with them are moved too.
 */
final class MenuArranger {

	private static final int LANGUAGE = 5;
	private static final int OPTIONS = 0;
	private static final int OPEN_TO_LAN = 7;
	private static final int BIG = 200;
	private static final int HALF = 98;
	private static final int BIG_IN_WORLD = 204;
	private static final int ROW_HEIGHT = 24;

	private MenuArranger() {
	}

	/**
	 * There is a new row with icons between the third row and the last one.
	 */
	static void arrangeTitle(GuiScreen screen, List<GuiButton> buttons) {
		int iconsY = screen.height / 4 + 48 + ROW_HEIGHT * 3;
		int oldLastRow = iconsY + 12;
		int lastRow = iconsY + ROW_HEIGHT;
		if (buttons.stream().noneMatch(button -> button.id == OPTIONS && button.yPosition == oldLastRow)) {
			//Another mod has made its own menu
			return;
		}
		for (GuiButton button : buttons) {
			if (button.yPosition >= oldLastRow && button.yPosition < lastRow + ROW_HEIGHT) {
				button.yPosition += lastRow - oldLastRow;
			}
		}
		if (buttons.removeIf(button -> button.id == LANGUAGE)) {
			buttons.add(new IconButton(LANGUAGE, screen.width / 2 - 22, iconsY, "icon/language", "options.language.tooltip", null));
			buttons.add(new IconButton(-1, screen.width / 2 + 2, iconsY, "icon/accessibility", "options.accessibility.tooltip",
					() -> OptionsScreens.createAccessibility(screen, Minecraft.getMinecraft().gameSettings)));
		}
	}

	static void arrangePause(GuiScreen screen, List<GuiButton> buttons) {
		int center = screen.width / 2;
		for (GuiButton button : buttons) {
			if (button.id == OPEN_TO_LAN) {
				button.displayString = I18n.format("options.worldOptions.button");
				button.enabled = Minecraft.getMinecraft().isSingleplayer();
			}
			if (button.xPosition == center - 100 && button.width == BIG) {
				button.xPosition = center - 102;
				button.width = BIG_IN_WORLD;
			} else if (button.xPosition == center - 100 && button.width == HALF) {
				button.xPosition = center - 102;
			} else if (button.xPosition == center + 2 && button.width == HALF) {
				button.xPosition = center + 4;
			}
		}
	}
}
