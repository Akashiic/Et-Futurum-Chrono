package ganymedes01.etfuturum.client.gui;

import ganymedes01.etfuturum.items.BundleContents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.List;

/**
 * Shows what is in a bundle between its name and the other lines.
 */
public final class BundleTooltip extends Gui {

	public static final BundleTooltip INSTANCE = new BundleTooltip();

	private static final int COLUMNS = 4;
	private static final int MAX_SLOTS = 12;
	private static final int SLOT_SIZE = 24;
	private static final int WIDTH = COLUMNS * SLOT_SIZE;
	private static final int BAR_HEIGHT = 13;
	private static final int BAR_FILL_WIDTH = WIDTH - 2;
	private static final int FRAME_BORDER = 2;
	private static final int BAR_MARGIN = 4;
	private static final int LINE_HEIGHT = 10;
	private static final int NAME_HEIGHT = 12;
	private static final int DESCRIPTION_LINE_HEIGHT = 9;
	private static final int DESCRIPTION_COLOR = 0xAAAAAA;
	private static final int Z = 300;

	private static final ResourceLocation SLOT = sprite("slot_background");
	private static final ResourceLocation HIGHLIGHT_BACK = sprite("slot_highlight_back");
	private static final ResourceLocation HIGHLIGHT_FRONT = sprite("slot_highlight_front");
	private static final ResourceLocation BAR_BORDER = sprite("bundle_progressbar_border");
	private static final ResourceLocation BAR_FILL = sprite("bundle_progressbar_fill");
	private static final ResourceLocation BAR_FULL = sprite("bundle_progressbar_full");

	private final RenderItem itemRenderer = new RenderItem();

	private BundleTooltip() {
		zLevel = Z;
		itemRenderer.zLevel = Z;
	}

	private static ResourceLocation sprite(String name) {
		return new ResourceLocation("textures/gui/sprites/container/bundle/" + name + ".png");
	}

