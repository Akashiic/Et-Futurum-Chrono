package ganymedes01.etfuturum.entities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;

import java.util.Random;

/**
 * Foals can be better than both parents, and the difference between them matters.
 */
public final class HorseBreeding {

	private static final double SPREAD = 0.15D;

	private HorseBreeding() {
	}

	/**
	 * @param min The lowest value that horses have in nature
	 * @param max The highest one
	 */
	public static double getValue(EntityLivingBase parent, EntityLivingBase mate, IAttribute attribute, double min, double max, Random random) {
		double first = Math.max(min, Math.min(max, parent.getEntityAttribute(attribute).getBaseValue()));
		double second = Math.max(min, Math.min(max, mate.getEntityAttribute(attribute).getBaseValue()));
		double range = Math.abs(first - second) + SPREAD * (max - min) * 2;
		double quality = (random.nextDouble() + random.nextDouble() + random.nextDouble()) / 3 - 0.5D;
		double value = (first + second) / 2 + range * quality;
		//What goes over the limits is turned back
		return value > max ? 2 * max - value : value < min ? 2 * min - value : value;
	}
}
