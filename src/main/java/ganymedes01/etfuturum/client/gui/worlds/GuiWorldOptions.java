package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.ModernTextField;
import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import ganymedes01.etfuturum.mixins.early.moderngui.client.WorldInfoAccessor;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.HttpUtil;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings.GameType;
import net.minecraft.world.storage.WorldInfo;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.HashMap;
import java.util.Map;

/**
 * Changes the world while it is open, and lets other players join. Only for the world of this game: 1.7.10 doesn't tell the player whether
 * they could change the one of a server.
 */
public class GuiWorldOptions extends GuiScreen {

	private static final int APPLY = 0;
	private static final int CANCEL = 1;

	private static final int HEADER_HEIGHT = 33;
	private static final int ROW_WIDTH = 312;
	private static final int ROW_HEIGHT = 24;
	private static final int BIG_BUTTON = 308;
	private static final int BUTTON = 150;
	private static final int RIGHT_X = 158;
	private static final int MIN_PORT = 1024;
	private static final int MAX_PORT = 65535;
	private static final int TEXT_COLOR = 0xE0E0E0;
	private static final int ERROR_COLOR = 0xDF5050;
	private static final GameType[] GAME_MODES = {GameType.SURVIVAL, GameType.CREATIVE, GameType.ADVENTURE};

	private final GuiScreen parent;
	private final IntegratedServer server;
	private final LanServer lanServer;
	private final boolean isHardcore;
	private final State initial = new State();
	private final State wanted = new State();
	/** When the player doesn't write one */
	private int freePort;
	/** What is wrong with the port. Null when nothing is */
	private String portError;

	private OptionList list;
	private GuiButton apply;
	private Option defaultMode;
	private Option personalMode;
	private Option commands;
	private Option difficulty;
	private Option rules;
	private Option lan;
	private Option guestCommands;
	private Option forcedMode;
	private ModernTextField port;
	private Option hovered;

	public GuiWorldOptions(GuiScreen parent, IntegratedServer server) {
		this.parent = parent;
		this.server = server;
		lanServer = (LanServer) server;
		WorldInfo info = server.worldServers[0].getWorldInfo();
		isHardcore = info.isHardcoreModeEnabled();
		EntityPlayerMP player = getOwner();
		initial.defaultMode = info.getGameType();
		initial.personalMode = player == null ? initial.defaultMode : player.theItemInWorldManager.getGameType();
		initial.hasCommands = info.areCommandsAllowed();
		initial.isPublic = server.getPublic();
		initial.port = initial.isPublic ? lanServer.etfuturum$getLanPort() : 0;
		initial.guestCommands = lanServer.etfuturum$canGuestsUseCommands();
		initial.isModeForced = lanServer.etfuturum$isGameModeForced();
		wanted.set(initial);
	}

	private EntityPlayerMP getOwner() {
		return server.getConfigurationManager().func_152612_a/*getPlayerByUsername*/(server.getServerOwner());
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
		initial.difficulty = mc.gameSettings.difficulty;
		if (wanted.difficulty == null) {
			wanted.difficulty = initial.difficulty;
		}
		String writtenPort = port == null ? initial.isPublic ? String.valueOf(initial.port) : "" : port.getText();
		port = new ModernTextField(fontRendererObj, 0, 0, BUTTON, 20);
		port.setMaxStringLength(32);
		port.setText(writtenPort);

		defaultMode = new Option(BIG_BUTTON);
		personalMode = new Option(BIG_BUTTON);
		commands = new Option(BUTTON);
		difficulty = new Option(BUTTON);
		rules = new Option(BUTTON);
		lan = new Option(BUTTON);
		guestCommands = new Option(BUTTON);
		forcedMode = new Option(BUTTON);
		double scroll = list == null ? 0 : list.getScroll();
		list = new OptionList();
		list.setScroll(scroll);

		buttonList.clear();
		buttonList.add(apply = new GuiButton(APPLY, width / 2 - 154, height - 26, BUTTON, 20, I18n.format("menu.multiplayerOptions.applyChanges")));
		buttonList.add(new GuiButton(CANCEL, width / 2 + 4, height - 26, BUTTON, 20, I18n.format("gui.cancel")));
		checkPort();
		update();
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
	}

	private static String getGameModeName(GameType mode) {
		return I18n.format("selectWorld.gameMode." + mode.getName());
	}

	private static String getOnOff(boolean isOn) {
		return I18n.format(isOn ? "options.on" : "options.off");
	}

