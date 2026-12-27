package ganymedes01.etfuturum.world.nether.biome;

import net.minecraft.init.Blocks;

public class BiomeSoulSandValley extends NetherBiomeBase {
	public BiomeSoulSandValley(int id) {
		super(id);
		fogSkyColor = 0x1B4745;
		this.topBlock = Blocks.soul_sand;
		this.fillerBlock = Blocks.soul_sand;
	}
}
