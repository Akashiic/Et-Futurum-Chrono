package ganymedes01.etfuturum.world.nether.biome;

import ganymedes01.etfuturum.world.nether.biome.decorator.SoulSandValleyDecorator;
import net.minecraft.init.Blocks;

public class BiomeSoulSandValley extends NetherBiomeBase {
	public BiomeSoulSandValley(int id) {
		super(id, new SoulSandValleyDecorator());
		fogSkyColor = 0x1B4745;
		this.topBlock = Blocks.soul_sand;
		this.fillerBlock = Blocks.soul_sand;
	}
}
