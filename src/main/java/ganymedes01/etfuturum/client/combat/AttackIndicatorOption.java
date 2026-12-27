package ganymedes01.etfuturum.client.combat;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiOptionsRowList;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.client.event.GuiScreenEvent;

import java.util.List;

/**
 * The button for the {@link AttackIndicator} in the video settings. Angelica and OptiFine have their own screen for those, with them it is in
 * the options.
 */
public final class AttackIndicatorOption {

	public static final AttackIndicatorOption INSTANCE = new AttackIndicatorOption();

	private static final int ID = 0x4B4154;
	private static final int WIDTH = 150;
	private static final int HEIGHT = 20;
	private static final int LEFT = 155;
	private static final int COLUMN = 160;
	/** Where the options can have space, from the top. */
	private static final int[] ROWS = {42, 18, 138, 162};

	private AttackIndicatorOption() {
	}

	@SubscribeEvent
	@SuppressWarnings("unchecked")
	public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
		if (event.gui instanceof GuiVideoSettings settings) {
			try {
				addToVideoSettings(settings);
			} catch (RuntimeException e) {
				Logger.warn("Could not add the attack indicator to the video settings: " + e);
			}
		} else if (event.gui instanceof GuiOptions && (ModsList.ANGELICA.isLoaded() || FMLClientHandler.instance().hasOptifine())) {
			addToOptions(event.gui.width, event.gui.height, event.buttonList);
		}
	}

	private static void addToVideoSettings(GuiVideoSettings settings) {
		Object list = ReflectionHelper.getPrivateValue(GuiVideoSettings.class, settings, "optionsRowList", "field_146501_h");
		if (!(list instanceof GuiOptionsRowList rowList)) {
			return;
		}
		List<Object> rows = ReflectionHelper.getPrivateValue(GuiOptionsRowList.class, rowList, "field_148184_k");
		int left = settings.width / 2 - LEFT;
		if (!rows.isEmpty()) {
			GuiOptionsRowList.Row last = (GuiOptionsRowList.Row) rows.get(rows.size() - 1);
			GuiButton first = ReflectionHelper.getPrivateValue(GuiOptionsRowList.Row.class, last, "field_148323_b");
			GuiButton second = ReflectionHelper.getPrivateValue(GuiOptionsRowList.Row.class, last, "field_148324_c");
			if (first != null && second == null) {
				rows.set(rows.size() - 1, new GuiOptionsRowList.Row(first, new OptionButton(left + COLUMN, 0)));
				return;
			}
		}
		rows.add(new GuiOptionsRowList.Row(new OptionButton(left, 0), null));
	}

	private static void addToOptions(int width, int height, List<GuiButton> buttons) {
		for (int row : ROWS) {
			for (int column = 0; column < 2; column++) {
				int x = width / 2 - LEFT + column * COLUMN;
				int y = height / 6 + row;
				if (buttons.stream().noneMatch(button -> button.xPosition < x + WIDTH && x < button.xPosition + button.width && button.yPosition < y + HEIGHT && y < button.yPosition + button.height)) {
					buttons.add(new OptionButton(x, y));
					return;
				}
			}
		}
	}

	public static GuiButton createButton() {
		return new OptionButton(0, 0);
	}

	private static String getText() {
		return I18n.format("options.attackIndicator") + ": " + I18n.format(ConfigMechanics.attackIndicator.translationKey);
	}

	/**
	 * Changes the setting itself, because the list of the video settings only knows the options of the game.
	 */
	private static final class OptionButton extends GuiButton {

		private OptionButton(int x, int y) {
			super(ID, x, y, WIDTH, HEIGHT, getText());
		}

		@Override
		public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
			if (!super.mousePressed(mc, mouseX, mouseY)) {
				return false;
			}
			ConfigMechanics.setAttackIndicator(ConfigMechanics.attackIndicator.next());
			displayString = getText();
			return true;
		}
	}
}
