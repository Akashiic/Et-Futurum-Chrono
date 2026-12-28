package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;
import org.lwjgl.util.glu.Project;

/**
 * What is behind the menus: the panorama of the title screen or the world, blurred and darkened.
 */
public final class MenuBackground {

	static final ResourceLocation MENU = getTexture("menu_background");
	static final ResourceLocation[] PANORAMA = new ResourceLocation[6];
	private static final ResourceLocation PANORAMA_OVERLAY = getTexture("panorama_overlay");
	private static final ResourceLocation WORLD_MENU = getTexture("inworld_menu_background");
	private static final ResourceLocation LIST = getTexture("menu_list_background");
	private static final ResourceLocation WORLD_LIST = getTexture("inworld_menu_list_background");
	private static final ResourceLocation HEADER = getTexture("header_separator");
	private static final ResourceLocation WORLD_HEADER = getTexture("inworld_header_separator");
	private static final ResourceLocation FOOTER = getTexture("footer_separator");
	private static final ResourceLocation WORLD_FOOTER = getTexture("inworld_footer_separator");

	private static final ResourceLocation TAB_HEADER = getTexture("tab_header_background");

	static {
		for (int i = 0; i < PANORAMA.length; i++) {
			PANORAMA[i] = getTexture("panorama_" + i);
		}
	}

	/** The corners of the sides of the panorama, in the order of its textures. */
	private static final int[][][] SIDES = {
			{{-1, -1, 1}, {-1, 1, 1}, {1, 1, 1}, {1, -1, 1}},
			{{1, -1, 1}, {1, 1, 1}, {1, 1, -1}, {1, -1, -1}},
			{{1, -1, -1}, {1, 1, -1}, {-1, 1, -1}, {-1, -1, -1}},
			{{-1, -1, -1}, {-1, 1, -1}, {-1, 1, 1}, {-1, -1, 1}},
			{{-1, -1, -1}, {-1, -1, 1}, {1, -1, 1}, {1, -1, -1}},
			{{-1, 1, 1}, {-1, 1, -1}, {1, 1, -1}, {1, 1, 1}}
	};
	private static final int[][] CORNERS = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
	private static final float PANORAMA_FOV = 85F;
	private static final float PANORAMA_PITCH = 10F;
	private static final float SPIN_PER_TICK = 0.1F;
	private static final float MILLISECONDS_PER_TICK = 50F;

	/** Size of the pattern of the menus and lists on the screen. */
	private static final int PATTERN_SIZE = 32;
	private static final int TAB_HEADER_PATTERN_SIZE = 16;
	private static final int SEPARATOR_HEIGHT = 2;
	private static final int SCROLLER_WIDTH = 6;

	/** Each one has half of the size of the one before. Drawing the screen on them and back is what blurs it. */
	private static final Framebuffer[] BLUR_STEPS = new Framebuffer[3];

	private static boolean drawnInThisFrame;
	private static float spin;
	private static long lastTime;
	private static long lastLoadingTime;

	private MenuBackground() {
	}

	private static ResourceLocation getTexture(String name) {
		return new ResourceLocation("textures/gui/modern/" + name + ".png");
	}

	static void startFrame(Minecraft mc, float partialTicks) {
		drawnInThisFrame = false;
		long time = Minecraft.getSystemTime();
		if (mc.theWorld == null) {
			spin = MathHelper.wrapAngleTo180_float(spin + Math.min(time - lastTime, 1000L) / MILLISECONDS_PER_TICK * SPIN_PER_TICK);
		}
		lastTime = time;
	}

	private static ResourceLocation getMenu() {
		return Minecraft.getMinecraft().theWorld == null ? MENU : WORLD_MENU;
	}

	/**
	 * Draws it only once in each frame, because both the screens and the lists on them ask for it, and it would cover what is already there.
	 */
	public static void draw(int width, int height) {
		if (drawBlurred(width, height)) {
			drawPattern(getMenu(), 0, 0, width, height, 0);
		}
	}

	/**
	 * Draws it with another pattern behind the tabs.
	 */
	public static void drawWithTabs(int width, int height) {
		if (drawBlurred(width, height)) {
			GuiSprites.drawPart(TAB_HEADER, 0, 0, width, TabBar.HEIGHT, 0, 0, width, TabBar.HEIGHT, TAB_HEADER_PATTERN_SIZE, TAB_HEADER_PATTERN_SIZE);
			drawPattern(getMenu(), 0, TabBar.HEIGHT, width, height - TabBar.HEIGHT, -TabBar.HEIGHT);
		}
	}

