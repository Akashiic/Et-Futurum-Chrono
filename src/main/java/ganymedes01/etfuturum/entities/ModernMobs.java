package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

/**
 * Tells the mobs of the game and of this mod from those of other mods, whose behavior stays as it was.
 */
public final class ModernMobs {

	private static final String GAME = "net.minecraft.entity.";
	private static final String THIS_MOD = "ganymedes01.etfuturum.";
	private static final double TOLERANCE = 0.001D;

	private ModernMobs() {
	}

	/**
	 * @return If it is one of the game or of this mod, and not a subclass of another mod
	 */
	public static boolean isKnown(Entity mob) {
		String name = mob.getClass().getName();
		return name.startsWith(GAME) || name.startsWith(THIS_MOD);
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
