package ganymedes01.etfuturum.potion;

import ganymedes01.etfuturum.entities.AirSupply;
import net.minecraft.entity.EntityLivingBase;

/**
 * The faster mining is in {@link ganymedes01.etfuturum.core.handlers.ServerEventHandler}.
 */
public class PotionConduitPower extends ModPotions {

	protected PotionConduitPower(String name, int id) {
		super(name, id, false, 0x1DC2D1);
		setPotionName("potion." + name);
	}

	@Override
	public void performEffect(EntityLivingBase entity, int level) {
		AirSupply.refillUnderWater(entity);
	}

	@Override
	public boolean isReady(int duration, int level) {
		return true;
	}
}
