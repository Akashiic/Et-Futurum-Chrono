package ganymedes01.etfuturum.client.hud;

import ganymedes01.etfuturum.client.options.TextBackground;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The scores at the side of the screen. With more than there is space for, the highest ones are shown.
 */
public final class Sidebar {

	private static final int MAX_SCORES = 15;
	private static final int LINE_HEIGHT = 9;
	private static final int MARGIN = 3;
	private static final int BACKGROUND = 76 << 24;
	private static final int TITLE_BACKGROUND = 102 << 24;
	private static final int TEXT_COLOR = 0xFFFFFFFF;
	private static final String SEPARATOR = ": ";

	private Sidebar() {
	}

	public static void draw(ScoreObjective objective, int width, int height, FontRenderer font) {
		Scoreboard scoreboard = objective.getScoreboard();
		List<Score> scores = new ArrayList<>(scoreboard.func_96534_i/*getSortedScores*/(objective));
		scores.sort(Comparator.comparingInt(Score::getScorePoints).reversed().thenComparing(Score::getPlayerName, String.CASE_INSENSITIVE_ORDER));
		if (scores.size() > MAX_SCORES) {
			scores = scores.subList(0, MAX_SCORES);
		}
		String title = objective.getDisplayName();
		int widest = font.getStringWidth(title);
		for (Score score : scores) {
			widest = Math.max(widest, font.getStringWidth(getName(scoreboard, score)) + font.getStringWidth(SEPARATOR) + font.getStringWidth(getPoints(score)));
		}
		int linesHeight = scores.size() * LINE_HEIGHT;
		int bottom = height / 2 + linesHeight / 3;
		int top = bottom - linesHeight;
		int left = width - widest - MARGIN;
		int right = width - MARGIN + 2;
		Gui.drawRect(left - 2, top - LINE_HEIGHT - 1, right, top - 1, TextBackground.getColor(TITLE_BACKGROUND));
		Gui.drawRect(left - 2, top - 1, right, bottom, TextBackground.getColor(BACKGROUND));
		font.drawString(title, left + widest / 2 - font.getStringWidth(title) / 2, top - LINE_HEIGHT, TEXT_COLOR);
		int y = top;
		for (Score score : scores) {
			String points = getPoints(score);
			font.drawString(getName(scoreboard, score), left, y, TEXT_COLOR);
			font.drawString(points, right - font.getStringWidth(points), y, TEXT_COLOR);
			y += LINE_HEIGHT;
		}
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	private static String getName(Scoreboard scoreboard, Score score) {
		return ScorePlayerTeam.formatPlayerName(scoreboard.getPlayersTeam(score.getPlayerName()), score.getPlayerName());
	}

	private static String getPoints(Score score) {
		return EnumChatFormatting.RED + String.valueOf(score.getScorePoints());
	}
}
