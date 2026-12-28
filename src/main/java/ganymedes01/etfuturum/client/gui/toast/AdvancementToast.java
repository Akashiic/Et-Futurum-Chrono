package ganymedes01.etfuturum.client.gui.toast;

import ganymedes01.etfuturum.advancement.AdvancementFrame;
import ganymedes01.etfuturum.advancement.Advancements;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.recipebook.BookItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.stats.Achievement;

import java.util.List;

/**
 * Tells the player about an achievement.
 */
public final class AdvancementToast implements Toast {

	private static final int TEXT_X = 30;
	private static final int TEXT_WIDTH = 125;
	private static final int LINE_HEIGHT = 9;
	private static final int TITLE_COLOR = 0xFFFF00;
	private static final int CHALLENGE_COLOR = 0xFF88FF;
	/** Names that need more than one line come after the title */
	private static final long TITLE_TIME = 1500L;
	private static final float FADE_TIME = 300F;
	/** The font draws text without any alpha as if it was opaque */
	private static final int MIN_ALPHA = 4;

	private final Achievement achievement;
	private final AdvancementFrame frame;

	public AdvancementToast(Achievement achievement) {
		this.achievement = achievement;
		frame = Advancements.getFrame(achievement);
	}

	@Override
	public boolean isDone(long visibleTime) {
		return visibleTime >= Toast.getDisplayTime();
	}

	@Override
	public void onShown() {
		if (frame == AdvancementFrame.CHALLENGE) {
			Toasts.playSound("challenge_complete");
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public void draw(Minecraft mc, long visibleTime) {
		GuiSprites.draw("toast/advancement", 0, 0, WIDTH, HEIGHT);
		FontRenderer font = mc.fontRenderer;
		String title = I18n.format("advancements.toast." + frame.getName());
		int titleColor = frame == AdvancementFrame.CHALLENGE ? CHALLENGE_COLOR : TITLE_COLOR;
		List<String> lines = font.listFormattedStringToWidth(achievement.func_150951_e().getUnformattedText(), TEXT_WIDTH);
		if (lines.size() == 1) {
			font.drawString(title, TEXT_X, 7, titleColor);
			font.drawString(lines.get(0), TEXT_X, 18, 0xFFFFFF);
		} else if (visibleTime < TITLE_TIME) {
			drawFading(font, title, 11, titleColor, TITLE_TIME - visibleTime);
		} else {
			int y = HEIGHT / 2 - lines.size() * LINE_HEIGHT / 2;
			for (String line : lines) {
				drawFading(font, line, y, 0xFFFFFF, visibleTime - TITLE_TIME);
				y += LINE_HEIGHT;
			}
		}
		BookItems.draw(achievement.theItemStack, 8, 8);
	}

	private static void drawFading(FontRenderer font, String text, int y, int color, long time) {
		int alpha = (int) (Math.min(time / FADE_TIME, 1F) * 255);
		if (alpha >= MIN_ALPHA) {
			font.drawString(text, TEXT_X, y, alpha << 24 | color);
		}
	}
}
