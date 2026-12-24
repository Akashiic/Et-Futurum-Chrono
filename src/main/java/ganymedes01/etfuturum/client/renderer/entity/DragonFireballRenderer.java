package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL12;

public class DragonFireballRenderer extends Render {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/dragon_fireball.png");
	private static final float SIZE = 2;

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
		OpenGLHelper.pushMatrix();
		bindEntityTexture(entity);
		OpenGLHelper.translate(x, y, z);
		OpenGLHelper.enableRescaleNormal();
		OpenGLHelper.scale(SIZE, SIZE, SIZE);
		OpenGLHelper.rotate(180 - renderManager.playerViewY, 0, 1, 0);
		OpenGLHelper.rotate(-renderManager.playerViewX, 1, 0, 0);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setNormal(0, 1, 0);
		tessellator.addVertexWithUV(-0.5D, -0.25D, 0, 0, 1);
		tessellator.addVertexWithUV(0.5D, -0.25D, 0, 1, 1);
		tessellator.addVertexWithUV(0.5D, 0.75D, 0, 1, 0);
		tessellator.addVertexWithUV(-0.5D, 0.75D, 0, 0, 0);
		tessellator.draw();
		OpenGLHelper.disableRescaleNormal();
		OpenGLHelper.popMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TEXTURE;
	}
}
