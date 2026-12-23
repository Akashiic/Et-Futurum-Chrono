package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

/**
 * Models of the heads of dragons and piglins, with parts that can move.
 */
public abstract class ModelMobHead extends ModelBase {

	protected static final float PIXEL = 0.0625F;
	private static final float ANIMATION_SPEED = (float) Math.PI * 0.2F;

	protected final ModelRenderer head = new ModelRenderer(this);

	/**
	 * @param animation How long it has been moving, in ticks
	 */
	public abstract void render(float animation);

	public static class Dragon extends ModelMobHead {

		private static final float SCALE = 0.75F;

		private final ModelRenderer jaw = new ModelRenderer(this);

		public Dragon() {
			textureWidth = 256;
			textureHeight = 256;
			head.setTextureSize(textureWidth, textureHeight);
			jaw.setTextureSize(textureWidth, textureHeight);
			head.setTextureOffset(176, 44).addBox(-6, -1, -24, 12, 5, 16);
			head.setTextureOffset(112, 30).addBox(-8, -8, -10, 16, 16, 16);
			head.mirror = true;
			head.setTextureOffset(0, 0).addBox(-5, -12, -4, 2, 4, 6);
			head.setTextureOffset(112, 0).addBox(-5, -3, -22, 2, 2, 4);
			head.mirror = false;
			head.setTextureOffset(0, 0).addBox(3, -12, -4, 2, 4, 6);
			head.setTextureOffset(112, 0).addBox(3, -3, -22, 2, 2, 4);
			jaw.setTextureOffset(176, 65).addBox(-6, 0, -16, 12, 4, 16);
			jaw.setRotationPoint(0, 4, -8);
			head.addChild(jaw);
			head.setRotationPoint(0, -7.986666F / SCALE, 0);
		}

		@Override
		public void render(float animation) {
			jaw.rotateAngleX = (MathHelper.sin(animation * ANIMATION_SPEED) + 1) * 0.2F;
			head.render(PIXEL * SCALE);
		}
	}

	public static class Piglin extends ModelMobHead {

		private static final float LEFT_EAR_SPEED = 1.2F;

		private final ModelRenderer leftEar = new ModelRenderer(this);
		private final ModelRenderer rightEar = new ModelRenderer(this);

		public Piglin() {
			textureWidth = 64;
			textureHeight = 64;
			head.setTextureSize(textureWidth, textureHeight);
			leftEar.setTextureSize(textureWidth, textureHeight);
			rightEar.setTextureSize(textureWidth, textureHeight);
			head.setTextureOffset(0, 0).addBox(-5, -8, -4, 10, 8, 8);
			head.setTextureOffset(31, 1).addBox(-2, -4, -5, 4, 4, 1);
			head.setTextureOffset(2, 4).addBox(2, -2, -5, 1, 2, 1);
			head.setTextureOffset(2, 0).addBox(-3, -2, -5, 1, 2, 1);
			leftEar.setTextureOffset(51, 6).addBox(0, 0, -2, 1, 5, 4);
			leftEar.setRotationPoint(4.5F, -6, 0);
			rightEar.setTextureOffset(39, 6).addBox(-1, 0, -2, 1, 5, 4);
			rightEar.setRotationPoint(-4.5F, -6, 0);
			head.addChild(leftEar);
			head.addChild(rightEar);
		}

		@Override
		public void render(float animation) {
			leftEar.rotateAngleZ = -(MathHelper.cos(animation * ANIMATION_SPEED * LEFT_EAR_SPEED) + 2.5F) * 0.2F;
			rightEar.rotateAngleZ = (MathHelper.cos(animation * ANIMATION_SPEED) + 2.5F) * 0.2F;
			head.render(PIXEL);
		}
	}
}
