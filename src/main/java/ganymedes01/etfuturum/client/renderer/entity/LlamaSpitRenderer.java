package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelLlamaSpit;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class LlamaSpitRenderer extends Render {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/llama_spit.png");
	private static final float SCALE = 0.0625F;

	private final ModelLlamaSpit model = new ModelLlamaSpit();

	@Override
	public void doRender(Entity spit, double x, double y, double z, float yaw, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x, y + 0.15D, z);
		GL11.glRotatef(spit.prevRotationYaw + (spit.rotationYaw - spit.prevRotationYaw) * partialTicks - 90, 0, 1, 0);
		GL11.glRotatef(spit.prevRotationPitch + (spit.rotationPitch - spit.prevRotationPitch) * partialTicks, 0, 0, 1);
		bindEntityTexture(spit);
		model.render(spit, 0, 0, 0, 0, 0, SCALE);
		GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity spit) {
		return TEXTURE;
	}
}
