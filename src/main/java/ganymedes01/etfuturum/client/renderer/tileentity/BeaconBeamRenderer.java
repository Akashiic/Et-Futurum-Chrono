package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.renderer.item.SpyglassView;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * Draws the beams of beacons and of the blocks that have the same kind of beam.
 */
public final class BeaconBeamRenderer {

	public static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/beacon_beam.png");
	/** The highest part of a beam has no end that can be seen */
	public static final int ENDLESS = 2048;

	private static final double RADIUS = 0.2D;
	private static final double GLOW_RADIUS = 0.25D;
	/** A beam that is farther away than this is drawn wider, so it can still be seen */
	private static final double WIDER_DISTANCE = 96;
	private static final float GLOW_ALPHA = 32 / 255.0F;
	private static final float FULL_BRIGHTNESS = 240;
	/** Ticks until the beam looks the same again */
	private static final int PERIOD = 40;
	private static final double DEGREES_PER_TICK = 2.25D;

	private BeaconBeamRenderer() {
	}

	public static double getTime(World world, float partialTicks) {
		return world.getTotalWorldTime() % PERIOD + partialTicks;
	}

	/**
	 * Draws a part of the beam of a beacon. The texture has to be bound.
	 *
	 * @param x Of the block, from the camera
	 */
	public static void render(double x, double y, double z, double time, int start, int height, float[] color) {
		double scale = SpyglassView.isActive() ? 1 : Math.max(1, Math.sqrt((x + 0.5D) * (x + 0.5D) + (z + 0.5D) * (z + 0.5D)) / WIDER_DISTANCE);
		render(x, y, z, time, start, height, 1, color, RADIUS * scale, GLOW_RADIUS * scale);
	}

	/**
	 * @param textureScale How often the texture is repeated in each block
	 */
	public static void render(double x, double y, double z, double time, int start, int height, double textureScale, float[] color, double radius, double glowRadius) {
		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, FULL_BRIGHTNESS, FULL_BRIGHTNESS);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
		OpenGLHelper.disableLighting();
		OpenGLHelper.enableCull();
		OpenGLHelper.disableBlend();
		OpenGLHelper.disableAlpha();
		OpenGLHelper.depthMask(true);

		double scroll = -time * 0.2D - MathHelper.floor_double(-time * 0.1D);
		double bottomV = scroll - MathHelper.floor_double(scroll) - 1;
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setColorRGBA_F(color[0], color[1], color[2], 1);
		double angle = Math.toRadians(45 - time * DEGREES_PER_TICK);
		addSides(x + 0.5D, y + start, z + 0.5D, height, radius, angle, bottomV, bottomV + height * textureScale * (0.5D / radius));
		tessellator.draw();

		OpenGLHelper.enableBlend();
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
		OpenGLHelper.depthMask(false);
		tessellator.startDrawingQuads();
		tessellator.setColorRGBA_F(color[0], color[1], color[2], GLOW_ALPHA);
		addSides(x + 0.5D, y + start, z + 0.5D, height, glowRadius * Math.sqrt(2), Math.PI / 4, bottomV, bottomV + height * textureScale);
		tessellator.draw();

		OpenGLHelper.depthMask(true);
		OpenGLHelper.disableBlend();
		OpenGLHelper.enableAlpha();
		OpenGLHelper.enableLighting();
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
	}

	/**
	 * @param radius From the middle to the edges
	 * @param angle  Of the first edge
	 */
	private static void addSides(double x, double y, double z, int height, double radius, double angle, double bottomV, double topV) {
		Tessellator tessellator = Tessellator.instance;
		for (int side = 0; side < 4; side++) {
			double startAngle = angle + side * Math.PI / 2;
			double endAngle = startAngle + Math.PI / 2;
			double startX = x + Math.cos(startAngle) * radius;
			double startZ = z + Math.sin(startAngle) * radius;
			double endX = x + Math.cos(endAngle) * radius;
			double endZ = z + Math.sin(endAngle) * radius;
			tessellator.addVertexWithUV(startX, y + height, startZ, 1, topV);
			tessellator.addVertexWithUV(startX, y, startZ, 1, bottomV);
			tessellator.addVertexWithUV(endX, y, endZ, 0, bottomV);
			tessellator.addVertexWithUV(endX, y + height, endZ, 0, topV);
		}
	}
}
