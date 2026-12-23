package ganymedes01.etfuturum.client.renderer.block;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import ganymedes01.etfuturum.blocks.BlockCalibratedSculkSensor;
import ganymedes01.etfuturum.blocks.BlockSculkSensor;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

/**
 * Renders both kinds of sculk sensors: half a block with four tendrils, the calibrated one also has an amethyst crystal in the middle.
 */
@ThreadSafeISBRH(perThread = false)
public class BlockSculkSensorRenderer extends BlockModelBase {

	/**
	 * The start and end of each tendril in pixels, the texture goes from the first point to the second one
	 */
	private static final double[][] TENDRILS = {
			{5.83D, 0.17D, 0.17D, 5.83D},
			{10.17D, 0.17D, 15.83D, 5.83D},
			{10.17D, 15.83D, 15.83D, 10.17D},
			{5.83D, 15.83D, 0.17D, 10.17D}
	};
	private static final int FULL_BRIGHTNESS = 0xF000F0;
	/**
	 * For the south, west, north and east side. The texture is made for sensors that point north.
	 */
	private static final int[] TOP_ROTATIONS = {3, 2, 0, 1};

	public BlockSculkSensorRenderer(int modelID) {
		super(modelID);
	}

	@Override
	protected void renderInventoryModel(Block block, int meta, int modelId, RenderBlocks renderer, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
		renderer.uvRotateTop = getTopRotation(block, meta);
		renderStandardInventoryCube(block, meta, modelId, renderer, 0, 0, 0, 1, 0.5D, 1);
		renderer.uvRotateTop = 0;
		Tessellator.instance.setNormal(0.0F, 1.0F, 0.0F);
		renderTendrils(((BlockSculkSensor) block).getTendrilIcon(meta), 0, 0, 0);
		if (block instanceof BlockCalibratedSculkSensor) {
			renderAmethyst(((BlockCalibratedSculkSensor) block).getAmethystIcon(), 0, 0, 0);
		}
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		int meta = world.getBlockMetadata(x, y, z);
		renderer.uvRotateTop = getTopRotation(block, meta);
		renderStandardWorldCube(world, x, y, z, block, modelId, renderer, 0, 0, 0, 1, 0.5D, 1);
		renderer.uvRotateTop = 0;
		if (renderer.hasOverrideBlockTexture()) { //Only the cracks of the base
			return true;
		}

		Tessellator tessellator = Tessellator.instance;
		int brightness = block.getMixedBrightnessForBlock(world, x, y, z);
		tessellator.setBrightness(BlockSculkSensor.isActive(meta) ? FULL_BRIGHTNESS : brightness);
		tessellator.setColorOpaque_F(0.8F, 0.8F, 0.8F);
		renderTendrils(((BlockSculkSensor) block).getTendrilIcon(meta), x, y, z);
		if (block instanceof BlockCalibratedSculkSensor) {
			tessellator.setBrightness(brightness);
			tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
			renderAmethyst(((BlockCalibratedSculkSensor) block).getAmethystIcon(), x, y, z);
		}
		return true;
	}

	private static int getTopRotation(Block block, int meta) {
		return block instanceof BlockCalibratedSculkSensor ? TOP_ROTATIONS[meta >> 2 & 3] : 0;
	}

	private static void renderTendrils(IIcon icon, double x, double y, double z) {
		for (double[] tendril : TENDRILS) {
			renderDoubleSidedQuad(icon, x, y, z, 4, 8, 12, 16, tendril[0], tendril[1], tendril[2], tendril[3], 8, 16);
		}
	}

	private static void renderAmethyst(IIcon icon, double x, double y, double z) {
		renderDoubleSidedQuad(icon, x, y, z, 0, 4, 16, 16, 0, 0, 16, 16, 8, 20);
		renderDoubleSidedQuad(icon, x, y, z, 0, 4, 16, 16, 0, 16, 16, 0, 8, 20);
	}

	private static void renderDoubleSidedQuad(IIcon icon, double x, double y, double z, double startU, double startV, double endU, double endV,
											  double startX, double startZ, double endX, double endZ, double minY, double maxY) {
		renderPixelQuad(icon, x, y, z, startU, startV, endU, endV, startX, maxY, startZ, startX, minY, startZ, endX, minY, endZ, endX, maxY, endZ);
		renderPixelQuad(icon, x, y, z, endU, startV, startU, endV, endX, maxY, endZ, endX, minY, endZ, startX, minY, startZ, startX, maxY, startZ);
	}
}
