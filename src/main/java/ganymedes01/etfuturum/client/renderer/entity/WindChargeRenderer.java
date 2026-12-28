package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.ModelWindCharge;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class WindChargeRenderer extends Render {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/wind_charge.png");
	private static final float SCROLL_SPEED = 0.03F;

	private final ModelWindCharge model = new ModelWindCharge();

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
		float age = entity.ticksExisted + partialTicks;
		OpenGLHelper.pushMatrix();
		OpenGLHelper.translate(x, y, z);
		bindEntityTexture(entity);
		beginWind(age * SCROLL_SPEED);
		model.render(age);
		endWind();
		OpenGLHelper.popMatrix();
	}

	/**
	 * For translucent wind whose texture moves sideways. Its parts are always as bright as their place, no matter where they point to.
	 */
	public static void beginWind(float scroll) {
		OpenGLHelper.matrixMode(GL11.GL_TEXTURE);
		OpenGLHelper.loadIdentity();
		OpenGLHelper.translate(scroll % 1, 0, 0);
		OpenGLHelper.matrixMode(GL11.GL_MODELVIEW);
		OpenGLHelper.enableBlend();
		OpenGLHelper.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		OpenGLHelper.disableCull();
		OpenGLHelper.disableLighting();
		//The parts would hide each other, because they are not drawn from back to front
		GL11.glDepthMask(false);
		OpenGLHelper.colour(1, 1, 1);
	}

	public static void endWind() {
		GL11.glDepthMask(true);
		OpenGLHelper.enableLighting();
		OpenGLHelper.enableCull();
		OpenGLHelper.disableBlend();
		OpenGLHelper.matrixMode(GL11.GL_TEXTURE);
		OpenGLHelper.loadIdentity();
		OpenGLHelper.matrixMode(GL11.GL_MODELVIEW);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TEXTURE;
	}
}
