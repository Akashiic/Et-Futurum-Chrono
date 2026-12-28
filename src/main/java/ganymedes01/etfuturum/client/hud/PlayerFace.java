package ganymedes01.etfuturum.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

/**
 * The front of the head of a player, with their hat.
 */
final class PlayerFace {

	private static final int SIZE = 8;
	private static final double SKIN_SIZE = 64;
	private static final int FACE = 8;
	private static final int HAT = 40;

	/** The server only sends the skins of the players that are near, so they are kept */
	private static final Map<String, ResourceLocation> SKINS = new HashMap<>();

	private PlayerFace() {
	}

	private static ResourceLocation getSkin(String name) {
		EntityPlayer player = Minecraft.getMinecraft().theWorld.getPlayerEntityByName(name);
		if (player instanceof AbstractClientPlayer) {
			SKINS.put(name, ((AbstractClientPlayer) player).getLocationSkin());
		}
		return SKINS.getOrDefault(name, AbstractClientPlayer.locationStevePng);
	}

	static void draw(String name, int x, int y) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(getSkin(name));
		//Some mods have skins with all layers, which are twice as high
		int width = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
		int height = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
		double skinHeight = width <= 0 ? SKIN_SIZE / 2 : SKIN_SIZE * height / width;
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		addPart(tessellator, x, y, FACE, skinHeight);
		addPart(tessellator, x, y, HAT, skinHeight);
		tessellator.draw();
	}

	private static void addPart(Tessellator tessellator, int x, int y, int u, double skinHeight) {
		double left = u / SKIN_SIZE;
		double right = (u + SIZE) / SKIN_SIZE;
		double top = SIZE / skinHeight;
		double bottom = 2 * SIZE / skinHeight;
		tessellator.addVertexWithUV(x, y + SIZE, 0, left, bottom);
		tessellator.addVertexWithUV(x + SIZE, y + SIZE, 0, right, bottom);
		tessellator.addVertexWithUV(x + SIZE, y, 0, right, top);
		tessellator.addVertexWithUV(x, y, 0, left, top);
	}
}
