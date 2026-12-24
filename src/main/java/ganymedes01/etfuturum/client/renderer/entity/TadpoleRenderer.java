package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelTadpole;
import ganymedes01.etfuturum.entities.EntityTadpole;
import net.minecraft.util.ResourceLocation;

public class TadpoleRenderer extends AnimatedMobRenderer<EntityTadpole> {

	private static final ResourceLocation TEXTURE = getTexture("tadpole");

	public TadpoleRenderer() {
		// The shadows of babies are drawn at half their size
		super(new ModelTadpole(), 0.28F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityTadpole tadpole) {
		return TEXTURE;
	}
}
