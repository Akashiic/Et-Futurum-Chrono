package ganymedes01.etfuturum.client.gui.options;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.SearchScreen;
import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import ganymedes01.etfuturum.client.gui.worlds.WorldFiles;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The lists of the resource packs. The ones that are chosen are only used when the player leaves the screen, and only if they are not the same
 * as before. Newer versions also accept files dropped in the window, which can't be known here, so the text about it is left out.
 */
public class GuiPacks extends SearchScreen implements GuiYesNoCallback {

	private static final int HEADER_HEIGHT = 49;
	private static final int FOOTER_HEIGHT = 33;
	private static final int LIST_WIDTH = 200;
	private static final int LIST_MARGIN = 15;
	private static final int ROW_HEIGHT = 36;
	private static final int TITLE_HEIGHT = 13;
	private static final int ICON_SIZE = 32;
	private static final int SCROLLBAR_WIDTH = 6;
	private static final int TEXT_WIDTH = 157;
	private static final int MAX_LINES = 2;
	private static final int DESCRIPTION_COLOR = 0x808080;
	private static final int BUILTIN_COLOR = 0xAAAAAA;
	private static final int HOVERED_ICON_COLOR = 0xA0909090;
	private static final int INCOMPATIBLE_COLOR = 0xFF770000;
	private static final int TICKS_BETWEEN_CHECKS = 20;
	private static final int OPEN_FOLDER = 0;
	private static final int DONE = 1;

	private final ResourcePackRepository repository;
	/** The first one is the one above the other ones */
	private final List<PackEntry> chosen = new ArrayList<>();
	private final List<PackEntry> available = new ArrayList<>();
	private PackList availableList;
	private PackList chosenList;
	private GuiButton openFolder;
	private PackEntry waitingForAnswer;
	private long folderState;
	private int ticks;

	public GuiPacks(GuiScreen parent, ResourcePackRepository repository) {
		super(parent, "resourcePack.title", "gui.packSelection.search", 30);
		this.repository = repository;
		for (Object pack : repository.getRepositoryEntries()) {
			chosen.add(0, new PackEntry((ResourcePackRepository.Entry) pack));
		}
		chosen.add(new PackEntry(null));
		findPacks();
	}

	/**
	 * Looks for files that were added or removed.
	 */
	@SuppressWarnings("unchecked")
	private void findPacks() {
		folderState = getFolderState();
		repository.updateRepositoryEntriesAll();
		List<ResourcePackRepository.Entry> packs = new ArrayList<>(repository.getRepositoryEntriesAll());
		removeMissing(chosen, packs);
		removeMissing(available, packs);
		for (PackEntry entry : chosen) {
			packs.remove(entry.pack);
		}
		for (PackEntry entry : available) {
			packs.remove(entry.pack);
		}
		packs.sort(Comparator.comparing(ResourcePackRepository.Entry::getResourcePackName));
		for (ResourcePackRepository.Entry pack : packs) {
			available.add(new PackEntry(pack));
		}
	}

	private static void removeMissing(List<PackEntry> entries, List<ResourcePackRepository.Entry> packs) {
		entries.removeIf(entry -> {
			if (entry.pack == null || packs.contains(entry.pack)) {
				return false;
			}
			entry.deleteIcon();
			return true;
		});
	}

	private long getFolderState() {
		File[] files = repository.getDirResourcepacks().listFiles();
		long state = 0;
		if (files != null) {
			for (File file : files) {
				state += file.getName().hashCode() * 31L + file.lastModified() + file.length();
			}
		}
		return state;
	}

	@Override
	public void initGui() {
		super.initGui();
		openFolder = addButton(OPEN_FOLDER, width / 2 - 154, height - 26, "pack.openFolder");
		addButton(DONE, width / 2 + 4, height - 26, "gui.done");
		addList(availableList = new PackList(width / 2 - LIST_MARGIN - LIST_WIDTH, "pack.available.title", available, availableList));
		addList(chosenList = new PackList(width / 2 + LIST_MARGIN, "pack.selected.title", chosen, chosenList));
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		chosen.forEach(PackEntry::deleteIcon);
		available.forEach(PackEntry::deleteIcon);
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (++ticks % TICKS_BETWEEN_CHECKS == 0 && getFolderState() != folderState) {
			findPacks();
			filter();
		}
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button.id == OPEN_FOLDER) {
			WorldFiles.open(repository.getDirResourcepacks());
		} else {
			close();
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void close() {
		List<ResourcePackRepository.Entry> packs = new ArrayList<>();
		for (PackEntry entry : chosen) {
			if (entry.pack != null) {
				packs.add(0, entry.pack);
			}
		}
		if (!packs.equals(repository.getRepositoryEntries())) {
			repository.func_148527_a(packs);
			mc.gameSettings.resourcePacks.clear();
			for (ResourcePackRepository.Entry pack : packs) {
				mc.gameSettings.resourcePacks.add(pack.getResourcePackName());
			}
			mc.gameSettings.saveOptions();
			mc.refreshResources();
		}
		mc.displayGuiScreen(parent);
	}

	@Override
	protected void filter() {
		availableList.fill();
		chosenList.fill();
	}

	@Override
	protected boolean useList(int key) {
		PackList list = isFocused(availableList) ? availableList : isFocused(chosenList) ? chosenList : null;
		if (list == null) {
			return false;
		}
		PackEntry selected = list.selected;
		if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER || key == Keyboard.KEY_SPACE) {
			if (selected != null && selected.pack != null) {
				transfer(selected);
				focus(availableList.selected == null ? chosenList : availableList);
			}
			return true;
		}
		if (key == Keyboard.KEY_UP || key == Keyboard.KEY_DOWN) {
			int step = key == Keyboard.KEY_UP ? -1 : 1;
			if (!isShiftKeyDown()) {
				list.move(step);
			} else if (canMove(selected, step)) {
				move(selected, step);
			}
			return true;
		}
		return false;
	}

