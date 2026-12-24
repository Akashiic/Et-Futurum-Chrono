package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.client.animation.KeyframeAnimation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityBat;
import org.lwjgl.opengl.GL11;

import java.util.Map;

public class ModelModernBat extends AnimatedModel<EntityBat> {

	private static final Map<String, KeyframeAnimation> ANIMATIONS = KeyframeAnimation.load("bat");

	public ModelModernBat() {
		super(32, 32);
		AnimatedPart body = root.child("body", 0, 17, 0).box(0, 0, -1.5F, 0, -1, 3, 5, 2);
		AnimatedPart head = root.child("head", 0, 17, 0).box(0, 7, -2, -3, -1, 4, 3, 2);
		head.child("right_ear", -1.5F, -2, 0).box(1, 15, -2.5F, -4, 0, 3, 5, 0);
		head.child("left_ear", 1.1F, -3, 0).box(8, 15, -0.1F, -3, 0, 3, 5, 0);
		AnimatedPart rightWing = body.child("right_wing", -1.5F, 0, 0).box(12, 0, -2, -2, 0, 2, 7, 0);
		rightWing.child("right_wing_tip", -2, 0, 0).box(16, 0, -6, -2, 0, 6, 8, 0);
		AnimatedPart leftWing = body.child("left_wing", 1.5F, 0, 0).box(12, 7, 0, -2, 0, 2, 7, 0);
		leftWing.child("left_wing_tip", 2, 0, 0).box(16, 8, 0, -2, 0, 6, 8, 0);
		body.child("feet", 0, 5, 0).box(16, 16, -1.5F, 0, 0, 3, 2, 0);
	}

	@Override
	protected void animate(EntityBat bat, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		if (bat.getIsBatHanging()) {
			root.get("head").rotateAngleY = headYaw * RADIANS;
			ANIMATIONS.get("rest").applyStatic(root);
		} else {
			ANIMATIONS.get("fly").applyLooping(root, age);
		}
	}

	@Override
	public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
		//The wings are flat and have two different sides
		GL11.glEnable(GL11.GL_CULL_FACE);
		super.render(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
		GL11.glDisable(GL11.GL_CULL_FACE);
	}
}
