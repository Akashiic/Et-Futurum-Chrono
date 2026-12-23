package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Dies if it has no water next to it.
 */
public class BlockCoralBlock extends BaseSubtypesBlock {

	private final boolean dead;

	public BlockCoralBlock(boolean dead) {
		super(Material.rock, CoralTypes.getNames("coral_block", dead));
		this.dead = dead;
		setHardness(1.5F);
		setResistance(10);
		setToolClass("pickaxe", 0);
		setBlockSound(dead ? Block.soundTypePiston : ModSounds.soundCoralBlock);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		if (!dead) {
			CoralTypes.dieLaterWithoutWater(world, x, y, z, this);
		}
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!dead) {
			CoralTypes.dieLaterWithoutWater(world, x, y, z, this);
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (!dead) {
			CoralTypes.dieWithoutWater(world, x, y, z, ModBlocks.DEAD_CORAL_BLOCK.get());
		}
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return ModBlocks.DEAD_CORAL_BLOCK.getItem();
	}
}
