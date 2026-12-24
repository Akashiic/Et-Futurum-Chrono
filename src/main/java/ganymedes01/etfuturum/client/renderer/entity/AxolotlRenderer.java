package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelAxolotl;
import ganymedes01.etfuturum.client.model.ModelBabyAxolotl;
import ganymedes01.etfuturum.entities.EntityAxolotl;
import net.minecraft.util.ResourceLocation;

import java.util.Locale;

public class AxolotlRenderer extends AnimatedMobRenderer<EntityAxolotl> {

	private static final ResourceLocation[] TEXTURES = createTextures("");
	private static final ResourceLocation[] BABY_TEXTURES = createTextures("_baby");

	public AxolotlRenderer() {
		super(new ModelAxolotl(), new ModelBabyAxolotl(), 0.5F);
	}

	private static ResourceLocation[] createTextures(String suffix) {
		EntityAxolotl.Variant[] variants = EntityAxolotl.Variant.values();
		ResourceLocation[] textures = new ResourceLocation[variants.length];
		for (EntityAxolotl.Variant variant : variants) {
			textures[variant.ordinal()] = getTexture("axolotl_" + variant.name().toLowerCase(Locale.ENGLISH) + suffix);
		}
		return textures;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityAxolotl axolotl) {
		return (axolotl.isChild() ? BABY_TEXTURES : TEXTURES)[axolotl.getVariant().ordinal()];
	}
}
