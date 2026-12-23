package ganymedes01.etfuturum.potion;

import net.minecraft.entity.EntityLivingBase;

/**
 * The faster mining is in {@link ganymedes01.etfuturum.core.handlers.ServerEventHandler}.
 */
public class PotionConduitPower extends ModPotions {

	private static final int FULL_AIR = 300;

	protected PotionConduitPower(String name, int id) {
		super(name, id, false, 0x1DC2D1);
		setPotionName("potion." + name);
	}

	@Override
	public void performEffect(EntityLivingBase entity, int level) {
		entity.setAir(FULL_AIR);
	}

	@Override
	public boolean isReady(int duration, int level) {
		return true;
	}
}