	/**
	 * Writes what is chosen on the buttons, and finds which ones can be used.
	 */
	private void update() {
		boolean canChange = !isHardcore && wanted.hasCommands;
		String cannotChangeMode = isHardcore ? "options.worldOptions.game_mode.disabled.tooltip" : "options.worldOptions.game_mode.disabled.operator.tooltip";
		defaultMode.set("options.worldOptions.game_mode", getGameModeName(wanted.defaultMode), canChange,
				canChange ? "options.worldOptions.game_mode.tooltip" : cannotChangeMode);
		personalMode.set("options.worldOptions.personal_game_mode", getGameModeName(wanted.personalMode), canChange,
				canChange ? "options.worldOptions.personal_game_mode.tooltip" : cannotChangeMode);
		boolean canChangeCommands = !isHardcore || initial.hasCommands;
		commands.set("selectWorld.allowCommands.new", getOnOff(wanted.hasCommands), canChangeCommands,
				canChangeCommands ? "options.worldOptions.allow_commands.tooltip" : "options.worldOptions.allow_commands.disabled.tooltip");
		difficulty.set("options.difficulty", I18n.format(isHardcore ? "options.difficulty.hardcore" : wanted.difficulty.getDifficultyResourceKey()), !isHardcore,
				isHardcore ? "options.worldOptions.difficulty.disabled.hardcore.tooltip" : null);
		boolean canChangeRules = !isHardcore && initial.hasCommands;
		rules.set("editGamerule.inGame.button", null, canChangeRules,
				canChangeRules ? null : isHardcore ? "editGamerule.inGame.disabled.hardcore.tooltip" : "editGamerule.inGame.disabled.tooltip");

		lan.set("menu.multiplayerOptions.lan", getOnOff(wanted.isPublic), true, wanted.isPublic ? "menu.multiplayerOptions.network.lan.tooltip" : "menu.multiplayerOptions.network.off.tooltip");
		port.setEnabled(wanted.isPublic);
		if (!wanted.isPublic) {
			port.setFocused(false);
		}
		port.setHint(wanted.isPublic ? String.valueOf(freePort) : I18n.format("lanServer.port"));
		port.setTextColor(portError == null ? TEXT_COLOR : ERROR_COLOR);
		boolean canChangeGuests = wanted.isPublic && wanted.hasCommands;
		guestCommands.set("options.worldOptions.guest.command_access", getOnOff(wanted.guestCommands), canChangeGuests,
				!wanted.isPublic ? "options.worldOptions.guest.command_access.disabled.scope.tooltip"
						: canChangeGuests ? "options.worldOptions.guest.command_access.tooltip" : "options.worldOptions.guest.command_access.disabled.commands.tooltip");
		String forcedTooltip = isHardcore ? "options.worldOptions.guest.force_game_mode.off.hardcore.tooltip"
				: !wanted.isPublic ? "options.worldOptions.guest.force_game_mode.off.scope.tooltip"
				: wanted.guestCommands ? "options.worldOptions.guest.force_game_mode.off.commands.tooltip"
				: wanted.isModeForced ? "options.worldOptions.guest.force_game_mode.on.tooltip" : "options.worldOptions.guest.force_game_mode.off.tooltip";
		forcedMode.set("options.worldOptions.guest.force_game_mode", getOnOff(wanted.isModeForced), wanted.isPublic && !wanted.guestCommands && !isHardcore, forcedTooltip);
		apply.enabled = (!wanted.isPublic || portError == null) && !wanted.equalsState(initial);
	}

	/**
	 * The options for the other players depend on the ones that were changed.
	 */
	private void updateGuestRules() {
		boolean canChange = wanted.isPublic && wanted.hasCommands;
		wanted.guestCommands = canChange && initial.guestCommands;
		updateForcedMode();
	}

	private void updateForcedMode() {
		wanted.isModeForced = isHardcore || !wanted.isPublic || !wanted.guestCommands && initial.isModeForced;
	}

	private void checkPort() {
		portError = null;
		wanted.port = 0;
		if (!wanted.isPublic) {
			return;
		}
		if (freePort == 0) {
			freePort = initial.isPublic ? initial.port : findFreePort();
		}
		String text = port.getText().trim();
		if (text.isEmpty()) {
			wanted.port = freePort;
			return;
		}
		try {
			int number = Integer.parseInt(text);
			if (number < MIN_PORT || number > MAX_PORT) {
				portError = "lanServer.port.invalid";
			} else if (number != initial.port && !isFree(number)) {
				portError = "lanServer.port.unavailable";
			} else {
				wanted.port = number;
			}
		} catch (NumberFormatException e) {
			portError = "lanServer.port.invalid";
		}
	}

	private static int findFreePort() {
		try {
			return HttpUtil.func_76181_a/*getSuitableLanPort*/();
		} catch (IOException e) {
			return 25564;
		}
	}

	private static boolean isFree(int port) {
		try (ServerSocket ignored = new ServerSocket(port)) {
			return true;
		} catch (IOException e) {
			return false;
		}
	}

