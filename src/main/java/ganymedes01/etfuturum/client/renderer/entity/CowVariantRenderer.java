package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.QuadrupedVariantModel;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.renderer.entity.RenderCow;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.util.ResourceLocation;

public class CowVariantRenderer extends RenderCow {

	private final VariantModels variants = new VariantModels("cow", mainModel, QuadrupedVariantModel.createCow(), QuadrupedVariantModel.createWarmCow(), QuadrupedVariantModel.createColdCow(), QuadrupedVariantModel.createCalf());

	public CowVariantRenderer() {
		super(new ModelCow(), 0.7F);
	}

	@Override
	public void doRender(EntityLiving cow, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = variants.getModel((EntityCow) cow);
		super.doRender(cow, x, y, z, yaw, partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityCow cow) {
		return VariantModels.hasVariant(cow) ? variants.getTexture(cow) : super.getEntityTexture(cow);
	}
}
