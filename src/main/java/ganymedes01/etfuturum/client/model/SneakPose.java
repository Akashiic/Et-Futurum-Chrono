package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

/**
 * Sneaking players bend at the hips, their legs stay as long as they are.
 */
public final class SneakPose {

	/** How much lower the upper body is, in pixels of the model. */
	public static final float BODY_DROP = 3.2F;
	/** How much lower the whole player is, in blocks. */
	public static final double PLAYER_DROP = 0.1171875D;

	private static final float HEAD_DROP = 4.2F;
	private static final float LEG_HEIGHT = 12;
	private static final float RIDING_LEG_PITCH = -1.4137167F;
	private static final float RIDING_LEG_ROLL = 0.07853982F;

	private final ModelRenderer[] lowered = new ModelRenderer[3];
	private final float[] heights = new float[3];

	/**
	 * The game does not reset these parts. If something else has moved them since, it stays that way.
	 */
	public void reset() {
		for (int i = 0; i < lowered.length; i++) {
			if (lowered[i] != null && lowered[i].rotationPointY == heights[i] + BODY_DROP) {
				lowered[i].rotationPointY = heights[i];
			}
			lowered[i] = null;
		}
	}

	public void apply(ModelBiped model) {
		if (model.isRiding) {
			model.bipedRightLeg.rotateAngleX = model.bipedLeftLeg.rotateAngleX = RIDING_LEG_PITCH;
			model.bipedRightLeg.rotateAngleZ = RIDING_LEG_ROLL;
			model.bipedLeftLeg.rotateAngleZ = -RIDING_LEG_ROLL;
		}
		if (!model.isSneak) {
			return;
		}
		model.bipedHead.rotationPointY = model.bipedHeadwear.rotationPointY = HEAD_DROP;
		model.bipedRightLeg.rotationPointY = model.bipedLeftLeg.rotationPointY = LEG_HEIGHT;
		lower(0, model.bipedBody);
		lower(1, model.bipedRightArm);
		lower(2, model.bipedLeftArm);
	}

	private void lower(int index, ModelRenderer part) {
		lowered[index] = part;
		heights[index] = part.rotationPointY;
		part.rotationPointY += BODY_DROP;
	}
}
