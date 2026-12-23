package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.tileentities.TileEntityTestInstance;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Loads a structure with test blocks and runs the test in it.
 */
public class BlockTestInstance extends BlockOperator {

	public BlockTestInstance() {
		super("test_instance_block", "test_instance_block");
	}

	@Override
	public TileEntity createTileEntity(World world, int meta) {
		return new TileEntityTestInstance();
	}
}
