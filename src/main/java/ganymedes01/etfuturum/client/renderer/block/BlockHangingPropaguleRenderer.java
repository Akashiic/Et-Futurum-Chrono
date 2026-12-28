package ganymedes01.etfuturum.client.renderer.block;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import ganymedes01.etfuturum.blocks.BlockHangingPropagule;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

@ThreadSafeISBRH(perThread = false)
public class BlockHangingPropaguleRenderer extends BlockModelBase {

	/**
	 * Half the width of a two pixel wide plane that is rotated by 45 degrees
	 */
	private static final double DIAGONAL = Math.sqrt(0.5D);
	private static final int[] MIN_Y = {13, 10, 7, 3, 0};

	public BlockHangingPropaguleRenderer(int modelID) {
		super(modelID);
		set2DInventory();
	}

	@Override
	public void renderInventoryBlock(Block block, int meta, int modelID, RenderBlocks renderer) {
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		int age = BlockHangingPropagule.getAge(world, x, y, z);
		IIcon icon = renderer.getBlockIconFromSideAndMetadata(block, 0, age);
		Tessellator.instance.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));

		float offsetX = (float) PlantOffset.HORIZONTAL.getX(x, z);
		float offsetZ = (float) PlantOffset.HORIZONTAL.getZ(x, z);
		Tessellator.instance.addTranslation(offsetX, 0, offsetZ);
		Tessellator.instance.setColorOpaque_F(1, 1, 1);
		renderCross(icon, x, y, z, 14, 16, 0, 0);
		renderCap(icon, x, y, z);
		if (age >= 2) {
			renderCross(icon, x, y, z, MIN_Y[age], 10, 3, MIN_Y[age]);
		}
		renderBox(icon, x, y, z, 13, 14, 2, 0, 3);
		if (age >= 1) {
			renderBox(icon, x, y, z, 10, 13, 7, 5, 10);
		}
		Tessellator.instance.addTranslation(-offsetX, 0, -offsetZ);
		return true;
	}

	private void renderCross(IIcon icon, int x, int y, int z, double minY, double maxY, double u, double v) {
		double min = 8 - DIAGONAL;
		double max = 8 + DIAGONAL;
		double maxV = v + maxY - minY;
		renderPixelQuad(icon, x, y, z, u, v, u + 2, maxV, min, maxY, min, min, minY, min, max, minY, max, max, maxY, max);
		renderPixelQuad(icon, x, y, z, u, v, u + 2, maxV, max, maxY, max, max, minY, max, min, minY, min, min, maxY, min);
		renderPixelQuad(icon, x, y, z, u, v, u + 2, maxV, min, maxY, max, min, minY, max, max, minY, min, max, maxY, min);
		renderPixelQuad(icon, x, y, z, u, v, u + 2, maxV, max, maxY, min, max, minY, min, min, minY, max, min, maxY, max);
	}

	/**
	 * The four small leaves that point outwards and slightly down.
	 */
	private void renderCap(IIcon icon, int x, int y, int z) {
		double inner = 14;
		double outer = 13.2D;
		renderCapLeaf(icon, x, y, z, 7, inner, 7, 7, outer, 5, 9, outer, 5, 9, inner, 7);
		renderCapLeaf(icon, x, y, z, 9, inner, 9, 9, outer, 11, 7, outer, 11, 7, inner, 9);
		renderCapLeaf(icon, x, y, z, 7, inner, 9, 5, outer, 9, 5, outer, 7, 7, inner, 7);
		renderCapLeaf(icon, x, y, z, 9, inner, 7, 11, outer, 7, 11, outer, 9, 9, inner, 9);
	}

	private void renderCapLeaf(IIcon icon, int x, int y, int z, double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4) {
		renderPixelQuad(icon, x, y, z, 8, 5, 10, 3, x1, y1, z1, x2, y2, z2, x3, y3, z3, x4, y4, z4);
		renderPixelQuad(icon, x, y, z, 6, 5, 8, 3, x4, y4, z4, x3, y3, z3, x2, y2, z2, x1, y1, z1);
	}

	private void renderBox(IIcon icon, int x, int y, int z, double minY, double maxY, double sideV, double topV, double bottomV) {
		Tessellator tessellator = Tessellator.instance;
		double endV = sideV + maxY - minY;
		tessellator.setColorOpaque_F(0.8F, 0.8F, 0.8F);
		renderPixelQuad(icon, x, y, z, 0, sideV, 2, endV, 9, maxY, 7, 9, minY, 7, 7, minY, 7, 7, maxY, 7);
		renderPixelQuad(icon, x, y, z, 0, sideV, 2, endV, 7, maxY, 9, 7, minY, 9, 9, minY, 9, 9, maxY, 9);
		tessellator.setColorOpaque_F(0.6F, 0.6F, 0.6F);
		renderPixelQuad(icon, x, y, z, 0, sideV, 2, endV, 7, maxY, 7, 7, minY, 7, 7, minY, 9, 7, maxY, 9);
		renderPixelQuad(icon, x, y, z, 0, sideV, 2, endV, 9, maxY, 9, 9, minY, 9, 9, minY, 7, 9, maxY, 7);
		tessellator.setColorOpaque_F(1, 1, 1);
		renderPixelQuad(icon, x, y, z, 0, topV, 2, topV + 2, 7, maxY, 7, 7, maxY, 9, 9, maxY, 9, 9, maxY, 7);
		tessellator.setColorOpaque_F(0.5F, 0.5F, 0.5F);
		renderPixelQuad(icon, x, y, z, 0, bottomV, 2, bottomV + 2, 7, minY, 9, 7, minY, 7, 9, minY, 7, 9, minY, 9);
	}
}
