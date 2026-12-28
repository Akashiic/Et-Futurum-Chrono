package ganymedes01.etfuturum.api.mappings;

import ganymedes01.etfuturum.core.utils.LootBonus;
import net.minecraft.item.Item;

import java.util.Random;

public class RawOreDropMapping extends RegistryMapping<Item> {

	private static final int MIN_EXTRA = 2;
	private static final int MAX_EXTRA = 5;

	private boolean exdrops;

	/**
	 * Used by raw ores to keep a registry of what block drops which raw ores.
	 * Args:
	 * ore: Item to drop
	 * meta: Meta
	 */
	public RawOreDropMapping(Item ore, int meta) {
		super(ore, meta);
	}

	public boolean getDropsExtra() {
		return exdrops;
	}

	public void setDropsExtra(boolean exdrops) {
		this.exdrops = exdrops;
	}

	public int getDropAmount(Random rand, int fortune) {
		return LootBonus.ore(rand, getDropsExtra() ? MIN_EXTRA + rand.nextInt(MAX_EXTRA - MIN_EXTRA + 1) : 1, fortune);
	}

	@Override
	public boolean equals(Object o) {
		return ((RawOreDropMapping) o).exdrops == exdrops && super.equals(o);
	}
}