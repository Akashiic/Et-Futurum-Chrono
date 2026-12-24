package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.entities.EntityCamel;
import net.minecraft.util.ResourceLocation;

public class CamelHuskRenderer extends CamelRenderer {

	private static final ResourceLocation TEXTURE = getTexture("camel_husk");
	private static final ResourceLocation SADDLE_TEXTURE = getTexture("camel_husk_saddle");

	@Override
	protected ResourceLocation getSaddleTexture() {
		return SADDLE_TEXTURE;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityCamel camel) {
		return TEXTURE;
	}
}
