package ganymedes01.etfuturum.client.hud;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.options.TextBackground;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiPlayerInfo;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.resources.I18n;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The list of who is on the server. It only has as many lines as there are players.
 */
public final class PlayerList {

	private static final int MAX_PLAYERS = 80;
	private static final int MAX_ROWS = 20;
	private static final int TOP = 10;
	private static final int LINE_HEIGHT = 9;
	private static final int COLUMN_SPACE = 5;
	private static final int HEAD_SPACE = 9;
	/** For the bars of the connection and what is around them */
	private static final int PING_SPACE = 13;
	private static final int HEARTS_SPACE = 90;
	private static final int SCREEN_MARGIN = 50;
	private static final int LINE_BACKGROUND = 0x20FFFFFF;
	private static final int[] PINGS = {150, 300, 600, 1000};

	private static final int HEART_SIZE = 9;
	/** With more hearts than that there is only a number */
	private static final int MIN_HEART_WIDTH = 3;
	private static final int FULL_HEALTH = 20;

	private static final Map<String, Health> HEALTH = new HashMap<>();
	private static final Set<String> HEALTH_OBJECTIVES = new HashSet<>();

	private PlayerList() {
	}

	/**
	 * Called while it is not shown.
	 */
	public static void hide() {
		HEALTH.clear();
	}

	/**
	 * The server says which objectives are shown with hearts.
	 */
	public static void setHealthScores(String objective, boolean isHealth) {
		if (isHealth) {
			HEALTH_OBJECTIVES.add(objective);
		} else {
			HEALTH_OBJECTIVES.remove(objective);
		}
	}

	/**
	 * Only if the server knows who the players really are.
	 */
	private static boolean hasHeads(Minecraft mc, NetHandlerPlayClient handler) {
		return mc.isIntegratedServerRunning() ? mc.getIntegratedServer().isServerInOnlineMode() : handler.getNetworkManager().channel().pipeline().get("decrypt") != null;
	}

	/**
	 * @param objective Of the scores to show, or null
	 * @param ticks     A clock for the hearts
	 */
	public static void draw(Minecraft mc, int width, ScoreObjective objective, int ticks) {
		NetHandlerPlayClient handler = mc.thePlayer.sendQueue;
		FontRenderer font = mc.fontRenderer;
		Scoreboard scoreboard = mc.theWorld.getScoreboard();
		List<GuiPlayerInfo> players = new ArrayList<>(handler.playerInfoList);
		players.sort(Comparator.comparing((GuiPlayerInfo player) -> getTeamName(scoreboard, player.name)).thenComparing(player -> player.name, String.CASE_INSENSITIVE_ORDER));
		if (players.size() > MAX_PLAYERS) {
			players = players.subList(0, MAX_PLAYERS);
		}
		if (players.isEmpty()) {
			return;
		}
		boolean hasHearts = objective != null && HEALTH_OBJECTIVES.contains(objective.getName());
		int nameWidth = 0;
		int scoreWidth = hasHearts ? HEARTS_SPACE : 0;
		for (GuiPlayerInfo player : players) {
			nameWidth = Math.max(nameWidth, font.getStringWidth(getName(scoreboard, player)));
			if (objective != null && !hasHearts) {
				scoreWidth = Math.max(scoreWidth, font.getStringWidth(" " + getPoints(scoreboard, player, objective)));
			}
		}
		int rows = players.size();
		int columns = 1;
		while (rows > MAX_ROWS) {
			columns++;
			rows = (players.size() + columns - 1) / columns;
		}
		int headSpace = hasHeads(mc, handler) ? HEAD_SPACE : 0;
		int columnWidth = Math.min(columns * (headSpace + nameWidth + scoreWidth + PING_SPACE), width - SCREEN_MARGIN) / columns;
		int totalWidth = columnWidth * columns + (columns - 1) * COLUMN_SPACE;
		int left = width / 2 - totalWidth / 2;
		Gui.drawRect(width / 2 - totalWidth / 2 - 1, TOP - 1, width / 2 + totalWidth / 2 + 1, TOP + rows * LINE_HEIGHT, 0x80000000);
		for (int i = 0; i < players.size(); i++) {
			GuiPlayerInfo player = players.get(i);
			int x = left + i / rows * (columnWidth + COLUMN_SPACE);
			int y = TOP + i % rows * LINE_HEIGHT;
			Gui.drawRect(x, y, x + columnWidth, y + LINE_HEIGHT - 1, TextBackground.getColor(LINE_BACKGROUND));
			if (headSpace > 0) {
				PlayerFace.draw(player.name, x, y);
			}
			font.drawStringWithShadow(getName(scoreboard, player), x + headSpace, y, 0xFFFFFFFF);
			int scoreLeft = x + headSpace + nameWidth + 1;
			if (scoreWidth > COLUMN_SPACE) {
				if (hasHearts) {
					drawHearts(font, player.name, scoreboard.func_96529_a/*getValueFromObjective*/(player.name, objective).getScorePoints(), scoreLeft, scoreLeft + scoreWidth, y, ticks);
				} else {
					String points = getPoints(scoreboard, player, objective);
					font.drawStringWithShadow(points, scoreLeft + scoreWidth - font.getStringWidth(points), y, 0xFFFFFFFF);
				}
			}
			GL11.glColor4f(1F, 1F, 1F, 1F);
			GuiSprites.draw("icon/ping_" + getPing(player.responseTime), x + columnWidth - 11, y, 10, 8);
		}
	}

