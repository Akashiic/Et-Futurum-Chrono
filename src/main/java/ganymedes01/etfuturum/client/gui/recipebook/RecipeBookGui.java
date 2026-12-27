package ganymedes01.etfuturum.client.gui.recipebook;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.gui.inventory.GuiBlastFurnace;
import ganymedes01.etfuturum.client.gui.inventory.GuiSmoker;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.mixins.early.recipebook.client.GuiContainerAccessor;
import ganymedes01.etfuturum.mixins.early.recipebook.client.GuiScreenAccessor;
import ganymedes01.etfuturum.network.PlaceRecipeMessage;
import ganymedes01.etfuturum.recipebook.BookRecipe;
import ganymedes01.etfuturum.recipebook.RecipeBookType;
import ganymedes01.etfuturum.recipebook.RecipeGrid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The recipe book of the open screen, with the button that opens it. It is not a screen, but a part of the ones that make something.
 */
public final class RecipeBookGui {

	public static final Events EVENTS = new Events();

	static final int WIDTH = 147;
	static final int HEIGHT = 166;
	private static final int OFFSET = 86;
	/** With less than this, the book covers the screen. */
	private static final int MIN_WIDTH = 379;
	private static final int BUTTON_WIDTH = 20;
	private static final int BUTTON_HEIGHT = 18;
	private static final int TAB_X = -30;
	private static final int TAB_Y = 3;
	private static final int TAB_WIDTH = 35;
	private static final int TAB_HEIGHT = 27;
	private static final int FILTER_X = 110;
	private static final int FILTER_Y = 12;
	private static final int FILTER_WIDTH = 26;
	private static final int FILTER_HEIGHT = 16;
	private static final int GRID_X = 11;
	private static final int GRID_Y = 31;
	private static final int CELL = 25;
	private static final int COLUMNS = 5;
	private static final int PAGE_SIZE = COLUMNS * 4;
	private static final int GRID_HEIGHT = 126;
	private static final int BACK_X = GRID_X + 27;
	private static final int FORWARD_X = GRID_X + 82;
	private static final int PAGE_Y = GRID_Y + 106;
	private static final int PAGE_WIDTH = 12;
	private static final int PAGE_HEIGHT = 17;
	private static final int MAX_SEARCH = 50;
	private static final int TOOLTIP_MARGIN = 3;
	private static final int MAX_TOOLTIP_DISTANCE = 5;
	/** Of one line, with its margins */
	private static final int TOOLTIP_HEIGHT = 14;
	/** How much above the mouse tooltips are in 1.7.10 */
	private static final int TOOLTIP_OFFSET = 12;
	private static final long MILLISECONDS_PER_ITEM = 1500L;
	private static final long HIGHLIGHT_TIME = 750L;
	/** Buttons of other mods that are farther than this from the window do not belong to it. */
	private static final int BUTTON_DISTANCE = 32;
	private static final int GHOST_COLOR = 0x30FF0000;
	private static final int GHOST_COVER = 0x30FFFFFF;
	private static final ResourceLocation BACKGROUND = new ResourceLocation("textures/gui/modern/recipe_book.png");

	private static RecipeBookGui current;

	private final Minecraft mc = Minecraft.getMinecraft();
	private final GuiContainer gui;
	private final GuiContainerAccessor window;
	private final RecipeGrid grid;
	private final RecipeBookType type;
	private final int buttonX;
	private final int buttonY;

	private int left;
	private int top;
	private int windowLeft;
	private boolean isNarrow;
	private GuiTextField search;
	private RecipeCategory tab = RecipeCategory.ALL;
	private final List<RecipeCategory> tabs = new ArrayList<>();
	private final List<RecipeCategory> tabsWithNew = new ArrayList<>();
	private List<RecipeGroup> groups = Collections.emptyList();
	private int page;
	private RecipeVariants variants;
	/** Since when each group is animated because it has something new. */
	private final Map<RecipeGroup, Long> highlights = new IdentityHashMap<>();
	private long tabHighlightTime;

