package ganymedes01.etfuturum.client.gui.credits;

import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiConfirmOpenLink;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

/**
 * Who made the game, and what it was made with.
 */
public class GuiCredits extends GuiScreen implements GuiYesNoCallback {

	private static final int DONE = 0;
	private static final int CREDITS = 1;
	private static final int ATTRIBUTION = 2;
	private static final int LICENSES = 3;
	private static final int BUTTON_WIDTH = 210;
	private static final int TOP = 63;
	private static final int ROW_HEIGHT = 28;

	private final GuiScreen parent;

	public GuiCredits(GuiScreen parent) {
		this.parent = parent;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		buttonList.clear();
		buttonList.add(new GuiButton(CREDITS, width / 2 - BUTTON_WIDTH / 2, TOP, BUTTON_WIDTH, 20, I18n.format("credits_and_attribution.button.credits")));
		buttonList.add(new GuiButton(ATTRIBUTION, width / 2 - BUTTON_WIDTH / 2, TOP + ROW_HEIGHT, BUTTON_WIDTH, 20, I18n.format("credits_and_attribution.button.attribution")));
		buttonList.add(new GuiButton(LICENSES, width / 2 - BUTTON_WIDTH / 2, TOP + ROW_HEIGHT * 2, BUTTON_WIDTH, 20, I18n.format("credits_and_attribution.button.licenses")));
		buttonList.add(new GuiButton(DONE, width / 2 - 100, height - 26, 200, 20, I18n.format("gui.done")));
	}

	private static String getLink(int id) {
		return id == ATTRIBUTION ? "https://aka.ms/MinecraftJavaAttribution" : "https://aka.ms/MinecraftJavaLicenses";
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button.id == DONE) {
			mc.displayGuiScreen(parent);
		} else if (button.id == CREDITS) {
			mc.displayGuiScreen(new GuiCreditsRoll(this));
		} else {
			mc.displayGuiScreen(new GuiConfirmOpenLink(this, getLink(button.id), button.id, true));
		}
	}

	@Override
	public void confirmClicked(boolean isConfirmed, int id) {
		if (isConfirmed) {
			try {
				Desktop.getDesktop().browse(URI.create(getLink(id)));
			} catch (IOException | UnsupportedOperationException e) {
				Logger.error("Could not open the link " + getLink(id) + ": " + e);
			}
		}
		mc.displayGuiScreen(this);
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(parent);
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		drawCenteredString(fontRendererObj, I18n.format("credits_and_attribution.screen.title"), width / 2, 12, 0xFFFFFF);
		super.drawScreen(mouseX, mouseY, partialTicks);
	}
}
