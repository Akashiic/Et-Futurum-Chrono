package ganymedes01.etfuturum.client.gui.toast;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.client.sound.CurrentMusic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.resources.I18n;
import org.lwjgl.opengl.GL11;

/**
 * Says at the left of the screen which music is playing. In the pause menu it stays there.
 */
public final class NowPlayingToast {

	private static final int HEIGHT = 30;
	private static final int TEXT_X = 30;
	private static final int TEXT_Y = 11;
	private static final int TEXT_COLOR = 0xD3D3D3;
	private static final int MARGIN = 7;
	private static final int NOTES_SIZE = 16;
	private static final int NOTES_FRAMES = 8;
	private static final int TICKS_PER_FRAME = 2;
	private static final float SLIDE_TIME = 600F;
	private static final float DEPTH = 500F;

	/** White, light gray, light blue, blue, cyan, green, lime, yellow, orange, pink, red and magenta */
	private static final int[] COLORS = {0xF9FFFE, 0x9D9D97, 0x3AB3DA, 0x3C44AA, 0x169C9C, 0x5E7C16, 0x80C71F, 0xFED83D, 0xF9801D, 0xF38BAA, 0xB02E26, 0xC74EBD};
	private static final int TICKS_PER_COLOR = 30;
	private static final float BRIGHTNESS = 1.25F;
	private static final float WHITE = 0xE6 / 255F;

	private static final long HIDDEN = -1;

	/** When it began to come in */
	private static long startTime = HIDDEN;
	private int ticks;

	/**
	 * Called when music starts, or when the player wants to see it.
	 */
	public static void show() {
		startTime = Minecraft.getSystemTime();
	}

	private static boolean isMusicOn(Minecraft mc) {
		return ModernGuis.areActive() && mc.gameSettings.getSoundLevel(SoundCategory.MUSIC) > 0F && mc.gameSettings.getSoundLevel(SoundCategory.MASTER) > 0F;
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			ticks++;
		}
	}

	@SubscribeEvent
	public void onRenderTick(TickEvent.RenderTickEvent event) {
		Minecraft mc = Minecraft.getMinecraft();
		int mode = ModernOption.MUSIC_TOAST.get();
		if (event.phase != TickEvent.Phase.END || mode == 0 || mc.theWorld == null || !isMusicOn(mc)) {
			return;
		}
		float visiblePart = 1F;
		if (!(mc.currentScreen instanceof GuiIngameMenu)) {
			visiblePart = mode == 2 && !mc.gameSettings.hideGUI ? getVisiblePart() : 0F;
		}
		String name = visiblePart > 0F ? CurrentMusic.getName() : null;
		if (name != null) {
			mc.entityRenderer.setupOverlayRendering();
			draw(mc, I18n.format(name), visiblePart);
		}
	}

	private static float getVisiblePart() {
		if (startTime == HIDDEN) {
			return 0F;
		}
		long time = Minecraft.getSystemTime() - startTime;
		float leaving = (time - SLIDE_TIME - Toast.getDisplayTime()) / SLIDE_TIME;
		if (leaving >= 1F) {
			startTime = HIDDEN;
			return 0F;
		}
		float progress = leaving > 0F ? leaving : Math.min(1F, time / SLIDE_TIME);
		return leaving > 0F ? 1F - progress * progress : progress * progress;
	}

	private void draw(Minecraft mc, String text, float visiblePart) {
		int width = TEXT_X + mc.fontRenderer.getStringWidth(text) + MARGIN;
		GL11.glPushMatrix();
		GL11.glTranslatef(width * visiblePart - width, 0F, DEPTH);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.drawNineSlice("toast/now_playing", 0, 0, width, HEIGHT, 160, 32, 4);
		float step = ticks % TICKS_PER_COLOR / (float) TICKS_PER_COLOR;
		int color = ticks / TICKS_PER_COLOR;
		GL11.glColor4f(getColor(color, step, 16), getColor(color, step, 8), getColor(color, step, 0), 1F);
		int frame = ticks / TICKS_PER_FRAME % NOTES_FRAMES;
		GuiSprites.drawPart(GuiSprites.get("icon/music_notes"), MARGIN, MARGIN, NOTES_SIZE, NOTES_SIZE, 0, frame * NOTES_SIZE, NOTES_SIZE, NOTES_SIZE, NOTES_SIZE,
				NOTES_SIZE * NOTES_FRAMES);
		mc.fontRenderer.drawStringWithShadow(text, TEXT_X, TEXT_Y, TEXT_COLOR);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GL11.glPopMatrix();
	}

	/**
	 * @param step  From one color to the next one, from 0 to 1
	 * @param shift Of red, green or blue
	 */
	private static float getColor(int color, float step, int shift) {
		float from = getColor(color % COLORS.length, shift);
		return from + (getColor((color + 1) % COLORS.length, shift) - from) * step;
	}

	private static float getColor(int color, int shift) {
		return color == 0 ? WHITE : Math.min(1F, (COLORS[color] >> shift & 0xFF) * BRIGHTNESS / 255F);
	}
}
