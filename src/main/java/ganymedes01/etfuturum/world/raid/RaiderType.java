package ganymedes01.etfuturum.world.raid;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityEvoker;
import ganymedes01.etfuturum.entities.EntityPillager;
import ganymedes01.etfuturum.entities.EntityRavager;
import ganymedes01.etfuturum.entities.EntityVindicator;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.Random;
import java.util.function.Function;

/**
 * Who comes with a wave, and how many of them. The first number is for a wave that doesn't exist.
 */
enum RaiderType {
	VINDICATOR(EntityVindicator::new, 0, 0, 2, 0, 1, 4, 2, 5),
	EVOKER(EntityEvoker::new, 0, 0, 0, 0, 0, 1, 1, 2),
	PILLAGER(EntityPillager::new, 0, 4, 3, 3, 4, 4, 4, 2),
	WITCH(EntityWitch::new, 0, 0, 0, 0, 3, 0, 0, 1),
	RAVAGER(EntityRavager::new, 0, 0, 0, 1, 0, 1, 0, 2);

	static final RaiderType[] VALUES = values();

	private final Function<World, EntityCreature> constructor;
	private final int[] counts;

	RaiderType(Function<World, EntityCreature> constructor, int... counts) {
		this.constructor = constructor;
		this.counts = counts;
	}

	boolean isEnabled() {
		return switch (this) {
			case VINDICATOR -> ConfigEntities.enableVindicators;
			case EVOKER -> ConfigEntities.enableEvokers;
			case PILLAGER -> ConfigEntities.enablePillagers;
			case RAVAGER -> ConfigEntities.enableRavagers;
			case WITCH -> true;
		};
	}

	/**
	 * @return If there is anyone who comes with the first waves
	 */
	static boolean isAnyEnabled() {
		return ConfigEntities.enableVindicators || ConfigEntities.enablePillagers;
	}

	EntityCreature create(World world) {
		return constructor.apply(world);
	}

	int getCount(int wave) {
		return counts[Math.min(wave, counts.length - 1)];
	}

	int getBonusCount(Random random, int wave, EnumDifficulty difficulty, boolean isBonusWave) {
		boolean isEasy = difficulty == EnumDifficulty.EASY;
		int most = switch (this) {
			case VINDICATOR, PILLAGER -> isEasy || difficulty == EnumDifficulty.NORMAL ? 1 : 2;
			case WITCH -> isEasy || wave <= 2 || wave == 4 ? 0 : 1;
			case RAVAGER -> !isEasy && isBonusWave ? 1 : 0;
			case EVOKER -> 0;
		};
		return most > 0 ? random.nextInt(most + 1) : 0;
	}
}
