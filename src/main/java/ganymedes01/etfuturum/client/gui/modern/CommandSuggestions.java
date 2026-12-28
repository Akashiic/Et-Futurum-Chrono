package ganymedes01.etfuturum.client.gui.modern;

import ganymedes01.etfuturum.client.options.ModernOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.resources.I18n;
import net.minecraft.command.ICommand;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.ClientCommandHandler;
import org.lwjgl.input.Keyboard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.TreeSet;

/**
 * The list of commands and arguments that newer versions show while the player writes a command. The server only knows what comes next, not how
 * the whole command has to look like, so the colors of the arguments just alternate.
 */
public class CommandSuggestions {

	private static final int LINE_HEIGHT = 12;
	/** Some servers kick players that ask more often, such as for each letter. */
	private static final int REQUEST_DELAY = 10;
	private static final int SELECTED_COLOR = 0xFFFF00;
	private static final int OTHER_COLOR = 0xAAAAAA;
	private static final int LITERAL_COLOR = 0xAAAAAA;
	private static final int ERROR_COLOR = 0xFF5555;
	private static final int[] ARGUMENT_COLORS = {0x55FFFF, 0xFFFF55, 0x55FF55, 0xFF55FF, 0xFFAA00};
	private static final String COMMAND_LIST = "/";

	/** The names of all commands that the player can use, without the slash. */
	private static final Collection<String> COMMANDS = new TreeSet<>();
	/** Which server they are from, null until it sent them. */
	private static NetHandlerPlayClient commandSource;

	private final Minecraft mc = Minecraft.getMinecraft();
	private final FontRenderer font;
	private final GuiTextField input;
	private final boolean onlyCommands;
	private final int maxLines;
	private final int background;
	/** 0 if the list is below the text field. */
	private final int screenHeight;
	private final Queue<String> requests = new ArrayDeque<>();

	private int ticks;
	private int nextRequest;
	private boolean wantsCommands;
	private String wantedRequest;
	private boolean allowed;
	private boolean showWhenReady;
	private boolean isUsingSuggestion;

	/** The text and the cursor for which everything else is. */
	private String text = "";
	private int cursor;
	private int wordStart;
	private List<String> candidates = Collections.emptyList();
	private String error;
	/** Of each word, see {@link CommandUsage#getArguments} */
	private int[] arguments = {};
	/** What the command still needs, or null while the server was not asked for suggestions yet */
	private CommandUsage usage;

	private boolean isVisible;
	private String originalText;
	private int originalCursor;
	private int current;
	private int offset;
	private boolean tabCycles;
	private int lastMouseX;
	private int lastMouseY;

	/**
	 * @param onlyCommands If they don't need a slash
	 * @param screenHeight If the list is above the text field, which is at the bottom then, 0 otherwise
	 */
	public CommandSuggestions(FontRenderer font, GuiTextField input, boolean onlyCommands, int maxLines, int background, int screenHeight) {
		this.font = font;
		this.input = input;
		this.onlyCommands = onlyCommands;
		this.maxLines = maxLines;
		this.background = background;
		this.screenHeight = screenHeight;
		if (commandSource != mc.getNetHandler()) {
			commandSource = null;
			COMMANDS.clear();
		}
		//Always, because the permissions of the player can change
		wantsCommands = true;
	}

	public void setAllowed(boolean allowed) {
		this.allowed = allowed;
		if (!allowed) {
			isVisible = false;
		}
	}

	/**
	 * Has to be called every tick.
	 */
	public void tick() {
		ticks++;
		if ((wantsCommands || wantedRequest != null) && ticks >= nextRequest) {
			String request = wantsCommands ? COMMAND_LIST : wantedRequest;
			if (wantsCommands) {
				wantsCommands = false;
			} else {
				wantedRequest = null;
			}
			requests.add(request);
			nextRequest = ticks + REQUEST_DELAY;
			mc.getNetHandler().addToSendQueue(new C14PacketTabComplete(request));
		}
		if (!input.getText().equals(text) || input.getCursorPosition() != cursor) {
			update();
		}
	}

