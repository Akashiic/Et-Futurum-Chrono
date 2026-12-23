package ganymedes01.etfuturum.client.renderer.block;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import ganymedes01.etfuturum.blocks.IQuadModelBlock;
import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

/**
 * Renders the {@link QuadModel} of a block.
 */
@ThreadSafeISBRH(perThread = false)
public class BlockQuadModelRenderer extends BlockModelBase {

	private static final int FULL_BRIGHTNESS = 15 << 20 | 15 << 4;

	public BlockQuadModelRenderer(int modelID) {
		super(modelID);
	}

	@Override
	public void renderInventoryBlock(Block block, int meta, int modelID, RenderBlocks renderer) {
		QuadModel model = ((IQuadModelBlock) block).getItemModel();
		if (model == null) {
			return;
		}
		Tessellator tessellator = Tessellator.instance;
		OpenGLHelper.translate(-0.5F, -0.5F, -0.5F);
		tessellator.startDrawingQuads();
		for (QuadModel.Quad quad : model.getQuads()) {
			tessellator.setNormal(quad.getNormalX(), quad.getNormalY(), quad.getNormalZ());
			addVertices(tessellator, quad, ((IQuadModelBlock) block).getModelIcon(quad.getIcon(), meta), 0, 0, 0);
		}
		tessellator.draw();
		OpenGLHelper.translate(0.5F, 0.5F, 0.5F);
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		IQuadModelBlock modelBlock = (IQuadModelBlock) block;
		QuadModel model = modelBlock.getModel(world, x, y, z);
		if (model.getQuads().isEmpty()) {
			return false;
		}

		double posX = x;
		double posZ = z;
		double maxOffset = modelBlock.getMaxModelOffset();
		if (maxOffset > 0) {
			long hash = (x * 3129871L) ^ z * 116129781L; //The same calculation as for grass, but both halves of a plant get the same offset
			hash = hash * hash * 42317861L + hash * 11L;
			posX += ((hash >> 16 & 15L) / 15.0D * 2 - 1) * maxOffset;
			posZ += ((hash >> 24 & 15L) / 15.0D * 2 - 1) * maxOffset;
		}

		int color = block.colorMultiplier(world, x, y, z);
		float red = (color >> 16 & 255) / 255.0F;
		float green = (color >> 8 & 255) / 255.0F;
		float blue = (color & 255) / 255.0F;
		if (EntityRenderer.anaglyphEnable) {
			float anaglyphRed = (red * 30.0F + green * 59.0F + blue * 11.0F) / 100.0F;
			float anaglyphGreen = (red * 30.0F + green * 70.0F) / 100.0F;
			float anaglyphBlue = (red * 30.0F + blue * 70.0F) / 100.0F;
			red = anaglyphRed;
			green = anaglyphGreen;
			blue = anaglyphBlue;
		}

		Tessellator tessellator = Tessellator.instance;
		int meta = world.getBlockMetadata(x, y, z);
		int brightness = block.getMixedBrightnessForBlock(world, x, y, z);
		for (QuadModel.Quad quad : model.getQuads()) {
			IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : modelBlock.getModelIcon(quad.getIcon(), meta);
			float shade = quad.getShade();
			tessellator.setBrightness(quad.isEmissive() ? FULL_BRIGHTNESS : brightness);
			if (quad.isTinted()) {
				tessellator.setColorOpaque_F(red * shade, green * shade, blue * shade);
			} else {
				tessellator.setColorOpaque_F(shade, shade, shade);
			}
			addVertices(tessellator, quad, icon, posX, y, posZ);
		}
		return true;
	}

	private static void addVertices(Tessellator tessellator, QuadModel.Quad quad, IIcon icon, double x, double y, double z) {
		for (int i = 0; i < 4; i++) {
			tessellator.addVertexWithUV(x + quad.getX(i) / 16, y + quad.getY(i) / 16, z + quad.getZ(i) / 16, icon.getInterpolatedU(quad.getU(i)), icon.getInterpolatedV(quad.getV(i)));
		}
	}
}
