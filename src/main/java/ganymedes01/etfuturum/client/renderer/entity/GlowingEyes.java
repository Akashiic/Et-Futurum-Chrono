package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

/**
 * For eyes drawn over a mob, which are always as bright as their texture, no matter where they look or how dark their place is.
 */
public final class GlowingEyes {

	private static final int FULL_LIGHT = 0xF0;

	private GlowingEyes() {
	}

	public static void begin() {
		OpenGLHelper.enableBlend();
		OpenGLHelper.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDepthMask(false);
		GL11.glDisable(GL11.GL_LIGHTING);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, FULL_LIGHT, FULL_LIGHT);
		GL11.glColor4f(1, 1, 1, 1);
	}

	public static void end(EntityLivingBase entity, float partialTicks) {
		int light = entity.isBurning() ? 0xF000F0 : entity.getBrightnessForRender(partialTicks);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 0xFFFF, light >> 16);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDepthMask(true);
	}
}
