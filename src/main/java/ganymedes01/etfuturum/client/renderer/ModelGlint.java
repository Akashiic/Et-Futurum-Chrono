package ganymedes01.etfuturum.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class ModelGlint {

	private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");

	private ModelGlint() {
	}

	/**
	 * Draws the model again, the way armor shines.
	 */
	public static void render(Runnable model) {
		if (ModernGlint.isEnabled()) {
			ModernGlint.MODEL.render(model);
			return;
		}
		float ticks = Minecraft.getMinecraft().thePlayer.ticksExisted + Minecraft.getMinecraft().timer.renderPartialTicks;
		Minecraft.getMinecraft().getTextureManager().bindTexture(GLINT);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glDepthFunc(GL11.GL_EQUAL);
		GL11.glDepthMask(false);
		GL11.glDisable(GL11.GL_LIGHTING);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);
		GL11.glColor4f(0.38F, 0.19F, 0.608F, 1);
		for (int layer = 0; layer < 2; layer++) {
			GL11.glMatrixMode(GL11.GL_TEXTURE);
			GL11.glLoadIdentity();
			GL11.glScalef(0.33333334F, 0.33333334F, 0.33333334F);
			GL11.glRotatef(30 - layer * 60, 0, 0, 1);
			GL11.glTranslatef(0, ticks * (0.001F + layer * 0.003F) * 20, 0);
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			model.run();
		}
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glLoadIdentity();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glColor4f(1, 1, 1, 1);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDepthMask(true);
		GL11.glDepthFunc(GL11.GL_LEQUAL);
		GL11.glDisable(GL11.GL_BLEND);
	}
}
