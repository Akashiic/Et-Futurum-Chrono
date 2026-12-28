package ganymedes01.etfuturum.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

/**
 * The moving stars of the portals of the End. They are flat on the screen, whatever the shape they are seen through is.
 */
public final class EndPortalEffect {

	public static final int PORTAL_LAYERS = 15;
	public static final int GATEWAY_LAYERS = 16;

	private static final ResourceLocation SKY = new ResourceLocation("textures/environment/end_sky.png");
	private static final ResourceLocation STARS = new ResourceLocation("textures/entity/end_portal.png");

	/** The first color is for the sky and also for the first layer of stars. */
	private static final float[][] COLORS = {
			{0.022087F, 0.098399F, 0.110818F}, {0.011892F, 0.095924F, 0.089485F}, {0.027636F, 0.101689F, 0.100326F}, {0.046564F, 0.109883F, 0.114838F},
			{0.064901F, 0.117696F, 0.097189F}, {0.063761F, 0.086895F, 0.123646F}, {0.084817F, 0.111994F, 0.166380F}, {0.097489F, 0.154120F, 0.091064F},
			{0.106152F, 0.131144F, 0.195191F}, {0.097721F, 0.110188F, 0.187229F}, {0.133516F, 0.138278F, 0.148582F}, {0.070006F, 0.243332F, 0.235792F},
			{0.196766F, 0.142899F, 0.214696F}, {0.047281F, 0.315338F, 0.321970F}, {0.204675F, 0.390010F, 0.302066F}, {0.080955F, 0.314821F, 0.661491F}
	};
	private static final long TICKS_PER_DAY = 24000L;
	private static final float MILLISECONDS_PER_TICK = 50F;

	private static final FloatBuffer MODEL_VIEW = GLAllocation.createDirectFloatBuffer(16);
	private static final FloatBuffer PROJECTION = GLAllocation.createDirectFloatBuffer(16);
	private static final FloatBuffer PLANE = GLAllocation.createDirectFloatBuffer(4);
	private static final FloatBuffer BLACK = GLAllocation.createDirectFloatBuffer(4);

	private EndPortalEffect() {
	}

	/**
	 * Draws a shape of the world with it.
	 *
	 * @param shape Adds the vertices of its quads to the tessellator, with no texture position or color
	 */
	public static void draw(int layers, float time, Runnable shape) {
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_FOG_BIT | GL11.GL_CURRENT_BIT);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
		GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MODEL_VIEW);
		GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, PROJECTION);
		//The plane of the eye is given in the position of the shape, so the texture follows the matrices that are put on it below
		setTexturePlane(GL11.GL_S, 1F, 0F, 0F);
		setTexturePlane(GL11.GL_T, 0F, 1F, 0F);
		setTexturePlane(GL11.GL_R, 0F, 0F, 1F);
		GL11.glEnable(GL11.GL_TEXTURE_GEN_S);
		GL11.glEnable(GL11.GL_TEXTURE_GEN_T);
		GL11.glEnable(GL11.GL_TEXTURE_GEN_R);
		for (int layer = 0; layer <= layers; layer++) {
			startLayer(layer, time);
			if (layer == 1) {
				//The fog is already in the first layer, so it only has to hide the others
				BLACK.clear();
				BLACK.put(0F).put(0F).put(0F).put(1F).flip();
				GL11.glFog(GL11.GL_FOG_COLOR, BLACK);
			}
			GL11.glTranslatef(0.5F, 0.5F, 0F);
			GL11.glScalef(0.5F, 0.5F, 1F);
			GL11.glMultMatrix(PROJECTION);
			GL11.glMultMatrix(MODEL_VIEW);
			Tessellator.instance.startDrawingQuads();
			shape.run();
			Tessellator.instance.draw();
			stopLayer();
		}
		GL11.glDisable(GL11.GL_TEXTURE_GEN_S);
		GL11.glDisable(GL11.GL_TEXTURE_GEN_T);
		GL11.glDisable(GL11.GL_TEXTURE_GEN_R);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
		GL11.glPopAttrib();
	}

	/**
	 * Covers a screen with it.
	 */
	public static void drawScreen(int width, int height) {
		float time = Minecraft.getSystemTime() % (long) (TICKS_PER_DAY * MILLISECONDS_PER_TICK) / MILLISECONDS_PER_TICK / TICKS_PER_DAY;
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_FOG);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		for (int layer = 0; layer <= PORTAL_LAYERS; layer++) {
			startLayer(layer, time);
			Tessellator tessellator = Tessellator.instance;
			tessellator.startDrawingQuads();
			tessellator.addVertexWithUV(0D, height, 0D, 0D, 0D);
			tessellator.addVertexWithUV(width, height, 0D, 1D, 0D);
			tessellator.addVertexWithUV(width, 0D, 0D, 1D, 1D);
			tessellator.addVertexWithUV(0D, 0D, 0D, 0D, 1D);
			tessellator.draw();
			stopLayer();
		}
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	public static float getTime(World world, float partialTicks) {
		return world == null ? 0F : (world.getTotalWorldTime() % TICKS_PER_DAY + partialTicks) / TICKS_PER_DAY;
	}

	/**
	 * Leaves the matrix of the texture ready for positions from 0 to 1 on the screen, from the bottom left corner.
	 */
	private static void startLayer(int layer, float time) {
		if (layer == 0) {
			Minecraft.getMinecraft().getTextureManager().bindTexture(SKY);
			GL11.glDisable(GL11.GL_BLEND);
		} else if (layer == 1) {
			Minecraft.getMinecraft().getTextureManager().bindTexture(STARS);
			GL11.glEnable(GL11.GL_BLEND);
			OpenGlHelper.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE);
		}
		float[] color = COLORS[Math.max(layer - 1, 0)];
		GL11.glColor4f(color[0], color[1], color[2], 1F);
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		if (layer > 0) {
			GL11.glTranslatef(0.25F, 0.25F, 0F);
			GL11.glScalef(0.5F, 0.5F, 1F);
			GL11.glTranslatef(17F / layer, (2F + layer / 1.5F) * time * 1.5F, 0F);
			GL11.glRotatef((layer * layer * 4321F + layer * 9F) * 2F, 0F, 0F, 1F);
			float scale = (4.5F - layer / 4F) * 2F;
			GL11.glScalef(scale, scale, 1F);
		}
	}

	private static void stopLayer() {
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
	}

	private static void setTexturePlane(int coordinate, float x, float y, float z) {
		PLANE.clear();
		PLANE.put(x).put(y).put(z).put(0F).flip();
		GL11.glTexGeni(coordinate, GL11.GL_TEXTURE_GEN_MODE, GL11.GL_EYE_LINEAR);
		GL11.glTexGen(coordinate, GL11.GL_EYE_PLANE, PLANE);
	}
}