	/**
	 * Chooses the pack, or stops using it.
	 */
	private void transfer(PackEntry entry) {
		if (chosen.contains(entry)) {
			chosen.remove(entry);
			available.add(0, entry);
			select(availableList, entry);
		} else if (entry.problem != null) {
			waitingForAnswer = entry;
			mc.displayGuiScreen(new GuiYesNo(this, I18n.format("pack.incompatible.confirm.title"), I18n.format("pack.incompatible.confirm." + entry.problem), 0));
		} else {
			choose(entry);
		}
	}

	private void choose(PackEntry entry) {
		available.remove(entry);
		chosen.add(0, entry);
		select(chosenList, entry);
	}

	@Override
	public void confirmClicked(boolean result, int id) {
		mc.displayGuiScreen(this);
		if (result && available.contains(waitingForAnswer)) {
			choose(waitingForAnswer);
		}
		waitingForAnswer = null;
	}

	private void select(PackList list, PackEntry entry) {
		availableList.selected = null;
		chosenList.selected = null;
		list.selected = entry;
		filter();
	}

	private boolean canMove(PackEntry entry, int step) {
		int index = chosen.indexOf(entry) + step;
		return entry != null && entry.pack != null && chosen.contains(entry) && index >= 0 && index < chosen.size() && chosen.get(index).pack != null;
	}

	private void move(PackEntry entry, int step) {
		Collections.swap(chosen, chosen.indexOf(entry), chosen.indexOf(entry) + step);
		select(chosenList, entry);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		if (openFolder.func_146115_a()) {
			WidgetTooltip.draw(this, I18n.format("pack.folderInfo"), openFolder.yPosition, openFolder.height, mouseX, mouseY);
		}
	}

	private class PackList extends MenuList<MenuList.Row> {

		private final String title;
		private final List<PackEntry> entries;
		private PackEntry selected;

		private PackList(int left, String title, List<PackEntry> entries, PackList old) {
			super(GuiPacks.this.mc, left, LIST_WIDTH, HEADER_HEIGHT, GuiPacks.this.height - FOOTER_HEIGHT, LIST_WIDTH - 4, ROW_HEIGHT, true);
			this.title = EnumChatFormatting.UNDERLINE + "" + EnumChatFormatting.BOLD + I18n.format(title);
			this.entries = entries;
			fill();
			if (old != null) {
				selected = old.selected;
				setScroll(old.getScroll());
			}
		}

		private void fill() {
			String filter = getFilter().toLowerCase(Locale.ROOT);
			rows.clear();
			rows.add(new TitleRow(this));
			for (PackEntry entry : entries) {
				if (entry.contains(filter)) {
					rows.add(new PackRow(this, entry));
				}
			}
			setScroll(getScroll());
		}

		private void move(int step) {
			int index = Math.max(1, Math.min(rows.indexOf(getSelected()) + step, rows.size() - 1));
			if (index < rows.size()) {
				selected = ((PackRow) rows.get(index)).entry;
				show(rows.get(index));
			}
		}

		private int getScrollbarSpace() {
			return canScroll() ? SCROLLBAR_WIDTH : 0;
		}

		@Override
		protected int getRowWidth() {
			return super.getRowWidth() - getScrollbarSpace();
		}

		@Override
		protected int getScrollbarX() {
			return left + LIST_WIDTH - SCROLLBAR_WIDTH;
		}

		@Override
		protected boolean canSelect() {
			return true;
		}

		@Override
		protected MenuList.Row getSelected() {
			for (MenuList.Row row : rows) {
				if (row instanceof PackRow && ((PackRow) row).entry == selected) {
					return row;
				}
			}
			return null;
		}

		@Override
		protected boolean isFocused() {
			return GuiPacks.this.isFocused(this);
		}
	}

