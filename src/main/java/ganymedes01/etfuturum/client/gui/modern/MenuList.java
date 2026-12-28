package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.List;

/**
 * A list of newer versions. Unlike the one of 1.7.10, each row has its own height, and only the scrollbar can be dragged.
 */
public abstract class MenuList<T extends MenuList.Row> {

	/** Around what is inside of each row, and above the first row and below the last one */
	private static final int PADDING = 2;
	private static final int SCROLLBAR_WIDTH = 6;
	private static final int MIN_SCROLLER_HEIGHT = 32;

	protected final Minecraft mc;
	protected final List<T> rows = new ArrayList<>();
	protected final int width;
	protected final int top;
	protected final int bottom;
	private final int rowWidth;
	private final int scrollRate;
	/** The lists inside of tabs don't have a background and lines of their own */
	private final boolean hasBackground;
	private double scroll;
	private boolean isScrolling;
	private int lastMouseY;

	protected MenuList(Minecraft mc, int width, int top, int bottom, int rowWidth, int rowHeight, boolean hasBackground) {
		this.mc = mc;
		this.width = width;
		this.top = top;
		this.bottom = bottom;
		this.rowWidth = rowWidth;
		this.scrollRate = rowHeight / 2;
		this.hasBackground = hasBackground;
	}

	public boolean isEmpty() {
		return rows.isEmpty();
	}

	public double getScroll() {
		return scroll;
	}

	public void setScroll(double scroll) {
		this.scroll = Math.max(Math.min(scroll, getMaxScroll()), 0);
	}

	private int getContentHeight() {
		int height = PADDING * 2;
		for (T row : rows) {
			height += row.height;
		}
		return height;
	}

	private int getMaxScroll() {
		return Math.max(getContentHeight() - (bottom - top), 0);
	}

	private int getScrollerHeight() {
		int height = bottom - top;
		return Math.min(Math.max(height * height / getContentHeight(), MIN_SCROLLER_HEIGHT), Math.max(height - 8, MIN_SCROLLER_HEIGHT));
	}

	protected int getRowLeft() {
		return width / 2 - rowWidth / 2;
	}

	private int getScrollbarX() {
		return getRowLeft() + rowWidth + SCROLLBAR_WIDTH + 2;
	}

	private boolean contains(int mouseX, int mouseY) {
		return mouseX >= 0 && mouseX < width && mouseY >= top && mouseY < bottom;
	}

	public void draw(GuiScreen screen, int mouseX, int mouseY) {
		drag(mouseY);
		if (hasBackground) {
			MenuBackground.drawList(0, top, width, bottom - top, (int) scroll);
		}
		MenuBackground.startClipping(0, top, width, bottom - top, screen.height);
		int left = getRowLeft();
		int y = top + PADDING - (int) scroll;
		boolean isInside = contains(mouseX, mouseY);
		for (int i = 0; i < rows.size(); i++) {
			T row = rows.get(i);
			row.y = y + PADDING;
			if (y + row.height >= top && y <= bottom) {
				boolean isHovered = isInside && mouseX >= left && mouseX < left + rowWidth && mouseY >= y && mouseY < y + row.height;
				//Where the mouse can't press anything
				row.draw(i, left + PADDING, row.y, rowWidth - PADDING * 2, row.height - PADDING * 2, isInside ? mouseX : -1, isInside ? mouseY : -1, isHovered);
			}
			y += row.height;
		}
		MenuBackground.stopClipping();
		if (hasBackground) {
			MenuBackground.drawListSeparators(0, top, width, bottom);
		}
		int maxScroll = getMaxScroll();
		if (maxScroll > 0) {
			int scrollerHeight = getScrollerHeight();
			int scrollerY = Math.max((int) scroll * (bottom - top - scrollerHeight) / maxScroll + top, top);
			MenuBackground.drawScrollbar(getScrollbarX(), top, bottom - top, scrollerY, scrollerHeight);
		}
	}

	private void drag(int mouseY) {
		if (!isScrolling) {
			return;
		}
		if (!Mouse.isButtonDown(0)) {
			isScrolling = false;
		} else if (mouseY < top) {
			setScroll(0);
		} else if (mouseY > bottom) {
			setScroll(getMaxScroll());
		} else {
			setScroll(scroll + (mouseY - lastMouseY) * Math.max(1D, (double) getMaxScroll() / Math.max(1, bottom - top - getScrollerHeight())));
		}
		lastMouseY = mouseY;
	}

	public void scrollWheel(int wheel) {
		if (wheel != 0) {
			setScroll(scroll - Integer.signum(wheel) * scrollRate);
		}
	}

	public void press(int mouseX, int mouseY) {
		if (!contains(mouseX, mouseY)) {
			return;
		}
		int scrollbarX = getScrollbarX();
		if (getMaxScroll() > 0 && mouseX >= scrollbarX && mouseX <= scrollbarX + SCROLLBAR_WIDTH) {
			isScrolling = true;
			lastMouseY = mouseY;
			return;
		}
		//A row can change the list
		for (T row : new ArrayList<>(rows)) {
			if (mouseY >= row.y - PADDING && mouseY < row.y - PADDING + row.height) {
				row.press(mouseX, mouseY);
				return;
			}
		}
	}

	public void release(int mouseX, int mouseY) {
		isScrolling = false;
		for (T row : new ArrayList<>(rows)) {
			row.release(mouseX, mouseY);
		}
	}

	public abstract static class Row {

		final int height;
		/** Of what is inside of the row, when it was last drawn */
		int y;

		protected Row(int height) {
			this.height = height;
		}

		/**
		 * @param width  Of the space inside of the row, like the position and the height
		 * @param mouseX It is -1 outside of the list, like the other one.
		 */
		protected abstract void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered);

		protected void press(int mouseX, int mouseY) {
		}

		protected void release(int mouseX, int mouseY) {
		}
	}
}
