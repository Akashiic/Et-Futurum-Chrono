package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelTrident;
import ganymedes01.etfuturum.entities.EntityThrownTrident;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class TridentRenderer extends Render {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/trident.png");
	private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
	private static final ModelTrident MODEL = new ModelTrident();

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks - 90, 0, 1, 0);
		GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks + 90, 0, 0, 1);
		renderModel(((EntityThrownTrident) entity).isEnchanted());
		GL11.glPopMatrix();
	}

	/**
	 * Draws one that points downwards, for the entity and for hands.
	 */
	public static void renderModel(boolean enchanted) {
		boolean rescale = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		GL11.glColor4f(1, 1, 1, 1);
		MODEL.render();
		if (enchanted) {
			renderGlint();
		}
		if (!rescale) {
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		}
	}

	/**
	 * The way armor shines.
	 */
	private static void renderGlint() {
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
			MODEL.render();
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

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TEXTURE;
	}
}
