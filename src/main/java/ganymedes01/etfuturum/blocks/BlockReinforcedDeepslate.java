package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.world.IBlockAccess;

import java.util.Random;

public class BlockReinforcedDeepslate extends BaseColumnBlock {

	public BlockReinforcedDeepslate() {
		super(Material.rock, "reinforced_deepslate", "reinforced_deepslate_side", "reinforced_deepslate_top", "reinforced_deepslate_bottom");
		setBlockSound(ModSounds.soundDeepslate);
		setHardness(55.0F);
		setResistance(2000.0F); //1200 in the versions that don't divide it, same as obsidian
	}

	@Override
	public int quantityDropped(Random random) {
		return 0;
	}

	@Override
	protected boolean canSilkHarvest() {
		return false;
	}

	@Override
	public int getMobilityFlag() {
		return 2;
	}

	@Override
	public boolean canEntityDestroy(IBlockAccess world, int x, int y, int z, Entity entity) {
		return false;
	}
}
