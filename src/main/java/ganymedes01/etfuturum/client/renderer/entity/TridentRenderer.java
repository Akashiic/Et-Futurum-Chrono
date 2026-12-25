package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelTrident;
import ganymedes01.etfuturum.client.renderer.ModelGlint;
import ganymedes01.etfuturum.entities.EntityThrownTrident;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class TridentRenderer extends Render {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/trident.png");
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
			ModelGlint.render(MODEL::render);
		}
		if (!rescale) {
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		}
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TEXTURE;
	}
}
