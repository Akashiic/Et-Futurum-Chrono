package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelFrog;
import ganymedes01.etfuturum.entities.EntityFrog;
import net.minecraft.util.ResourceLocation;

public class FrogRenderer extends AnimatedMobRenderer<EntityFrog> {

	private static final ResourceLocation TEMPERATE = getTexture("frog_temperate");
	private static final ResourceLocation WARM = getTexture("frog_warm");
	private static final ResourceLocation COLD = getTexture("frog_cold");

	public FrogRenderer() {
		super(new ModelFrog(), 0.3F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityFrog frog) {
		return switch (frog.getVariant()) {
			case TEMPERATE -> TEMPERATE;
			case WARM -> WARM;
			case COLD -> COLD;
		};
	}
}
