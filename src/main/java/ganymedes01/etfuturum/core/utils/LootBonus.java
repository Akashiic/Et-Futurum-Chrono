package ganymedes01.etfuturum.core.utils;

import java.util.Random;

/**
 * The formulas that the newest version uses for what fortune adds.
 */
public final class LootBonus {

	private LootBonus() {
	}

	/**
	 * @param count What drops without fortune
	 */
	public static int ore(Random rand, int count, int fortune) {
		return fortune > 0 ? count * Math.max(1, rand.nextInt(fortune + 2)) : count;
	}

	/**
	 * @param multiplier How many more each level can add
	 */
	public static int uniform(Random rand, int count, int fortune, int multiplier) {
		return fortune > 0 ? count + rand.nextInt(fortune * multiplier + 1) : count;
	}
}
