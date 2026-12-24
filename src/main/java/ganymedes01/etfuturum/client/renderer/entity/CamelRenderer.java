package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelCamel;
import ganymedes01.etfuturum.entities.EntityCamel;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class CamelRenderer extends AnimatedMobRenderer<EntityCamel> {

	private static final ResourceLocation TEXTURE = getTexture("camel");
	private static final ResourceLocation BABY_TEXTURE = getTexture("camel_baby");
	private static final ResourceLocation SADDLE_TEXTURE = getTexture("camel_saddle");

	public CamelRenderer() {
		super(ModelCamel.createAdult(), ModelCamel.createBaby(), 0.7F);
		setRenderPassModel(ModelCamel.createSaddle());
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		EntityCamel camel = (EntityCamel) entity;
		if (pass != 0 || camel.isChild() || camel.isInvisible() || !camel.isHorseSaddled()) {
			return -1;
		}
		bindTexture(getSaddleTexture());
		return 1;
	}

	protected ResourceLocation getSaddleTexture() {
		return SADDLE_TEXTURE;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityCamel camel) {
		return camel.isChild() ? BABY_TEXTURE : TEXTURE;
	}
}
