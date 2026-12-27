package ganymedes01.etfuturum.world.nether.biome;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.init.Blocks;

public class BiomeCrimsonForest extends NetherBiomeBase {

	public BiomeCrimsonForest(int id) {
		super(id);
		this.setColor(0xFA9418);
		fogSkyColor = 0x330303;
		this.topBlock = ModBlocks.NYLIUM.get();
		this.fillerBlock = Blocks.netherrack;
	}
}
