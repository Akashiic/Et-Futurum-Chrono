package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.entities.EntityFrostbite;
import net.minecraft.entity.EntityLivingBase;

public class FrostbiteRenderer extends ClothedZombieRenderer {

	public FrostbiteRenderer() {
		super("frostbite", false);
	}

	@Override
	protected boolean isShaking(EntityLivingBase entity) {
		return ((EntityFrostbite) entity).isTurningIntoZombie();
	}
}
