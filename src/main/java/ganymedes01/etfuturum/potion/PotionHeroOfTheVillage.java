package ganymedes01.etfuturum.potion;

import net.minecraft.entity.EntityLivingBase;

/**
 * Does nothing by itself, villagers react to it.
 */
public class PotionHeroOfTheVillage extends ModPotions {

	protected PotionHeroOfTheVillage(String name, int id) {
		super("hero_of_the_village_icon", id, false, 0x44FF44);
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