	private static int findWord(String text) {
		int start = text.length();
		while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) {
			start--;
		}
		return start;
	}

	private int getCommandStart() {
		return text.startsWith("/") ? 1 : onlyCommands ? 0 : -1;
	}

	/**
	 * Finds what fits to the text again.
	 */
	public void update() {
		text = input.getText();
		cursor = input.getCursorPosition();
		arguments = getCommandStart() < 0 ? new int[0] : CommandUsage.getArguments(text, getCommandStart());
		if (isUsingSuggestion) {
			return;
		}
		isVisible = false;
		showWhenReady = false;
		wantedRequest = null;
		candidates = Collections.emptyList();
		error = null;
		usage = null;
		int commandStart = getCommandStart();
		String before = text.substring(0, cursor);
		wordStart = findWord(before);
		if (commandStart < 0 || cursor < commandStart) {
			return;
		}
		if (wordStart <= commandStart) {
			wordStart = commandStart;
			setCandidates(getCommands());
		} else {
			wantedRequest = COMMAND_LIST + before.substring(commandStart);
		}
		if (candidates.isEmpty() && cursor == text.length() && !isKnown(commandStart) && !text.substring(commandStart).trim().isEmpty()) {
			error = I18n.format("command.context.parse_error", I18n.format("command.unknown.command"), commandStart, text.substring(0, commandStart) + I18n.format("command.context.here"));
		}
	}

	/**
	 * Nothing until the server sent its commands, so that the list doesn't change while the player reads it.
	 */
	private Collection<String> getCommands() {
		if (commandSource == null) {
			return Collections.emptyList();
		}
		if (onlyCommands) {
			return COMMANDS;
		}
		Collection<String> commands = new TreeSet<>(COMMANDS);
		for (Object command : ClientCommandHandler.instance.getCommands().values()) {
			commands.add(((ICommand) command).getCommandName());
		}
		return commands;
	}

	private boolean isKnown(int commandStart) {
		//The commands that begin with more slashes are of plugins and mods
		return commandSource == null || getCommands().contains(getWord(commandStart)) || text.startsWith("/", commandStart);
	}

	private String getWord(int start) {
		int end = start;
		while (end < text.length() && !Character.isWhitespace(text.charAt(end))) {
			end++;
		}
		return text.substring(start, end);
	}

	private void setCandidates(Collection<String> all) {
		String word = text.substring(wordStart, cursor);
		String prefix = word.toLowerCase(Locale.ROOT);
		candidates = new ArrayList<>();
		for (String candidate : all) {
			if (candidate.toLowerCase(Locale.ROOT).startsWith(prefix) && !candidate.equals(word)) {
				candidates.add(candidate);
			}
		}
		int commandStart = getCommandStart();
		if (commandStart >= 0 && cursor == text.length()) {
			usage = CommandUsage.find(text, commandStart);
		}
		if (allowed && ModernOption.COMMAND_SUGGESTIONS.isOn() || showWhenReady) {
			show();
		}
	}

	private void show() {
		if (!candidates.isEmpty()) {
			isVisible = true;
			originalText = text;
			originalCursor = cursor;
			offset = 0;
			current = 0;
			tabCycles = false;
		}
	}

	/**
	 * @return False if something else asked for it
	 */
	public boolean receive(String[] answer) {
		String request = requests.poll();
		if (request == null) {
			return false;
		}
		Collection<String> received = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
		for (String suggestion : answer) {
			suggestion = EnumChatFormatting.getTextWithoutFormattingCodes(suggestion);
			if (!suggestion.isEmpty()) {
				received.add(suggestion);
			}
		}
		if (request.equals(COMMAND_LIST)) {
			commandSource = mc.getNetHandler();
			COMMANDS.clear();
			for (String command : received) {
				COMMANDS.add(command.startsWith("/") ? command.substring(1) : command);
			}
			if (!isVisible) {
				update();
			}
			return true;
		}
		int commandStart = getCommandStart();
		if (request.equals(commandStart < 0 ? text.substring(0, cursor) : COMMAND_LIST + text.substring(Math.min(commandStart, cursor), cursor)) && !isVisible) {
			setCandidates(received);
		}
		return true;
	}

	/**
	 * @return If the key was used
	 */
	public boolean keyTyped(int key) {
		if (!isVisible) {
			if (key != Keyboard.KEY_TAB || onlyCommands) {
				return false;
			}
			if (candidates.isEmpty() && getCommandStart() < 0 && cursor > 0) {
				wantedRequest = text.substring(0, cursor);
				showWhenReady = true;
			} else {
				show();
			}
			return true;
		}
		switch (key) {
			case Keyboard.KEY_UP -> {
				cycle(-1);
				tabCycles = false;
			}
			case Keyboard.KEY_DOWN -> {
				cycle(1);
				tabCycles = false;
			}
			case Keyboard.KEY_TAB -> {
				if (tabCycles) {
					cycle(GuiScreen.isShiftKeyDown() ? -1 : 1);
				}
				use();
			}
			case Keyboard.KEY_ESCAPE -> isVisible = false;
			default -> {
				return false;
			}
		}
		return true;
	}

	private void cycle(int direction) {
		current = (current + direction + candidates.size()) % candidates.size();
		if (current < offset) {
			offset = current;
		} else if (current >= offset + maxLines) {
			offset = current + 1 - maxLines;
		}
	}

	private void use() {
		String suggestion = candidates.get(current);
		isUsingSuggestion = true;
		input.setText(originalText.substring(0, wordStart) + suggestion + originalText.substring(originalCursor));
		input.setCursorPosition(wordStart + suggestion.length());
		update();
		isUsingSuggestion = false;
		tabCycles = true;
	}

	/**
	 * @return The rest of the selected suggestion, or null
	 */
	String getSuffix() {
		if (!isVisible) {
			return null;
		}
		String completed = originalText.substring(0, wordStart) + candidates.get(current) + originalText.substring(originalCursor);
		return completed.startsWith(input.getText()) ? completed.substring(input.getText().length()) : null;
	}

	/**
	 * @param position In the whole text
	 */
	int getColor(int position, int defaultColor) {
		int commandStart = getCommandStart();
		if (commandStart < 0) {
			return defaultColor;
		}
		if (position < commandStart) {
			return LITERAL_COLOR;
		}
		if (!isKnown(commandStart)) {
			return ERROR_COLOR;
		}
		int word = 0;
		for (int i = commandStart; i < position && i < text.length(); i++) {
			if (text.charAt(i) == ' ') {
				word++;
			}
		}
		int argument = word < arguments.length ? arguments[word] : CommandUsage.WORD;
		return argument == CommandUsage.WORD ? LITERAL_COLOR : ARGUMENT_COLORS[argument % ARGUMENT_COLORS.length];
	}

	private int getScreenX(int position, int width) {
		int start = Math.min(position, input.getText().length());
		int left = input instanceof ModernTextField field ? field.getLeft() : input.xPosition;
		int x = left + font.getStringWidth(input.getText().substring(0, start));
		return Math.max(0, Math.min(x, left + input.getWidth() - width));
	}

	private int getListWidth() {
		int width = 0;
		for (String candidate : candidates) {
			width = Math.max(width, font.getStringWidth(candidate));
		}
		return width;
	}

	private int getLines() {
		return Math.min(candidates.size(), maxLines);
	}

	private int getListX(int width) {
		return getScreenX(wordStart, width) - (screenHeight > 0 ? 1 : 0);
	}

	private int getListY() {
		return screenHeight > 0 ? screenHeight - 15 - getLines() * LINE_HEIGHT : 71;
	}

	public void draw(int mouseX, int mouseY) {
		if (!isVisible) {
			if (error != null) {
				int width = font.getStringWidth(error);
				int x = getScreenX(getCommandStart(), width);
				int y = screenHeight > 0 ? screenHeight - 27 : 72;
				Gui.drawRect(x - 1, y, x + width + 1, y + LINE_HEIGHT, background);
				font.drawStringWithShadow(error, x, y + 2, 0xFFFFFF);
			} else if (usage != null) {
				drawUsage();
			}
			return;
		}
		int width = getListWidth();
		int left = getListX(width);
		int right = left + width + 1;
		int top = getListY();
		int bottom = top + getLines() * LINE_HEIGHT;
		boolean hasMouseMoved = mouseX != lastMouseX || mouseY != lastMouseY;
		lastMouseX = mouseX;
		lastMouseY = mouseY;
		if (candidates.size() > maxLines) {
			Gui.drawRect(left, top - 1, right, top, background);
			Gui.drawRect(left, bottom, right, bottom + 1, background);
			for (int x = left; x < right; x += 2) {
				if (offset > 0) {
					Gui.drawRect(x, top - 1, x + 1, top, 0xFFFFFFFF);
				}
				if (offset + maxLines < candidates.size()) {
					Gui.drawRect(x, bottom, x + 1, bottom + 1, 0xFFFFFFFF);
				}
			}
		}
		Gui.drawRect(left, top, right, bottom, background);
		for (int i = 0; i < getLines(); i++) {
			int y = top + i * LINE_HEIGHT;
			if (hasMouseMoved && mouseX > left && mouseX < right && mouseY > y && mouseY < y + LINE_HEIGHT) {
				current = offset + i;
			}
			font.drawStringWithShadow(candidates.get(offset + i), left + 1, y + 2, offset + i == current ? SELECTED_COLOR : OTHER_COLOR);
		}
	}

	private void drawUsage() {
		int width = 0;
		for (String line : usage.lines) {
			width = Math.max(width, font.getStringWidth(line));
		}
		int x = getScreenX(usage.position, width);
		for (int i = 0; i < usage.lines.size(); i++) {
			int y = screenHeight > 0 ? screenHeight - 27 - i * LINE_HEIGHT : 72 + i * LINE_HEIGHT;
			Gui.drawRect(x - 1, y, x + width + 1, y + LINE_HEIGHT, background);
			font.drawStringWithShadow(usage.lines.get(i), x, y + 2, OTHER_COLOR);
		}
	}

	private boolean contains(int mouseX, int mouseY) {
		if (!isVisible) {
			return false;
		}
		int width = getListWidth();
		int left = getListX(width);
		return mouseX >= left && mouseX <= left + width + 1 && mouseY >= getListY() && mouseY <= getListY() + getLines() * LINE_HEIGHT;
	}

	public boolean mouseClicked(int mouseX, int mouseY, int button) {
		if (button != 0 || !contains(mouseX, mouseY)) {
			return false;
		}
		int line = (mouseY - getListY()) / LINE_HEIGHT + offset;
		if (line < candidates.size()) {
			current = line;
			use();
		}
		return true;
	}

	/**
	 * @param direction Positive to the start of the list
	 */
	public boolean mouseScrolled(int direction) {
		if (!contains(lastMouseX, lastMouseY)) {
			return false;
		}
		offset = Math.max(0, Math.min(offset - Integer.signum(direction), candidates.size() - maxLines));
		return true;
	}
}
