package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelGoat;
import ganymedes01.etfuturum.entities.EntityGoat;
import net.minecraft.util.ResourceLocation;

public class GoatRenderer extends AnimatedMobRenderer<EntityGoat> {

	private static final ResourceLocation TEXTURE = getTexture("goat_adult");
	private static final ResourceLocation BABY_TEXTURE = getTexture("goat_baby");

	public GoatRenderer() {
		super(ModelGoat.createAdult(), ModelGoat.createBaby(), 0.7F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityGoat goat) {
		return goat.isChild() ? BABY_TEXTURE : TEXTURE;
	}
}
