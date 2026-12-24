package ganymedes01.etfuturum.entities;

import net.minecraft.entity.IEntityLivingData;

import java.util.Random;

/**
 * Added to vanilla squids, so some of them are babies.
 */
public interface IGrowingSquid {

	int BABY_AGE = -24000;

	int etfuturum$getAge();

	/**
	 * @param age Below 0 for babies, it goes up in each tick
	 */
	void etfuturum$setAge(int age);

	/**
	 * Squids that spawn together. The first one is never a baby.
	 */
	class GroupData implements IEntityLivingData {

		private static final float BABY_CHANCE = 0.05F;

		public static IEntityLivingData join(IGrowingSquid squid, Random random, IEntityLivingData group) {
			if (group == null) {
				return new GroupData();
			}
			if (group instanceof GroupData && random.nextFloat() <= BABY_CHANCE) {
				squid.etfuturum$setAge(BABY_AGE);
			}
			return group;
		}
	}
}
