package ganymedes01.etfuturum.client.gui.modern;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.client.gui.toast.Toast;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Collections;
import java.util.List;

/**
 * The message about something that the game has done, in the corner of the screen.
 */
public final class SystemToast {

	public static final SystemToast INSTANCE = new SystemToast();

	private static final long SLIDE_TIME = 600L;
	private static final int MAX_LINE_WIDTH = 200;
	private static final int LINE_HEIGHT = 12;
	private static final int TEXT_X = 18;
	/** The sizes of the parts of the texture that are not stretched */
	private static final int TEXTURE_WIDTH = 160;
	private static final int TEXTURE_HEIGHT = 64;
	private static final int LEFT = 17;
	private static final int TOP = 30;
	private static final int RIGHT = 4;
	private static final int BOTTOM = 4;

	private List<String> title = Collections.emptyList();
	private List<String> message = Collections.emptyList();
	private int width;
	private int height;
	private long startTime;
	private boolean isLeaving;

	private SystemToast() {
	}

	/**
	 * Only on the thread that draws.
	 */
	@SuppressWarnings("unchecked")
	public void show(String newTitle, String newMessage) {
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		title = font.listFormattedStringToWidth(newTitle, MAX_LINE_WIDTH);
		message = newMessage == null || newMessage.isEmpty() ? Collections.emptyList() : font.listFormattedStringToWidth(newMessage, MAX_LINE_WIDTH);
		int textWidth = 160;
		for (String line : title) {
			textWidth = Math.max(textWidth, font.getStringWidth(line));
		}
		for (String line : message) {
			textWidth = Math.max(textWidth, font.getStringWidth(line));
		}
		width = textWidth + 30;
		height = 20 + (title.size() - 1) * LINE_HEIGHT + Math.max(message.size(), 1) * LINE_HEIGHT;
		startTime = Minecraft.getSystemTime();
		isLeaving = false;
		playSound("in");
	}

	private static void playSound(String name) {
		Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation(Reference.MCAssetVer, "ui.toast." + name), 1F));
	}

	@SubscribeEvent
	public void onRenderTick(TickEvent.RenderTickEvent event) {
		if (event.phase != TickEvent.Phase.END || title.isEmpty()) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		long time = Minecraft.getSystemTime() - startTime;
		long leaving = time - SLIDE_TIME - Toast.getDisplayTime();
		if (leaving > SLIDE_TIME) {
			title = Collections.emptyList();
			return;
		}
		if (leaving > 0 && !isLeaving) {
			isLeaving = true;
			playSound("out");
		}
		float hidden = leaving > 0 ? (float) leaving / SLIDE_TIME : 1F - Math.min((float) time / SLIDE_TIME, 1F);
		mc.entityRenderer.setupOverlayRendering();
		int screenWidth = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaledWidth();
		GL11.glPushMatrix();
		//In front of the open screen and its items
		GL11.glTranslatef(screenWidth - width * (1F - hidden * hidden), 0F, 500F);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		drawBackground();
		int y = message.isEmpty() ? LINE_HEIGHT : 7;
		y = drawLines(mc.fontRenderer, title, y, 0xFFFFFF00);
		drawLines(mc.fontRenderer, message, y, 0xFFFFFFFF);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GL11.glPopMatrix();
	}

	private static int drawLines(FontRenderer font, List<String> lines, int y, int color) {
		for (String line : lines) {
			font.drawString(line, TEXT_X, y, color);
			y += LINE_HEIGHT;
		}
		return y;
	}

	private void drawBackground() {
		drawRow(0, 0, Math.min(TOP, height - BOTTOM));
		int middle = TEXTURE_HEIGHT - TOP - BOTTOM;
		for (int y = TOP; y < height - BOTTOM; y += middle) {
			drawRow(y, TOP, Math.min(middle, height - BOTTOM - y));
		}
		drawRow(height - BOTTOM, TEXTURE_HEIGHT - BOTTOM, BOTTOM);
	}

	private void drawRow(int y, int v, int rowHeight) {
		drawPart(0, y, 0, v, LEFT, rowHeight);
		int middle = TEXTURE_WIDTH - LEFT - RIGHT;
		for (int x = LEFT; x < width - RIGHT; x += middle) {
			drawPart(x, y, LEFT, v, Math.min(middle, width - RIGHT - x), rowHeight);
		}
		drawPart(width - RIGHT, y, TEXTURE_WIDTH - RIGHT, v, RIGHT, rowHeight);
	}

	private static void drawPart(int x, int y, int u, int v, int partWidth, int partHeight) {
		GuiSprites.drawPart(GuiSprites.get("toast/system"), x, y, partWidth, partHeight, u, v, partWidth, partHeight, TEXTURE_WIDTH, TEXTURE_HEIGHT);
	}
}
