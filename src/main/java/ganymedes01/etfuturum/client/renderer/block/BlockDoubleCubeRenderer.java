package ganymedes01.etfuturum.client.renderer.block;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

@ThreadSafeISBRH(perThread = false)
public class BlockDoubleCubeRenderer extends BlockModelBase {

	private final float innerSizeMax;
	private final float innerSizeMin;

	public BlockDoubleCubeRenderer(int secondSize, int modelID) {
		super(modelID);
		innerSizeMax = secondSize * 0.0625F;
		innerSizeMin = (16 - secondSize) * 0.0625F;
	}

	@Override
	protected void renderStandardInventoryCube(Block block, int meta, int modelID, RenderBlocks renderer, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
		super.renderStandardInventoryCube(block, meta, modelID, renderer, innerSizeMin, innerSizeMin, innerSizeMin, innerSizeMax, innerSizeMax, innerSizeMax);
		renderer.setOverrideBlockTexture(getOuterIcon(block, meta));
		super.renderStandardInventoryCube(block, meta, modelID, renderer, minX, minY, minZ, maxX, maxY, maxZ);
		renderer.clearOverrideBlockTexture();
	}

	/**
	 * All sides of the outer cube have the texture of the bottom.
	 */
	private static IIcon getOuterIcon(Block block, int meta) {
		return block.getIcon(0, meta);
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		renderer.setRenderBounds(innerSizeMin, innerSizeMin, innerSizeMin, innerSizeMax, innerSizeMax, innerSizeMax);
		renderer.renderAllFaces = true;
		renderer.renderStandardBlock(block, x, y, z);
		renderer.renderAllFaces = false;
		renderer.setRenderBounds(0, 0, 0, 1, 1, 1);
		if (renderer.hasOverrideBlockTexture()) {
			return renderer.renderStandardBlock(block, x, y, z);
		}
		renderer.setOverrideBlockTexture(getOuterIcon(block, world.getBlockMetadata(x, y, z)));
		boolean rendered = renderer.renderStandardBlock(block, x, y, z);
		renderer.clearOverrideBlockTexture();
		return rendered;
	}
}
