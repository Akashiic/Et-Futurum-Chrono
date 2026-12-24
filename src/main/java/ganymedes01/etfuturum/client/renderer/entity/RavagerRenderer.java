package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelRavager;
import ganymedes01.etfuturum.entities.EntityRavager;
import net.minecraft.util.ResourceLocation;

public class RavagerRenderer extends AnimatedMobRenderer<EntityRavager> {

	private static final ResourceLocation TEXTURE = getTexture("ravager");

	public RavagerRenderer() {
		super(new ModelRavager(), 1.1F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityRavager entity) {
		return TEXTURE;
	}
}
