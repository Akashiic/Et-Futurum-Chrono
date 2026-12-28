package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * Small zombies of newer versions have a model of their own instead of a smaller one with a big head. Armor of this version still has the texture of
 * the big model, so its parts are made smaller to fit.
 */
public class ModelBabyDrowned extends ModelDrowned {

	private static final float PIXEL = 0.0625F;
	/** The size of the head, the body, the arms and the legs of this model compared with the big one. */
	private static final float[][] ARMOR_SCALES = {{0.75F, 0.75F, 0.75F}, {0.5F, 5 / 12F, 0.5F}, {0.5F, 5 / 12F, 0.5F}, {0.5F, 1 / 3F, 0.5F}};

	protected final boolean isArmor;

	public ModelBabyDrowned(float size, boolean isArmor) {
		super(size, isArmor);
		this.isArmor = isArmor;
		if (isArmor) {
			bipedBody.setRotationPoint(0, 15, 0);
		} else {
			bipedHead = part(3, 3);
			bipedHead.addBox(-3, -6.25F, -3, 6, 6, 6, 0);
			bipedHead.setTextureOffset(35, 3).addBox(-3, -6.15F, -3, 6, 6, 6, 0.25F);
			bipedHeadwear = part(0, 0);
			bipedBody = part(16, 16);
			bipedBody.addBox(-2, -2.5F, -1, 4, 5, 2, size);
			bipedBody.setRotationPoint(0, 17.5F, 0);
			bipedRightArm = new Arm(this, 36, 16);
			bipedRightArm.addBox(-1, -0.5F, -1, 2, 5, 2, size);
			bipedLeftArm = new Arm(this, 28, 16);
			bipedLeftArm.addBox(-1, -0.5F, -1, 2, 5, 2, size);
			bipedRightLeg = part(8, 16);
			bipedRightLeg.addBox(-1, 0, -1, 2, 4, 2, size);
			bipedLeftLeg = part(0, 16);
			bipedLeftLeg.addBox(-1, 0, -1, 2, 4, 2, size);
		}
	}

	protected ModelRenderer part(int textureX, int textureY) {
		return new ModelRenderer(this, textureX, textureY);
	}

	protected float[] getHeadArmorScale() {
		return ARMOR_SCALES[0];
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
		super.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
		bipedHead.setRotationPoint(0, 15.25F, 0);
		bipedHeadwear.setRotationPoint(0, 15.25F, 0);
		float turn = bipedBody.rotateAngleY;
		float armX = onGround > 0 ? MathHelper.cos(turn) * 2.5F : 3;
		float armZ = onGround > 0 ? MathHelper.sin(turn) * 2.5F : 0;
		bipedRightArm.setRotationPoint(-armX, 15.5F, armZ);
		bipedLeftArm.setRotationPoint(armX, 15.5F, -armZ);
		bipedRightLeg.setRotationPoint(-1, 20, 0);
		bipedLeftLeg.setRotationPoint(1, 20, 0);
	}

	@Override
	public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
		setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
		render(bipedHead, getHeadArmorScale(), scale);
		render(bipedHeadwear, getHeadArmorScale(), scale);
		render(bipedBody, ARMOR_SCALES[1], scale);
		render(bipedRightArm, ARMOR_SCALES[2], scale);
		render(bipedLeftArm, ARMOR_SCALES[2], scale);
		render(bipedRightLeg, ARMOR_SCALES[3], scale);
		render(bipedLeftLeg, ARMOR_SCALES[3], scale);
	}

	private void render(ModelRenderer part, float[] armorScale, float scale) {
		if (!isArmor) {
			part.render(scale);
			return;
		}
		// The size has to change around the point that the part turns around
		GL11.glPushMatrix();
		part.postRender(scale);
		GL11.glScalef(armorScale[0], armorScale[1], armorScale[2]);
		float x = part.rotationPointX;
		float y = part.rotationPointY;
		float z = part.rotationPointZ;
		float angleX = part.rotateAngleX;
		float angleY = part.rotateAngleY;
		float angleZ = part.rotateAngleZ;
		part.setRotationPoint(0, 0, 0);
		part.rotateAngleX = part.rotateAngleY = part.rotateAngleZ = 0;
		part.render(scale);
		part.setRotationPoint(x, y, z);
		part.rotateAngleX = angleX;
		part.rotateAngleY = angleY;
		part.rotateAngleZ = angleZ;
		GL11.glPopMatrix();
	}

	/**
	 * RenderBiped expects the hand where long arms end.
	 */
	protected static class Arm extends ModelRenderer {

		protected Arm(ModelBabyDrowned model, int textureX, int textureY) {
			super(model, textureX, textureY);
		}

		@Override
		public void postRender(float scale) {
			super.postRender(scale);
			GL11.glTranslatef(PIXEL, -5.5F * PIXEL, -PIXEL);
		}
	}
}
