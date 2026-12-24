package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.QuadrupedVariantModel;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.renderer.entity.RenderMooshroom;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.util.ResourceLocation;

/**
 * Mooshrooms, whose babies have a model of their own.
 */
public class MooshroomRenderer extends RenderMooshroom {

	private final ModelBase adultModel = mainModel;
	private final ModelBase babyModel = QuadrupedVariantModel.createCalf();
	private final ResourceLocation babyTexture;

	public MooshroomRenderer(String color) {
		super(new ModelCow(), 0.7F);
		babyTexture = new ResourceLocation("textures/entity/mooshroom_" + color + "_baby.png");
	}

	private static boolean isModernBaby(EntityMooshroom mooshroom) {
		return ConfigEntities.enableModernBabies && mooshroom.isChild();
	}

	@Override
	public void doRender(EntityMooshroom mooshroom, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = isModernBaby(mooshroom) ? babyModel : adultModel;
		super.doRender(mooshroom, x, y, z, yaw, partialTicks);
	}

	protected ResourceLocation getAdultTexture(EntityMooshroom mooshroom) {
		return super.getEntityTexture(mooshroom);
	}

	@Override
	protected final ResourceLocation getEntityTexture(EntityMooshroom mooshroom) {
		return isModernBaby(mooshroom) ? babyTexture : getAdultTexture(mooshroom);
	}
}
