package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelBabyBee;
import ganymedes01.etfuturum.client.model.ModelBee;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityBee;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

public class BeeRenderer extends RenderLiving {
	private static final ResourceLocation field_229040_a_ = new ResourceLocation("textures/entity/bee/bee_angry.png");
	private static final ResourceLocation field_229041_g_ = new ResourceLocation("textures/entity/bee/bee_angry_nectar.png");
	private static final ResourceLocation field_229042_h_ = new ResourceLocation("textures/entity/bee/bee.png");
	private static final ResourceLocation field_229043_i_ = new ResourceLocation("textures/entity/bee/bee_nectar.png");

	private static final ResourceLocation BABY = new ResourceLocation("textures/entity/bee_baby.png");
	private static final ResourceLocation BABY_NECTAR = new ResourceLocation("textures/entity/bee_baby_nectar.png");
	private static final ResourceLocation BABY_ANGRY = new ResourceLocation("textures/entity/bee_baby_angry.png");
	private static final ResourceLocation BABY_ANGRY_NECTAR = new ResourceLocation("textures/entity/bee_baby_angry_nectar.png");

	private final ModelBase adultModel = mainModel;
	private final ModelBase babyModel = new ModelBabyBee();

	public BeeRenderer() {
		super(new ModelBee(), 0.4F);
	}

	private static boolean isModernBaby(EntityLiving bee) {
		return ConfigEntities.enableModernBabies && bee.isChild();
	}

	@Override
	public void doRender(EntityLiving bee, double x, double y, double z, float yaw, float partialTicks) {
		mainModel = isModernBaby(bee) ? babyModel : adultModel;
		super.doRender(bee, x, y, z, yaw, partialTicks);
	}

	@Override
	public ResourceLocation getEntityTexture(Entity entity) {
		return getBeeTexture((EntityBee) entity);
	}

	public ResourceLocation getBeeTexture(EntityBee entity) {
		if (isModernBaby(entity)) {
			if (entity.isAngry()) {
				return entity.hasNectar() ? BABY_ANGRY_NECTAR : BABY_ANGRY;
			}
			return entity.hasNectar() ? BABY_NECTAR : BABY;
		}
		if (entity.isAngry()) {
			return entity.hasNectar() ? field_229041_g_ : field_229040_a_;
		} else {
			return entity.hasNectar() ? field_229043_i_ : field_229042_h_;
		}
	}
}
