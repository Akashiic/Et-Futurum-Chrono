package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.tileentities.TileEntityStructureBlock;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Saves and loads structures. The metadata is 1 plus the number of the mode, 0 is the item.
 */
public class BlockStructureBlock extends BlockOperator {

	public BlockStructureBlock() {
		super("structure_block", "structure_block", "structure_block_save", "structure_block_load", "structure_block_corner", "structure_block_data");
	}

	public static TileEntityStructureBlock.Mode getMode(int meta) {
		return meta < 1 || meta > TileEntityStructureBlock.Mode.VALUES.length ? TileEntityStructureBlock.Mode.LOAD : TileEntityStructureBlock.Mode.VALUES[meta - 1];
	}

	public static void setMode(World world, int x, int y, int z, TileEntityStructureBlock.Mode mode) {
		world.setBlockMetadataWithNotify(x, y, z, mode.ordinal() + 1, 3);
	}

	@Override
	public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
		return TileEntityStructureBlock.Mode.LOAD.ordinal() + 1;
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TileEntityStructureBlock tile) {
			tile.setPowered(world.isBlockIndirectlyGettingPowered(x, y, z));
		}
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityStructureBlock();
	}
}
