package ganymedes01.etfuturum.potion;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.mixins.early.glowing.EntityFlagInvoker;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;

/**
 * Shows an outline of the entity through walls, the client does that in
 * {@link ganymedes01.etfuturum.client.renderer.GlowOutlineRenderer}.
 */
public class PotionGlowing extends ModPotions {

	/**
	 * The same as in newer versions, unless elytra were moved to it.
	 */
	private static final int FLAG = ConfigMixins.enableElytra && ConfigFunctions.elytraDataWatcherFlag == 6 ? 7 : 6;

	protected PotionGlowing(String name, int id) {
		super(name + "_icon", id, false, 0x94A061);
		setPotionName("potion." + name);
	}

	/**
	 * Works on both sides, for entities that are seen by the client.
	 */
	public static boolean isGlowing(EntityLivingBase entity) {
		return ((EntityFlagInvoker) entity).etfuturum$getFlag(FLAG);
	}

	private static void setGlowing(EntityLivingBase entity, boolean glowing) {
		if (!entity.worldObj.isRemote && isGlowing(entity) != glowing) {
			((EntityFlagInvoker) entity).etfuturum$setFlag(FLAG, glowing);
		}
	}

	/**
	 * Also in each tick, because nothing is called for effects that are loaded.
	 */
	@Override
	public void performEffect(EntityLivingBase entity, int level) {
		setGlowing(entity, true);
	}

	@Override
	public boolean isReady(int duration, int level) {
		return true;
	}

	@Override
	public void applyAttributesModifiersToEntity(EntityLivingBase entity, BaseAttributeMap attributes, int level) {
		super.applyAttributesModifiersToEntity(entity, attributes, level);
		setGlowing(entity, true);
	}

	@Override
	public void removeAttributesModifiersFromEntity(EntityLivingBase entity, BaseAttributeMap attributes, int level) {
		super.removeAttributesModifiersFromEntity(entity, attributes, level);
		setGlowing(entity, false);
	}
}
