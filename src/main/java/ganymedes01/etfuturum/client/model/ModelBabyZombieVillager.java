package ganymedes01.etfuturum.client.model;

import net.minecraft.entity.Entity;

public class ModelBabyZombieVillager extends ModelBabyDrowned {

	private static final float[] HEAD_ARMOR_SCALE = {1, 1, 1};

	public ModelBabyZombieVillager(float size, boolean isArmor) {
		super(size, isArmor);
		if (!isArmor) {
			bipedHead = part(0, 0);
			bipedHead.addBox(-4, -8, -3.5F, 8, 8, 7, 0);
			bipedHead.setTextureOffset(0, 31).addBox(-4, -8, -3.5F, 8, 8, 7, 0.3F);
			bipedHead.setTextureOffset(0, 46).addBox(-7, -5, -6, 14, 1, 12, 0);
			bipedHead.setTextureOffset(23, 0).addBox(-1, -2, -4.5F, 2, 2, 1, 0);
			bipedBody = part(0, 15);
			bipedBody.addBox(-2, -2.75F, -1.5F, 4, 5, 3, size);
			bipedBody.setTextureOffset(16, 22).addBox(-2, -2.75F, -1.5F, 4, 6, 3, size + 0.1F);
			bipedBody.setRotationPoint(0, 18.75F, 0);
			bipedRightArm = new Arm(this, 24, 15);
			bipedRightArm.addBox(-1, -0.5F, -1, 2, 5, 2, size);
			bipedLeftArm = new Arm(this, 16, 15);
			bipedLeftArm.addBox(-1, -0.5F, -1, 2, 5, 2, size);
			bipedRightLeg = part(8, 23);
			bipedRightLeg.addBox(-1, -0.5F, -1, 2, 3, 2, size);
			bipedLeftLeg = part(0, 23);
			bipedLeftLeg.addBox(-1, -0.5F, -1, 2, 3, 2, size);
		}
	}

	@Override
	protected float[] getHeadArmorScale() {
		return HEAD_ARMOR_SCALE;
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
		super.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
		bipedHead.rotationPointY = bipedHeadwear.rotationPointY = 16;
		if (!isArmor) {
			bipedRightLeg.rotationPointY = bipedLeftLeg.rotationPointY = 21.5F;
		}
	}
}
