package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.AnimatedModel;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/**
 * Renders a mob whose babies can have a model of their own.
 */
public abstract class AnimatedMobRenderer<T extends EntityLiving> extends RenderLiving {

	protected final AnimatedModel<T> adultModel;
	protected final AnimatedModel<T> babyModel;

	protected AnimatedMobRenderer(AnimatedModel<T> adultModel, AnimatedModel<T> babyModel, float shadowSize) {
		super(adultModel, shadowSize);
		this.adultModel = adultModel;
		this.babyModel = babyModel;
	}

	protected AnimatedMobRenderer(AnimatedModel<T> model, float shadowSize) {
		this(model, model, shadowSize);
	}

	protected static ResourceLocation getTexture(String name) {
		return new ResourceLocation("textures/entity/" + name + ".png");
	}

	protected abstract ResourceLocation getMobTexture(T entity);

	protected AnimatedModel<T> getModel(T entity) {
		return entity.isChild() ? babyModel : adultModel;
	}

	/**
	 * @return If it shivers, like zombies that turn into villagers
	 */
	protected boolean isShaking(T entity) {
		return false;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		if (isShaking((T) entity)) {
			yaw += (float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.4D);
		}
		super.rotateCorpse(entity, age, yaw, partialTicks);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = getModel((T) entity);
		super.doRender(entity, x, y, z, yaw, partialTicks);
	}

	@Override
	@SuppressWarnings("unchecked")
	protected ResourceLocation getEntityTexture(Entity entity) {
		return getMobTexture((T) entity);
	}
}
