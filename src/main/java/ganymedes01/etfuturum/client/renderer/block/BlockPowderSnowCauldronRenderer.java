package ganymedes01.etfuturum.client.renderer.block;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockPowderSnowCauldron;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

@ThreadSafeISBRH(perThread = false)
public class BlockPowderSnowCauldronRenderer extends BlockCauldronBaseRenderer {

	public BlockPowderSnowCauldronRenderer(int modelID) {
		super(modelID);
		set2DInventory();
	}

	@Override
	public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		super.renderWorldBlock(world, x, y, z, block, modelId, renderer);
		float height = BlockPowderSnowCauldron.getContentHeight(world.getBlockMetadata(x, y, z));
		renderer.renderFaceYPos(block, x, y - 1.0F + height, z, ModBlocks.POWDER_SNOW.get().getIcon(1, 0));
		return true;
	}
}
