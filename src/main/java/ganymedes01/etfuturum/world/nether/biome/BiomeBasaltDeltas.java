package ganymedes01.etfuturum.world.nether.biome;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.world.nether.biome.decorator.BasaltDeltasDecorator;

public class BiomeBasaltDeltas extends NetherBiomeBase {
	public BiomeBasaltDeltas(int id) {
		super(id, new BasaltDeltasDecorator());
		fogSkyColor = 0x685F70;
		topBlock = ModBlocks.BLACKSTONE.get();
		fillerBlock = ModBlocks.BASALT.get();
	}
}
