package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

/**
 * What the icon of a server does when it is pressed: the right half joins, and the quarters of the left one move the server in the list.
 */
public final class ServerRows {

	private static final int ICON_SIZE = 32;
	private static final int HOVERED_ICON_COLOR = 0xA0909090;

	private ServerRows() {
	}

	private static boolean isInside(int x, int y) {
		return x >= 0 && x < ICON_SIZE && y >= 0 && y < ICON_SIZE;
	}

	/**
	 * The position is the one of the mouse, from the corner of the icon.
	 */
	public static boolean isJoin(int x, int y) {
		return isInside(x, y) && x >= ICON_SIZE / 2;
	}

	public static boolean isUp(int x, int y) {
		return isInside(x, y) && x < ICON_SIZE / 2 && y < ICON_SIZE / 2;
	}

	public static boolean isDown(int x, int y) {
		return isInside(x, y) && x < ICON_SIZE / 2 && y >= ICON_SIZE / 2;
	}

	public static void drawButtons(int index, int count, int iconX, int iconY, int mouseX, int mouseY) {
		Gui.drawRect(iconX, iconY, iconX + ICON_SIZE, iconY + ICON_SIZE, HOVERED_ICON_COLOR);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		drawButton("join", isJoin(mouseX, mouseY), iconX, iconY);
		if (index > 0) {
			drawButton("move_up", isUp(mouseX, mouseY), iconX, iconY);
		}
		if (index < count - 1) {
			drawButton("move_down", isDown(mouseX, mouseY), iconX, iconY);
		}
	}

	private static void drawButton(String name, boolean isHovered, int x, int y) {
		GuiSprites.draw("server_list/" + name + (isHovered ? "_highlighted" : ""), x, y, ICON_SIZE, ICON_SIZE);
	}
}
