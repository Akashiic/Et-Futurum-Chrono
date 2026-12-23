package ganymedes01.etfuturum.client.renderer.block;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import ganymedes01.etfuturum.blocks.BlockLightningRod;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

@ThreadSafeISBRH(perThread = false)
public class BlockLightningRodRenderer extends BlockModelBase {

	public BlockLightningRodRenderer(int modelID) {
		super(modelID);
	}

	@Override
	protected void renderInventoryModel(Block block, int meta, int modelId, RenderBlocks renderer, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
		renderRod(renderer.getBlockIconFromSideAndMetadata(block, 0, 0), ForgeDirection.UP, 0, 0, 0, false);
	}

	@Override
	public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
		int meta = world.getBlockMetadata(x, y, z);
		Tessellator.instance.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
		renderRod(renderer.getBlockIconFromSideAndMetadata(block, 0, meta), BlockLightningRod.getFacing(meta), x, y, z, true);
		return true;
	}

	private void renderRod(IIcon icon, ForgeDirection facing, double x, double y, double z, boolean shade) {
		renderBox(icon, facing, x, y, z, shade, 6, 12, 10, 16, 0, 0, 4, 4, 4);
		renderBox(icon, facing, x, y, z, shade, 7, 0, 9, 12, 0, 4, 2, 16, 6);
	}

	/**
	 * Draws a box that is centered on the axis the rod points to, given for a rod that points up.
	 *
	 * @param endV The V coordinate at which the texture of the bottom and top face ends
	 */
	private void renderBox(IIcon icon, ForgeDirection facing, double x, double y, double z, boolean shade,
						   double min, double minY, double max, double maxY, double u1, double v1, double u2, double v2, double endV) {
		//Vertices of each face start at the top left corner of the texture and go counterclockwise
		renderQuad(icon, facing, ForgeDirection.NORTH, x, y, z, shade, u1, v1, u2, v2, max, maxY, min, max, minY, min, min, minY, min, min, maxY, min);
		renderQuad(icon, facing, ForgeDirection.SOUTH, x, y, z, shade, u1, v1, u2, v2, min, maxY, max, min, minY, max, max, minY, max, max, maxY, max);
		renderQuad(icon, facing, ForgeDirection.WEST, x, y, z, shade, u1, v1, u2, v2, min, maxY, min, min, minY, min, min, minY, max, min, maxY, max);
		renderQuad(icon, facing, ForgeDirection.EAST, x, y, z, shade, u1, v1, u2, v2, max, maxY, max, max, minY, max, max, minY, min, max, maxY, min);
		renderQuad(icon, facing, ForgeDirection.UP, x, y, z, shade, u1, v1, u2, endV, min, maxY, min, min, maxY, max, max, maxY, max, max, maxY, min);
		renderQuad(icon, facing, ForgeDirection.DOWN, x, y, z, shade, u1, v1, u2, endV, min, minY, max, min, minY, min, max, minY, min, max, minY, max);
	}

	private void renderQuad(IIcon icon, ForgeDirection facing, ForgeDirection side, double x, double y, double z, boolean shade,
							double u1, double v1, double u2, double v2, double... vertices) {
		Tessellator tessellator = Tessellator.instance;
		ForgeDirection rotatedSide = ForgeDirection.getOrientation(rotateSide(facing, side));
		if (shade) {
			float color = rotatedSide.offsetY > 0 ? 1.0F : rotatedSide.offsetY < 0 ? 0.5F : rotatedSide.offsetZ != 0 ? 0.8F : 0.6F;
			tessellator.setColorOpaque_F(color, color, color);
		} else {
			tessellator.setNormal(rotatedSide.offsetX, rotatedSide.offsetY, rotatedSide.offsetZ);
		}
		double[] rotated = new double[12];
		for (int i = 0; i < 12; i += 3) {
			rotated[i] = rotateX(facing, vertices[i], vertices[i + 1], vertices[i + 2]);
			rotated[i + 1] = rotateY(facing, vertices[i + 1], vertices[i + 2]);
			rotated[i + 2] = rotateZ(facing, vertices[i], vertices[i + 1], vertices[i + 2]);
		}
		renderPixelQuad(icon, x, y, z, u1, v1, u2, v2, rotated);
	}

	private static double rotateX(ForgeDirection facing, double x, double y, double z) {
		return switch (facing) {
			case SOUTH -> 16 - x;
			case EAST -> y;
			case WEST -> 16 - y;
			default -> x;
		};
	}

	private static double rotateY(ForgeDirection facing, double y, double z) {
		return switch (facing) {
			case UP, UNKNOWN -> y;
			case DOWN -> 16 - y;
			default -> z;
		};
	}

	private static double rotateZ(ForgeDirection facing, double x, double y, double z) {
		return switch (facing) {
			case DOWN -> 16 - z;
			case NORTH -> 16 - y;
			case SOUTH -> y;
			case EAST -> x;
			case WEST -> 16 - x;
			default -> z;
		};
	}

	private static int rotateSide(ForgeDirection facing, ForgeDirection side) {
		double x = 8 + side.offsetX * 8;
		double y = 8 + side.offsetY * 8;
		double z = 8 + side.offsetZ * 8;
		double newX = rotateX(facing, x, y, z);
		double newY = rotateY(facing, y, z);
		double newZ = rotateZ(facing, x, y, z);
		return newY == 0 ? 0 : newY == 16 ? 1 : newZ == 0 ? 2 : newZ == 16 ? 3 : newX == 0 ? 4 : 5;
	}
}
