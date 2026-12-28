package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.List;

/**
 * A screen with lists where one row can be selected, and a text field that hides the rows that don't have what is written there.
 */
public abstract class SearchScreen extends GuiScreen {

	private static final long DOUBLE_CLICK_TIME = 250L;
	private static final int SEARCH_WIDTH = 200;
	private static final int SEARCH_HEIGHT = 15;

	protected final GuiScreen parent;
	private final String title;
	private final String searchHint;
	private final int searchTop;
	private final List<MenuList<?>> lists = new ArrayList<>();
	private ModernTextField search;
	/** The one that was last used. Null when it was the text field */
	private MenuList<?> focused;
	private Object lastPressed;
	private long lastPress;

	protected SearchScreen(GuiScreen parent, String title, String searchHint, int searchTop) {
		this.parent = parent;
		this.title = title;
		this.searchHint = searchHint;
		this.searchTop = searchTop;
	}

	@Override
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
		String text = getFilter();
		search = new ModernTextField(fontRendererObj, (width - SEARCH_WIDTH) / 2, searchTop, SEARCH_WIDTH, SEARCH_HEIGHT).setSearchHint(searchHint);
		search.setText(text);
		buttonList.clear();
		lists.clear();
		focus(null);
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
	}

	/**
	 * Leaves the screen, also with the key that does it.
	 */
	protected abstract void close();

	/**
	 * Shows only what has the text.
	 */
	protected abstract void filter();

	/**
	 * @return Whether the key does something in the list that was last used
	 */
	protected abstract boolean useList(int key);

	protected void addList(MenuList<?> list) {
		lists.add(list);
	}

	protected String getFilter() {
		return search == null ? "" : search.getText();
	}

	public boolean isFocused(MenuList<?> list) {
		return focused == list;
	}

	public void focus(MenuList<?> list) {
		focused = list;
		search.setFocused(list == null);
	}

	/**
	 * @return Whether the same thing was pressed right before
	 */
	public boolean isDoubleClick(Object pressed) {
		long time = System.currentTimeMillis();
		boolean isDoubleClick = pressed.equals(lastPressed) && time - lastPress < DOUBLE_CLICK_TIME;
		lastPressed = pressed;
		lastPress = time;
		return isDoubleClick;
	}

	public void playClick() {
		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1F));
	}

	@Override
	public void updateScreen() {
		search.updateCursorCounter();
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			close();
		} else if (!useList(key) && search.textboxKeyTyped(character, key)) {
			filter();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		if (search.contains(mouseX, mouseY)) {
			focus(null);
			search.mouseClicked(mouseX, mouseY, button);
		}
		if (button == 0) {
			for (MenuList<?> list : new ArrayList<>(lists)) {
				if (list.contains(mouseX, mouseY)) {
					list.press(mouseX, mouseY);
				}
			}
		}
		if (mc.currentScreen == this) {
			super.mouseClicked(mouseX, mouseY, button);
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
		super.mouseMovedOrUp(mouseX, mouseY, button);
		if (button == 0) {
			for (MenuList<?> list : lists) {
				list.release(mouseX, mouseY);
			}
		}
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		int mouseX = Mouse.getEventX() * width / mc.displayWidth;
		int mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1;
		int wheel = Mouse.getEventDWheel();
		for (MenuList<?> list : lists) {
			if (list.contains(mouseX, mouseY)) {
				list.scrollWheel(wheel);
			}
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		MenuBackground.draw(width, height);
		for (MenuList<?> list : lists) {
			list.draw(this, mouseX, mouseY);
		}
		drawCenteredString(fontRendererObj, I18n.format(title), width / 2, 4, 0xFFFFFF);
		search.drawTextBox();
		for (GuiButton button : (List<GuiButton>) buttonList) {
			button.drawButton(mc, mouseX, mouseY);
		}
	}

	@SuppressWarnings("unchecked")
	protected GuiButton addButton(int id, int x, int y, String text) {
		GuiButton button = new GuiButton(id, x, y, 150, 20, I18n.format(text));
		buttonList.add(button);
		return button;
	}
}