	private static String getTeamName(Scoreboard scoreboard, String player) {
		Team team = scoreboard.getPlayersTeam(player);
		return team == null ? "" : team.getRegisteredName();
	}

	private static String getName(Scoreboard scoreboard, GuiPlayerInfo player) {
		return ScorePlayerTeam.formatPlayerName(scoreboard.getPlayersTeam(player.name), player.name);
	}

	private static String getPoints(Scoreboard scoreboard, GuiPlayerInfo player, ScoreObjective objective) {
		return EnumChatFormatting.YELLOW + String.valueOf(scoreboard.func_96529_a/*getValueFromObjective*/(player.name, objective).getScorePoints());
	}

	private static String getPing(int time) {
		if (time < 0) {
			return "unknown";
		}
		int bars = PINGS.length + 1;
		for (int limit : PINGS) {
			if (time < limit) {
				break;
			}
			bars--;
		}
		return String.valueOf(bars);
	}

	private static void drawHearts(FontRenderer font, String player, int health, int left, int right, int y, int ticks) {
		Health state = HEALTH.computeIfAbsent(player, name -> new Health(health));
		state.update(health, ticks);
		int full = (Math.max(health, state.displayed) + 1) / 2;
		if (full <= 0) {
			return;
		}
		int hearts = Math.max(health, Math.max(state.displayed, FULL_HEALTH)) / 2;
		int heartWidth = (int) Math.min((float) (right - left - 4) / hearts, HEART_SIZE);
		if (heartWidth <= MIN_HEART_WIDTH) {
			float part = Math.max(0F, Math.min(1F, (float) health / FULL_HEALTH));
			String number = Float.toString(health / 2F);
			String text = I18n.format("multiplayer.player.list.hp", number);
			if (right - font.getStringWidth(text) < left) {
				text = number;
			}
			font.drawStringWithShadow(text, (right + left - font.getStringWidth(text)) / 2, y, 0xFF000000 | (int) ((1F - part) * 255F) << 16 | (int) (part * 255F) << 8);
			return;
		}
		boolean blinks = state.isBlinking(ticks);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		String container = blinks ? "container_blinking" : "container";
		for (int i = full; i < hearts; i++) {
			drawHeart(container, left + i * heartWidth, y);
		}
		for (int i = 0; i < full; i++) {
			int x = left + i * heartWidth;
			drawHeart(container, x, y);
			if (blinks) {
				drawHeart(i, state.displayed, "full_blinking", "half_blinking", x, y);
			}
			boolean isAbsorbing = i >= FULL_HEALTH / 2;
			drawHeart(i, health, isAbsorbing ? "absorbing_full_blinking" : "full", isAbsorbing ? "absorbing_half_blinking" : "half", x, y);
		}
	}

	private static void drawHeart(int index, int health, String full, String half, int x, int y) {
		if (index * 2 + 1 <= health) {
			drawHeart(index * 2 + 1 < health ? full : half, x, y);
		}
	}

	private static void drawHeart(String name, int x, int y) {
		GuiSprites.draw("hud/heart/" + name, x, y, HEART_SIZE, HEART_SIZE);
	}

	/**
	 * Lost health is still shown for a moment.
	 */
	private static final class Health {

		private static final int DISPLAY_TICKS = 20;
		private static final int HURT_TICKS = 20;
		private static final int HEAL_TICKS = 10;
		private static final int BLINK_TICKS = 6;

		private int last;
		private int displayed;
		private int updateTick;
		private int blinkEnd;

		private Health(int health) {
			last = health;
			displayed = health;
		}

		private void update(int health, int ticks) {
			if (health != last) {
				blinkEnd = ticks + (health < last ? HURT_TICKS : HEAL_TICKS);
				last = health;
				updateTick = ticks;
			}
			if (ticks - updateTick > DISPLAY_TICKS) {
				displayed = health;
			}
		}

		private boolean isBlinking(int ticks) {
			return blinkEnd > ticks && (blinkEnd - ticks) % BLINK_TICKS >= BLINK_TICKS / 2;
		}
	}
}
