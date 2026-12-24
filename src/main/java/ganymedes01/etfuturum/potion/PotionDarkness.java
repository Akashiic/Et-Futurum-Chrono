package ganymedes01.etfuturum.potion;

import net.minecraft.entity.EntityLivingBase;

/**
 * Makes it hard to see, the client does that in {@link ganymedes01.etfuturum.client.DarknessFog}.
 */
public class PotionDarkness extends ModPotions {

	/**
	 * This effect does not have particles, and there are none if the color is 0.
	 */
	private static final int NO_PARTICLES = 0;

	protected PotionDarkness(String name, int id) {
		super(name + "_icon", id, true, NO_PARTICLES);
		setPotionName("potion." + name);
	}

	@Override
	public void performEffect(EntityLivingBase entity, int level) {
	}

	@Override
	public boolean isReady(int duration, int level) {
		return false;
	}
}
