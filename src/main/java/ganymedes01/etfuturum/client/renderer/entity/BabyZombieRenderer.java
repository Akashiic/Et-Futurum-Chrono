package ganymedes01.etfuturum.client.renderer.entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Renders small zombies for the renderers of the big ones.
 */
class BabyZombieRenderer<T extends EntityLiving> extends RenderBiped {

	private final Function<T, ResourceLocation> texture;
	private final Predicate<T> isShaking;
	private final BabyArmorRenderer babyArmor;

	BabyZombieRenderer(ModelBiped model, ModelBiped armor, ModelBiped leggings, Function<T, ResourceLocation> texture, Predicate<T> isShaking) {
		super(model, 0.5F);
		field_82423_g = armor;
		field_82425_h = leggings;
		babyArmor = BabyArmorRenderer.createZombie(armor, leggings);
		this.texture = texture;
		this.isShaking = isShaking;
	}

	@Override
	protected int shouldRenderPass(EntityLiving entity, int pass, float partialTicks) {
		int result = super.shouldRenderPass(entity, pass, partialTicks);
		if (result > 0) {
			setRenderPassModel(babyArmor.bind(entity, pass, renderPassModel));
		}
		return result;
	}

	/**
	 * MCP name: {@code bindSecondArmorLayer}
	 */
	@Override
	protected void func_82408_c(EntityLiving entity, int pass, float partialTicks) {
		super.func_82408_c(entity, pass, partialTicks);
		babyArmor.bindOverlay(entity, pass, renderPassModel);
	}

	@Override
	protected void renderEquippedItems(EntityLiving entity, float partialTicks) {
		// The model is not a smaller one, so the item doesn't have to follow that
		mainModel.isChild = false;
		super.renderEquippedItems(entity, partialTicks);
		mainModel.isChild = true;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		if (isShaking.test((T) entity)) {
			yaw += (float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.4D);
		}
		super.rotateCorpse(entity, age, yaw, partialTicks);
	}

	@Override
	@SuppressWarnings("unchecked")
	protected ResourceLocation getEntityTexture(Entity entity) {
		return texture.apply((T) entity);
	}
}
