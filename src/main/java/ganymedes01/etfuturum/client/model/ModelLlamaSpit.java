package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.entities.EntityLlamaSpit;

public class ModelLlamaSpit extends AnimatedModel<EntityLlamaSpit> {

	public ModelLlamaSpit() {
		super(64, 32);
		root.child("main", 0, 0, 0).box(0, 0, -4, 0, 0, 2, 2, 2).box(0, 0, 0, -4, 0, 2, 2, 2).box(0, 0, 0, 0, -4, 2, 2, 2).box(0, 0, 0, 0, 0, 2, 2, 2)
				.box(0, 0, 2, 0, 0, 2, 2, 2).box(0, 0, 0, 2, 0, 2, 2, 2).box(0, 0, 0, 0, 2, 2, 2, 2);
	}

	@Override
	protected void animate(EntityLlamaSpit spit, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
	}
}
