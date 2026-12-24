package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.AnimatedModel;
import ganymedes01.etfuturum.client.model.ModelPufferfish;
import ganymedes01.etfuturum.entities.EntityPufferfish;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class PufferfishRenderer extends AnimatedMobRenderer<EntityPufferfish> {

	private static final ResourceLocation TEXTURE = getTexture("pufferfish");

	private final ModelPufferfish mediumModel = new ModelPufferfish(EntityPufferfish.HALF_PUFFED);
	private final ModelPufferfish largeModel = new ModelPufferfish(EntityPufferfish.PUFFED);

	public PufferfishRenderer() {
		super(new ModelPufferfish(EntityPufferfish.SMALL), 0.1F);
	}

	@Override
	protected AnimatedModel<EntityPufferfish> getModel(EntityPufferfish fish) {
		return switch (fish.getPuffState()) {
			case EntityPufferfish.SMALL -> adultModel;
			case EntityPufferfish.HALF_PUFFED -> mediumModel;
			default -> largeModel;
		};
	}

	@Override
	public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
		shadowSize = 0.1F + 0.1F * ((EntityPufferfish) entity).getPuffState();
		super.doRender(entity, x, y, z, yaw, partialTicks);
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		GL11.glTranslatef(0, MathHelper.cos(age * 0.05F) * 0.08F, 0);
		super.rotateCorpse(entity, age, yaw, partialTicks);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityPufferfish fish) {
		return TEXTURE;
	}
}
