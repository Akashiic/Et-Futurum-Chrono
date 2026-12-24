package ganymedes01.etfuturum.potion;

import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;

/**
 * Keeps the air that someone under water still has, but doesn't refill it.
 */
public class PotionBreathOfTheNautilus extends ModPotions {

	private static final int FULL_AIR = 300;

	protected PotionBreathOfTheNautilus(String name, int id) {
		super(name + "_icon", id, false, 0x00FFEE);
		setPotionName("potion." + name);
	}

	/**
	 * Gives back the air that was used in this tick, which is less often with respiration.
	 */
	@Override
	public void performEffect(EntityLivingBase entity, int level) {
		if (entity.isInsideOfMaterial(Material.water) && !entity.canBreatheUnderwater() && !entity.isPotionActive(waterBreathing) && entity.getAir() < FULL_AIR
				&& entity.getRNG().nextInt(EnchantmentHelper.getRespiration(entity) + 1) == 0) {
			entity.setAir(entity.getAir() + 1);
		}
	}

	@Override
	public boolean isReady(int duration, int level) {
		return true;
	}
}
