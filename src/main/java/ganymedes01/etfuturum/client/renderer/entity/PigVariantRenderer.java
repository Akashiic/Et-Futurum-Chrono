package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelTechnobladeCrown;
import ganymedes01.etfuturum.client.model.QuadrupedVariantModel;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.util.ResourceLocation;

public class PigVariantRenderer extends TechnobladeCrownRenderer {

	private final VariantModels variants;
	private final ModelTechnobladeCrown pigletCrown = new ModelTechnobladeCrown();

	public PigVariantRenderer() {
		QuadrupedVariantModel pig = QuadrupedVariantModel.createPig(false);
		variants = new VariantModels("pig", mainModel, pig, pig, QuadrupedVariantModel.createPig(true), QuadrupedVariantModel.createPiglet());
		pigletCrown.crown = new ModelRenderer(pigletCrown, 0, 0);
		pigletCrown.crown.addBox(-4, -6, -6, 8, 8, 8, 0.1F);
		pigletCrown.crown.setRotationPoint(0, 19, -2);
	}

	@Override
	public void doRender(EntityLiving pig, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = variants.getModel((EntityPig) pig);
		super.doRender(pig, x, y, z, yaw, partialTicks);
	}

	@Override
	protected ModelBase getCrown(EntityPig pig) {
		if (pig.isChild() && VariantModels.hasVariant(pig)) {
			pigletCrown.isChild = false;
			return pigletCrown;
		}
		return super.getCrown(pig);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity pig) {
		return VariantModels.hasVariant((EntityPig) pig) ? variants.getTexture((EntityPig) pig) : super.getEntityTexture(pig);
	}
}
