package ganymedes01.etfuturum.client.loading;

import ganymedes01.etfuturum.client.SpawnChunkProgress;
import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.renderer.EndPortalEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;

/**
 * What is on the screen while a world is being opened, saved or changed, like in newer versions.
 */
public final class ModernLoadingScreen {

	private static final String SHUTDOWN_KEY = "forge.client.shutdown.internal";
	private static final int WHITE = 0xFFFFFFFF;
	private static final int BLACK = 0xFF000000;

	private static final int BAR_WIDTH = 200;
	private static final int BAR_HEIGHT = 2;
	private static final int BAR_COLOR = 0xFF00FF00;
	private static final float BAR_SPEED = 0.2F;
	private static final float MILLISECONDS_PER_TICK = 50F;

	private static final int BOX_PADDING = 12;
	private static final int BOX_BORDER = 0xFFA0A0A0;

	private static final int CHUNK_SIZE = 2;
	private static final int MAP_RADIUS = 17;
	private static final int GENERATED_CHUNK = 0xFF303572;
	private static final int FULL_CHUNK = 0xFFFFFFFF;

	private static Background background = Background.PANORAMA;
	private static boolean openingWorld;
	private static boolean showsSpawn;
	private static boolean changingDimension;
	private static float shownProgress;
	private static long lastTime;

	private ModernLoadingScreen() {
	}

	public static void startOpeningWorld() {
		openingWorld = true;
		showsSpawn = true;
		background = Background.PANORAMA;
		shownProgress = 0F;
	}

	public static void stopOpeningWorld() {
		openingWorld = false;
	}

	/**
	 * The chunks around the spawn of a world are only shown until the player is in it.
	 */
	public static void stopShowingSpawn() {
		showsSpawn = false;
	}

	private static boolean hasMap() {
		return showsSpawn && SpawnChunkProgress.hasChunks();
	}

	public static void startChangingDimension(int from, int to, boolean isDead) {
		changingDimension = true;
		if (isDead) {
			background = Background.PANORAMA;
		} else if (from == -1 || to == -1) {
			background = Background.NETHER_PORTAL;
		} else if (from == 1 || to == 1) {
			background = Background.END_PORTAL;
		} else {
			background = Background.PANORAMA;
		}
	}

	public static void stopChangingDimension() {
		changingDimension = false;
	}

	public static void resetBackground() {
		background = Background.PANORAMA;
	}

	/**
	 * Draws what the game does between two screens, when all it knows are these texts.
	 */
	public static void drawWork(int width, int height, Framebuffer screen, String title, String detail, int progress) {
		boolean hasTitle = title != null && !title.isEmpty();
		boolean hasDetail = detail != null && !detail.isEmpty();
		if (changingDimension && !hasTitle && !hasDetail || hasMap()) {
			drawTerrain(width, height, screen);
			return;
		}
		MenuBackground.drawForLoading(width, height, screen);
		if (hasDetail && detail.equals(I18n.format(SHUTDOWN_KEY))) {
			drawMessage(I18n.format("menu.savingLevel"), width, height);
		} else if (openingWorld) {
			drawMessage(I18n.format("selectWorld.resource_load"), width, height);
		} else if (hasTitle || hasDetail) {
			drawMessage(hasTitle ? title : detail, width, height);
			int bottom = height / 2 + BOX_PADDING * 2 + 9;
			if (hasTitle && hasDetail) {
				drawCentered(detail, width, bottom);
			}
			if (progress >= 0) {
				drawBar(width / 2 - BAR_WIDTH / 2, bottom + 12, progress / 100F);
			}
		}
	}

