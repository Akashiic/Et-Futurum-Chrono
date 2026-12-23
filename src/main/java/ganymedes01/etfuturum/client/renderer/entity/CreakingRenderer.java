package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.ModelCreaking;
import ganymedes01.etfuturum.entities.EntityCreaking;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class CreakingRenderer extends AnimatedMobRenderer<EntityCreaking> {

	private static final ResourceLocation TEXTURE = getTexture("creaking");
	private static final ResourceLocation EYES_TEXTURE = getTexture("creaking_eyes");

	public CreakingRenderer() {
		super(new ModelCreaking(false), 0.6F);
		setRenderPassModel(new ModelCreaking(true));
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		if (pass != 0 || !((EntityCreaking) entity).hasGlowingEyes()) {
			return -1;
		}
		bindTexture(EYES_TEXTURE);
		OpenGLHelper.enableBlend();
		GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
		GL11.glDepthMask(!entity.isInvisible());
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 0xF0, 0);
		GL11.glColor4f(1, 1, 1, 1);
		return 1;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityCreaking creaking) {
		return TEXTURE;
	}
}
