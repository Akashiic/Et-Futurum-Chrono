package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.entities.EntityDrowned;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

/**
 * A zombie whose left arm and leg have textures of their own. Drowned also swim and throw tridents.
 */
public class ModelDrowned extends ModelZombie {

	private static final float PI = (float) Math.PI;

	private float swimAmount;

	/**
	 * @param isArmor If it has the texture of armor
	 */
	public ModelDrowned(float size, boolean isArmor) {
		super(size, isArmor);
		if (!isArmor) {
			bipedLeftArm = new ModelRenderer(this, 32, 48);
			bipedLeftArm.addBox(-1, -2, -2, 4, 12, 4, size);
			bipedLeftArm.setRotationPoint(5, 2, 0);
			bipedLeftLeg = new ModelRenderer(this, 16, 48);
			bipedLeftLeg.addBox(-2, 0, -2, 4, 12, 4, size);
			bipedLeftLeg.setRotationPoint(1.9F, 12, 0);
		}
	}

	@Override
	public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks) {
		swimAmount = entity instanceof EntityDrowned drowned ? drowned.getSwimAmount(partialTicks) : 0;
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
		super.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
		if (entity instanceof EntityDrowned drowned) {
			animateDrowned(this, drowned, swimAmount, limbSwing, limbSwingAmount, age);
		}
	}

	static void animateDrowned(ModelBiped model, EntityDrowned drowned, float swimAmount, float limbSwing, float limbSwingAmount, float age) {
		if (drowned.isAimingTrident()) {
			model.bipedRightArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + PI) * limbSwingAmount * 0.5F - PI;
			model.bipedRightArm.rotateAngleY = 0;
		}
		if (swimAmount <= 0) {
			return;
		}
		float swing = swimAmount * MathHelper.sin(0.1F * age);
		model.bipedRightArm.rotateAngleX = mix(swimAmount, model.bipedRightArm.rotateAngleX, -PI * 0.8F) + 0.35F * swing;
		model.bipedLeftArm.rotateAngleX = mix(swimAmount, model.bipedLeftArm.rotateAngleX, -PI * 0.8F) - 0.35F * swing;
		model.bipedRightArm.rotateAngleZ = mix(swimAmount, model.bipedRightArm.rotateAngleZ, -0.15F);
		model.bipedLeftArm.rotateAngleZ = mix(swimAmount, model.bipedLeftArm.rotateAngleZ, 0.15F);
		model.bipedLeftLeg.rotateAngleX -= 0.55F * swing;
		model.bipedRightLeg.rotateAngleX += 0.55F * swing;
		model.bipedHead.rotateAngleX = model.bipedHeadwear.rotateAngleX = 0;
	}

	private static float mix(float amount, float from, float to) {
		return from + (to - from) * amount;
	}
}