	/**
	 * Draws what comes after that, while the terrain is not there. Only the first time it is known how much is ready.
	 */
	public static void drawTerrain(int width, int height, Framebuffer screen) {
		boolean hasMap = hasMap();
		drawBackground(hasMap ? Background.PANORAMA : background, width, height, screen);
		int textTop = height / 2 - 50;
		if (hasMap) {
			drawMap(width / 2, height / 2);
			textTop = height / 2 - MAP_RADIUS * CHUNK_SIZE - 27;
		}
		drawCentered(I18n.format("multiplayer.downloadingTerrain"), width, textTop);
		if (hasMap) {
			long time = Minecraft.getSystemTime();
			double kept = Math.pow(1D - BAR_SPEED, Math.min(time - lastTime, 1000L) / MILLISECONDS_PER_TICK);
			lastTime = time;
			float progress = SpawnChunkProgress.getProgress();
			shownProgress = progress + (shownProgress - progress) * (float) kept;
			drawBar(width / 2 - BAR_WIDTH / 2, textTop + 12, shownProgress);
		}
	}

	private static void drawBackground(Background background, int width, int height, Framebuffer screen) {
		if (background == Background.END_PORTAL) {
			EndPortalEffect.drawScreen(width, height);
		} else if (background == Background.NETHER_PORTAL) {
			drawNetherPortal(width, height);
		} else {
			MenuBackground.drawForLoading(width, height, screen);
		}
	}

	private static void drawNetherPortal(int width, int height) {
		IIcon icon = Blocks.portal.getBlockTextureFromSide(1);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_FOG);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.addVertexWithUV(0D, height, 0D, icon.getMinU(), icon.getMaxV());
		tessellator.addVertexWithUV(width, height, 0D, icon.getMaxU(), icon.getMaxV());
		tessellator.addVertexWithUV(width, 0D, 0D, icon.getMaxU(), icon.getMinV());
		tessellator.addVertexWithUV(0D, 0D, 0D, icon.getMinU(), icon.getMinV());
		tessellator.draw();
		GL11.glEnable(GL11.GL_ALPHA_TEST);
	}

	private static void drawMap(int centerX, int centerY) {
		int size = (MAP_RADIUS * 2 + 1) * CHUNK_SIZE;
		int left = centerX - size / 2;
		int top = centerY - size / 2;
		Gui.drawRect(left, top, left + size, top + size, BLACK);
		for (int x = -MAP_RADIUS; x <= MAP_RADIUS; x++) {
			for (int z = -MAP_RADIUS; z <= MAP_RADIUS; z++) {
				byte state = SpawnChunkProgress.getState(SpawnChunkProgress.getSpawnChunkX() + x, SpawnChunkProgress.getSpawnChunkZ() + z);
				if (state != SpawnChunkProgress.EMPTY) {
					int chunkLeft = left + (x + MAP_RADIUS) * CHUNK_SIZE;
					int chunkTop = top + (z + MAP_RADIUS) * CHUNK_SIZE;
					Gui.drawRect(chunkLeft, chunkTop, chunkLeft + CHUNK_SIZE, chunkTop + CHUNK_SIZE,
							state == SpawnChunkProgress.POPULATED ? FULL_CHUNK : GENERATED_CHUNK);
				}
			}
		}
	}

	private static void drawBar(int left, int top, float progress) {
		Gui.drawRect(left, top, left + BAR_WIDTH, top + BAR_HEIGHT, BLACK);
		Gui.drawRect(left, top, left + Math.round(progress * BAR_WIDTH), top + BAR_HEIGHT, BAR_COLOR);
	}

	private static void drawMessage(String message, int width, int height) {
		int boxWidth = Minecraft.getMinecraft().fontRenderer.getStringWidth(message) + BOX_PADDING * 2;
		int boxHeight = 9 + BOX_PADDING * 2;
		int left = width / 2 - boxWidth / 2;
		int top = height / 2 - 4;
		Gui.drawRect(left, top, left + boxWidth, top + boxHeight, BOX_BORDER);
		Gui.drawRect(left + 1, top + 1, left + boxWidth - 1, top + boxHeight - 1, BLACK);
		drawText(message, left + BOX_PADDING, top + BOX_PADDING);
	}

	private static void drawCentered(String text, int width, int y) {
		drawText(text, width / 2 - Minecraft.getMinecraft().fontRenderer.getStringWidth(text) / 2, y);
	}

	private static void drawText(String text, int x, int y) {
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		font.drawStringWithShadow(text, x, y, WHITE);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	private enum Background {
		PANORAMA, NETHER_PORTAL, END_PORTAL
	}
}
