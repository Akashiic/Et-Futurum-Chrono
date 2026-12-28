package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.client.WorldIconManager;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.ModernTextField;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiErrorScreen;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.SaveFormatComparator;
import net.minecraft.world.storage.WorldInfo;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * The list of the worlds. It is still the screen of 1.7.10 for what opens worlds and for the other mods.
 */
public class GuiWorlds extends GuiSelectWorld {

	private static final int BACK = 0;
	private static final int PLAY = 1;
	private static final int DELETE = 2;
	private static final int CREATE = 3;
	private static final int EDIT = 6;
	private static final int RECREATE = 7;

	private static final int HEADER_HEIGHT = 49;
	private static final int FOOTER_HEIGHT = 60;
	private static final int ROW_WIDTH = 270;
	private static final int ROW_HEIGHT = 36;
	private static final int ICON_SIZE = 32;
	private static final int TEXT_X = ICON_SIZE + 3;
	private static final int MAX_TEXT_WIDTH = 231;
	private static final int INFO_COLOR = 0x808080;
	private static final int HOVERED_ICON_COLOR = 0xA0909090;
	private static final long DOUBLE_CLICK_TIME = 250L;
	private static final String VERSION = "1.7.10";

	private final DateFormat dateFormat = new SimpleDateFormat();
	private ModernTextField search;
	private WorldList list;
	/** The name of the folder of the selected world */
	private String selected;
	private boolean isListFocused;
	private long lastClick;
	private GuiButton play;
	private GuiButton edit;
	private GuiButton delete;
	private GuiButton recreate;

	public GuiWorlds(GuiScreen parent) {
		super(parent);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
		buttonList.clear();
		if (!loadWorlds()) {
			return;
		}
		if (field_146639_s.isEmpty()) {
			mc.displayGuiScreen(new GuiCreateWorld(field_146632_a));
			return;
		}
		String text = search == null ? "" : search.getText();
		search = new ModernTextField(fontRendererObj, width / 2 - 100, 21, 200, 20).setSearchHint("gui.selectWorld.search");
		search.setText(text);
		search.setFocused(!isListFocused);
		func_146618_g();
		double scroll = list == null ? 0 : list.getScroll();
		list = new WorldList();
		list.setScroll(scroll);
		updateButtons();
	}

