package ganymedes01.etfuturum.potion;

import ganymedes01.etfuturum.api.elytra.IElytraPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionHelper;

public class PotionSlowFalling extends ModPotions {

	/** Makes an awkward potion one with the first three bits, which is one of the two combinations that 1.7.10 doesn't use. */
	public static final String INGREDIENT = "+0+1+2-3&4-4+13";
	private static final String REQUIREMENTS = "0 & 1 & 2 & !3 & 2+6";
	/** How much slower gravity is, after the drag of the air. */
	private static final double LIFT = 0.07D * 0.98D;

	protected PotionSlowFalling(String name, int id) {
		super(name + "_icon", id, false, 0xF3CFB9);
		setPotionName("potion." + name);
		setEffectiveness(0.5D);
		PotionHelper.potionRequirements.put(id, REQUIREMENTS);
	}

	@Override
	public void performEffect(EntityLivingBase entity, int level) {
		entity.fallDistance = 0;
		if (entity.motionY > 0 || entity.isInWater() || entity.handleLavaMovement() || entity.isOnLadder() || entity.isRiding() || entity instanceof EntityPlayer player && player.capabilities.isFlying
				|| entity instanceof IElytraPlayer glider && glider.etfu$isElytraFlying()) {
			return;
		}
		entity.motionY += LIFT;
	}

	@Override
	public boolean isReady(int duration, int level) {
		return true;
	}

	@Override
	public boolean hasPacket() {
		return true;
	}
}
