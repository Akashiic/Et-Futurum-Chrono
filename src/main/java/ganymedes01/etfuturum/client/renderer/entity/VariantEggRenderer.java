package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.EntityVariantEgg;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class VariantEggRenderer extends Render {

	private final RenderSnowball brown = new RenderSnowball(ModItems.BROWN_EGG.get());
	private final RenderSnowball blue = new RenderSnowball(ModItems.BLUE_EGG.get());

	@Override
	public void setRenderManager(RenderManager manager) {
		super.setRenderManager(manager);
		brown.setRenderManager(manager);
		blue.setRenderManager(manager);
	}

	@Override
	public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
		(((EntityVariantEgg) entity).isCold() ? blue : brown).doRender(entity, x, y, z, yaw, partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TextureMap.locationItemsTexture;
	}
}
