package ganymedes01.etfuturum.gamerule;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

import java.util.List;

/**
 * Hurts mobs that are pushed by too many others.
 */
public class EntityCramming {

	public static final DamageSource DAMAGE = new DamageSource("etfuturum.cramming").setDamageBypassesArmor();
	private static final float AMOUNT = 6;

	private EntityCramming() {
	}

	/**
	 * @param entities All that touch the entity
	 */
	public static void check(EntityLivingBase entity, List<?> entities) {
		if (entity.worldObj.isRemote || entity.getHealth() <= 0 || entity.getRNG().nextInt(4) != 0) {
			return;
		}
		int limit = ModernGameRule.ENTITY_CRAMMING.getNumber(entity.worldObj);
		if (limit <= 0 || entities.size() < limit) {
			return;
		}
		int count = 0;
		for (Object other : entities) {
			//Those that are dying still take up space, but the others should not die because of them
			if (((Entity) other).canBePushed() && ((Entity) other).ridingEntity == null && !(other instanceof EntityLivingBase living && living.getHealth() <= 0)) {
				count++;
			}
		}
		if (count >= limit) {
			entity.attackEntityFrom(DAMAGE, AMOUNT);
		}
	}
}
