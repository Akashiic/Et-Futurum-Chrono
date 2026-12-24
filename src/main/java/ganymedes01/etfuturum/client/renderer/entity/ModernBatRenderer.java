package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelModernBat;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.util.ResourceLocation;

/**
 * Renders vanilla bats.
 */
public class ModernBatRenderer extends AnimatedMobRenderer<EntityBat> {

	private static final ResourceLocation TEXTURE = getTexture("bat_modern");

	public ModernBatRenderer() {
		super(new ModelModernBat(), 0.25F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityBat bat) {
		return TEXTURE;
	}
}
