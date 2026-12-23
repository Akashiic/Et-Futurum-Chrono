package ganymedes01.etfuturum.client.renderer.block;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import ganymedes01.etfuturum.blocks.BlockSculkShrieker;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Half a block with a hollow part on top of it.
 */
@ThreadSafeISBRH(perThread = false)
public class BlockSculkShriekerRenderer extends BlockModelBase {

	private static final double MIN = 1;
	private static final double MAX = 15;
	private static final double MIN_Y = 8;
	/**
	 * How far the inner sides are away from the outer ones
	 */
	private static final double INSET = 0.02D;

	public BlockSculkShriekerRenderer(int modelID) {
		super(modelID);
	}

	@Override
	protected void renderInventoryModel(Block block, int meta, int modelId, RenderBlocks renderer, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
		renderStandardInventoryCube(block, meta, modelId, renderer, 0, 0, 0, 1, 0.5D, 1);
		renderHollowPart((BlockSculkShrieker) block, 0, 0, 0, false);
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		renderStandardWorldCube(world, x, y, z, block, modelId, renderer, 0, 0, 0, 1, 0.5D, 1);
		if (!renderer.hasOverrideBlockTexture()) { //Otherwise only the cracks of the lower half
			Tessellator.instance.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
			renderHollowPart((BlockSculkShrieker) block, x, y, z, true);
		}
		return true;
	}

	private static void renderHollowPart(BlockSculkShrieker block, double x, double y, double z, boolean shade) {
		IIcon side = block.getIcon(2, 0);
		IIcon top = block.getRimIcon();
		renderZSide(side, ForgeDirection.NORTH, x, y, z, MIN, shade);
		renderZSide(side, ForgeDirection.NORTH, x, y, z, MAX - INSET, shade);
		renderZSide(side, ForgeDirection.SOUTH, x, y, z, MAX, shade);
		renderZSide(side, ForgeDirection.SOUTH, x, y, z, MIN + INSET, shade);
		renderXSide(side, ForgeDirection.WEST, x, y, z, MIN, shade);
		renderXSide(side, ForgeDirection.WEST, x, y, z, MAX - INSET, shade);
		renderXSide(side, ForgeDirection.EAST, x, y, z, MAX, shade);
		renderXSide(side, ForgeDirection.EAST, x, y, z, MIN + INSET, shade);

		prepare(ForgeDirection.UP, shade);
		renderPixelQuad(top, x, y, z, 1, 1, 15, 15, MIN, MAX, MIN, MIN, MAX, MAX, MAX, MAX, MAX, MAX, MAX, MIN);
		prepare(ForgeDirection.DOWN, shade);
		double minY = MAX - INSET;
		renderPixelQuad(top, x, y, z, 1, 1, 15, 15, MIN, minY, MAX, MIN, minY, MIN, MAX, minY, MIN, MAX, minY, MAX);
	}

	private static void renderZSide(IIcon icon, ForgeDirection dir, double x, double y, double z, double sideZ, boolean shade) {
		double left = dir == ForgeDirection.NORTH ? MAX : MIN;
		double right = MIN + MAX - left;
		prepare(dir, shade);
		renderPixelQuad(icon, x, y, z, 1, 1, 15, 8, left, MAX, sideZ, left, MIN_Y, sideZ, right, MIN_Y, sideZ, right, MAX, sideZ);
	}

	private static void renderXSide(IIcon icon, ForgeDirection dir, double x, double y, double z, double sideX, boolean shade) {
		double left = dir == ForgeDirection.WEST ? MIN : MAX;
		double right = MIN + MAX - left;
		prepare(dir, shade);
		renderPixelQuad(icon, x, y, z, 1, 1, 15, 8, sideX, MAX, left, sideX, MIN_Y, left, sideX, MIN_Y, right, sideX, MAX, right);
	}

	private static void prepare(ForgeDirection dir, boolean shade) {
		if (shade) {
			float color = dir.offsetY > 0 ? 1.0F : dir.offsetY < 0 ? 0.5F : dir.offsetZ != 0 ? 0.8F : 0.6F;
			Tessellator.instance.setColorOpaque_F(color, color, color);
		} else {
			Tessellator.instance.setNormal(dir.offsetX, dir.offsetY, dir.offsetZ);
		}
	}
}
