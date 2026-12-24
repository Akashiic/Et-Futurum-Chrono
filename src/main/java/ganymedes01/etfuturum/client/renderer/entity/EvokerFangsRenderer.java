package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelEvokerFangs;
import ganymedes01.etfuturum.entities.EntityEvokerFangs;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class EvokerFangsRenderer extends Render {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/evoker_fangs.png");

	private final ModelEvokerFangs model = new ModelEvokerFangs();

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
		if (((EntityEvokerFangs) entity).getBiteProgress(partialTicks) == 0) {
			return;
		}
		GL11.glPushMatrix();
		GL11.glDisable(GL11.GL_CULL_FACE);
		bindEntityTexture(entity);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glTranslated(x, y, z);
		GL11.glRotatef(90 - entity.rotationYaw, 0, 1, 0);
		GL11.glScalef(-1, -1, 1);
		GL11.glTranslatef(0, -1.501F, 0);
		model.render(entity, 0, 0, entity.ticksExisted + partialTicks, 0, 0, 0.0625F);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TEXTURE;
	}
}
