package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityHusk;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class HuskRenderer extends RenderBiped {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/husk.png");
	private static final float SCALE = 1.0625F;

	private final BabyZombieRenderer<EntityHusk> babyRenderer = BabyZombies.create("husk_baby", EntityHusk::isTurningIntoZombie);

	public HuskRenderer() {
		super(new ModelZombie(), 0.5F);
	}

	@Override
	public void setRenderManager(RenderManager manager) {
		super.setRenderManager(manager);
		babyRenderer.setRenderManager(manager);
	}

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		if (ConfigEntities.enableModernBabies && entity.isChild()) {
			babyRenderer.doRender(entity, x, y, z, yaw, partialTicks);
		} else {
			super.doRender(entity, x, y, z, yaw, partialTicks);
		}
	}

	/**
	 * Creates the armor, which has to raise its arms too.
	 */
	@Override
	protected void func_82421_b() {
		field_82423_g = new ModelZombie(1, true);
		field_82425_h = new ModelZombie(0.5F, true);
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
		GL11.glScalef(SCALE, SCALE, SCALE);
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		if (((EntityHusk) entity).isTurningIntoZombie()) {
			yaw += (float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.4D);
		}
		super.rotateCorpse(entity, age, yaw, partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(Entity entity) {
		return TEXTURE;
	}
}
