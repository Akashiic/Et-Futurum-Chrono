package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelZombie;

/**
 * Zombie villagers of newer versions, and their armor.
 */
public class ModelModernZombieVillager extends ModelVillagerZombie {

	private static final float HAT_SIZE = 0.5F;
	private static final float ROBE_COVER = 0.1F;

	public ModelModernZombieVillager() {
		super(0);
		bipedHead.addChild(ModelModernVillager.createHat(this, HAT_SIZE));

		bipedBody = ModelModernVillager.part(this, 16, 20);
		bipedBody.addBox(-4, 0, -3, 8, 12, 6, 0);
		bipedBody.setTextureOffset(0, 38).addBox(-4, 0, -3, 8, 20, 6, 0.05F);

		bipedRightArm = ModelModernVillager.part(this, 44, 22);
		bipedRightArm.addBox(-3, -2, -2, 4, 12, 4, 0);
		bipedRightArm.setRotationPoint(-5, 2, 0);
		bipedLeftArm = ModelModernVillager.part(this, 44, 22);
		bipedLeftArm.mirror = true;
		bipedLeftArm.addBox(-1, -2, -2, 4, 12, 4, 0);
		bipedLeftArm.setRotationPoint(5, 2, 0);

		bipedRightLeg = ModelModernVillager.part(this, 0, 22);
		bipedRightLeg.addBox(-2, 0, -2, 4, 12, 4, 0);
		bipedRightLeg.setRotationPoint(-2, 12, 0);
		bipedLeftLeg = ModelModernVillager.part(this, 0, 22);
		bipedLeftLeg.mirror = true;
		bipedLeftLeg.addBox(-2, 0, -2, 4, 12, 4, 0);
		bipedLeftLeg.setRotationPoint(2, 12, 0);
	}

	/**
	 * The helmet sits higher, because the head does as well. The rest is a bit bigger to cover the robe.
	 */
	public static ModelZombie createArmor(float size) {
		ModelZombie model = new ModelZombie(size, true);
		model.bipedHead = new ModelRenderer(model, 0, 0);
		model.bipedHead.addBox(-4, -10, -4, 8, 8, 8, size);
		float bigger = size + ROBE_COVER;
		model.bipedBody = new ModelRenderer(model, 16, 16);
		model.bipedBody.addBox(-4, 0, -2, 8, 12, 4, bigger);
		model.bipedRightLeg = new ModelRenderer(model, 0, 16);
		model.bipedRightLeg.addBox(-2, 0, -2, 4, 12, 4, bigger);
		model.bipedRightLeg.setRotationPoint(-2, 12, 0);
		model.bipedLeftLeg = new ModelRenderer(model, 0, 16);
		model.bipedLeftLeg.mirror = true;
		model.bipedLeftLeg.addBox(-2, 0, -2, 4, 12, 4, bigger);
		model.bipedLeftLeg.setRotationPoint(2, 12, 0);
		return model;
	}
}
