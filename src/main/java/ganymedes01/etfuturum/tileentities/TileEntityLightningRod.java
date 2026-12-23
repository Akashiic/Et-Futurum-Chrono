package ganymedes01.etfuturum.tileentities;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/**
 * Has no data. It only exists so the lightning rods that are loaded can be found in {@link World#loadedTileEntityList},
 * which only contains tile entities that can update.
 */
public class TileEntityLightningRod extends TileEntity {

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
		return oldBlock != newBlock;
	}
}
