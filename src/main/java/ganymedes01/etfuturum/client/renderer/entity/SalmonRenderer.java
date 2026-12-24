package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelSalmon;
import ganymedes01.etfuturum.entities.EntitySalmon;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class SalmonRenderer extends FishRenderer<EntitySalmon> {

	private static final ResourceLocation TEXTURE = getTexture("salmon");

	public SalmonRenderer() {
		super(new ModelSalmon(), 0.4F, 0.2F, 0);
	}

	@Override
	protected float getSway(boolean inWater, float age) {
		return inWater ? super.getSway(true, age) : 1.3F * super.getSway(false, 1.7F * age);
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
		float scale = ((EntitySalmon) entity).getVariant().scale;
		GL11.glScalef(scale, scale, scale);
	}

	@Override
	protected ResourceLocation getMobTexture(EntitySalmon salmon) {
		return TEXTURE;
	}
}
