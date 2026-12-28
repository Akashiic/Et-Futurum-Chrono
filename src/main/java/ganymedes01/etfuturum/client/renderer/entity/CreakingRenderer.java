package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelCreaking;
import ganymedes01.etfuturum.entities.EntityCreaking;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class CreakingRenderer extends AnimatedMobRenderer<EntityCreaking> {

	private static final int EYES_PASS = 0;
	private static final ResourceLocation TEXTURE = getTexture("creaking");
	private static final ResourceLocation EYES_TEXTURE = getTexture("creaking_eyes");

	public CreakingRenderer() {
		super(new ModelCreaking(false), 0.6F);
		setRenderPassModel(new ModelCreaking(true));
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		boolean hasEyes = ((EntityCreaking) entity).hasGlowingEyes();
		if (hasEyes && pass == EYES_PASS + 1) {
			GlowingEyes.end(entity, partialTicks);
		}
		if (!hasEyes || pass != EYES_PASS) {
			return -1;
		}
		bindTexture(EYES_TEXTURE);
		GlowingEyes.begin();
		return 1;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityCreaking creaking) {
		return TEXTURE;
	}
}
