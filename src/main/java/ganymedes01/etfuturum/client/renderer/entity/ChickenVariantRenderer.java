package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ChickenVariantModel;
import net.minecraft.client.model.ModelChicken;
import net.minecraft.client.renderer.entity.RenderChicken;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.util.ResourceLocation;

public class ChickenVariantRenderer extends RenderChicken {

	private final VariantModels variants;

	public ChickenVariantRenderer() {
		super(new ModelChicken(), 0.3F);
		ChickenVariantModel chicken = ChickenVariantModel.createChicken(false);
		variants = new VariantModels("chicken", mainModel, chicken, chicken, ChickenVariantModel.createChicken(true), ChickenVariantModel.createChick());
	}

	@Override
	public void doRender(EntityLiving chicken, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = variants.getModel((EntityChicken) chicken);
		super.doRender(chicken, x, y, z, yaw, partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityChicken chicken) {
		return VariantModels.hasVariant(chicken) ? variants.getTexture(chicken) : super.getEntityTexture(chicken);
	}
}
