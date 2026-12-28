package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.handlers.AnimalVariantEvents;
import ganymedes01.etfuturum.storage.AnimalVariant;
import net.minecraft.entity.Entity;

import java.util.Random;

/**
 * Sheep are mostly brown where it is warm and black where it is cold. The colors are the metadata of wool.
 */
public final class SheepColors {

	private static final int WHITE = 0;
	private static final int PINK = 6;
	private static final int GRAY = 7;
	private static final int LIGHT_GRAY = 8;
	private static final int BROWN = 12;
	private static final int BLACK = 15;

	private static final int UNCOMMON = 5;
	private static final int RARE = 3;
	private static final int PINK_CHANCE = 500;

	private SheepColors() {
	}

	public static int getForBiome(Entity sheep, Random random) {
		String climate = AnimalVariantEvents.getClimate(sheep);
		if (climate.equals(AnimalVariant.WARM)) {
			return choose(random, BROWN, BLACK, GRAY, LIGHT_GRAY, WHITE);
		}
		if (climate.equals(AnimalVariant.COLD)) {
			return choose(random, BLACK, BROWN, LIGHT_GRAY, GRAY, WHITE);
		}
		return choose(random, WHITE, BROWN, BLACK, GRAY, LIGHT_GRAY);
	}

	private static int choose(Random random, int common, int rare, int... uncommon) {
		int value = random.nextInt(100);
		if (value < uncommon.length * UNCOMMON) {
			return uncommon[value / UNCOMMON];
		}
		if (value < uncommon.length * UNCOMMON + RARE) {
			return rare;
		}
		return random.nextInt(PINK_CHANCE) == 0 ? PINK : common;
	}
}