	private class TitleRow extends MenuList.Row {

		private final PackList list;

		private TitleRow(PackList list) {
			super(TITLE_HEIGHT);
			this.list = list;
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			fontRendererObj.drawStringWithShadow(list.title, x - 2 + (width + 4) / 2 - fontRendererObj.getStringWidth(list.title) / 2, y, 0xFFFFFF);
		}
	}

	private class PackRow extends MenuList.Row {

		private final PackList list;
		private final PackEntry entry;
		private int left;

		private PackRow(PackList list, PackEntry entry) {
			super(ROW_HEIGHT);
			this.list = list;
			this.entry = entry;
		}

		@Override
		@SuppressWarnings("unchecked")
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			left = x;
			if (entry.problem != null) {
				Gui.drawRect(x - 1, y - 1, x + width + 1, y + height + 1, INCOMPATIBLE_COLOR);
			}
			GL11.glColor4f(1F, 1F, 1F, 1F);
			GuiSprites.draw(entry.getIcon(), x, y, ICON_SIZE, ICON_SIZE);
			String name = entry.name;
			String description = entry.description;
			if (isHovered || list.isFocused() && list.selected == entry) {
				Gui.drawRect(x, y, x + ICON_SIZE, y + ICON_SIZE, HOVERED_ICON_COLOR);
				GL11.glColor4f(1F, 1F, 1F, 1F);
				if (entry.problem != null) {
					name = I18n.format("pack.incompatible");
					description = I18n.format("pack.incompatible." + entry.problem);
				}
				if (entry.pack != null) {
					drawArrows(x, y, mouseX - x, mouseY - y);
				}
			}
			int textWidth = TEXT_WIDTH - list.getScrollbarSpace();
			if (fontRendererObj.getStringWidth(name) > textWidth) {
				name = shorten(name, textWidth);
			}
			fontRendererObj.drawStringWithShadow(name, x + ICON_SIZE + 2, y + 1, 0xFFFFFF);
			List<String> lines = fontRendererObj.listFormattedStringToWidth(description, textWidth);
			for (int i = 0; i < Math.min(lines.size(), MAX_LINES); i++) {
				String line = i == MAX_LINES - 1 && lines.size() > MAX_LINES ? shorten(lines.get(i) + ' ' + lines.get(i + 1), textWidth) : lines.get(i);
				fontRendererObj.drawStringWithShadow(line, x + ICON_SIZE + 2, y + 12 + i * fontRendererObj.FONT_HEIGHT, entry.pack == null ? BUILTIN_COLOR : DESCRIPTION_COLOR);
			}
			GL11.glColor4f(1F, 1F, 1F, 1F);
		}

		private String shorten(String text, int width) {
			return fontRendererObj.trimStringToWidth(text, width - fontRendererObj.getStringWidth("...")) + "...";
		}

		private void drawArrows(int x, int y, int mouseX, int mouseY) {
			if (list == availableList) {
				drawArrow("select", x, y, isOverIcon(mouseX, mouseY));
				return;
			}
			drawArrow("unselect", x, y, isOverIcon(mouseX, mouseY) && mouseX < ICON_SIZE / 2);
			if (canMove(entry, -1)) {
				drawArrow("move_up", x, y, isOverUp(mouseX, mouseY));
			}
			if (canMove(entry, 1)) {
				drawArrow("move_down", x, y, isOverDown(mouseX, mouseY));
			}
		}

		private void drawArrow(String name, int x, int y, boolean isOver) {
			GuiSprites.draw("transferable_list/" + name + (isOver ? "_highlighted" : ""), x, y, ICON_SIZE, ICON_SIZE);
		}

		private boolean isOverIcon(int mouseX, int mouseY) {
			return mouseX >= 0 && mouseX < ICON_SIZE && mouseY >= 0 && mouseY < ICON_SIZE;
		}

		private boolean isOverUp(int mouseX, int mouseY) {
			return isOverIcon(mouseX, mouseY) && mouseX >= ICON_SIZE / 2 && mouseY < ICON_SIZE / 2;
		}

		private boolean isOverDown(int mouseX, int mouseY) {
			return isOverIcon(mouseX, mouseY) && mouseX >= ICON_SIZE / 2 && mouseY >= ICON_SIZE / 2;
		}

		@Override
		protected void press(int mouseX, int mouseY) {
			select(list, entry);
			focus(list);
			int x = mouseX - left;
			int y = mouseY - getY();
			if (entry.pack == null || !isOverIcon(x, y)) {
				return;
			}
			if (list == availableList || x < ICON_SIZE / 2) {
				transfer(entry);
			} else if (isOverUp(x, y) && canMove(entry, -1)) {
				move(entry, -1);
			} else if (isOverDown(x, y) && canMove(entry, 1)) {
				move(entry, 1);
			}
		}
	}
}
