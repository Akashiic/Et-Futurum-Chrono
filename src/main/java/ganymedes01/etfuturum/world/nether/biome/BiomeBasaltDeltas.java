package ganymedes01.etfuturum.world.nether.biome;

import ganymedes01.etfuturum.ModBlocks;

public class BiomeBasaltDeltas extends NetherBiomeBase {
	public BiomeBasaltDeltas(int id) {
		super(id);
		fogSkyColor = 0x685F70;
		topBlock = ModBlocks.BLACKSTONE.get();
		fillerBlock = ModBlocks.BASALT.get();
	}
}