	private int knownVersion = -1;
	private long inventoryHash;
	/** It stops while Ctrl is held. */
	private long time;
	private long lastTime = Minecraft.getSystemTime();
	private int heldButton = -1;

	private BookRecipe ghost;
	private BookRecipe lastPlaced;

	private RecipeBookGui(GuiContainer gui, RecipeGrid grid, int buttonX, int buttonY) {
		this.gui = gui;
		this.window = (GuiContainerAccessor) gui;
		this.grid = grid;
		this.type = grid.type;
		this.buttonX = buttonX;
		this.buttonY = buttonY;
	}

	/**
	 * @return null if the screen has no recipe book.
	 */
	public static RecipeBookGui get(GuiScreen screen) {
		return current != null && current.gui == screen ? current : null;
	}

	private static RecipeBookGui create(GuiContainer gui) {
		RecipeGrid grid = RecipeGrid.of(gui.inventorySlots);
		if (grid == null) {
			return null;
		}
		if (gui instanceof GuiInventory) {
			return new RecipeBookGui(gui, grid, 104, 61);
		}
		if (gui instanceof GuiCrafting) {
			return new RecipeBookGui(gui, grid, 5, 34);
		}
		boolean isFurnace = gui instanceof GuiFurnace || gui instanceof GuiBlastFurnace || gui instanceof GuiSmoker;
		return isFurnace ? new RecipeBookGui(gui, grid, 20, 34) : null;
	}

	public static void showGhost(int windowId, long id) {
		if (current != null && current.gui == Minecraft.getMinecraft().currentScreen && current.gui.inventorySlots.windowId == windowId) {
			current.ghost = ClientRecipeBook.getRecipe(id);
		}
	}

	public boolean isOpen() {
		return ClientRecipeBook.isOpen(type);
	}

	public boolean coversScreen() {
		return isOpen() && isNarrow;
	}

	/**
	 * Whether this part of the screen is taken by the book or by the window that it moved to the right.
	 */
	public boolean intersects(int x, int y, int width, int height) {
		if (!isOpen()) {
			return false;
		}
		int right = isNarrow ? left + WIDTH : windowLeft + window.etfuturum$getXSize();
		return x < right && x + width > left + TAB_X && y < top + HEIGHT && y + height > top;
	}

	private void init(List<GuiButton> buttons) {
		isNarrow = gui.width < MIN_WIDTH;
		left = (gui.width - WIDTH) / 2 - (isNarrow ? 0 : OFFSET);
		top = (gui.height - HEIGHT) / 2;
		String text = search == null ? "" : search.getText();
		boolean wasFocused = search != null && search.isFocused();
		search = new GuiTextField(mc.fontRenderer, left + 26, top + 14, 79, 12);
		search.setMaxStringLength(MAX_SEARCH);
		search.setText(text);
		search.setFocused(wasFocused);
		variants = null;
		if (isOpen() && !isNarrow) {
			int oldLeft = window.etfuturum$getGuiLeft();
			int xSize = window.etfuturum$getXSize();
			int newLeft = 177 + (gui.width - xSize - 200) / 2;
			window.etfuturum$setGuiLeft(newLeft);
			windowLeft = newLeft;
			for (GuiButton button : buttons) {
				int beforeBook = button.xPosition - oldLeft + left + TAB_X;
				if (button.xPosition + button.width <= oldLeft && beforeBook >= 0) {
					button.xPosition = button.xPosition < oldLeft - BUTTON_DISTANCE ? button.xPosition : beforeBook;
				} else if (button.xPosition + button.width > oldLeft - BUTTON_DISTANCE && button.xPosition < oldLeft + xSize + BUTTON_DISTANCE) {
					button.xPosition += newLeft - oldLeft;
				}
			}
		}
	}

	/**
	 * NEI puts the inventory in the middle of the screen before it is drawn.
	 */
	public void keepWindowInPlace() {
		if (isOpen() && !isNarrow) {
			window.etfuturum$setGuiLeft(windowLeft);
		}
	}

