package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import net.minecraft.util.MathHelper;

public class ModelNautilus extends AnimatedModel<EntityAbstractNautilus> {

	private static final KeyframeAnimation SWIMMING = KeyframeAnimation.load("nautilus").get("swimming");
	private static final float ARMOR_GROWTH = 0.01F;
	private static final float SADDLE_GROWTH = 0.2F;
	private static final float MAX_ANGLE = 10;
	private static final float CORAL_ANGLE = (float) Math.PI / 4;

	private final boolean hasBody;
	private AnimatedPart corals;

	private ModelNautilus(int textureSize, boolean hasBody) {
		super(textureSize, textureSize);
		this.hasBody = hasBody;
	}

	private AnimatedPart createShell(float growth) {
		return root.child("root", 0, 29, -6).child("shell", 0, -13, 5).box(0, 0, -7, -10, -7, 14, 10, 16, growth);
	}

	private AnimatedPart createWholeShell(float growth) {
		return createShell(growth).box(0, 26, -7, 0, -7, 14, 8, 20, growth).box(48, 26, -7, 0, 6, 14, 8, 0);
	}

	public static ModelNautilus createAdult() {
		ModelNautilus model = new ModelNautilus(128, true);
		model.createWholeShell(0);
		AnimatedPart body = model.root.get("root").child("body", 0, -8.5F, 12.3F).box(0, 54, -5, -4.51F, -3, 10, 8, 14).box(0, 76, -5, -4.51F, 7, 10, 8, 0);
		body.child("upper_mouth", 0, -2.51F, 7).box(54, 54, -5, -2, 0, 10, 4, 4, -0.001F);
		body.child("inner_mouth", 0, -0.51F, 7.5F).box(54, 70, -3, -2, -0.5F, 6, 4, 4);
		body.child("lower_mouth", 0, 1.49F, 7).box(54, 62, -5, -1.98F, 0, 10, 4, 4, -0.001F);
		return model;
	}

	/**
	 * Has corals on its shell, which armor hides.
	 */
	public static ModelNautilus createCoral() {
		ModelNautilus model = createAdult();
		model.corals = model.root.get("shell").child("corals", 8, 4.5F, -8);
		AnimatedPart yellow = model.corals.child("yellow_coral", 0, -11, 11);
		yellow.child("yellow_coral_second", 0, 0, 2, 0, -CORAL_ANGLE, 0).box(0, 85, -4.5F, -3.5F, 0, 6, 8, 0);
		yellow.child("yellow_coral_first", 0, 0, 0, 0, CORAL_ANGLE, 0).box(0, 85, -4.5F, -3.5F, 0, 6, 8, 0);
		AnimatedPart pink = model.corals.child("pink_coral", -12.5F, -18, 11).box(-8, 94, -4.5F, 4.5F, 0, 6, 0, 8);
		pink.child("pink_coral_second", -1.5F, 4.5F, 4, 0, 0, CORAL_ANGLE * 2).box(-8, 94, -3, 0, -4, 6, 0, 8);
		AnimatedPart blue = model.corals.child("blue_coral", -14, 0, 5.5F);
		blue.child("blue_coral_second", 0, 0, -2, 0, CORAL_ANGLE, 0).box(0, 102, -3.5F, -5.5F, 0, 5, 10, 0);
		blue.child("blue_coral_first", 0, 0, 0, 0, -CORAL_ANGLE, 0).box(0, 102, -3.5F, -5.5F, 0, 5, 10, 0);
		AnimatedPart red = model.corals.child("red_coral", 0, 0, 0);
		red.child("red_coral_second", -0.5F, -1, 1.5F, 0, -0.829F, 0).box(0, 112, -2.5F, -5.5F, 0, 4, 10, 0);
		red.child("red_coral_first", 0, 0, 0, 0, CORAL_ANGLE, 0).box(0, 112, -4.5F, -5.5F, 0, 6, 10, 0);
		return model;
	}

	public static ModelNautilus createBaby() {
		ModelNautilus model = new ModelNautilus(64, true);
		AnimatedPart nautilus = model.root.child("root", -0.5F, 28, -0.5F);
		nautilus.child("shell", 3, -8, -2).box(0, 0, -6, -4, -1, 7, 4, 7).box(0, 11, -6, 0, -1, 7, 4, 9).box(23, 11, -6, 0, 5, 7, 4, 0);
		AnimatedPart body = nautilus.child("body", 0.5F, -5, 3).box(0, 24, -2.5F, -3.01F, -1, 5, 4, 7).box(0, 35, -2.5F, -3.01F, 4.1F, 5, 4, 0);
		body.child("upper_mouth", 0, -2.01F, 3.9F).box(24, 24, -2.5F, -1, 0, 5, 2, 2, -0.001F);
		body.child("inner_mouth", 0, -1.01F, 4.9F).box(24, 32, -1.5F, -1, -1, 3, 2, 2);
		body.child("lower_mouth", 0, -0.01F, 3.9F).box(24, 28, -2.5F, -1, 0, 5, 2, 2, -0.001F);
		return model;
	}

	public static ModelNautilus createArmor() {
		ModelNautilus model = new ModelNautilus(128, false);
		model.createWholeShell(ARMOR_GROWTH);
		return model;
	}

	public static ModelNautilus createSaddle() {
		ModelNautilus model = new ModelNautilus(128, false);
		model.createShell(SADDLE_GROWTH);
		return model;
	}

	@Override
	protected void animate(EntityAbstractNautilus nautilus, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		if (corals != null) {
			corals.showModel = nautilus.getArmor() == null;
		}
		if (hasBody) {
			AnimatedPart body = root.get("body");
			body.rotateAngleX = MathHelper.clamp_float(headPitch, -MAX_ANGLE, MAX_ANGLE) * RADIANS;
			body.rotateAngleY = MathHelper.clamp_float(headYaw, -MAX_ANGLE, MAX_ANGLE) * RADIANS;
			SWIMMING.applyWalk(root, limbSwing + age / 5, limbSwingAmount + 0.2F, 2, 3);
		}
	}
}