	private void press(Option option) {
		if (option == defaultMode) {
			wanted.defaultMode = getNext(wanted.defaultMode);
		} else if (option == personalMode) {
			wanted.personalMode = getNext(wanted.personalMode);
		} else if (option == commands) {
			wanted.hasCommands = !wanted.hasCommands;
			if (!wanted.hasCommands) {
				wanted.defaultMode = initial.defaultMode;
				wanted.personalMode = initial.defaultMode;
			}
			updateGuestRules();
		} else if (option == difficulty) {
			wanted.difficulty = EnumDifficulty.getDifficultyEnum(wanted.difficulty.getDifficultyId() + 1);
		} else if (option == rules) {
			mc.displayGuiScreen(new GuiGameRules(this, getRules(), this::setRules));
			return;
		} else if (option == lan) {
			wanted.isPublic = !wanted.isPublic;
			port.setText(wanted.isPublic && initial.isPublic ? String.valueOf(initial.port) : "");
			checkPort();
			updateGuestRules();
		} else if (option == guestCommands) {
			wanted.guestCommands = !wanted.guestCommands;
			updateForcedMode();
		} else if (option == forcedMode) {
			wanted.isModeForced = !wanted.isModeForced;
		}
		update();
	}

	private static GameType getNext(GameType mode) {
		for (int i = 0; i < GAME_MODES.length - 1; i++) {
			if (GAME_MODES[i] == mode) {
				return GAME_MODES[i + 1];
			}
		}
		return GAME_MODES[0];
	}

	private Map<String, String> getRules() {
		GameRules current = server.worldServers[0].getGameRules();
		Map<String, String> values = new HashMap<>();
		for (String rule : current.getRules()) {
			values.put(rule, current.getGameRuleStringValue(rule));
		}
		return values;
	}

	private void setRules(Map<String, String> values) {
		Map<String, String> changed = new HashMap<>(values);
		changed.entrySet().removeAll(getRules().entrySet());
		lanServer.etfuturum$schedule(() -> {
			GameRules current = server.worldServers[0].getGameRules();
			changed.forEach(current::setOrCreateGameRule);
		});
	}

	private void applyChanges() {
		if (wanted.difficulty != initial.difficulty) {
			mc.gameSettings.difficulty = wanted.difficulty;
			mc.gameSettings.saveOptions();
		}
		State state = new State();
		state.set(wanted);
		State old = new State();
		old.set(initial);
		boolean closes = old.isPublic && (!state.isPublic || state.port != old.port);
		boolean opens = state.isPublic && (!old.isPublic || closes);
		lanServer.etfuturum$schedule(() -> {
			for (WorldServer world : server.worldServers) {
				if (state.defaultMode != old.defaultMode) {
					world.getWorldInfo().setGameType(state.defaultMode);
				}
			}
			((WorldInfoAccessor) server.worldServers[0].getWorldInfo()).setAllowCommands(state.hasCommands);
			EntityPlayerMP player = getOwner();
			if (state.personalMode != old.personalMode && player != null) {
				player.setGameType(state.personalMode);
			}
			if (closes) {
				lanServer.etfuturum$closeLan();
			}
			lanServer.etfuturum$setGuestRules(state.guestCommands, state.isModeForced);
			mc.func_152344_a/*addScheduledTask*/(() -> {
				if (closes) {
					say(new ChatComponentTranslation("menu.multiplayerOptions.publish.stopped"));
				}
				if (opens) {
					open(state.port);
				}
			});
		});
	}

	private void open(int port) {
		if (lanServer.etfuturum$openToLan(port)) {
			ChatComponentText number = new ChatComponentText("[" + lanServer.etfuturum$getLanPort() + "]");
			number.getChatStyle().setColor(EnumChatFormatting.GREEN);
			say(new ChatComponentTranslation("menu.multiplayerOptions.publish.started.lan", number));
		} else {
			say(new ChatComponentTranslation("commands.publish.failed"));
		}
	}