	private void toggle() {
		ClientRecipeBook.toggleOpen(type);
		search.setFocused(false);
		gui.setWorldAndResolution(mc, gui.width, gui.height);
	}

	private void playClick() {
		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1F));
	}

	int getSwapIndex() {
		return (int) (time / MILLISECONDS_PER_ITEM);
	}

	private void updateTime() {
		long now = Minecraft.getSystemTime();
		if (!GuiScreen.isCtrlKeyDown()) {
			time += now - lastTime;
		}
		lastTime = now;
	}

	private long getInventoryHash() {
		long hash = 0;
		for (ItemStack stack : mc.thePlayer.inventory.mainInventory) {
			hash = hash * 31 + getHash(stack);
		}
		for (Slot slot : grid.slots) {
			hash = hash * 31 + getHash(slot.getStack());
		}
		return hash;
	}

	private static long getHash(ItemStack stack) {
		return stack == null || stack.getItem() == null ? 0 : (stack.getItem().hashCode() * 31L + stack.getItemDamage()) * 127 + stack.stackSize * 2L + (stack.hasTagCompound() ? 1 : 0);
	}

	private void updateRecipes() {
		int version = ClientRecipeBook.update();
		long hash = getInventoryHash();
		if (version == knownVersion && hash == inventoryHash) {
			return;
		}
		knownVersion = version;
		inventoryHash = hash;
		ClientRecipeBook.updateCraftable(grid.getAvailableItems(mc.thePlayer), grid);
		updateTabs();
		updateGroups(false);
	}

	private boolean isFiltering() {
		return ClientRecipeBook.isFiltering(type);
	}

	private List<RecipeGroup.Entry> getShown(RecipeGroup group) {
		return isFiltering() ? group.craftable : group.visible;
	}

	private void updateTabs() {
		tabs.clear();
		tabsWithNew.clear();
		for (RecipeCategory category : RecipeCategory.getTabs(type)) {
			boolean isUsed = category == RecipeCategory.ALL;
			for (RecipeGroup group : ClientRecipeBook.getGroups(type)) {
				if (group.category == category && !group.visible.isEmpty()) {
					isUsed = true;
					if (hasNew(group)) {
						tabsWithNew.add(category);
						break;
					}
				}
			}
			if (isUsed) {
				tabs.add(category);
			}
		}
		if (!tabs.contains(tab)) {
			tab = RecipeCategory.ALL;
		}
		tabHighlightTime = Minecraft.getSystemTime();
	}

	private boolean hasNew(RecipeGroup group) {
		for (RecipeGroup.Entry entry : getShown(group)) {
			if (entry.isNew) {
				return true;
			}
		}
		return false;
	}

	private void updateGroups(boolean firstPage) {
		String text = search.getText().toLowerCase(Locale.ROOT);
		List<RecipeGroup> found = new ArrayList<>();
		for (RecipeGroup group : ClientRecipeBook.getGroups(type)) {
			if ((tab == RecipeCategory.ALL || group.category == tab) && !getShown(group).isEmpty() && (text.isEmpty() || group.matches(text))) {
				found.add(group);
			}
		}
		groups = found;
		if (firstPage || page >= getPages()) {
			page = 0;
		}
		showPage();
	}

	private int getPages() {
		return (groups.size() + PAGE_SIZE - 1) / PAGE_SIZE;
	}

	private void showPage() {
		for (int i = page * PAGE_SIZE; i < Math.min(groups.size(), (page + 1) * PAGE_SIZE); i++) {
			RecipeGroup group = groups.get(i);
			if (hasNew(group)) {
				highlights.put(group, Minecraft.getSystemTime());
				getShown(group).forEach(entry -> entry.isNew = false);
			}
		}
	}

	private static boolean isInside(int mouseX, int mouseY, int x, int y, int width, int height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

	private boolean isOnButton(int mouseX, int mouseY) {
		return !coversScreen() && isInside(mouseX, mouseY, window.etfuturum$getGuiLeft() + buttonX, window.etfuturum$getGuiTop() + buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
	}

	private boolean isOnFilter(int mouseX, int mouseY) {
		return isInside(mouseX, mouseY, left + FILTER_X, top + FILTER_Y, FILTER_WIDTH, FILTER_HEIGHT);
	}

	private boolean isOnPageButton(int mouseX, int mouseY, boolean forward) {
		return (forward ? page < getPages() - 1 : page > 0)
				&& isInside(mouseX, mouseY, left + (forward ? FORWARD_X : BACK_X), top + PAGE_Y, PAGE_WIDTH, PAGE_HEIGHT);
	}

	private RecipeCategory getTabAt(int mouseX, int mouseY) {
		int index = (mouseY - top - TAB_Y) / TAB_HEIGHT;
		return isInside(mouseX, mouseY, left + TAB_X, top + TAB_Y, TAB_WIDTH, tabs.size() * TAB_HEIGHT) ? tabs.get(index) : null;
	}

	/**
	 * @return The place in the page, or -1
	 */
	private int getCellAt(int mouseX, int mouseY) {
		if (!isInside(mouseX, mouseY, left + GRID_X, top + GRID_Y, COLUMNS * CELL, PAGE_SIZE / COLUMNS * CELL)) {
			return -1;
		}
		int cell = (mouseY - top - GRID_Y) / CELL * COLUMNS + (mouseX - left - GRID_X) / CELL;
		return page * PAGE_SIZE + cell < groups.size() ? cell : -1;
	}

	public void draw(int mouseX, int mouseY) {
		updateTime();
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		if (!coversScreen()) {
			GuiSprites.draw(isOnButton(mouseX, mouseY) ? "recipe_book/button_highlighted" : "recipe_book/button", window.etfuturum$getGuiLeft() + buttonX,
					window.etfuturum$getGuiTop() + buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
		}
		if (isOpen()) {
			updateRecipes();
			//What is below the variants does not react to the mouse
			int x = variants == null ? mouseX : -1000;
			GuiSprites.drawPart(BACKGROUND, left, top, WIDTH, HEIGHT, 1, 1, WIDTH, HEIGHT, 256, 256);
			drawTabs();
			drawSearch();
			drawFilter(x, mouseY);
			drawPage(x, mouseY);
			if (variants != null) {
				GL11.glPushMatrix();
				GL11.glTranslatef(0F, 0F, 100F);
				variants.draw(mouseX, mouseY, getSwapIndex());
				GL11.glPopMatrix();
			}
		}
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	/**
	 * What is new grows and shrinks once.
	 */
	private static void startHighlight(long since, int centerX, int centerY) {
		GL11.glPushMatrix();
		long passed = Minecraft.getSystemTime() - since;
		if (passed < HIGHLIGHT_TIME) {
			float scale = 1F + 0.1F * (float) Math.sin((float) passed / HIGHLIGHT_TIME * Math.PI);
			GL11.glTranslatef(centerX, centerY, 0F);
			GL11.glScalef(scale, scale, 1F);
			GL11.glTranslatef(-centerX, -centerY, 0F);
		}
	}

	private void drawTabs() {
		for (int i = 0; i < tabs.size(); i++) {
			RecipeCategory category = tabs.get(i);
			boolean isSelected = category == tab;
			int x = left + TAB_X - (isSelected ? 2 : 0);
			int y = top + TAB_Y + i * TAB_HEIGHT;
			startHighlight(tabsWithNew.contains(category) ? tabHighlightTime : 0, x + 8, y + 12);
			GuiSprites.draw(isSelected ? "recipe_book/tab_selected" : "recipe_book/tab", x, y, TAB_WIDTH, TAB_HEIGHT);
			if (category.secondIcon == null) {
				BookItems.draw(category.icon, x + 9, y + 5);
			} else {
				BookItems.draw(category.icon, x + 3, y + 5);
				BookItems.draw(category.secondIcon, x + 14, y + 5);
			}
			GL11.glPopMatrix();
		}
	}

	private void drawSearch() {
		search.drawTextBox();
		if (search.getText().isEmpty() && !search.isFocused()) {
			mc.fontRenderer.drawStringWithShadow("\u00a7o" + I18n.format("gui.recipebook.search_hint"), search.xPosition + 4, search.yPosition + 2, 0x808080);
		}
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	private void drawFilter(int mouseX, int mouseY) {
		String name = (type == RecipeBookType.CRAFTING ? "recipe_book/filter_" : "recipe_book/furnace_filter_") + (isFiltering() ? "enabled" : "disabled");
		GuiSprites.draw(isOnFilter(mouseX, mouseY) ? name + "_highlighted" : name, left + FILTER_X, top + FILTER_Y, FILTER_WIDTH, FILTER_HEIGHT);
	}

	private void drawPage(int mouseX, int mouseY) {
		if (getPages() > 1) {
			String text = I18n.format("gui.recipebook.page", page + 1, getPages());
			mc.fontRenderer.drawString(text, left + GRID_X + (COLUMNS * CELL - mc.fontRenderer.getStringWidth(text)) / 2, top + GRID_Y + 110, 0xFFFFFF);
			GL11.glColor4f(1F, 1F, 1F, 1F);
			if (page > 0) {
				GuiSprites.draw(isOnPageButton(mouseX, mouseY, false) ? "recipe_book/page_backward_highlighted" : "recipe_book/page_backward",
						left + BACK_X, top + PAGE_Y, PAGE_WIDTH, PAGE_HEIGHT);
			}
			if (page < getPages() - 1) {
				GuiSprites.draw(isOnPageButton(mouseX, mouseY, true) ? "recipe_book/page_forward_highlighted" : "recipe_book/page_forward",
						left + FORWARD_X, top + PAGE_Y, PAGE_WIDTH, PAGE_HEIGHT);
			}
		}
		int hovered = getCellAt(mouseX, mouseY);
		for (int cell = 0; cell < PAGE_SIZE && page * PAGE_SIZE + cell < groups.size(); cell++) {
			drawGroup(groups.get(page * PAGE_SIZE + cell), left + GRID_X + cell % COLUMNS * CELL, top + GRID_Y + cell / COLUMNS * CELL, cell == hovered);
		}
	}

	private RecipeGroup.Entry getShownEntry(RecipeGroup group) {
		List<RecipeGroup.Entry> shown = getShown(group);
		return shown.get(getSwapIndex() % shown.size());
	}

	private void drawGroup(RecipeGroup group, int x, int y, boolean isHovered) {
		List<RecipeGroup.Entry> shown = getShown(group);
		boolean hasMany = shown.size() > 1;
		startHighlight(highlights.getOrDefault(group, 0L), x + 8, y + 12);
		GuiSprites.draw((hasMany ? "recipe_book/slot_many_" : "recipe_book/slot_") + (group.craftable.isEmpty() ? "uncraftable" : "craftable"), x, y, CELL, CELL);
		if (isHovered) {
			GuiSprites.draw("recipe_book/slot_highlight_back", x, y, CELL, CELL);
		}
		ItemStack output = getShownEntry(group).recipe.output;
		int offset = 4;
		if (hasMany && haveSameOutput(shown)) {
			BookItems.draw(output, x + offset + 1, y + offset + 1);
			GL11.glTranslatef(0F, 0F, 20F);
			offset--;
		}
		BookItems.draw(output, x + offset, y + offset);
		if (isHovered) {
			GuiSprites.draw("recipe_book/slot_highlight_front", x, y, CELL, CELL);
		}
		GL11.glPopMatrix();
	}

	private static boolean haveSameOutput(List<RecipeGroup.Entry> entries) {
		ItemStack first = entries.get(0).recipe.output;
		for (RecipeGroup.Entry entry : entries) {
			if (!first.isItemEqual(entry.recipe.output)) {
				return false;
			}
		}
		return true;
	}

	private static ItemStack getExample(List<ItemStack> ingredient, int index) {
		List<ItemStack> examples = ClientRecipeBook.getExamples(ingredient);
		return examples.get(index % examples.size());
	}

	/**
	 * Shows where the ingredients of a recipe go. The position of the window is already applied.
	 */
	public void drawGhosts() {
		if (ghost == null) {
			return;
		}
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		for (Slot slot : grid.slots) {
			drawGhost(slot);
		}
		drawGhost(grid.result);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
	}

	private void drawGhost(Slot slot) {
		ItemStack stack = getGhost(slot);
		if (stack == null) {
			return;
		}
		int x = slot.xDisplayPosition;
		int y = slot.yDisplayPosition;
		boolean isResult = slot == grid.result;
		int border = isResult && !(gui instanceof GuiInventory) ? 4 : 0;
		Gui.drawRect(x - border, y - border, x + 16 + border, y + 16 + border, GHOST_COLOR);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		BookItems.draw(stack, x, y);
		Gui.drawRect(x, y, x + 16, y + 16, GHOST_COVER);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		if (isResult && stack.stackSize > 1) {
			String amount = String.valueOf(stack.stackSize);
			mc.fontRenderer.drawStringWithShadow(amount, x + 17 - mc.fontRenderer.getStringWidth(amount), y + 9, 0xFFFFFF);
		}
	}

	private ItemStack getGhost(Slot slot) {
		if (ghost == null || slot == null || slot.getHasStack()) {
			return null;
		}
		if (slot == grid.result) {
			return ghost.output;
		}
		int[] slots = ghost.getGridSlots(grid.width, grid.height);
		for (int i = 0; i < slots.length; i++) {
			if (grid.slots[slots[i]] == slot && ghost.ingredients.get(i) != null) {
				return getExample(ghost.ingredients.get(i), getSwapIndex());
			}
		}
		return null;
	}

	public void onSlotClicked(Slot slot) {
		if (slot != null && (slot == grid.result || slot == grid.fuel || Arrays.asList(grid.slots).contains(slot))) {
			ghost = null;
			lastPlaced = null;
		}
	}

	public void drawTooltips(int mouseX, int mouseY) {
		List<String> lines = getTooltip(mouseX, mouseY);
		if (lines != null) {
			((GuiScreenAccessor) gui).etfuturum$drawTooltip(lines, mouseX, getTooltipY(mouseX, mouseY));
			GL11.glDisable(GL11.GL_LIGHTING);
		}
	}

	/**
	 * The tooltips of buttons are below them, or above where there is no space, so that they don't cover the button.
	 *
	 * @return Where the mouse has to be for the tooltip to be there.
	 */
	private int getTooltipY(int mouseX, int mouseY) {
		int buttonTop;
		int buttonHeight;
		if (isOnButton(mouseX, mouseY)) {
			buttonTop = window.etfuturum$getGuiTop() + buttonY;
			buttonHeight = BUTTON_HEIGHT;
		} else if (isOpen() && variants == null && isOnFilter(mouseX, mouseY)) {
			buttonTop = top + FILTER_Y;
			buttonHeight = FILTER_HEIGHT;
		} else if (isOpen() && variants == null && (isOnPageButton(mouseX, mouseY, true) || isOnPageButton(mouseX, mouseY, false))) {
			buttonTop = top + PAGE_Y;
			buttonHeight = PAGE_HEIGHT;
		} else if (isOpen() && variants == null && getTabAt(mouseX, mouseY) != null) {
			buttonTop = mouseY - (mouseY - top - TAB_Y) % TAB_HEIGHT;
			buttonHeight = TAB_HEIGHT;
		} else {
			return mouseY;
		}
		int y = mouseY + TOOLTIP_MARGIN;
		if (buttonTop + buttonHeight * 2 + TOOLTIP_HEIGHT <= gui.height - MAX_TOOLTIP_DISTANCE) {
			y += getTooltipDistance(y, buttonTop, buttonHeight);
		} else {
			y -= TOOLTIP_HEIGHT + getTooltipDistance(y, buttonTop + buttonHeight, buttonHeight);
		}
		return y + TOOLTIP_OFFSET;
	}

	private static int getTooltipDistance(int y, int buttonY, int buttonHeight) {
		float distance = Math.min(Math.abs(y - buttonY), buttonHeight) / (float) buttonHeight;
		int farthest = buttonHeight - TOOLTIP_MARGIN;
		return Math.round(farthest + distance * (MAX_TOOLTIP_DISTANCE - farthest));
	}

	private List<String> getTooltip(int mouseX, int mouseY) {
		if (mc.thePlayer.inventory.getItemStack() != null) {
			return null;
		}
		if (isOnButton(mouseX, mouseY)) {
			return Collections.singletonList(I18n.format("gui.recipebook.tooltip"));
		}
		if (!coversScreen()) {
			for (Object object : gui.inventorySlots.inventorySlots) {
				Slot slot = (Slot) object;
				if (isInside(mouseX - window.etfuturum$getGuiLeft(), mouseY - window.etfuturum$getGuiTop(), slot.xDisplayPosition, slot.yDisplayPosition, 16, 16)) {
					ItemStack stack = getGhost(slot);
					return stack == null ? null : BookItems.getTooltip(stack);
				}
			}
		}
		if (!isOpen() || variants != null) {
			return null;
		}
		if (isOnFilter(mouseX, mouseY)) {
			return Collections.singletonList(I18n.format("gui.recipebook.toggleRecipes." + (isFiltering() ? getFilterName() : "all")));
		}
		RecipeCategory hoveredTab = getTabAt(mouseX, mouseY);
		if (hoveredTab != null) {
			return Collections.singletonList(I18n.format(hoveredTab.name));
		}
		if (isOnPageButton(mouseX, mouseY, true)) {
			return Collections.singletonList(I18n.format("gui.recipebook.next_page"));
		}
		if (isOnPageButton(mouseX, mouseY, false)) {
			return Collections.singletonList(I18n.format("gui.recipebook.previous_page"));
		}
		int cell = getCellAt(mouseX, mouseY);
		if (cell < 0) {
			return null;
		}
		RecipeGroup group = groups.get(page * PAGE_SIZE + cell);
		List<String> lines = BookItems.getTooltip(getShownEntry(group).recipe.output);
		if (getShown(group).size() > 1) {
			lines.add(I18n.format("gui.recipebook.moreRecipes"));
		}
		return lines;
	}

	private String getFilterName() {
		switch (type) {
			case FURNACE:
				return "smeltable";
			case BLAST_FURNACE:
				return "blastable";
			case SMOKER:
				return "smokable";
			default:
				return "craftable";
		}
	}

	/**
	 * @return true if the current event of the mouse is only for the book.
	 */
	public boolean handleMouse() {
		int button = Mouse.getEventButton();
		if (button < 0) {
			return heldButton >= 0;
		}
		if (!Mouse.getEventButtonState()) {
			boolean wasHeld = heldButton == button;
			if (wasHeld) {
				heldButton = -1;
			}
			return wasHeld;
		}
		int x = Mouse.getEventX() * gui.width / mc.displayWidth;
		int y = gui.height - Mouse.getEventY() * gui.height / mc.displayHeight - 1;
		if (click(x, y, button)) {
			heldButton = button;
			return true;
		}
		return false;
	}

	public boolean click(int mouseX, int mouseY, int button) {
		if (button == 0 && isOnButton(mouseX, mouseY)) {
			playClick();
			toggle();
			return true;
		}
		if (!isOpen()) {
			return false;
		}
		if (variants != null) {
			BookRecipe recipe = button == 0 ? variants.getRecipeAt(mouseX, mouseY) : null;
			if (recipe != null) {
				playClick();
				place(recipe, variants.isCraftable(recipe));
			}
			if (recipe != null || !variants.contains(mouseX, mouseY)) {
				variants = null;
			}
			return true;
		}
		boolean isOnMagnifier = isInside(mouseX, mouseY, left + 8, top + 13, 17, 14);
		search.mouseClicked(isOnMagnifier ? search.xPosition : mouseX, mouseY, button);
		int cell = getCellAt(mouseX, mouseY);
		if (cell >= 0) {
			clickGroup(groups.get(page * PAGE_SIZE + cell), cell, button);
		} else if (button == 0) {
			clickControls(mouseX, mouseY);
		}
		return isNarrow || isInside(mouseX, mouseY, left, top, WIDTH, HEIGHT) || getTabAt(mouseX, mouseY) != null;
	}

	private void clickControls(int mouseX, int mouseY) {
		RecipeCategory clickedTab = getTabAt(mouseX, mouseY);
		if (clickedTab != null) {
			if (clickedTab != tab) {
				playClick();
				tab = clickedTab;
				updateGroups(true);
			}
		} else if (isOnFilter(mouseX, mouseY)) {
			playClick();
			ClientRecipeBook.toggleFilter(type);
			updateGroups(false);
		} else if (isOnPageButton(mouseX, mouseY, true)) {
			playClick();
			page++;
			showPage();
		} else if (isOnPageButton(mouseX, mouseY, false)) {
			playClick();
			page--;
			showPage();
		}
	}

	private void clickGroup(RecipeGroup group, int cell, int button) {
		if (button == 0) {
			playClick();
			RecipeGroup.Entry entry = getShownEntry(group);
			place(entry.recipe, entry.isCraftable);
		} else if (button == 1 && getShown(group).size() > 1) {
			playClick();
			variants = new RecipeVariants(group, isFiltering(), type != RecipeBookType.CRAFTING, left + GRID_X + cell % COLUMNS * CELL,
					top + GRID_Y + cell / COLUMNS * CELL, left + GRID_X + COLUMNS * CELL / 2, top + GRID_Y + GRID_HEIGHT / 2);
		}
	}

	private void place(BookRecipe recipe, boolean isCraftable) {
		if (!isCraftable && recipe == lastPlaced) {
			return;
		}
		lastPlaced = recipe;
		ghost = null;
		EtFuturum.networkWrapper.sendToServer(new PlaceRecipeMessage(gui.inventorySlots.windowId, recipe.id, GuiScreen.isShiftKeyDown()));
		if (isNarrow) {
			toggle();
		}
	}

	/**
	 * @return true if the current event of the keyboard is only for the book.
	 */
	public boolean handleKeyboard() {
		return isOpen() && Keyboard.getEventKeyState() && type(Keyboard.getEventCharacter(), Keyboard.getEventKey());
	}

	public boolean type(char character, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			if (variants != null) {
				variants = null;
				return true;
			}
			if (isNarrow) {
				toggle();
				return true;
			}
			return false;
		}
		if (search.isFocused()) {
			if (search.textboxKeyTyped(character, key)) {
				updateGroups(true);
			}
			return true;
		}
		if (key == mc.gameSettings.keyBindChat.getKeyCode() && variants == null) {
			search.setFocused(true);
			return true;
		}
		return false;
	}

	public static final class Events {

		private Events() {
		}

		/**
		 * The last one, so that the buttons of other mods are already there.
		 */
		@SubscribeEvent(priority = EventPriority.LOWEST)
		@SuppressWarnings("unchecked")
		public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
			if (!(event.gui instanceof GuiContainer) || !ClientRecipeBook.isAvailable()) {
				current = null;
				return;
			}
			if (current == null || current.gui != event.gui) {
				current = create((GuiContainer) event.gui);
			}
			if (current != null) {
				current.init(event.buttonList);
			}
		}
	}
}
