package ganymedes01.etfuturum.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Makes water slow down less.
 */
public class PotionDolphinsGrace extends ModPotions {

	private static final double NORMAL_DRAG = 0.8D;
	private static final double DRAG = 0.96D;

	protected PotionDolphinsGrace(String name, int id) {
		super(name + "_icon", id, false, 0x88A3BE);
		setPotionName("potion." + name);
	}

	@Override
	public void performEffect(EntityLivingBase entity, int level) {
		if (entity.isInWater() && !entity.isRiding() && !(entity instanceof EntityPlayer player && player.capabilities.isFlying)) {
			entity.motionX *= DRAG / NORMAL_DRAG;
			entity.motionZ *= DRAG / NORMAL_DRAG;
		}
	}

	@Override
	public boolean isReady(int duration, int level) {
		return true;
	}
}