	private boolean loadWorlds() {
		try {
			field_146639_s = mc.getSaveLoader().getSaveList();
			sort(field_146639_s);
			return true;
		} catch (AnvilConverterException e) {
			Logger.error("Could not load the list of worlds: " + e);
			mc.displayGuiScreen(new GuiErrorScreen(I18n.format("selectWorld.unable_to_load"), e.getMessage()));
			return false;
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void sort(List worlds) {
		Collections.sort(worlds);
	}

	/**
	 * Adds the buttons, which have the same numbers as in 1.7.10.
	 */
	@Override
	public void func_146618_g() {
		int left = width / 2 - 154;
		play = addButton(PLAY, left, height - 52, 150, "selectWorld.select");
		addButton(CREATE, left + 158, height - 52, 150, "selectWorld.create");
		edit = addButton(EDIT, left, height - 28, 71, "selectWorld.edit");
		delete = addButton(DELETE, left + 79, height - 28, 71, "selectWorld.delete");
		recreate = addButton(RECREATE, left + 158, height - 28, 71, "selectWorld.recreate");
		addButton(BACK, left + 237, height - 28, 71, "gui.back");
	}

	@SuppressWarnings("unchecked")
	private GuiButton addButton(int id, int x, int y, int buttonWidth, String key) {
		GuiButton button = new GuiButton(id, x, y, buttonWidth, 20, I18n.format(key));
		buttonList.add(button);
		return button;
	}

	private void updateButtons() {
		boolean isSelected = list.getSelected() != null;
		play.enabled = isSelected;
		edit.enabled = isSelected;
		delete.enabled = isSelected;
		recreate.enabled = isSelected;
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
		WorldIconManager.clearCache();
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (!button.enabled) {
			return;
		}
		WorldRow row = list == null ? null : list.getSelected();
		if (button.id == BACK) {
			mc.displayGuiScreen(field_146632_a);
		} else if (button.id == CREATE) {
			mc.displayGuiScreen(new GuiCreateWorld(this));
		} else if (row != null) {
			if (button.id == PLAY) {
				func_146615_e(row.index);
			} else if (button.id == EDIT) {
				mc.displayGuiScreen(new GuiEditWorld(this, row.folder));
			} else if (button.id == DELETE) {
				mc.displayGuiScreen(func_152129_a(this, row.name, row.index));
			} else if (button.id == RECREATE) {
				recreate(row.folder);
			}
		}
	}

	private void recreate(String folder) {
		ISaveHandler save = mc.getSaveLoader().getSaveLoader(folder, false);
		WorldInfo info = save.loadWorldInfo();
		save.flush();
		if (info != null) {
			GuiCreateWorld screen = new GuiCreateWorld(this);
			screen.func_146318_a(info);
			mc.displayGuiScreen(screen);
		}
	}

	@Override
	public void confirmClicked(boolean result, int id) {
		if (result && id >= 0 && id < field_146639_s.size()) {
			ISaveFormat saves = mc.getSaveLoader();
			saves.flushCache();
			saves.deleteWorldDirectory(func_146621_a(id));
			selected = null;
		}
		mc.displayGuiScreen(this);
	}

	@Override
	public void updateScreen() {
		if (search != null) {
			search.updateCursorCounter();
		}
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(field_146632_a);
		} else if (key == Keyboard.KEY_UP || key == Keyboard.KEY_DOWN) {
			list.move(key == Keyboard.KEY_UP ? -1 : 1);
		} else if ((key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) && isListFocused) {
			if (play.enabled) {
				playClick();
				actionPerformed(play);
			}
		} else if (search.textboxKeyTyped(character, key)) {
			list.fill();
			updateButtons();
		}
	}

	private static void playClick() {
		Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1F));
	}

	private void setListFocused(boolean isFocused) {
		isListFocused = isFocused;
		search.setFocused(!isFocused);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		if (search.contains(mouseX, mouseY)) {
			setListFocused(false);
		}
		if (search.isFocused()) {
			search.mouseClicked(mouseX, mouseY, button);
			//It keeps being written when nothing else is
			search.setFocused(true);
		}
		if (button == 0) {
			list.press(mouseX, mouseY);
		}
		if (mc.currentScreen == this) {
			for (Object object : buttonList.toArray()) {
				GuiButton pressed = (GuiButton) object;
				if (button == 0 && pressed.mousePressed(mc, mouseX, mouseY)) {
					pressed.func_146113_a(mc.getSoundHandler());
					actionPerformed(pressed);
					return;
				}
			}
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
		super.mouseMovedOrUp(mouseX, mouseY, button);
		if (button == 0 && list != null) {
			list.release(mouseX, mouseY);
		}
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		if (list != null) {
			list.scrollWheel(Mouse.getEventDWheel());
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		MenuBackground.draw(width, height);
		if (list == null) {
			return;
		}
		list.draw(this, mouseX, mouseY);
		drawCenteredString(fontRendererObj, I18n.format("selectWorld.title"), width / 2, 8, 0xFFFFFF);
		search.drawTextBox();
		for (Object button : buttonList) {
			((GuiButton) button).drawButton(mc, mouseX, mouseY);
		}
	}

	private String shorten(String text) {
		if (fontRendererObj.getStringWidth(text) <= MAX_TEXT_WIDTH) {
			return text;
		}
		return fontRendererObj.trimStringToWidth(text, MAX_TEXT_WIDTH - fontRendererObj.getStringWidth("...")) + "...";
	}

	private class WorldList extends MenuList<WorldRow> {

		private WorldList() {
			super(GuiWorlds.this.mc, GuiWorlds.this.width, HEADER_HEIGHT, GuiWorlds.this.height - FOOTER_HEIGHT, ROW_WIDTH, ROW_HEIGHT, true);
			fill();
		}

		private void fill() {
			rows.clear();
			String filter = search.getText().toLowerCase(Locale.ROOT);
			for (int i = 0; i < field_146639_s.size(); i++) {
				WorldRow row = new WorldRow(i, (SaveFormatComparator) field_146639_s.get(i));
				if (row.name.toLowerCase(Locale.ROOT).contains(filter) || row.folder.toLowerCase(Locale.ROOT).contains(filter)) {
					rows.add(row);
				}
			}
			setScroll(getScroll());
			if (getSelected() == null) {
				selected = null;
			}
		}

		private void move(int step) {
			if (rows.isEmpty()) {
				return;
			}
			int index = getSelected() == null ? step > 0 ? 0 : rows.size() - 1 : Math.max(0, Math.min(rows.indexOf(getSelected()) + step, rows.size() - 1));
			selected = rows.get(index).folder;
			setListFocused(true);
			updateButtons();
			show(rows.get(index));
		}

		@Override
		protected boolean canSelect() {
			return true;
		}

		@Override
		protected WorldRow getSelected() {
			for (WorldRow row : rows) {
				if (row.folder.equals(selected)) {
					return row;
				}
			}
			return null;
		}

		@Override
		protected boolean isFocused() {
			return isListFocused;
		}
	}

	private class WorldRow extends MenuList.Row {

		/** Among all the worlds, even the ones that are not shown */
		private final int index;
		private final String folder;
		private final String name;
		private final String lastPlayed;
		private final String info;
		private int iconX;

		private WorldRow(int index, SaveFormatComparator world) {
			super(ROW_HEIGHT);
			this.index = index;
			folder = world.getFileName();
			name = func_146614_d(index);
			lastPlayed = shorten(folder + " (" + dateFormat.format(new Date(world.getLastTimePlayed())) + ")");
			info = shorten(getInfo(world));
		}

		private String getInfo(SaveFormatComparator world) {
			if (world.requiresConversion()) {
				return EnumChatFormatting.RED + I18n.format("selectWorld.conversion");
			}
			String text = world.isHardcoreModeEnabled() ? EnumChatFormatting.RED + I18n.format("gameMode.hardcore") + EnumChatFormatting.RESET
					: I18n.format("gameMode." + world.getEnumGameType().getName());
			if (world.getCheatsEnabled()) {
				text += ", " + I18n.format("selectWorld.commands");
			}
			return text + ", " + I18n.format("selectWorld.version") + " " + VERSION;
		}

		private boolean isOverIcon(int mouseX, int mouseY) {
			return mouseX >= iconX && mouseX < iconX + ICON_SIZE && mouseY >= getY() && mouseY < getY() + ICON_SIZE;
		}

		@Override
		protected void draw(int rowIndex, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			iconX = x;
			fontRendererObj.drawStringWithShadow(shorten(name), x + TEXT_X, y + 1, 0xFFFFFF);
			fontRendererObj.drawStringWithShadow(lastPlayed, x + TEXT_X, y + 12, INFO_COLOR);
			fontRendererObj.drawStringWithShadow(info, x + TEXT_X, y + 21, INFO_COLOR);
			GL11.glColor4f(1F, 1F, 1F, 1F);
			WorldIconManager.drawIcon(WorldIconManager.getOrLoadIcon(folder), x, y);
			if (isHovered) {
				Gui.drawRect(x, y, x + ICON_SIZE, y + ICON_SIZE, HOVERED_ICON_COLOR);
				GL11.glColor4f(1F, 1F, 1F, 1F);
				GuiSprites.draw(isOverIcon(mouseX, mouseY) ? "world_list/join_highlighted" : "world_list/join", x, y, ICON_SIZE, ICON_SIZE);
			}
		}

		@Override
		protected void press(int mouseX, int mouseY) {
			if (mouseX < iconX - 2 || mouseX >= iconX - 2 + ROW_WIDTH) {
				return;
			}
			long time = Minecraft.getSystemTime();
			boolean isDoubleClick = folder.equals(selected) && time - lastClick < DOUBLE_CLICK_TIME;
			lastClick = time;
			selected = folder;
			setListFocused(true);
			updateButtons();
			if (isDoubleClick || isOverIcon(mouseX, mouseY)) {
				playClick();
				func_146615_e(index);
			}
		}
	}
}
