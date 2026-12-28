package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * How well mobs see someone that they look for: sneaking, invisibility and the head of their own kind bring the range down.
 */
public final class MobVisibility {

	/** Closer than this, mobs always notice their targets. */
	private static final double MIN_RANGE = 2;
	private static final double SNEAKING = 0.8D;
	private static final double INVISIBLE = 0.7D;
	private static final double MIN_ARMOR = 0.1D;
	private static final double DISGUISED = 0.5D;

	private static final int HEAD = 4;
	private static final int SKELETON_SKULL = 0;
	private static final int ZOMBIE_HEAD = 2;
	private static final int CREEPER_HEAD = 4;

	private MobVisibility() {
	}

	/**
	 * @return How near the target has to be for the mob to notice it
	 */
	public static double getRange(Entity mob, EntityLivingBase target, double range) {
		double visibility = 1;
		if (target.isSneaking()) {
			visibility *= SNEAKING;
		}
		if (target.isInvisible()) {
			visibility *= INVISIBLE * Math.max(MIN_ARMOR, getArmorCover(target));
		}
		if (isDisguise(mob, target.getEquipmentInSlot(HEAD))) {
			visibility *= DISGUISED;
		}
		return Math.max(range * visibility, MIN_RANGE);
	}

	private static double getArmorCover(EntityLivingBase target) {
		int pieces = 0;
		for (int slot = 1; slot <= HEAD; slot++) {
			if (target.getEquipmentInSlot(slot) != null) {
				pieces++;
			}
		}
		return pieces / (double) HEAD;
	}

	private static boolean isDisguise(Entity mob, ItemStack head) {
		if (head == null) {
			return false;
		}
		if (mob instanceof EntityAbstractPiglin) {
			return PiglinItems.isPiglinHead(head);
		}
		if (head.getItem() != Items.skull) {
			return false;
		}
		return switch (head.getItemDamage()) {
			case SKELETON_SKULL -> mob.getClass() == EntitySkeleton.class && ((EntitySkeleton) mob).getSkeletonType() == 0;
			case ZOMBIE_HEAD -> mob.getClass() == EntityZombie.class && !((EntityZombie) mob).isVillager();
			case CREEPER_HEAD -> mob.getClass() == EntityCreeper.class;
			default -> false;
		};
	}
}
