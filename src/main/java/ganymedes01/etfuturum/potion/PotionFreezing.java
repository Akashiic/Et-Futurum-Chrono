package ganymedes01.etfuturum.potion;

import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.potion.PotionHelper;

import java.util.UUID;

/**
 * Freezes like powder snow and slows more and more down.
 */
public class PotionFreezing extends ModPotions {

	/** Makes an awkward potion one with the first four bits, which is the last combination that is free. */
	public static final String INGREDIENT = "+0+1+2+3&4-4+13";
	private static final String REQUIREMENTS = "0 & 1 & 2 & 3 & 3+6";
	private static final UUID SLOWNESS_ID = UUID.fromString("8f8bd4c5-31c5-4d0c-9d5c-6a5f6a7f35d1");
	private static final double MAX_SLOWNESS = -0.05D;
	/** Each change of the speed is sent to the players around. */
	private static final int SLOWNESS_STEPS = 10;

	protected PotionFreezing(String name, int id) {
		super(name + "_icon", id, true, 0x9EEEEE);
		setPotionName("potion." + name);
		setEffectiveness(0.25D);
		PotionHelper.potionRequirements.put(id, REQUIREMENTS);
	}

	@Override
	public void applyAttributesModifiersToEntity(EntityLivingBase entity, BaseAttributeMap attributes, int level) {
		super.applyAttributesModifiersToEntity(entity, attributes, level);
		if (!entity.worldObj.isRemote) {
			entity.worldObj.playSoundAtEntity(entity, Reference.MCAssetVer + ":event.mob_effect.freezing", 1, 1);
		}
	}

	@Override
	public void removeAttributesModifiersFromEntity(EntityLivingBase entity, BaseAttributeMap attributes, int level) {
		super.removeAttributesModifiersFromEntity(entity, attributes, level);
		slowDown(entity, 0);
	}

	@Override
	public void performEffect(EntityLivingBase entity, int level) {
		BlockPowderSnow.freezeByEffect(entity);
		if (!entity.worldObj.isRemote) {
			slowDown(entity, BlockPowderSnow.getFrozenTicks(entity) * SLOWNESS_STEPS / BlockPowderSnow.TICKS_TO_FREEZE);
		}
	}

	private static void slowDown(EntityLivingBase entity, int steps) {
		IAttributeInstance speed = entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
		if (speed == null || entity.worldObj.isRemote) {
			return;
		}
		double amount = MAX_SLOWNESS * steps / SLOWNESS_STEPS;
		AttributeModifier old = speed.getModifier(SLOWNESS_ID);
		if (old == null ? steps == 0 : old.getAmount() == amount) {
			return;
		}
		if (old != null) {
			speed.removeModifier(old);
		}
		if (steps > 0) {
			speed.applyModifier(new AttributeModifier(SLOWNESS_ID, "Freezing", amount, 0).setSaved(false));
		}
	}

	@Override
	public boolean isReady(int duration, int level) {
		return true;
	}
}
