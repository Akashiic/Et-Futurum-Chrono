package ganymedes01.etfuturum.client.gui.modern;

import ganymedes01.etfuturum.client.gui.options.LinkButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.opengl.GL11;

import java.util.function.Supplier;

/**
 * A small button with an icon instead of a text. The text is in its tooltip.
 */
public class IconButton extends LinkButton {

	private static final int SIZE = 20;
	private static final int ICON_SIZE = 15;

	private final String sprite;
	public final String tooltip;

	/**
	 * @param screen What it opens. Null when the screen of the button knows it by its number.
	 */
	public IconButton(int id, int x, int y, String sprite, String tooltip, Supplier<GuiScreen> screen) {
		super(x, y, tooltip, screen);
		this.id = id;
		this.sprite = sprite;
		this.tooltip = displayString;
		width = SIZE;
		displayString = "";
	}

	@Override
	public void drawButton(Minecraft mc, int mouseX, int mouseY) {
		super.drawButton(mc, mouseX, mouseY);
		if (visible) {
			GL11.glColor4f(1F, 1F, 1F, 1F);
			GuiSprites.draw(sprite, xPosition + (SIZE - ICON_SIZE) / 2, yPosition + (SIZE - ICON_SIZE) / 2, ICON_SIZE, ICON_SIZE);
		}
	}

	/**
	 * @return The one that the mouse is over, or null
	 */
	static IconButton findHovered(Iterable<?> buttons) {
		for (Object button : buttons) {
			if (button instanceof IconButton && ((GuiButton) button).visible && ((GuiButton) button).func_146115_a()) {
				return (IconButton) button;
			}
		}
		return null;
	}
}
