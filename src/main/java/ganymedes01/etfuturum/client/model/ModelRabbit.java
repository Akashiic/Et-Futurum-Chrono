package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import ganymedes01.etfuturum.entities.EntityRabbit;
import net.minecraft.client.model.ModelRenderer;

import java.util.Map;

public class ModelRabbit extends AnimatedModel<EntityRabbit> {

	private static final Map<String, KeyframeAnimation> ANIMATIONS = KeyframeAnimation.load("rabbit");
	private static final float PI = (float) Math.PI;

	private final KeyframeAnimation hop;
	private final KeyframeAnimation headTilt;

	/** JourneyMap reads these four by name to draw its map icon. The head already has the ears, so the others are empty. */
	protected ModelRenderer rabbitHead;
	protected final ModelRenderer rabbitRightEar = new ModelRenderer(this);
	protected final ModelRenderer rabbitLeftEar = new ModelRenderer(this);
	protected final ModelRenderer rabbitNose = new ModelRenderer(this);

	private ModelRabbit(int textureSize, String prefix) {
		super(textureSize, textureSize);
		hop = ANIMATIONS.get(prefix + "hop");
		headTilt = ANIMATIONS.get(prefix + "idle_head_tilt");
	}

	public static ModelRabbit createAdult() {
		ModelRabbit model = new ModelRabbit(64, "");
		AnimatedPart root = model.root;
		AnimatedPart body = root.child("body", 0, 23, 4, -PI / 8).box(0, 0, -4, -6, -9, 8, 6, 10);
		body.child("tail", 0, -4.9916F, 0.0125F).box(20, 16, -2, -3.0084F, -1.0125F, 4, 4, 4);
		AnimatedPart head = body.child("head", 0, -5.2929F, -8.1213F, PI / 8).box(0, 16, -2.5F, -3, -4, 5, 5, 5);
		head.child("left_ear", 1.5F, -3.7071F, -0.8787F).box(32, 0, -1, -4.2929F, -0.1213F, 2, 5, 1);
		head.child("right_ear", -1.5F, -3.7071F, -0.8787F).box(26, 0, -1, -4.2929F, -0.1213F, 2, 5, 1);
		AnimatedPart frontLegs = body.child("frontlegs", 0, -1.5349F, -6.3108F);
		frontLegs.child("right_front_leg", -2, 1.9239F, 0.3827F, PI / 8).box(36, 18, -0.9F, -1, -0.9F, 2, 4, 2);
		frontLegs.child("left_front_leg", 2, 1.9239F, 0.4827F, PI / 8).box(44, 18, -1, -1, -1, 2, 4, 2);
		AnimatedPart backLegs = root.child("backlegs", 0, 23, 4);
		backLegs.child("right_hind_leg", -3, 0.5F, 0).child("right_haunch", 0, -0.5F, 0, 0, PI / 8, 0).box(20, 24, -1, 0, -5, 2, 1, 6);
		backLegs.child("left_hind_leg", 3, 0.5F, 0).child("left_haunch", 0, -0.5F, 0, 0, -PI / 8, 0).box(36, 24, -1, 0, -5, 2, 1, 6);
		model.rabbitHead = head;
		return model;
	}

	public static ModelRabbit createBaby() {
		ModelRabbit model = new ModelRabbit(32, "baby_");
		AnimatedPart root = model.root;
		AnimatedPart body = root.child("body", 0, 23, 1.6F);
		body.child("body_cube", 0, -2, -1.6F, -PI / 6).box(0, 8, -2, -2, -3, 4, 3, 6);
		body.child("tail", 0, -2.2F, 2).child("tail_cube", -0.1F, 0, 0, -PI / 6).box(0, 21, -1.4F, -2.0268F, -1.0177F, 3, 3, 3);
		AnimatedPart head = body.child("head", 0, -5, -2.6F).box(0, 0, -2.5F, -3, -3, 5, 4, 4);
		head.child("right_ear", -1.5F, -3.5F, -0.5F).box(18, 0, -1, -3.5F, -0.5F, 2, 4, 1);
		head.child("left_ear", 1.5F, -3.5F, -0.5F).box(24, 0, -1, -3.5F, -0.5F, 2, 4, 1);
		AnimatedPart frontLegs = body.child("frontlegs", 0, -2.5F, -2.6F);
		frontLegs.child("left_front_leg", 1, 1, -0.5F, PI / 8).child("left_front_leg_cube", 0, 1, 0, -PI / 8).box(18, 8, -0.5F, -1.5F, -0.5F, 1, 3, 1);
		frontLegs.child("right_front_leg", -1, 1, -0.5F, PI / 8).child("right_front_leg_cube", 0, 1, 0, -PI / 8).box(14, 8, -0.5F, -1.5F, -0.5F, 1, 3, 1);
		AnimatedPart backLegs = root.child("backlegs", 0, 23, 2);
		backLegs.child("left_hind_leg", 1.5F, 0.5F, 0.5F, 0, PI, 0).child("left_haunch", 1, 0, 0.5F, 0, -PI / 4, 0).box(10, 17, -2, -0.5F, 0, 2, 1, 3);
		backLegs.child("right_hind_leg", -1.5F, 0.5F, 0.5F, 0, PI, 0).child("right_haunch", 0.5F, 0, -0.9F, 0, PI / 4, 0).box(0, 17, -2, -0.5F, 0, 2, 1, 3);
		model.rabbitHead = head;
		return model;
	}

	@Override
	protected void animate(EntityRabbit rabbit, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		if (!rabbit.headTiltAnimation.isStarted()) {
			AnimatedPart head = root.get("head");
			head.rotateAngleX = headPitch * RADIANS;
			head.rotateAngleY = headYaw * RADIANS;
		}
		hop.apply(root, rabbit.hopAnimation, age);
		headTilt.apply(root, rabbit.headTiltAnimation, age);
	}
}
