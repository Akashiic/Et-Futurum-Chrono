package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelCod;
import ganymedes01.etfuturum.entities.EntityCod;
import net.minecraft.util.ResourceLocation;

public class CodRenderer extends FishRenderer<EntityCod> {

	private static final ResourceLocation TEXTURE = getTexture("cod");

	public CodRenderer() {
		super(new ModelCod(), 0.3F, 0.1F, -0.1F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityCod cod) {
		return TEXTURE;
	}
}
