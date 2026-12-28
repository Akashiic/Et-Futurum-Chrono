package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.inventory.ContainerSelectionTable;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

/**
 * The screen of a table with four columns of buttons that can be scrolled.
 */
public abstract class GuiSelectionTable extends GuiContainer {

	protected static final int TEXT_COLOR = 0x404040;
	private static final int COLUMNS = 4;
	private static final int SCROLLER_WIDTH = 12;
	private static final int SCROLLER_HEIGHT = 15;
	private static final int SCROLLER_SPACE = 3;

	private final ContainerSelectionTable container;
	private final int gridX;
	private final int gridY;
	private final int rows;
	private final int buttonWidth;
	private final int buttonHeight;
	private final ResourceLocation background;
	private final ResourceLocation button;
	private final ResourceLocation buttonSelected;
	private final ResourceLocation buttonHighlighted;
	private final ResourceLocation scroller;
	private final ResourceLocation scrollerDisabled;
	private final ResourceLocation selectSound;
	private final String title;
	private int firstRow;
	private boolean scrolling;

	protected GuiSelectionTable(ContainerSelectionTable container, String name, String buttonName, String selectSound, int gridX, int gridY, int rows, int buttonWidth, int buttonHeight) {
		super(container);
		this.container = container;
		this.gridX = gridX;
		this.gridY = gridY;
		this.rows = rows;
		this.buttonWidth = buttonWidth;
		this.buttonHeight = buttonHeight;
		background = getTexture(name);
		button = getTexture(name + "_" + buttonName);
		buttonSelected = getTexture(name + "_" + buttonName + "_selected");
		buttonHighlighted = getTexture(name + "_" + buttonName + "_highlighted");
		scroller = getTexture(name + "_scroller");
		scrollerDisabled = getTexture(name + "_scroller_disabled");
		this.selectSound = new ResourceLocation(Reference.MCAssetVer, selectSound);
		title = "container.etfuturum." + name;
	}

	protected static ResourceLocation getTexture(String name) {
		return new ResourceLocation("textures/gui/" + name + ".png");
	}

	/**
	 * The buttons may be hidden while the table can't be used.
	 */
	protected int getVisibleOptions() {
		return container.getOptionCount();
	}

	protected int getTitleY() {
		return 5;
	}

	protected abstract void drawOption(int option, int x, int y);

	protected abstract void drawOptionTooltip(int option, int mouseX, int mouseY);

	private int getHiddenRows() {
		return Math.max((getVisibleOptions() + COLUMNS - 1) / COLUMNS - rows, 0);
	}

	private int getOptionAt(int mouseX, int mouseY) {
		int x = mouseX - guiLeft - gridX;
		int y = mouseY - guiTop - gridY;
		if (x < 0 || y < 0 || x >= COLUMNS * buttonWidth || y >= rows * buttonHeight) {
			return ContainerSelectionTable.NONE;
		}
		int option = (y / buttonHeight + firstRow) * COLUMNS + x / buttonWidth;
		return option < getVisibleOptions() ? option : ContainerSelectionTable.NONE;
	}

	protected final void drawSprite(ResourceLocation texture, int x, int y, int width, int height) {
		mc.getTextureManager().bindTexture(texture);
		Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(x, y, 0, 0, width, height, width, height);
	}

	private int getScrollerX() {
		return guiLeft + gridX + COLUMNS * buttonWidth + SCROLLER_SPACE;
	}

	private int getScrollRange() {
		return rows * buttonHeight - SCROLLER_HEIGHT;
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		int hiddenRows = getHiddenRows();
		firstRow = Math.min(firstRow, hiddenRows);
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(background);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		int scrollerY = guiTop + gridY + (hiddenRows == 0 ? 0 : getScrollRange() * firstRow / hiddenRows);
		drawSprite(hiddenRows == 0 ? scrollerDisabled : scroller, getScrollerX(), scrollerY, SCROLLER_WIDTH, SCROLLER_HEIGHT);
		int first = firstRow * COLUMNS;
		int last = Math.min(first + rows * COLUMNS, getVisibleOptions());
		int hovered = getOptionAt(mouseX, mouseY);
		for (int option = first; option < last; option++) {
			ResourceLocation texture = option == container.getSelected() ? buttonSelected : option == hovered ? buttonHighlighted : button;
			drawSprite(texture, getOptionX(option), getOptionY(option), buttonWidth, buttonHeight);
		}
		for (int option = first; option < last; option++) {
			drawOption(option, getOptionX(option), getOptionY(option));
		}
	}

	private int getOptionX(int option) {
		return guiLeft + gridX + option % COLUMNS * buttonWidth;
	}

	protected final int getOptionY(int option) {
		return guiTop + gridY + (option / COLUMNS - firstRow) * buttonHeight;
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		fontRendererObj.drawString(I18n.format(title), 8, getTitleY(), TEXT_COLOR);
		fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize - 94, TEXT_COLOR);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		int hovered = getOptionAt(mouseX, mouseY);
		if (hovered != ContainerSelectionTable.NONE && mc.thePlayer.inventory.getItemStack() == null) {
			drawOptionTooltip(hovered, mouseX, mouseY);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		int option = getOptionAt(mouseX, mouseY);
		if (option != ContainerSelectionTable.NONE) {
			if (option != container.getSelected() && container.enchantItem(mc.thePlayer, option)) {
				mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a/*createPositionedSoundRecord*/(selectSound, 1));
				mc.playerController.sendEnchantPacket(container.windowId, option);
			}
			return;
		}
		if (mouseX >= getScrollerX() && mouseX < getScrollerX() + SCROLLER_WIDTH && mouseY >= guiTop + gridY && mouseY < guiTop + gridY + rows * buttonHeight) {
			scrolling = true;
			scrollTo(mouseY);
			return;
		}
		super.mouseClicked(mouseX, mouseY, mouseButton);
	}

	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int mouseButton, long time) {
		if (scrolling) {
			scrollTo(mouseY);
		} else {
			super.mouseClickMove(mouseX, mouseY, mouseButton, time);
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int mouseButton) {
		if (mouseButton != -1) {
			scrolling = false;
		}
		super.mouseMovedOrUp(mouseX, mouseY, mouseButton);
	}

	private void scrollTo(int mouseY) {
		float progress = (mouseY - guiTop - gridY - SCROLLER_HEIGHT / 2F) / getScrollRange();
		firstRow = MathHelper.clamp_int(Math.round(progress * getHiddenRows()), 0, getHiddenRows());
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		int wheel = Mouse.getEventDWheel();
		if (wheel != 0) {
			firstRow = MathHelper.clamp_int(firstRow - Integer.signum(wheel), 0, getHiddenRows());
		}
	}
}
