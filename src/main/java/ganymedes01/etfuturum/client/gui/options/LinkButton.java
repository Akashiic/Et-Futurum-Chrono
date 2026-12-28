package ganymedes01.etfuturum.client.gui.options;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import java.util.function.Supplier;

/**
 * Opens another screen of options. It does it on its own, so that it also works on the screens of 1.7.10, which don't know it.
 */
public class LinkButton extends GuiButton {

	private final Supplier<GuiScreen> screen;

	public LinkButton(int x, int y, String name, Supplier<GuiScreen> screen) {
		super(-1, x, y, 150, 20, I18n.format(name));
		this.screen = screen;
	}

	@Override
	public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
		if (!super.mousePressed(mc, mouseX, mouseY)) {
			return false;
		}
		if (screen == null) {
			return true;
		}
		mc.gameSettings.saveOptions();
		mc.displayGuiScreen(screen.get());
		return true;
	}
}
