package ganymedes01.etfuturum.entities;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;

/**
 * Remembers how many animals of a group have spawned, because the first one is never a baby.
 */
public class AgeableGroupData implements IEntityLivingData {

	private static final int BABY_AGE = -24000;

	private final float babyChance;
	private int size;

	protected AgeableGroupData(float babyChance) {
		this.babyChance = babyChance;
	}

	/**
	 * Adds an animal to its group, and makes it a baby by chance. Call it at the end of onSpawnWithEgg.
	 *
	 * @param group      The group the animal belongs to, or null if it is the first one
	 * @param babyChance How likely each animal after the first one is a baby
	 * @return What onSpawnWithEgg has to return
	 */
	public static IEntityLivingData join(EntityAgeable animal, IEntityLivingData group, float babyChance) {
		AgeableGroupData data = group instanceof AgeableGroupData ageableGroup ? ageableGroup : new AgeableGroupData(babyChance);
		if (data.size > 0 && animal.getRNG().nextFloat() <= data.babyChance) {
			animal.setGrowingAge(BABY_AGE);
		}
		data.size++;
		return data;
	}
}
