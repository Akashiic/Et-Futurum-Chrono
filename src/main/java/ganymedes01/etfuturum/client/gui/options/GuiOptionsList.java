package ganymedes01.etfuturum.client.gui.options;

import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.client.options.ModernOptionButtons;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.function.Consumer;

/**
 * A screen of options like the ones of newer versions: a title, a list and the button that goes back.
 */
public class GuiOptionsList extends GuiScreen {

	/** Of the title, and also of the space below the list */
	public static final int HEADER_HEIGHT = 33;
	private static final int BUTTON_WIDTH = 150;
	private static final int BIG_BUTTON_WIDTH = 310;

	private final GuiScreen parent;
	private final String title;
	private final Consumer<GuiOptionsList> options;
	private OptionsList list;
	/** The button that waits for another one at its right */
	private GuiButton lastSmall;

	/**
	 * @param options Adds the options, every time the size of the screen changes
	 */
	GuiOptionsList(GuiScreen parent, String title, Consumer<GuiOptionsList> options) {
		this.parent = parent;
		this.title = title;
		this.options = options;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		buttonList.clear();
		buttonList.add(new GuiButton(0, width / 2 - 100, height - 26, 200, 20, I18n.format("gui.done")));
		double scroll = list == null ? 0 : list.getScroll();
		list = new OptionsList(mc, width, height);
		options.accept(this);
		endRow();
		list.setScroll(scroll);
	}

	void addHeader(String name) {
		endRow();
		list.addHeader(name);
	}

	void addBig(GameSettings.Options option) {
		endRow();
		GuiButton button = createButton(option);
		button.xPosition = getX(0);
		button.width = BIG_BUTTON_WIDTH;
		list.addRow(button);
	}

	/**
	 * Two of them are in each row.
	 */
	void addSmall(GameSettings.Options... options) {
		for (GameSettings.Options option : options) {
			addSmall(createButton(option));
		}
	}

	void addSmall(ModernOption... options) {
		for (ModernOption option : options) {
			addSmall(ModernOptionButtons.create(option));
		}
	}

	/**
	 * Adds buttons that do their work when they are pressed, without the screen.
	 */
	void addSmall(GuiButton... buttons) {
		for (GuiButton button : buttons) {
			if (lastSmall == null) {
				button.xPosition = getX(0);
				lastSmall = button;
			} else {
				button.xPosition = getX(1);
				list.addRow(lastSmall, button);
				lastSmall = null;
			}
		}
	}

	private void endRow() {
		if (lastSmall != null) {
			list.addRow(lastSmall);
			lastSmall = null;
		}
	}

	private int getX(int column) {
		return width / 2 - BIG_BUTTON_WIDTH / 2 + column * (BUTTON_WIDTH + 10);
	}

	private GuiButton createButton(GameSettings.Options option) {
		if (option.getEnumFloat()) {
			return new GuiOptionSlider(option.returnEnumOrdinal(), 0, 0, option);
		}
		return new GuiOptionButton(option.returnEnumOrdinal(), 0, 0, option, mc.gameSettings.getKeyBinding(option));
	}

	private void close() {
		mc.gameSettings.saveOptions();
		mc.displayGuiScreen(parent);
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		close();
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (keyCode == Keyboard.KEY_ESCAPE) {
			close();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		int scale = mc.gameSettings.guiScale;
		super.mouseClicked(mouseX, mouseY, button);
		if (mc.currentScreen == this) {
			if (button == 0) {
				list.press(mouseX, mouseY);
			}
			updateScale(scale);
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
		int scale = mc.gameSettings.guiScale;
		super.mouseMovedOrUp(mouseX, mouseY, button);
		list.release(mouseX, mouseY);
		updateScale(scale);
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		list.scrollWheel(Mouse.getEventDWheel());
	}

	private void updateScale(int oldScale) {
		if (mc.gameSettings.guiScale != oldScale && mc.currentScreen == this) {
			ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
			setWorldAndResolution(mc, resolution.getScaledWidth(), resolution.getScaledHeight());
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		list.draw(this, mouseX, mouseY);
		drawCenteredString(fontRendererObj, StringUtils.removeEnd(I18n.format(title), "..."), width / 2, 12, 0xFFFFFF);
		super.drawScreen(mouseX, mouseY, partialTicks);
		GuiButton hovered = list.getButton(mouseX, mouseY);
		String tooltip = hovered == null ? null : ModernOptionButtons.getTooltip(hovered);
		if (tooltip != null) {
			WidgetTooltip.draw(this, tooltip, hovered.yPosition, hovered.height, mouseX, mouseY);
		}
	}
}
