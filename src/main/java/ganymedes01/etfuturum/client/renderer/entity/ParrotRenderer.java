package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelParrot;
import ganymedes01.etfuturum.entities.EntityParrot;
import net.minecraft.util.ResourceLocation;

import java.util.EnumMap;
import java.util.Map;

public class ParrotRenderer extends AnimatedMobRenderer<EntityParrot> {

	private static final Map<EntityParrot.Variant, ResourceLocation> TEXTURES = new EnumMap<>(EntityParrot.Variant.class);

	static {
		for (EntityParrot.Variant variant : EntityParrot.Variant.VALUES) {
			TEXTURES.put(variant, getTexture("parrot_" + variant.getName()));
		}
	}

	public ParrotRenderer() {
		super(new ModelParrot(), 0.3F);
	}

	public static ResourceLocation getTexture(EntityParrot.Variant variant) {
		return TEXTURES.get(variant);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityParrot parrot) {
		return getTexture(parrot.getVariant());
	}
}
