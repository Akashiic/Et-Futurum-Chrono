package ganymedes01.etfuturum.client.gui.advancements;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import net.minecraft.item.ItemStack;

import java.util.Locale;

/**
 * The sides of the window where the tabs are. Each side is used when the one before is full.
 */
enum AdvancementTabSide {

	ABOVE(28, 32, 8, 6, 9, "left", "right"),
	BELOW(28, 32, 8, 6, 6, "left", "right"),
	LEFT(32, 28, 5, 10, 5, "top", "bottom"),
	RIGHT(32, 28, 5, 6, 5, "top", "bottom");

	private static final AdvancementTabSide[] VALUES = values();
	/** How many tabs there are on all sides */
	static final int TABS = 26;

	private final int width;
	private final int height;
	private final int tabs;
	private final int iconX;
	private final int iconY;
	private final String firstName;
	private final String lastName;

	AdvancementTabSide(int width, int height, int tabs, int iconX, int iconY, String firstName, String lastName) {
		this.width = width;
		this.height = height;
		this.tabs = tabs;
		this.iconX = iconX;
		this.iconY = iconY;
		this.firstName = firstName;
		this.lastName = lastName;
	}

	/**
	 * @param tab Number of the tab, counting all sides
	 */
	static AdvancementTabSide get(int tab) {
		for (AdvancementTabSide side : VALUES) {
			if (tab < side.tabs) {
				return side;
			}
			tab -= side.tabs;
		}
		throw new IllegalArgumentException("There is no place for the tab");
	}

	private int getIndex(int tab) {
		for (AdvancementTabSide side : VALUES) {
			if (side == this) {
				break;
			}
			tab -= side.tabs;
		}
		return tab;
	}

	private int getX(int index) {
		if (this == LEFT) {
			return 4 - width;
		}
		return this == RIGHT ? GuiAdvancements.WINDOW_WIDTH - 4 : (width + 4) * index;
	}

	private int getY(int index) {
		if (this == ABOVE) {
			return 4 - height;
		}
		return this == BELOW ? GuiAdvancements.WINDOW_HEIGHT - 4 : height * index;
	}

	void draw(int windowX, int windowY, int tab, boolean isSelected) {
		int index = getIndex(tab);
		String place = index == 0 ? firstName : index == tabs - 1 ? lastName : "middle";
		String name = "advancements/tab_" + name().toLowerCase(Locale.ROOT) + "_" + place + (isSelected ? "_selected" : "");
		GuiSprites.draw(name, windowX + getX(index), windowY + getY(index), width, height);
	}

	void drawIcon(int windowX, int windowY, int tab, ItemStack icon) {
		int index = getIndex(tab);
		GuiAdvancements.drawItem(icon, windowX + getX(index) + iconX, windowY + getY(index) + iconY, 0);
	}

	boolean isMouseOver(int windowX, int windowY, int tab, int mouseX, int mouseY) {
		int index = getIndex(tab);
		int x = windowX + getX(index);
		int y = windowY + getY(index);
		return mouseX > x && mouseX < x + width && mouseY > y && mouseY < y + height;
	}
}
