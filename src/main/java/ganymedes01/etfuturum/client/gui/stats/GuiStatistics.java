package ganymedes01.etfuturum.client.gui.stats;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.TabBar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.resources.I18n;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.stats.StatFileWriter;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.Collections;

/**
 * The statistics in tabs, like in newer versions.
 */
public class GuiStatistics extends GuiScreen implements IProgressMeter {

	private static final int GENERAL = 0;
	private static final int ITEMS = 1;
	private static final int MOBS = 2;
	private static final int FOOTER_HEIGHT = 33;
	static final int ROW_WIDTH = 280;
	/** Of every second row */
	static final int DARK_TEXT = 0xBABABA;
	/** What moves while the server has not answered */
	private static final String[] DOTS = {"O o o", "o O o", "o o O", "o O o"};
	private static final long DOTS_TIME = 300;

	private final GuiScreen parent;
	private final StatFileWriter stats;
	private final TabBar tabs = new TabBar("stat.generalButton", "stat.itemsButton", "stat.mobsButton");
	private final MenuList<?>[] lists = new MenuList<?>[3];
	private boolean isLoaded;

	public GuiStatistics(GuiScreen parent, StatFileWriter stats) {
		this.parent = parent;
		this.stats = stats;
		tabs.setEnabled(ITEMS, false);
		tabs.setEnabled(MOBS, false);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		buttonList.clear();
		buttonList.add(new GuiButton(0, width / 2 - 100, height - 26, 200, 20, I18n.format("gui.done")));
		if (isLoaded) {
			createLists();
		} else {
			mc.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.REQUEST_STATS));
		}
	}

	/**
	 * The statistics came from the server.
	 */
	@Override
	public void func_146509_g() {
		if (!isLoaded) {
			isLoaded = true;
			createLists();
		}
	}

	private void createLists() {
		int bottom = height - FOOTER_HEIGHT;
		lists[GENERAL] = new GeneralStatsList(mc, stats, width, bottom);
		lists[ITEMS] = new ItemStatsList(mc, stats, width, bottom);
		lists[MOBS] = new MobStatsList(mc, stats, width, bottom);
		tabs.setEnabled(ITEMS, !lists[ITEMS].isEmpty());
		tabs.setEnabled(MOBS, !lists[MOBS].isEmpty());
	}

	private MenuList<?> getList() {
		return lists[tabs.getSelected()];
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		mc.displayGuiScreen(parent);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (keyCode == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(parent);
		} else {
			tabs.pressKey(keyCode);
		}
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		if (getList() != null) {
			getList().scrollWheel(Mouse.getEventDWheel());
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		super.mouseClicked(mouseX, mouseY, button);
		if (button == 0 && mc.currentScreen == this && !tabs.press(mouseX, mouseY, width) && getList() != null) {
			getList().press(mouseX, mouseY);
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
		super.mouseMovedOrUp(mouseX, mouseY, button);
		if (button == 0 && getList() != null) {
			getList().release(mouseX, mouseY);
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		MenuBackground.drawWithTabs(width, height);
		MenuList<?> list = getList();
		if (list == null) {
			//Both lines are in the middle of the space, with 30 pixels below them
			int y = (TabBar.HEIGHT + height - FOOTER_HEIGHT - 48) / 2;
			drawCenteredString(fontRendererObj, I18n.format("multiplayer.downloadingStats"), width / 2, y, 0xFFFFFF);
			drawCenteredString(fontRendererObj, DOTS[(int) (Minecraft.getSystemTime() / DOTS_TIME % DOTS.length)], width / 2, y + fontRendererObj.FONT_HEIGHT, 0x808080);
		} else {
			list.draw(this, mouseX, mouseY);
		}
		tabs.draw(mouseX, mouseY, width);
		MenuBackground.drawTabFooter(width, height - FOOTER_HEIGHT);
		super.drawScreen(mouseX, mouseY, partialTicks);
		int tab = tabs.getTabAt(mouseX, mouseY, width);
		if (tab >= 0 && isLoaded && !tabs.isEnabled(tab)) {
			drawHoveringText(Collections.singletonList(I18n.format("gui.stats.none_found")), mouseX, mouseY, fontRendererObj);
		} else if (list instanceof ItemStatsList) {
			((ItemStatsList) list).drawTooltip(this, mouseX, mouseY);
		}
	}

	@Override
	public boolean doesGuiPauseGame() {
		//Without the server, the statistics don't come
		return isLoaded;
	}

	void drawText(String text, int mouseX, int mouseY) {
		drawHoveringText(Collections.singletonList(text), mouseX, mouseY, fontRendererObj);
	}
}