	/**
	 * Draws it with the pattern of the title screen, which can be moved.
	 */
	public static void drawScrolled(int width, int height, float scroll) {
		if (drawBlurred(width, height)) {
			GuiSprites.drawPart(MENU, 0, 0, width, height, 0, scroll, width, height, PATTERN_SIZE, PATTERN_SIZE);
		}
	}

	/**
	 * Draws the panorama even with a world open. While something is loading there are no frames of the game, so this also moves it.
	 *
	 * @param screen Where everything is being drawn
	 */
	public static void drawForLoading(int width, int height, Framebuffer screen) {
		long time = Minecraft.getSystemTime();
		spin = MathHelper.wrapAngleTo180_float(spin + Math.min(time - lastLoadingTime, 100L) / MILLISECONDS_PER_TICK * SPIN_PER_TICK);
		lastLoadingTime = time;
		lastTime = time;
		drawnInThisFrame = true;
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_FOG);
		drawPanorama(width, height);
		blur(Minecraft.getMinecraft(), screen, width, height);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		drawPattern(getMenu(), 0, 0, width, height, 0);
	}

	static void drawTabBackground(int x, int y, int width, int height) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.drawPart(MENU, x, y, width, height, 0, 0, width, height, PATTERN_SIZE, PATTERN_SIZE);
	}

	/**
	 * @return Whether it had not been drawn in this frame
	 */
	private static boolean drawBlurred(int width, int height) {
		if (drawnInThisFrame) {
			return false;
		}
		drawnInThisFrame = true;
		Minecraft mc = Minecraft.getMinecraft();
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_FOG);
		if (mc.theWorld == null) {
			drawPanorama(width, height);
		}
		blur(mc, mc.getFramebuffer(), width, height);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		return true;
	}

	private static void drawPattern(ResourceLocation texture, int x, int y, int width, int height, int scroll) {
		GuiSprites.drawPart(texture, x, y, width, height, x, y + scroll, width, height, PATTERN_SIZE, PATTERN_SIZE);
	}

	public static void drawPanorama(int width, int height) {
		if (!ModernGuis.hasPanorama()) {
			Gui.drawRect(0, 0, width, height, 0xFF202020);
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		Project.gluPerspective(PANORAMA_FOV, (float) mc.displayWidth / mc.displayHeight, 0.05F, 10F);
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		GL11.glRotatef(180F, 1F, 0F, 0F);
		GL11.glRotatef(PANORAMA_PITCH, 1F, 0F, 0F);
		GL11.glRotatef(-spin, 0F, 1F, 0F);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDepthMask(false);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Tessellator tessellator = Tessellator.instance;
		for (int side = 0; side < SIDES.length; side++) {
			GuiSprites.bind(PANORAMA[side]);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
			clampToEdge();
			tessellator.startDrawingQuads();
			for (int corner = 0; corner < CORNERS.length; corner++) {
				int[] position = SIDES[side][corner];
				tessellator.addVertexWithUV(position[0], position[1], position[2], CORNERS[corner][0], CORNERS[corner][1]);
			}
			tessellator.draw();
		}
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPopMatrix();
		GuiSprites.draw(PANORAMA_OVERLAY, 0, 0, width, height);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
	}

	/**
	 * Without it, the borders of the texture that is bound are mixed with the other side of it, or with black.
	 */
	private static void clampToEdge() {
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
	}

	/**
	 * Blurs what is on the screen. Needs framebuffers, without them the menus are only darkened.
	 */
	private static void blur(Minecraft mc, Framebuffer screen, int width, int height) {
		if (!OpenGlHelper.isFramebufferEnabled()) {
			return;
		}
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		int filter = screen.framebufferFilter;
		screen.setFramebufferFilter(GL11.GL_LINEAR);
		Framebuffer source = screen;
		for (int i = 0; i < BLUR_STEPS.length; i++) {
			int stepWidth = Math.max(mc.displayWidth >> i + 1, 1);
			int stepHeight = Math.max(mc.displayHeight >> i + 1, 1);
			if (BLUR_STEPS[i] == null) {
				BLUR_STEPS[i] = new Framebuffer(stepWidth, stepHeight, false);
				BLUR_STEPS[i].setFramebufferFilter(GL11.GL_LINEAR);
			} else if (BLUR_STEPS[i].framebufferWidth != stepWidth || BLUR_STEPS[i].framebufferHeight != stepHeight) {
				BLUR_STEPS[i].createBindFramebuffer(stepWidth, stepHeight);
				BLUR_STEPS[i].setFramebufferFilter(GL11.GL_LINEAR);
			}
			copy(source, BLUR_STEPS[i], width, height);
			source = BLUR_STEPS[i];
		}
		for (int i = BLUR_STEPS.length - 2; i >= 0; i--) {
			copy(source, BLUR_STEPS[i], width, height);
			source = BLUR_STEPS[i];
		}
		copy(source, screen, width, height);
		screen.setFramebufferFilter(filter);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
	}

	/**
	 * Every pixel is the average of four places half a pixel away, which makes the squares of the smaller sizes disappear.
	 */
	private static void copy(Framebuffer source, Framebuffer target, int width, int height) {
		target.bindFramebuffer(true);
		source.bindFramebufferTexture();
		clampToEdge();
		double maxU = (double) source.framebufferWidth / source.framebufferTextureWidth;
		double maxV = (double) source.framebufferHeight / source.framebufferTextureHeight;
		double offsetU = 0.5D / source.framebufferTextureWidth;
		double offsetV = 0.5D / source.framebufferTextureHeight;
		Tessellator tessellator = Tessellator.instance;
		GL11.glEnable(GL11.GL_BLEND);
		//The framebuffers do not have a useful alpha, so it does not come from them
		GL11.glBlendFunc(GL11.GL_CONSTANT_ALPHA, GL11.GL_ONE_MINUS_CONSTANT_ALPHA);
		GL11.glColorMask(true, true, true, false);
		for (int i = 0; i < 4; i++) {
			double u = (i & 1) == 0 ? -offsetU : offsetU;
			double v = (i & 2) == 0 ? -offsetV : offsetV;
			GL14.glBlendColor(0F, 0F, 0F, 1F / (i + 1));
			tessellator.startDrawingQuads();
			tessellator.addVertexWithUV(0, height, 0, u, v);
			tessellator.addVertexWithUV(width, height, 0, maxU + u, v);
			tessellator.addVertexWithUV(width, 0, 0, maxU + u, maxV + v);
			tessellator.addVertexWithUV(0, 0, 0, u, maxV + v);
			tessellator.draw();
		}
		GL11.glColorMask(true, true, true, true);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		source.unbindFramebufferTexture();
	}

	public static void drawList(int left, int top, int width, int height, int scroll) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		drawPattern(Minecraft.getMinecraft().theWorld == null ? LIST : WORLD_LIST, left, top, width, height, scroll);
	}

	/**
	 * Draws the lines above and below a list.
	 */
	public static void drawListSeparators(int left, int top, int width, int bottom) {
		boolean inWorld = Minecraft.getMinecraft().theWorld != null;
		drawSeparator(inWorld ? WORLD_HEADER : HEADER, left, top - SEPARATOR_HEIGHT, width);
		drawSeparator(inWorld ? WORLD_FOOTER : FOOTER, left, bottom, width);
	}

	static void drawTabSeparator(int left, int width) {
		drawSeparator(HEADER, left, TabBar.HEIGHT - SEPARATOR_HEIGHT, width);
	}

	/**
	 * The line above the buttons of the screens with tabs.
	 */
	public static void drawTabFooter(int width, int y) {
		drawSeparator(FOOTER, 0, y, width);
	}

	private static void drawSeparator(ResourceLocation texture, int x, int y, int width) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.drawPart(texture, x, y, width, SEPARATOR_HEIGHT, 0, 0, width, SEPARATOR_HEIGHT, PATTERN_SIZE, SEPARATOR_HEIGHT);
	}

	public static void drawScrollbar(int x, int top, int height, int scrollerY, int scrollerHeight) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.drawNineSlice("widget/scroller_background", x, top, SCROLLER_WIDTH, height, SCROLLER_WIDTH, 32, 1);
		GuiSprites.drawNineSlice("widget/scroller", x, scrollerY, SCROLLER_WIDTH, scrollerHeight, SCROLLER_WIDTH, 32, 1);
	}

	/**
	 * Keeps what is drawn inside of a part of the screen, given in the size of the GUI.
	 */
	public static void startClipping(int left, int top, int width, int height, int screenHeight) {
		Minecraft mc = Minecraft.getMinecraft();
		double scale = (double) mc.displayHeight / screenHeight;
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GL11.glScissor((int) (left * scale), (int) Math.floor(mc.displayHeight - (top + height) * scale), Math.max((int) (width * scale), 0), Math.max((int) Math.ceil(height * scale), 0));
	}

	public static void stopClipping() {
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
	}
}
