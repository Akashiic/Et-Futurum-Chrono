package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.tileentities.TileEntityTestBlock;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Starts a test with a redstone signal, or tells the {@link BlockTestInstance} how it went when it gets one. The metadata is the number of the mode.
 */
public class BlockTestBlock extends BlockOperator {

	private static final int SIGNAL = 15;
	private static final int SIGNAL_DURATION = 2;

	public BlockTestBlock() {
		super("test_block", "test_block_start", "test_block_log", "test_block_fail", "test_block_accept");
	}

	public static TileEntityTestBlock.Mode getMode(int meta) {
		return TileEntityTestBlock.Mode.VALUES[meta < TileEntityTestBlock.Mode.VALUES.length ? meta : 0];
	}

	private static TileEntityTestBlock getTile(IBlockAccess world, int x, int y, int z) {
		return world.getTileEntity(x, y, z) instanceof TileEntityTestBlock tile ? tile : null;
	}

	@Override
	public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
		TileEntityTestBlock tile = getTile(world, x, y, z);
		if (!world.isRemote && tile != null && getMode(world.getBlockMetadata(x, y, z)) != TileEntityTestBlock.Mode.START) {
			tile.setPowered(world.isBlockIndirectlyGettingPowered(x, y, z));
		}
	}

	/**
	 * Has to be called after the redstone signal of a start block was turned on.
	 */
	public void sendSignal(World world, int x, int y, int z) {
		world.notifyBlocksOfNeighborChange(x, y, z, this);
		world.scheduleBlockUpdate(x, y, z, this, SIGNAL_DURATION);
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		TileEntityTestBlock tile = getTile(world, x, y, z);
		if (tile != null && getMode(world.getBlockMetadata(x, y, z)) == TileEntityTestBlock.Mode.START && tile.isTriggered()) {
			tile.reset();
			world.notifyBlocksOfNeighborChange(x, y, z, this);
		}
	}

	@Override
	public boolean canProvidePower() {
		return true;
	}

	@Override
	public boolean canConnectRedstone(IBlockAccess world, int x, int y, int z, int side) {
		return false;
	}

	@Override
	public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
		TileEntityTestBlock tile = getTile(world, x, y, z);
		return tile != null && tile.isTriggered() && getMode(world.getBlockMetadata(x, y, z)) == TileEntityTestBlock.Mode.START ? SIGNAL : 0;
	}

	@Override
	public boolean shouldCheckWeakPower(IBlockAccess world, int x, int y, int z, int side) {
		return ConfigFunctions.enableModernRedstone;
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityTestBlock();
	}
}
