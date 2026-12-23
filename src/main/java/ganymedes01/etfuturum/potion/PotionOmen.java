package ganymedes01.etfuturum.potion;

import net.minecraft.entity.EntityLivingBase;

/**
 * Does nothing by itself, trial spawners react to it. There are no raids in this version.
 */
public class PotionOmen extends ModPotions {

	protected PotionOmen(String name, String icon, int id, int color) {
		super(icon, id, false, color);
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
