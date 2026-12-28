package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.Arrays;

/**
 * The tabs at the top of some screens.
 */
public class TabBar {

	public static final int HEIGHT = 24;
	private static final int MAX_WIDTH = 400;
	private static final int MARGIN = 14;
	/** In the texture */
	private static final int TAB_WIDTH = 130;

	private final String[] names;
	private final boolean[] isEnabled;
	private int selected;

	/**
	 * @param names Keys of the language files
	 */
	public TabBar(String... names) {
		this.names = names;
		isEnabled = new boolean[names.length];
		Arrays.fill(isEnabled, true);
	}

	public int getSelected() {
		return selected;
	}

	public void select(int tab) {
		selected = tab;
	}

	public void setEnabled(int tab, boolean enabled) {
		isEnabled[tab] = enabled;
	}

	public boolean isEnabled(int tab) {
		return isEnabled[tab];
	}

	private static int roundToEven(int number) {
		return number + (number & 1);
	}

	private static int getTabsWidth(int screenWidth) {
		return Math.min(MAX_WIDTH, screenWidth) - MARGIN * 2;
	}

	private int getTabWidth(int screenWidth) {
		return roundToEven(getTabsWidth(screenWidth) / names.length);
	}

	public int getTabX(int tab, int screenWidth) {
		return roundToEven((screenWidth - getTabsWidth(screenWidth)) / 2) + tab * getTabWidth(screenWidth);
	}

	/**
	 * @return The tab that is there, or -1
	 */
	public int getTabAt(int mouseX, int mouseY, int screenWidth) {
		for (int tab = 0; tab < names.length; tab++) {
			int x = getTabX(tab, screenWidth);
			if (mouseX >= x && mouseX < x + getTabWidth(screenWidth) && mouseY >= 0 && mouseY < HEIGHT) {
				return tab;
			}
		}
		return -1;
	}

	/**
	 * @return Whether another tab was selected
	 */
	public boolean press(int mouseX, int mouseY, int screenWidth) {
		return change(getTabAt(mouseX, mouseY, screenWidth));
	}

	/**
	 * Control with tab goes to the next one or to the one before, and control with a number goes to that one.
	 */
	public boolean pressKey(int key) {
		if (!GuiScreen.isCtrlKeyDown()) {
			return false;
		}
		if (key == Keyboard.KEY_TAB) {
			int step = GuiScreen.isShiftKeyDown() ? names.length - 1 : 1;
			int tab = selected;
			do {
				tab = (tab + step) % names.length;
			} while (!isEnabled[tab]);
			return change(tab);
		}
		return key >= Keyboard.KEY_1 && change(key - Keyboard.KEY_1);
	}

	private boolean change(int tab) {
		if (tab < 0 || tab >= names.length || tab == selected || !isEnabled[tab]) {
			return false;
		}
		selected = tab;
		return true;
	}

	/**
	 * Also draws the line that separates the tabs from what is below them.
	 */
	public void draw(int mouseX, int mouseY, int screenWidth) {
		int width = getTabWidth(screenWidth);
		int end = getTabX(names.length, screenWidth);
		MenuBackground.drawTabSeparator(0, getTabX(0, screenWidth));
		MenuBackground.drawTabSeparator(end, screenWidth - end);
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		int hovered = getTabAt(mouseX, mouseY, screenWidth);
		for (int tab = 0; tab < names.length; tab++) {
			int x = getTabX(tab, screenWidth);
			boolean isSelected = tab == selected;
			String sprite = "widget/tab" + (isSelected ? "_selected" : "") + (tab == hovered && isEnabled[tab] ? "_highlighted" : "");
			GuiSprites.drawNineSlice(sprite, x, 0, width, HEIGHT, TAB_WIDTH, HEIGHT, 2);
			String name = I18n.format(names[tab]);
			int textWidth = font.getStringWidth(name);
			int textX = x + 1 + (width - 2 - textWidth) / 2;
			if (isSelected) {
				MenuBackground.drawTabBackground(x + 2, 2, width - 4, HEIGHT - 2);
				int lineWidth = Math.min(textWidth, width - 4);
				int lineX = x + (width - lineWidth) / 2;
				Gui.drawRect(lineX, HEIGHT - 2, lineX + lineWidth, HEIGHT - 1, 0xFFFFFFFF);
			}
			font.drawStringWithShadow(name, textX, isSelected ? 8 : 10, isEnabled[tab] ? 0xFFFFFF : 0xA0A0A0);
			GL11.glColor4f(1F, 1F, 1F, 1F);
		}
	}
}
