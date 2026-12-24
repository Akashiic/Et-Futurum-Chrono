package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.entities.EntityIllusioner;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/**
 * Shows the images instead of the illusioner while it is invisible.
 */
public class IllusionerRenderer extends IllagerRenderer<EntityIllusioner> {

	public IllusionerRenderer() {
		super("illusioner");
		model.hat.showModel = true;
	}

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		if (!entity.isInvisible()) {
			super.doRender(entity, x, y, z, yaw, partialTicks);
			return;
		}
		EntityIllusioner illusioner = (EntityIllusioner) entity;
		float age = entity.ticksExisted + partialTicks;
		for (int i = 0; i < EntityIllusioner.IMAGES; i++) {
			Vec3 offset = illusioner.getImageOffset(i, partialTicks);
			super.doRender(entity, x + offset.xCoord + MathHelper.cos(i + age * 0.5F) * 0.025D, y + offset.yCoord + MathHelper.cos(i + age * 0.75F) * 0.0125D,
					z + offset.zCoord + MathHelper.cos(i + age * 0.7F) * 0.025D, yaw, partialTicks);
		}
	}

	@Override
	protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
		bindEntityTexture(entity);
		mainModel.render(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
	}
}
