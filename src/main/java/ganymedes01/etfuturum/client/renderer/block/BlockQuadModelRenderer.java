package ganymedes01.etfuturum.client.renderer.block;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import ganymedes01.etfuturum.blocks.IQuadModelBlock;
import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Arrays;
import java.util.function.IntFunction;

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
		QuadModel model = ((IQuadModelBlock) block).getItemModel(meta);
		if (model == null) {
			return;
		}
		OpenGLHelper.translate(-0.5F, -0.5F, -0.5F);
		drawModel(model, icon -> ((IQuadModelBlock) block).getModelIcon(icon, meta));
		OpenGLHelper.translate(0.5F, 0.5F, 0.5F);
	}

	/**
	 * Draws a model right away, for items and tile entities. The texture of the blocks has to be bound.
	 *
	 * @param icons Gets the icon for the number of an icon in the model
	 */
	public static void drawModel(QuadModel model, IntFunction<IIcon> icons) {
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		for (QuadModel.Quad quad : model.getQuads()) {
			tessellator.setNormal(quad.getNormalX(), quad.getNormalY(), quad.getNormalZ());
			addVertices(tessellator, quad, icons.apply(quad.getIcon()), 0, 0, 0);
		}
		tessellator.draw();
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
		if (block.isOpaqueCube()) {
			return renderCube(world, x, y, z, block, modelBlock, model, meta, renderer);
		}
		addModel(tessellator, model, renderer.hasOverrideBlockTexture() ? icon -> renderer.overrideBlockTexture : icon -> modelBlock.getModelIcon(icon, meta),
				block.getMixedBrightnessForBlock(world, x, y, z), red, green, blue, posX, y, posZ);
		return true;
	}

	/**
	 * Adds a model to a chunk, with the same light for all of it.
	 *
	 * @param icons Gets the icon for the number of an icon in the model
	 * @param red   The color is only used for tinted quads
	 */
	public static void addModel(Tessellator tessellator, QuadModel model, IntFunction<IIcon> icons, int brightness, float red, float green, float blue, double x, double y, double z) {
		for (QuadModel.Quad quad : model.getQuads()) {
			float shade = quad.getShade();
			tessellator.setBrightness(quad.isEmissive() ? FULL_BRIGHTNESS : brightness);
			if (quad.isTinted()) {
				tessellator.setColorOpaque_F(red * shade, green * shade, blue * shade);
			} else {
				tessellator.setColorOpaque_F(shade, shade, shade);
			}
			addVertices(tessellator, quad, icons.apply(quad.getIcon()), x, y, z);
		}
	}

	/**
	 * Renders a model that has all its faces on the sides of the block, so the light comes from the blocks next to it.
	 */
	private static boolean renderCube(IBlockAccess world, int x, int y, int z, Block block, IQuadModelBlock modelBlock, QuadModel model, int meta, RenderBlocks renderer) {
		Tessellator tessellator = Tessellator.instance;
		boolean smooth = Minecraft.isAmbientOcclusionEnabled() && block.getLightValue(world, x, y, z) == 0;
		float[] corners = new float[4];
		int[] brightness = new int[4];
		boolean rendered = false;
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			int sideX = x + side.offsetX;
			int sideY = y + side.offsetY;
			int sideZ = z + side.offsetZ;
			if (!renderer.renderAllFaces && !block.shouldSideBeRendered(world, sideX, sideY, sideZ, side.ordinal())) {
				continue;
			}
			rendered = true;
			if (smooth) {
				calculateCorners(world, sideX, sideY, sideZ, side, block, renderer, corners, brightness);
			} else {
				Arrays.fill(corners, 1);
				Arrays.fill(brightness, block.getMixedBrightnessForBlock(world, sideX, sideY, sideZ));
			}
			for (QuadModel.Quad quad : model.getQuads()) {
				if (quad.getNormalX() * side.offsetX + quad.getNormalY() * side.offsetY + quad.getNormalZ() * side.offsetZ < 0.5F) {
					continue;
				}
				IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : modelBlock.getModelIcon(quad.getIcon(), meta);
				for (int i = 0; i < 4; i++) {
					double a = (side.offsetX == 0 ? quad.getX(i) : quad.getY(i)) / 16;
					double b = (side.offsetZ == 0 ? quad.getZ(i) : quad.getY(i)) / 16;
					double[] weights = {(1 - a) * (1 - b), a * (1 - b), (1 - a) * b, a * b};
					float shade = 0;
					double sky = 0;
					double light = 0;
					for (int corner = 0; corner < 4; corner++) {
						shade += (float) (corners[corner] * weights[corner]);
						sky += (brightness[corner] >> 16 & 255) * weights[corner];
						light += (brightness[corner] & 255) * weights[corner];
					}
					shade *= quad.getShade();
					tessellator.setColorOpaque_F(shade, shade, shade);
					tessellator.setBrightness((int) Math.round(sky) << 16 | (int) Math.round(light));
					addVertex(tessellator, quad, i, icon, x, y, z);
				}
			}
		}
		return rendered;
	}

	/**
	 * Smooth lighting, calculated like for other blocks. The corners are (0, 0), (1, 0), (0, 1) and (1, 1). The first number is the position along
	 * the X axis, the second one is the position along the Z axis, and Y takes the place of the axis the side is on.
	 */
	private static void calculateCorners(IBlockAccess world, int x, int y, int z, ForgeDirection side, Block block, RenderBlocks renderer, float[] shades, int[] brightness) {
		int aX = side.offsetX == 0 ? 1 : 0;
		int aY = 1 - aX;
		int bZ = side.offsetZ == 0 ? 1 : 0;
		int bY = 1 - bZ;
		int frontLight = block.getMixedBrightnessForBlock(world, x, y, z);
		float frontShade = world.getBlock(x, y, z).getAmbientOcclusionLightValue();
		for (int corner = 0; corner < 4; corner++) {
			int a = (corner & 1) * 2 - 1;
			int b = (corner >> 1) * 2 - 1;
			Block first = world.getBlock(x + a * aX, y + a * aY, z);
			Block second = world.getBlock(x, y + b * bY, z + b * bZ);
			int firstLight = block.getMixedBrightnessForBlock(world, x + a * aX, y + a * aY, z);
			int secondLight = block.getMixedBrightnessForBlock(world, x, y + b * bY, z + b * bZ);
			float diagonalShade = first.getAmbientOcclusionLightValue();
			int diagonalLight = firstLight;
			if (first.getCanBlockGrass() || second.getCanBlockGrass()) {
				diagonalShade = world.getBlock(x + a * aX, y + a * aY + b * bY, z + b * bZ).getAmbientOcclusionLightValue();
				diagonalLight = block.getMixedBrightnessForBlock(world, x + a * aX, y + a * aY + b * bY, z + b * bZ);
			}
			shades[corner] = (first.getAmbientOcclusionLightValue() + second.getAmbientOcclusionLightValue() + diagonalShade + frontShade) / 4;
			brightness[corner] = renderer.getAoBrightness(firstLight, secondLight, diagonalLight, frontLight);
		}
	}

	private static void addVertices(Tessellator tessellator, QuadModel.Quad quad, IIcon icon, double x, double y, double z) {
		for (int i = 0; i < 4; i++) {
			addVertex(tessellator, quad, i, icon, x, y, z);
		}
	}

	private static void addVertex(Tessellator tessellator, QuadModel.Quad quad, int vertex, IIcon icon, double x, double y, double z) {
		tessellator.addVertexWithUV(x + quad.getX(vertex) / 16, y + quad.getY(vertex) / 16, z + quad.getZ(vertex) / 16,
				icon.getInterpolatedU(quad.getU(vertex)), icon.getInterpolatedV(quad.getV(vertex)));
	}
}
