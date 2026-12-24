package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelSniffer;
import ganymedes01.etfuturum.entities.EntitySniffer;
import net.minecraft.util.ResourceLocation;

public class SnifferRenderer extends AnimatedMobRenderer<EntitySniffer> {

	private static final ResourceLocation TEXTURE = getTexture("sniffer_adult");
	private static final ResourceLocation BABY_TEXTURE = getTexture("sniffer_baby");

	public SnifferRenderer() {
		super(ModelSniffer.createAdult(), ModelSniffer.createBaby(), 1.1F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntitySniffer sniffer) {
		return sniffer.isChild() ? BABY_TEXTURE : TEXTURE;
	}
}
