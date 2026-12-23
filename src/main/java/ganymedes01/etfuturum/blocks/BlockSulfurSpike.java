package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockSulfurSpike extends BaseSpeleothem {

	private static final int MAX_GROWTH_LENGTH = 2;

	public BlockSulfurSpike() {
		super(Material.rock, "sulfur_spike", ModSounds.soundSulfurSpike);
		this.setHardness(1.5F);
		this.setResistance(5F);
		this.setHarvestLevel("pickaxe", 0);
	}

	@Override
	protected Block getBlockToGrowOn() {
		return ModBlocks.SULFUR.get();
	}

	@Override
	protected int getMaxGrowthLength() {
		return MAX_GROWTH_LENGTH;
	}

	@Override
	public String getLandingSound() {
		return Reference.MODERN_ASSET_VER + ":block.sulfur_spike.land";
	}
}
