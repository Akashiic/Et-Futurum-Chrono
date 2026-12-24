package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelPolarBear;
import ganymedes01.etfuturum.entities.EntityPolarBear;
import net.minecraft.util.ResourceLocation;

public class PolarBearRenderer extends AnimatedMobRenderer<EntityPolarBear> {

	private static final ResourceLocation TEXTURE = getTexture("polar_bear_adult");
	private static final ResourceLocation BABY_TEXTURE = getTexture("polar_bear_baby");

	public PolarBearRenderer() {
		super(ModelPolarBear.createAdult(), ModelPolarBear.createBaby(), 0.9F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityPolarBear bear) {
		return bear.isChild() ? BABY_TEXTURE : TEXTURE;
	}
}
