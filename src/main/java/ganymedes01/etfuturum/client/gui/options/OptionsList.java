package ganymedes01.etfuturum.client.gui.options;

import ganymedes01.etfuturum.client.gui.modern.MenuList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.EnumChatFormatting;

/**
 * The list of buttons and sliders on the screens of options, with one or two of them in each row.
 */
class OptionsList extends MenuList<MenuList.Row> {

	private static final int ROW_WIDTH = 310;
	private static final int ROW_HEIGHT = 25;
	private static final int HEADER_HEIGHT = 18;
	private static final int TEXT_Y = 4;

	OptionsList(Minecraft mc, int width, int height) {
		super(mc, width, GuiOptionsList.HEADER_HEIGHT, height - GuiOptionsList.HEADER_HEIGHT, ROW_WIDTH, ROW_HEIGHT, true);
	}

	void addRow(GuiButton... buttons) {
		rows.add(new ButtonRow(buttons));
	}

	void addHeader(String name) {
		rows.add(new HeaderRow(rows.isEmpty() ? 0 : HEADER_HEIGHT, EnumChatFormatting.BOLD + "" + EnumChatFormatting.UNDERLINE + I18n.format(name)));
	}

	/**
	 * @return The one below the mouse, or null
	 */
	GuiButton getButton(int mouseX, int mouseY) {
		if (!contains(mouseX, mouseY)) {
			return null;
		}
		for (Row row : rows) {
			if (row instanceof ButtonRow) {
				for (GuiButton button : ((ButtonRow) row).buttons) {
					//Not func_146115_a, that is only updated for the rows that are drawn
					if (mouseX >= button.xPosition && mouseX < button.xPosition + button.width && mouseY >= getY(row) && mouseY < getY(row) + button.height) {
						return button;
					}
				}
			}
		}
		return null;
	}

	private class ButtonRow extends Row {

		private final GuiButton[] buttons;

		private ButtonRow(GuiButton[] buttons) {
			super(ROW_HEIGHT);
			this.buttons = buttons;
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			for (GuiButton button : buttons) {
				button.yPosition = y;
				button.drawButton(mc, mouseX, mouseY);
			}
		}

		@Override
		protected void press(int mouseX, int mouseY) {
			for (GuiButton button : buttons) {
				if (button.mousePressed(mc, mouseX, mouseY)) {
					button.func_146113_a(mc.getSoundHandler());
					if (button instanceof GuiOptionButton) {
						GameSettings.Options option = ((GuiOptionButton) button).returnEnumOptions();
						mc.gameSettings.setOptionValue(option, 1);
						button.displayString = mc.gameSettings.getKeyBinding(option);
					}
					return;
				}
			}
		}

		@Override
		protected void release(int mouseX, int mouseY) {
			for (GuiButton button : buttons) {
				button.mouseReleased(mouseX, mouseY);
			}
		}
	}

	private class HeaderRow extends Row {

		private final int space;
		private final String text;

		/**
		 * @param space Above the text
		 */
		private HeaderRow(int space, String text) {
			super(space + HEADER_HEIGHT);
			this.space = space;
			this.text = text;
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			mc.fontRenderer.drawStringWithShadow(text, OptionsList.this.width / 2 - mc.fontRenderer.getStringWidth(text) / 2, y + space + TEXT_Y, 0xFFFFFF);
		}
	}
}
