package ganymedes01.etfuturum.potion;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;

/**
 * Does nothing by itself: trial spawners and villages react to it, and raids start when their omen ends.
 */
public class PotionOmen extends ModPotions {

	private final String sound;

	protected PotionOmen(String name, String icon, int id, int color) {
		super(icon, id, false, color);
		setPotionName("potion." + name);
		sound = Reference.MCAssetVer + ":event.mob_effect." + name;
	}

	/**
	 * Runs when an entity gets the effect.
	 */
	@Override
	public void applyAttributesModifiersToEntity(EntityLivingBase entity, BaseAttributeMap attributes, int level) {
		super.applyAttributesModifiersToEntity(entity, attributes, level);
		if (!entity.worldObj.isRemote) {
			entity.worldObj.playSoundAtEntity(entity, sound, 1.0F, 1.0F);
		}
	}

	@Override
	public void performEffect(EntityLivingBase entity, int level) {
	}

	@Override
	public boolean isReady(int duration, int level) {
		return false;
	}
}
