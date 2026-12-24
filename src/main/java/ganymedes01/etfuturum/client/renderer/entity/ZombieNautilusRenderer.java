package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.AnimatedModel;
import ganymedes01.etfuturum.client.model.ModelNautilus;
import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import ganymedes01.etfuturum.entities.EntityZombieNautilus;
import net.minecraft.util.ResourceLocation;

public class ZombieNautilusRenderer extends NautilusRenderer {

	private static final ResourceLocation TEXTURE = getTexture("zombie_nautilus");
	private static final ResourceLocation CORAL_TEXTURE = getTexture("zombie_nautilus_coral");

	private final AnimatedModel<EntityAbstractNautilus> coralModel = ModelNautilus.createCoral();

	private static boolean isWarm(EntityAbstractNautilus nautilus) {
		return ((EntityZombieNautilus) nautilus).getVariant() == EntityZombieNautilus.Variant.WARM;
	}

	@Override
	protected AnimatedModel<EntityAbstractNautilus> getModel(EntityAbstractNautilus nautilus) {
		return isWarm(nautilus) ? coralModel : adultModel;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityAbstractNautilus nautilus) {
		return isWarm(nautilus) ? CORAL_TEXTURE : TEXTURE;
	}
}