	public void draw(ItemStack bundle, int mouseX, int mouseY, int screenWidth, int screenHeight) {
		Minecraft mc = Minecraft.getMinecraft();
		FontRenderer font = bundle.getItem().getFontRenderer(bundle);
		if (font == null) {
			font = mc.fontRenderer;
		}
		List<String> lines = bundle.getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips);
		BundleContents contents = new BundleContents(bundle);
		List<String> description = font.listFormattedStringToWidth(I18n.format("item.etfuturum.bundle.empty.description"), WIDTH);
		int gridHeight = contents.isEmpty() ? description.size() * DESCRIPTION_LINE_HEIGHT : getRows(contents) * SLOT_SIZE;
		int height = NAME_HEIGHT + gridHeight + BAR_MARGIN + BAR_HEIGHT + (lines.size() > 1 ? 2 + (lines.size() - 1) * LINE_HEIGHT : 0);
		int width = WIDTH;
		for (String line : lines) {
			width = Math.max(width, font.getStringWidth(line));
		}
		int x = mouseX + 12;
		int y = mouseY - 12;
		if (x + width > screenWidth) {
			x = Math.max(4, x - 28 - width);
		}
		y = Math.max(4, Math.min(y, screenHeight - height - 6));

		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		drawBackground(x, y, width, height);
		font.drawStringWithShadow(bundle.getRarity().rarityColor + lines.get(0), x, y, -1);
		int left = x + (width - WIDTH) / 2;
		int top = y + NAME_HEIGHT;
		if (contents.isEmpty()) {
			for (int i = 0; i < description.size(); i++) {
				font.drawStringWithShadow(description.get(i), left, top + i * DESCRIPTION_LINE_HEIGHT, DESCRIPTION_COLOR);
			}
		} else {
			drawItems(font, contents, left, top);
		}
		drawBar(font, contents, left, top + gridHeight + BAR_MARGIN);
		for (int i = 1; i < lines.size(); i++) {
			font.drawStringWithShadow(EnumChatFormatting.GRAY + lines.get(i), x, top + gridHeight + BAR_MARGIN + BAR_HEIGHT + 3 + (i - 1) * LINE_HEIGHT, -1);
		}
		ItemStack selected = contents.getSelectedItem();
		if (selected != null) {
			String name = selected.getRarity().rarityColor + selected.getDisplayName();
			int nameWidth = font.getStringWidth(name);
			int nameX = Math.max(4, Math.min(x + (width - nameWidth) / 2, screenWidth - nameWidth - 4));
			drawBackground(nameX, y - 17, nameWidth, 8);
			font.drawStringWithShadow(name, nameX, y - 17, -1);
		}
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		RenderHelper.enableStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
	}

	/**
	 * The same as in GuiScreen.
	 */
	private void drawBackground(int x, int y, int width, int height) {
		int color = 0xF0100010;
		drawGradientRect(x - 3, y - 4, x + width + 3, y - 3, color, color);
		drawGradientRect(x - 3, y + height + 3, x + width + 3, y + height + 4, color, color);
		drawGradientRect(x - 3, y - 3, x + width + 3, y + height + 3, color, color);
		drawGradientRect(x - 4, y - 3, x - 3, y + height + 3, color, color);
		drawGradientRect(x + width + 3, y - 3, x + width + 4, y + height + 3, color, color);
		int borderTop = 0x505000FF;
		int borderBottom = 0x5028007F;
		drawGradientRect(x - 3, y - 2, x - 2, y + height + 2, borderTop, borderBottom);
		drawGradientRect(x + width + 2, y - 2, x + width + 3, y + height + 2, borderTop, borderBottom);
		drawGradientRect(x - 3, y - 3, x + width + 3, y - 2, borderTop, borderTop);
		drawGradientRect(x - 3, y + height + 2, x + width + 3, y + height + 3, borderBottom, borderBottom);
	}

	private static int getRows(BundleContents contents) {
		return (Math.min(contents.getItems().size(), MAX_SLOTS) + COLUMNS - 1) / COLUMNS;
	}

	/**
	 * The first one is at the top left, after gaps if the first row is not full.
	 */
	private void drawItems(FontRenderer font, BundleContents contents, int left, int top) {
		List<ItemStack> items = contents.getItems();
		int shown = contents.getShownCount();
		int right = left + WIDTH;
		int bottom = top + getRows(contents) * SLOT_SIZE;
		int cell = 0;
		if (items.size() > MAX_SLOTS) {
			int hidden = 0;
			for (int i = shown; i < items.size(); i++) {
				hidden += items.get(i).stackSize;
			}
			drawCenteredString(font, "+" + hidden, right - SLOT_SIZE / 2, bottom - SLOT_SIZE + 10, -1);
			cell++;
		}
		for (int i = shown - 1; i >= 0; i--, cell++) {
			drawItem(font, items.get(i), i == contents.getSelected(), right - (cell % COLUMNS + 1) * SLOT_SIZE, bottom - (cell / COLUMNS + 1) * SLOT_SIZE);
		}
	}

	private void drawItem(FontRenderer font, ItemStack stack, boolean selected, int x, int y) {
		Minecraft mc = Minecraft.getMinecraft();
		drawSlot(selected ? HIGHLIGHT_BACK : SLOT, x, y);
		RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		itemRenderer.renderItemAndEffectIntoGUI(font, mc.getTextureManager(), stack, x + 4, y + 4);
		itemRenderer.renderItemOverlayIntoGUI(font, mc.getTextureManager(), stack, x + 4, y + 4);
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		if (selected) {
			drawSlot(HIGHLIGHT_FRONT, x, y);
		}
	}

	private void drawBar(FontRenderer font, BundleContents contents, int x, int y) {
		boolean full = contents.isFull();
		int fill = full ? BAR_FILL_WIDTH : (int) (contents.getWeight() * BAR_FILL_WIDTH + 1.0E-6D);
		if (fill > 0) {
			drawFrame(full ? BAR_FULL : BAR_FILL, 6, x + 1, y, fill, BAR_HEIGHT);
		}
		drawFrame(BAR_BORDER, 12, x, y, WIDTH, BAR_HEIGHT);
		String text = contents.isEmpty() ? "item.etfuturum.bundle.empty" : full ? "item.etfuturum.bundle.full" : null;
		if (text != null) {
			drawCenteredString(font, I18n.format(text), x + WIDTH / 2, y + 3, -1);
		}
	}

	/**
	 * Stretches a sprite without its corners.
	 */
	private static void drawFrame(ResourceLocation sprite, int size, int x, int y, int width, int height) {
		bind(sprite);
		int side = Math.min(FRAME_BORDER, width / 2);
		int[] widths = {side, width - side * 2, side};
		int[] heights = {FRAME_BORDER, height - FRAME_BORDER * 2, FRAME_BORDER};
		int[] starts = {0, FRAME_BORDER, size - FRAME_BORDER};
		int middle = size - FRAME_BORDER * 2;
		int drawY = y;
		for (int row = 0; row < 3; row++) {
			int drawX = x;
			for (int column = 0; column < 3; column++) {
				if (widths[column] > 0) {
					func_152125_a(drawX, drawY, starts[column], starts[row], column == 1 ? middle : side, row == 1 ? middle : FRAME_BORDER, widths[column], heights[row], size, size);
				}
				drawX += widths[column];
			}
			drawY += heights[row];
		}
		GL11.glDisable(GL11.GL_BLEND);
	}

	private static void drawSlot(ResourceLocation sprite, int x, int y) {
		bind(sprite);
		func_146110_a(x, y, 0, 0, SLOT_SIZE, SLOT_SIZE, SLOT_SIZE, SLOT_SIZE);
		GL11.glDisable(GL11.GL_BLEND);
	}

	private static void bind(ResourceLocation sprite) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(sprite);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glColor4f(1, 1, 1, 1);
	}
}
