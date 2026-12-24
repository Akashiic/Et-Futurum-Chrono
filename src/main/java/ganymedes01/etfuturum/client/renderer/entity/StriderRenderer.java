package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelStrider;
import ganymedes01.etfuturum.entities.EntityStrider;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class StriderRenderer extends AnimatedMobRenderer<EntityStrider> {

	private static final ResourceLocation TEXTURE = getTexture("strider_adult");
	private static final ResourceLocation COLD_TEXTURE = getTexture("strider_cold");
	private static final ResourceLocation BABY_TEXTURE = getTexture("strider_baby");
	private static final ResourceLocation COLD_BABY_TEXTURE = getTexture("strider_cold_baby");
	private static final ResourceLocation SADDLE_TEXTURE = getTexture("strider_saddle");

	public StriderRenderer() {
		super(new ModelStrider(false), new ModelStrider(true), 0.5F);
		setRenderPassModel(new ModelStrider(false));
	}

	@Override
	protected boolean isShaking(EntityStrider strider) {
		return strider.isCold();
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		if (pass != 0 || entity.isChild() || !((EntityStrider) entity).isSaddled()) {
			return -1;
		}
		bindTexture(SADDLE_TEXTURE);
		return 1;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityStrider strider) {
		if (strider.isChild()) {
			return strider.isCold() ? COLD_BABY_TEXTURE : BABY_TEXTURE;
		}
		return strider.isCold() ? COLD_TEXTURE : TEXTURE;
	}
}
