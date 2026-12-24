package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.entities.EntityDisplay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.nio.FloatBuffer;

/**
 * Puts the content of a display entity where it belongs. Blocks and items of other mods can fail if they have data that they never have otherwise, so
 * an error only makes the entity invisible.
 */
public abstract class DisplayRenderer<T extends EntityDisplay> extends Render {

	private static final float MAX_SHADOW_RADIUS = 8;
	private static final int MIRRORED_VIEW = 2;
	private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

	private static boolean hasLoggedError;

	/**
	 * @param progress How far the interpolation is
	 */
	protected abstract void renderContent(T display, float progress, float partialTicks);

	@Override
	@SuppressWarnings("unchecked")
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
		T display = (T) entity;
		display.receiveData();
		float progress = display.getProgress(partialTicks);
		shadowSize = Math.min(display.getShadowRadius(progress), MAX_SHADOW_RADIUS);
		shadowOpaque = display.getShadowStrength(progress);
		if (display.isBroken()) {
			return;
		}

		GL11.glPushMatrix();
		int depth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH);
		GL11.glTranslated(x, y, z);
		turn(display, partialTicks);
		display.getTransformation(progress).toMatrix(MATRIX);
		GL11.glMultMatrix(MATRIX);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL11.GL_NORMALIZE);
		try {
			renderContent(display, progress, partialTicks);
		} catch (Exception | StackOverflowError e) {
			display.setBroken();
			recover(depth);
			if (!hasLoggedError) {
				hasLoggedError = true;
				Logger.error("Can't draw " + display + ": " + e);
			}
		}
		GL11.glDisable(GL11.GL_NORMALIZE);
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glPopMatrix();
	}

	/**
	 * Undoes what is left over from an error in the middle of drawing.
	 *
	 * @param depth How many matrices there have to be
	 */
	static void recover(int depth) {
		try {
			Tessellator.instance.draw();
		} catch (IllegalStateException e) {
			//It was not drawing, as it should be
		}
		Tessellator.instance.setTranslation(0, 0, 0);
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		while (GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH) > depth) {
			GL11.glPopMatrix();
		}
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glDepthFunc(GL11.GL_LEQUAL);
		GL11.glDepthMask(true);
		GL11.glColorMask(true, true, true, true);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
		GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
		GL11.glColor4f(1, 1, 1, 1);
		enableLighting();
	}

	/**
	 * RenderHelper would also set the positions of the lights again, which turn with the display.
	 */
	static void enableLighting() {
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_LIGHT0);
		GL11.glEnable(GL11.GL_LIGHT1);
		GL11.glEnable(GL11.GL_COLOR_MATERIAL);
	}

	private void turn(T display, float partialTicks) {
		float yaw = display.prevRotationYaw + MathHelper.wrapAngleTo180_float(display.rotationYaw - display.prevRotationYaw) * partialTicks;
		float pitch = display.prevRotationPitch + (display.rotationPitch - display.prevRotationPitch) * partialTicks;
		EntityDisplay.Billboard billboard = display.getBillboard();
		if (billboard == EntityDisplay.Billboard.VERTICAL || billboard == EntityDisplay.Billboard.CENTER) {
			yaw = renderManager.playerViewY - 180;
		}
		if (billboard == EntityDisplay.Billboard.HORIZONTAL || billboard == EntityDisplay.Billboard.CENTER) {
			pitch = Minecraft.getMinecraft().gameSettings.thirdPersonView == MIRRORED_VIEW ? renderManager.playerViewX : -renderManager.playerViewX;
		}
		GL11.glRotatef(-yaw, 0, 1, 0);
		GL11.glRotatef(pitch, 1, 0, 0);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TextureMap.locationBlocksTexture;
	}
}
