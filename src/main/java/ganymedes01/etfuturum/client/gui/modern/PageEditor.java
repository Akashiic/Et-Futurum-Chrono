package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatAllowedCharacters;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/**
 * Text with many lines, where the player can move the cursor and select a part, like the pages of books in newer versions.
 */
public final class PageEditor {

	public static final int LINE_HEIGHT = 9;
	private static final int TEXT_COLOR = 0xFF000000;
	private static final int CURSOR_BLINK = 300;
	private static final int DOUBLE_CLICK = 250;
	private static final int CURSOR_TOP = 1;
	private static final int CURSOR_BOTTOM = 10;
	/** Added to the position in the line when the cursor goes up or down */
	private static final int LINE_SEEK_BIAS = 2;

	private final FontRenderer font;
	private final int width;
	private final int maxLength;
	private final int maxLines;
	private final List<Line> lines = new ArrayList<>();
	private String text = "";
	private int cursor;
	private int selectionStart;
	private long focusTime = Minecraft.getSystemTime();
	private long lastClick;

	/**
	 * @param maxLines With one line, the text is in the middle
	 */
	public PageEditor(FontRenderer font, int width, int maxLength, int maxLines) {
		this.font = font;
		this.width = width;
		this.maxLength = maxLength;
		this.maxLines = maxLines;
		splitLines();
	}

	public String getText() {
		return text;
	}

	/**
	 * Keeps text that is too long, which other mods or older versions could have written.
	 */
	public void setText(String text) {
		this.text = text;
		cursor = text.length();
		selectionStart = cursor;
		splitLines();
	}

	private void splitLines() {
		lines.clear();
		lines.addAll(split(text));
	}

	/**
	 * @return Where the lines start and end. The space or the line break between two lines is in neither of them.
	 */
	private List<Line> split(String text) {
		List<Line> split = new ArrayList<>();
		int start = 0;
		int space = -1;
		for (int i = 0; i < text.length(); i++) {
			char character = text.charAt(i);
			if (character == '\n') {
				split.add(new Line(start, i));
				start = i + 1;
				space = -1;
				continue;
			}
			if (character == ' ') {
				space = i;
			}
			if (i > start && maxLines > 1 && font.getStringWidth(text.substring(start, i + 1)) > width) {
				int end = space >= 0 ? space : i;
				split.add(new Line(start, end));
				start = space >= 0 ? space + 1 : i;
				space = -1;
				i = start - 1;
			}
		}
		split.add(new Line(start, text.length()));
		return split;
	}

	public void insert(String input) {
		StringBuilder allowed = new StringBuilder();
		for (char character : input.toCharArray()) {
			if (character == '\n' && maxLines > 1 || ChatAllowedCharacters.isAllowedCharacter(character)) {
				allowed.append(character);
			}
		}
		int start = Math.min(cursor, selectionStart);
		int end = Math.max(cursor, selectionStart);
		allowed.setLength(Math.min(allowed.length(), Math.max(0, maxLength - text.length() + end - start)));
		if (allowed.length() == 0 && start == end) {
			return;
		}
		String changed = text.substring(0, start) + allowed + text.substring(end);
		//Less text is always fine, for pages that already had too many lines
		if (changed.length() < text.length() || split(changed).size() <= maxLines) {
			text = changed;
			splitLines();
			cursor = start + allowed.length();
			selectionStart = cursor;
		}
	}

	private void deleteTo(int position) {
		if (cursor == selectionStart) {
			selectionStart = clamp(position);
		}
		insert("");
	}

	private int clamp(int position) {
		return Math.max(0, Math.min(position, text.length()));
	}

	private void moveCursor(int position, boolean isSelecting) {
		cursor = clamp(position);
		if (!isSelecting) {
			selectionStart = cursor;
		}
	}

	private int getCursorLine() {
		for (int i = 0; i < lines.size(); i++) {
			if (cursor >= lines.get(i).start && cursor <= lines.get(i).end) {
				return i;
			}
		}
		return lines.size() - 1;
	}

	private void moveLines(int offset) {
		Line line = lines.get(getCursorLine());
		int x = font.getStringWidth(text.substring(line.start, Math.max(line.start, cursor))) + LINE_SEEK_BIAS;
		moveCursor(getPosition(getCursorLine() + offset, x), GuiScreen.isShiftKeyDown());
	}

	private int getPosition(int line, int x) {
		Line found = lines.get(Math.max(0, Math.min(line, lines.size() - 1)));
		return found.start + font.trimStringToWidth(text.substring(found.start, found.end), Math.max(0, x)).length();
	}

	private int getPreviousWord() {
		int position = Math.max(0, Math.min(cursor, text.length() - 1));
		while (position > 0 && Character.isWhitespace(text.charAt(position - 1))) {
			position--;
		}
		while (position > 0 && !Character.isWhitespace(text.charAt(position - 1))) {
			position--;
		}
		return position;
	}

