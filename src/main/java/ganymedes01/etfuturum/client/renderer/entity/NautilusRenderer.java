package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.AnimatedModel;
import ganymedes01.etfuturum.client.model.ModelNautilus;
import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import ganymedes01.etfuturum.items.ItemNautilusArmor;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import java.util.EnumMap;
import java.util.Map;

public class NautilusRenderer extends AnimatedMobRenderer<EntityAbstractNautilus> {

	private static final ResourceLocation TEXTURE = getTexture("nautilus");
	private static final ResourceLocation BABY_TEXTURE = getTexture("nautilus_baby");
	private static final ResourceLocation SADDLE_TEXTURE = getTexture("nautilus_saddle");
	private static final Map<ItemNautilusArmor.Tier, ResourceLocation> ARMOR_TEXTURES = new EnumMap<>(ItemNautilusArmor.Tier.class);

	static {
		for (ItemNautilusArmor.Tier tier : ItemNautilusArmor.Tier.VALUES) {
			ARMOR_TEXTURES.put(tier, getTexture("nautilus_armor_" + tier.getName()));
		}
	}

	private final ModelBase armorModel = ModelNautilus.createArmor();
	private final ModelBase saddleModel = ModelNautilus.createSaddle();

	public NautilusRenderer() {
		this(ModelNautilus.createAdult(), ModelNautilus.createBaby());
	}

	protected NautilusRenderer(AnimatedModel<EntityAbstractNautilus> adultModel, AnimatedModel<EntityAbstractNautilus> babyModel) {
		super(adultModel, babyModel, 0.7F);
		setRenderPassModel(armorModel);
	}

	@Override
	protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
		EntityAbstractNautilus nautilus = (EntityAbstractNautilus) entity;
		if (pass == 0 && nautilus.getArmor() != null) {
			setRenderPassModel(armorModel);
			bindTexture(ARMOR_TEXTURES.get(nautilus.getArmor()));
			return 1;
		}
		if (pass == 1 && nautilus.isSaddled()) {
			setRenderPassModel(saddleModel);
			bindTexture(SADDLE_TEXTURE);
			return 1;
		}
		return -1;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityAbstractNautilus nautilus) {
		return nautilus.isChild() ? BABY_TEXTURE : TEXTURE;
	}
}
