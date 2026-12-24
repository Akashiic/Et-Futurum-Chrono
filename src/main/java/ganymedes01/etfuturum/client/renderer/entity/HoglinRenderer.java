package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelHoglin;
import ganymedes01.etfuturum.entities.EntityHoglin;
import ganymedes01.etfuturum.entities.IHoglin;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

/**
 * For zoglins as well.
 */
public class HoglinRenderer<T extends EntityLiving & IHoglin> extends AnimatedMobRenderer<T> {

	private final ResourceLocation texture, babyTexture;

	/**
	 * @param name What its textures are called
	 */
	public HoglinRenderer(String name) {
		super(new ModelHoglin<>(false), new ModelHoglin<>(true), 0.7F);
		texture = getTexture(name + "_adult");
		babyTexture = getTexture(name + "_baby");
	}

	@Override
	protected boolean isShaking(T entity) {
		return entity instanceof EntityHoglin hoglin && hoglin.isConverting();
	}

	@Override
	protected ResourceLocation getMobTexture(T entity) {
		return entity.isChild() ? babyTexture : texture;
	}
}
