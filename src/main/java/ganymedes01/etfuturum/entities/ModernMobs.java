package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntitySkeleton;

/**
 * Tells the mobs of the game and of this mod from those of other mods, whose behavior stays as it was.
 */
public final class ModernMobs {

	private static final String GAME = "net.minecraft.entity.";
	private static final String THIS_MOD = "ganymedes01.etfuturum.";
	/**
	 * EnderIO can put this in the place of every wither skeleton.
	 */
	private static final String ENDER_IO_WITHER_SKELETON = "crazypants.enderio.entity.EntityWitherSkeleton";
	private static final double TOLERANCE = 0.001D;

	private ModernMobs() {
	}

	/**
	 * @return If it is one of the game or of this mod, and not a subclass of another mod, unless that only stands in for one of the game
	 */
	public static boolean isKnown(Entity mob) {
		String name = mob.getClass().getName();
		return name.startsWith(GAME) || name.startsWith(THIS_MOD) || name.equals(ENDER_IO_WITHER_SKELETON);
	}

	/**
	 * @return The class of the mob, or of the one of the game that it stands in for
	 */
	public static Class<?> getType(Entity mob) {
		return isStandIn(mob) ? EntitySkeleton.class : mob.getClass();
	}

	/**
	 * @return If another mod has put it in the place of a mob of the game
	 */
	public static boolean isStandIn(Entity mob) {
		return mob instanceof EntitySkeleton && mob.getClass().getName().equals(ENDER_IO_WITHER_SKELETON);
	}

	/**
	 * Attributes are saved with mobs, so the ones of old worlds keep what they had before unless this changes it.
	 */
	public static void updateSavedAttribute(EntityLivingBase mob, IAttribute attribute, double old, double current) {
		IAttributeInstance instance = mob.getEntityAttribute(attribute);
		if (Math.abs(instance.getBaseValue() - old) < TOLERANCE) {
			instance.setBaseValue(current);
		}
	}
}
