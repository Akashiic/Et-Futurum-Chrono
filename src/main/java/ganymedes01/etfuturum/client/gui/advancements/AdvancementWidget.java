package ganymedes01.etfuturum.client.gui.advancements;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

import java.util.List;

/**
 * An achievement on the screen of the advancements, and the box with its description.
 */
class AdvancementWidget {

	static final int WIDTH = 28;
	static final int HEIGHT = 27;
	private static final int FRAME_SIZE = 26;
	private static final int LINE_HEIGHT = 9;
	private static final int MAX_TITLE_WIDTH = 163;
	private static final int MIN_TITLE_WIDTH = 80;
	private static final int[] DESCRIPTION_MARGINS = {0, 10, -10, 25, -25};
	private static final int DESCRIPTION_COLOR = 0x55FF55;
	private static final int CHALLENGE_DESCRIPTION_COLOR = 0xAA00AA;

	final Achievement achievement;
	private final StatFileWriter stats;
	private final FontRenderer font = Minecraft.getMinecraft().fontRenderer;
	private final List<String> title;
	private final List<String> description;
	private final int width;
	private AdvancementWidget parent;
	private int x;
	private int y;

	AdvancementWidget(Achievement achievement, StatFileWriter stats) {
		this.achievement = achievement;
		this.stats = stats;
		title = split(achievement.func_150951_e().getUnformattedText(), MAX_TITLE_WIDTH);
		int boxWidth = 29 + Math.max(getWidth(title), MIN_TITLE_WIDTH);
		description = splitDescription(achievement.getDescription(), boxWidth);
		width = Math.max(boxWidth, getWidth(description)) + 8;
	}

	private List<String> split(String text, int maxWidth) {
		return font.listFormattedStringToWidth(text, maxWidth);
	}

	private int getWidth(List<String> lines) {
		int max = 0;
		for (String line : lines) {
			max = Math.max(max, font.getStringWidth(line));
		}
		return max;
	}

	/**
	 * Splits it where its lines have almost the same width as the title.
	 */
	private List<String> splitDescription(String text, int preferredWidth) {
		List<String> best = null;
		int bestDistance = Integer.MAX_VALUE;
		for (int margin : DESCRIPTION_MARGINS) {
			List<String> lines = split(text, preferredWidth - margin);
			int distance = Math.abs(getWidth(lines) - preferredWidth);
			if (distance <= 10) {
				return lines;
			}
			if (distance < bestDistance) {
				bestDistance = distance;
				best = lines;
			}
		}
		return best;
	}

	void setParent(AdvancementWidget parent) {
		this.parent = parent;
	}

	void setPlace(int column, float row) {
		x = column * WIDTH;
		y = MathHelper.floor_float(row * HEIGHT);
	}

	int getX() {
		return x;
	}

	int getY() {
		return y;
	}

	boolean isDone() {
		return stats.hasAchievementUnlocked(achievement);
	}

	private String getFrame() {
		return "advancements/" + (achievement.getSpecial() ? "challenge" : "task") + (isDone() ? "_frame_obtained" : "_frame_unobtained");
	}

	/**
	 * @param isBorder The black border of the lines has to be drawn before all lines
	 */
	void drawLines(int scrollX, int scrollY, boolean isBorder) {
		if (parent == null) {
			return;
		}
		int startX = scrollX + parent.x + 13;
		int startY = scrollY + parent.y + 13;
		int middleX = scrollX + parent.x + 30;
		int endX = scrollX + x + 13;
		int endY = scrollY + y + 13;
		int border = isBorder ? 1 : 0;
		int color = isBorder ? 0xFF000000 : 0xFFFFFFFF;
		Gui.drawRect(startX, startY - border, middleX + 1 + border, startY + 1 + border, color);
		Gui.drawRect(middleX - border, endY - border, endX + 1, endY + 1 + border, color);
		Gui.drawRect(middleX - border, Math.min(startY, endY) - border, middleX + 1 + border, Math.max(startY, endY) + 1 + border, color);
	}

	void draw(int scrollX, int scrollY) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.draw(getFrame(), scrollX + x + 3, scrollY + y, FRAME_SIZE, FRAME_SIZE);
		drawIcon(scrollX, scrollY, 0);
	}

	private void drawIcon(int scrollX, int scrollY, int depth) {
		ItemStack icon = achievement.theItemStack;
		if (icon != null) {
			GuiAdvancements.drawItem(icon, scrollX + x + 8, scrollY + y + 5, depth);
		}
	}

	boolean isMouseOver(int scrollX, int scrollY, int mouseX, int mouseY) {
		int left = scrollX + x;
		int top = scrollY + y;
		return mouseX >= left && mouseX <= left + FRAME_SIZE && mouseY >= top && mouseY <= top + FRAME_SIZE;
	}

	/**
	 * Draws it again with its description.
	 *
	 * @param windowX Where 0 is on the screen
	 */
	void drawHovered(int scrollX, int scrollY, int windowX, int screenWidth) {
		int titleHeight = LINE_HEIGHT * title.size() + 17;
		int titleTop = scrollY + y + (FRAME_SIZE - titleHeight) / 2;
		int titleBottom = titleTop + titleHeight;
		int descriptionHeight = description.size() * LINE_HEIGHT;
		boolean isOnLeft = windowX + scrollX + x + width + FRAME_SIZE >= screenWidth;
		boolean isAbove = titleBottom + 6 + descriptionHeight >= AdvancementTab.INSIDE_HEIGHT;
		int left = scrollX + x + (isOnLeft ? 32 - width : 0);
		int boxHeight = titleHeight + 6 + descriptionHeight;

		GL11.glColor4f(1F, 1F, 1F, 1F);
		if (!description.isEmpty()) {
			GuiSprites.drawNineSlice("advancements/title_box", left, isAbove ? titleBottom - boxHeight : titleTop, width, boxHeight, 200, 26, 10);
		}
		GuiSprites.drawNineSlice(isDone() ? "advancements/box_obtained" : "advancements/box_unobtained", left, titleTop, width, titleHeight, 200, 26, 10);
		GuiSprites.draw(getFrame(), scrollX + x + 3, scrollY + y, FRAME_SIZE, FRAME_SIZE);

		drawText(title, isOnLeft ? left + 5 : scrollX + x + 32, titleTop + 9, 0xFFFFFF);
		int descriptionTop = isAbove ? titleTop - descriptionHeight + 1 : titleBottom;
		drawText(description, left + 5, descriptionTop, achievement.getSpecial() ? CHALLENGE_DESCRIPTION_COLOR : DESCRIPTION_COLOR);
		drawIcon(scrollX, scrollY, 200);
	}

	private void drawText(List<String> lines, int x, int y, int color) {
		for (String line : lines) {
			font.drawStringWithShadow(line, x, y, color);
			y += LINE_HEIGHT;
		}
	}
}
