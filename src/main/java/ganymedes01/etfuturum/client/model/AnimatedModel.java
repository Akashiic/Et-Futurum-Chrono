package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;

/**
 * A model that starts each frame in its resting pose.
 */
public abstract class AnimatedModel<T extends Entity> extends ModelBase {

	protected static final float RADIANS = (float) Math.PI / 180F;

	public final AnimatedPart root;

	protected AnimatedModel(int textureWidth, int textureHeight) {
		this.textureWidth = textureWidth;
		this.textureHeight = textureHeight;
		root = new AnimatedPart(this);
	}

	protected abstract void animate(T entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch);

	@Override
	@SuppressWarnings("unchecked")
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
		root.resetAll();
		animate((T) entity, limbSwing, limbSwingAmount, age, headYaw, headPitch);
	}

	@Override
	public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
		setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
		root.render(scale);
	}
}