	private int getNextWord() {
		int position = getWordEnd(Math.min(cursor, Math.max(0, text.length() - 1)));
		while (position < text.length() && Character.isWhitespace(text.charAt(position))) {
			position++;
		}
		return position;
	}

	private int getWordEnd(int position) {
		while (position < text.length() && !Character.isWhitespace(text.charAt(position))) {
			position++;
		}
		return position;
	}

	private void copy() {
		if (cursor != selectionStart) {
			GuiScreen.setClipboardString(text.substring(Math.min(cursor, selectionStart), Math.max(cursor, selectionStart)));
		}
	}

	/**
	 * @return False for keys that only write a character
	 */
	public boolean keyTyped(char character, int key) {
		boolean isControl = GuiScreen.isCtrlKeyDown();
		boolean isSelecting = GuiScreen.isShiftKeyDown();
		switch (character) {
			case 1 -> {
				cursor = text.length();
				selectionStart = 0;
				return true;
			}
			case 3 -> {
				copy();
				return true;
			}
			case 22 -> {
				insert(GuiScreen.getClipboardString());
				return true;
			}
			case 24 -> {
				copy();
				insert("");
				return true;
			}
			default -> {
			}
		}
		switch (key) {
			case Keyboard.KEY_BACK -> deleteTo(isControl ? getPreviousWord() : cursor - 1);
			case Keyboard.KEY_DELETE -> deleteTo(isControl ? getNextWord() : cursor + 1);
			case Keyboard.KEY_RETURN, Keyboard.KEY_NUMPADENTER -> insert("\n");
			case Keyboard.KEY_LEFT -> moveCursor(isControl ? getPreviousWord() : cursor - 1, isSelecting);
			case Keyboard.KEY_RIGHT -> moveCursor(isControl ? getNextWord() : cursor + 1, isSelecting);
			case Keyboard.KEY_UP -> moveLines(isControl ? 0 : -1);
			case Keyboard.KEY_DOWN -> moveLines(isControl ? 0 : 1);
			case Keyboard.KEY_HOME -> moveCursor(isControl ? 0 : lines.get(getCursorLine()).start, isSelecting);
			case Keyboard.KEY_END -> moveCursor(isControl ? text.length() : lines.get(getCursorLine()).end, isSelecting);
			default -> {
				return false;
			}
		}
		return true;
	}

	private int getLeft(Line line) {
		return maxLines == 1 ? (width - font.getStringWidth(text.substring(line.start, line.end))) / 2 : 0;
	}

	/**
	 * @param x From the left of the text
	 * @param y From the top of the first line
	 */
	public void mouseClicked(int x, int y) {
		long time = Minecraft.getSystemTime();
		if (time - lastClick < DOUBLE_CLICK) {
			selectionStart = getPreviousWord();
			cursor = getWordEnd(selectionStart);
		} else {
			moveTo(x, y, GuiScreen.isShiftKeyDown());
		}
		lastClick = time;
	}

	public void mouseDragged(int x, int y) {
		moveTo(x, y, true);
	}

	private void moveTo(int x, int y, boolean isSelecting) {
		int line = Math.max(0, Math.min(Math.floorDiv(y, LINE_HEIGHT), lines.size() - 1));
		moveCursor(getPosition(line, x - getLeft(lines.get(line))), isSelecting);
	}

	public void draw(int x, int y) {
		boolean isInside = cursor < text.length() || text.length() >= maxLength;
		boolean isCursorShown = (Minecraft.getSystemTime() - focusTime) / CURSOR_BLINK % 2 == 0;
		int cursorLine = getCursorLine();
		int start = Math.min(cursor, selectionStart);
		int end = Math.max(cursor, selectionStart);
		for (int i = 0; i < lines.size(); i++) {
			Line line = lines.get(i);
			int left = x + getLeft(line);
			int top = y + i * LINE_HEIGHT;
			font.drawString(text.substring(line.start, line.end), left, top, TEXT_COLOR);
			if (start != end && start <= line.end && end >= line.start) {
				int right = end > line.end ? x + width + 4 : left + font.getStringWidth(text.substring(line.start, end));
				TextFields.drawSelection(left + font.getStringWidth(text.substring(line.start, Math.max(start, line.start))), top, right, top + LINE_HEIGHT);
			}
			if (i == cursorLine && isCursorShown) {
				int cursorX = left + font.getStringWidth(text.substring(line.start, Math.max(line.start, cursor)));
				if (isInside) {
					Gui.drawRect(cursorX, top - CURSOR_TOP, cursorX + 1, top + CURSOR_BOTTOM, TEXT_COLOR);
				} else {
					font.drawString("_", cursorX + (maxLines == 1 && !text.isEmpty() ? 1 : 0), top, TEXT_COLOR);
				}
			}
		}
	}

	private static final class Line {

		private final int start;
		private final int end;

		private Line(int start, int end) {
			this.start = start;
			this.end = end;
		}
	}
}
