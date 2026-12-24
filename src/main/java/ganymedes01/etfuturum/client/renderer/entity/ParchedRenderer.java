package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelParched;
import net.minecraft.client.renderer.entity.RenderSkeleton;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class ParchedRenderer extends RenderSkeleton {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/parched.png");

	public ParchedRenderer() {
		mainModel = modelBipedMain = new ModelParched();
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TEXTURE;
	}
}