	private void say(ChatComponentTranslation message) {
		mc.ingameGUI.getChatGUI().printChatMessage(message);
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button == apply) {
			applyChanges();
		}
		mc.displayGuiScreen(parent);
	}

	@Override
	public void updateScreen() {
		port.updateCursorCounter();
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(parent);
		} else if (port.textboxKeyTyped(character, key)) {
			checkPort();
			update();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		port.setFocused(false);
		if (button == 0) {
			list.press(mouseX, mouseY);
		}
		if (mc.currentScreen == this) {
			super.mouseClicked(mouseX, mouseY, button);
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
		super.mouseMovedOrUp(mouseX, mouseY, button);
		if (button == 0) {
			list.release(mouseX, mouseY);
		}
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		list.scrollWheel(Mouse.getEventDWheel());
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		MenuBackground.draw(width, height);
		hovered = null;
		list.draw(this, mouseX, mouseY);
		drawCenteredString(fontRendererObj, I18n.format("options.worldOptions.title"), width / 2, 12, 0xFFFFFF);
		super.drawScreen(mouseX, mouseY, partialTicks);
		if (hovered != null && hovered.tooltip != null) {
			WidgetTooltip.draw(this, I18n.format(hovered.tooltip), hovered.yPosition, hovered.height, mouseX, mouseY);
		} else if (list.contains(mouseX, mouseY)) {
			port.drawTooltip(this, I18n.format(portError == null ? "lanServer.port" : portError).replace("\\n", "\n"), mouseX, mouseY);
		}
	}

	private static class State {

		private GameType defaultMode;
		private GameType personalMode;
		private boolean hasCommands;
		private EnumDifficulty difficulty;
		private boolean isPublic;
		private int port;
		private boolean guestCommands;
		private boolean isModeForced;

		private void set(State other) {
			defaultMode = other.defaultMode;
			personalMode = other.personalMode;
			hasCommands = other.hasCommands;
			difficulty = other.difficulty;
			isPublic = other.isPublic;
			port = other.port;
			guestCommands = other.guestCommands;
			isModeForced = other.isModeForced;
		}

		private boolean equalsState(State other) {
			return defaultMode == other.defaultMode && personalMode == other.personalMode && hasCommands == other.hasCommands && difficulty == other.difficulty
					&& isPublic == other.isPublic && port == other.port && guestCommands == other.guestCommands && isModeForced == other.isModeForced;
		}
	}

	private static class Option extends GuiButton {

		private String tooltip;

		private Option(int width) {
			super(0, 0, 0, width, 20, "");
		}

		private void set(String name, String value, boolean canUse, String tooltip) {
			displayString = value == null ? I18n.format(name) : I18n.format("options.generic_value", removeColon(I18n.format(name)), value);
			enabled = canUse;
			this.tooltip = tooltip;
		}

		/**
		 * The names from 1.7.10 end with it.
		 */
		private static String removeColon(String name) {
			String trimmed = name.trim();
			return trimmed.endsWith(":") ? trimmed.substring(0, trimmed.length() - 1).trim() : trimmed;
		}
	}

	private class OptionList extends MenuList<MenuList.Row> {

		private OptionList() {
			super(GuiWorldOptions.this.mc, GuiWorldOptions.this.width, HEADER_HEIGHT, GuiWorldOptions.this.height - HEADER_HEIGHT, ROW_WIDTH, ROW_HEIGHT, true);
			rows.add(new TitleRow("options.worldOptions.general.title", 25, 8));
			rows.add(new OptionRow(defaultMode, null));
			rows.add(new OptionRow(personalMode, null));
			rows.add(new OptionRow(commands, difficulty));
			rows.add(new OptionRow(rules, null));
			rows.add(new TitleRow("options.worldOptions.multiplayer.title", 41, 24));
			rows.add(new OptionRow(lan, null) {
				@Override
				protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
					super.draw(index, x, y, width, height, mouseX, mouseY, isHovered);
					port.setPosition(x + RIGHT_X, y);
					port.drawTextBox();
				}

				@Override
				protected void press(int mouseX, int mouseY) {
					super.press(mouseX, mouseY);
					if (wanted.isPublic) {
						port.mouseClicked(mouseX, mouseY, 0);
					}
				}
			});
			rows.add(new OptionRow(guestCommands, forcedMode));
		}
	}

	private class TitleRow extends MenuList.Row {

		private final String text;
		private final int textY;

		private TitleRow(String text, int height, int textY) {
			super(height);
			this.text = EnumChatFormatting.UNDERLINE + "" + EnumChatFormatting.BOLD + I18n.format(text);
			this.textY = textY;
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			drawCenteredString(fontRendererObj, text, GuiWorldOptions.this.width / 2, y + textY, 0xFFFFFF);
		}
	}

	private class OptionRow extends MenuList.Row {

		private final Option left;
		private final Option right;

		private OptionRow(Option left, Option right) {
			super(ROW_HEIGHT);
			this.left = left;
			this.right = right;
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			draw(left, x, y, mouseX, mouseY);
			draw(right, x + RIGHT_X, y, mouseX, mouseY);
		}

		private void draw(Option option, int x, int y, int mouseX, int mouseY) {
			if (option != null) {
				option.xPosition = x;
				option.yPosition = y;
				option.drawButton(mc, mouseX, mouseY);
				if (mouseX >= x && mouseX < x + option.width && mouseY >= y && mouseY < y + option.height) {
					hovered = option;
				}
			}
		}

		@Override
		protected void press(int mouseX, int mouseY) {
			for (Option option : new Option[]{left, right}) {
				if (option != null && option.mousePressed(mc, mouseX, mouseY)) {
					option.func_146113_a/*playPressSound*/(mc.getSoundHandler());
					GuiWorldOptions.this.press(option);
					return;
				}
			}
		}
	}
}
