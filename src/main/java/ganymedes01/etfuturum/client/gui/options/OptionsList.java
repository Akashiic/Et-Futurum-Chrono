package ganymedes01.etfuturum.client.gui.options;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.EnumChatFormatting;

import java.util.ArrayList;
import java.util.List;

/**
 * The list of buttons and sliders on the screens of options, with one or two of them in each row.
 */
class OptionsList extends GuiListExtended {

	private static final int ROW_HEIGHT = 25;

	private final List<IGuiListEntry> rows = new ArrayList<>();
	private final Minecraft mc;

	OptionsList(Minecraft mc, int width, int height) {
		super(mc, width, height, GuiOptionsList.HEADER_HEIGHT, height - GuiOptionsList.HEADER_HEIGHT, ROW_HEIGHT);
		this.mc = mc;
		field_148163_i = false;
	}

	void addRow(GuiButton... buttons) {
		rows.add(new ButtonRow(buttons));
	}

	void addHeader(String name) {
		rows.add(new HeaderRow(EnumChatFormatting.BOLD + "" + EnumChatFormatting.UNDERLINE + I18n.format(name)));
	}

	@Override
	public IGuiListEntry getListEntry(int index) {
		return rows.get(index);
	}

	@Override
	protected int getSize() {
		return rows.size();
	}

	@Override
	public int getListWidth() {
		return 310;
	}

	@Override
	protected int getScrollBarX() {
		return width / 2 + 163;
	}

	private class ButtonRow implements IGuiListEntry {

		private final GuiButton[] buttons;

		private ButtonRow(GuiButton[] buttons) {
			this.buttons = buttons;
		}

		@Override
		public void drawEntry(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX, int mouseY, boolean isHovered) {
			for (GuiButton button : buttons) {
				button.yPosition = y;
				button.drawButton(mc, mouseX, mouseY);
			}
		}

		@Override
		public boolean mousePressed(int index, int mouseX, int mouseY, int mouseButton, int relativeX, int relativeY) {
			for (GuiButton button : buttons) {
				if (button.mousePressed(mc, mouseX, mouseY)) {
					button.func_146113_a(mc.getSoundHandler());
					if (button instanceof GuiOptionButton) {
						GameSettings.Options option = ((GuiOptionButton) button).returnEnumOptions();
						mc.gameSettings.setOptionValue(option, 1);
						button.displayString = mc.gameSettings.getKeyBinding(option);
					}
					return true;
				}
			}
			return false;
		}

		@Override
		public void mouseReleased(int index, int mouseX, int mouseY, int mouseButton, int relativeX, int relativeY) {
			for (GuiButton button : buttons) {
				button.mouseReleased(mouseX, mouseY);
			}
		}
	}

	private class HeaderRow implements IGuiListEntry {

		private final String text;

		private HeaderRow(String text) {
			this.text = text;
		}

		@Override
		public void drawEntry(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX, int mouseY, boolean isHovered) {
			mc.fontRenderer.drawStringWithShadow(text, OptionsList.this.width / 2 - mc.fontRenderer.getStringWidth(text) / 2, y + 7, 0xFFFFFF);
		}

		@Override
		public boolean mousePressed(int index, int mouseX, int mouseY, int mouseButton, int relativeX, int relativeY) {
			return false;
		}

		@Override
		public void mouseReleased(int index, int mouseX, int mouseY, int mouseButton, int relativeX, int relativeY) {
		}
	}
}
