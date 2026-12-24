package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.ModelBreeze;
import ganymedes01.etfuturum.entities.EntityBreeze;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class BreezeRenderer extends AnimatedMobRenderer<EntityBreeze> {

	private static final ResourceLocation TEXTURE = getTexture("breeze");
	private static final ResourceLocation EYES_TEXTURE = getTexture("breeze_eyes");
	private static final ResourceLocation WIND_TEXTURE = getTexture("breeze_wind");
	private static final float SCROLL_SPEED = 0.02F;
	private static final int EYES = 0;
	private static final int WIND = 1;

	private final ModelBreeze eyes = new ModelBreeze(ModelBreeze.Layer.EYES);
	private final ModelBreeze wind = new ModelBreeze(ModelBreeze.Layer.WIND);

	public BreezeRenderer() {
		super(new ModelBreeze(ModelBreeze.Layer.BODY), 0.5F);
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		if (entity.isInvisible()) {
			return -1;
		}
		int light = entity.getBrightnessForRender(partialTicks);
		switch (pass) {
			case EYES:
				bindTexture(EYES_TEXTURE);
				setRenderPassModel(eyes);
				OpenGLHelper.enableBlend();
				OpenGLHelper.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
				OpenGLHelper.disableLighting();
				OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 0xF0, 0xF0);
				OpenGLHelper.colour(1, 1, 1);
				return 1;
			case WIND:
				OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 0xFFFF, light >> 16);
				bindTexture(WIND_TEXTURE);
				setRenderPassModel(wind);
				WindChargeRenderer.beginWind((entity.ticksExisted + partialTicks) * SCROLL_SPEED);
				return 1;
			case WIND + 1:
				WindChargeRenderer.endWind();
				return -1;
			default:
				return -1;
		}
	}

	@Override
	protected ResourceLocation getMobTexture(EntityBreeze breeze) {
		return TEXTURE;
	}
}
