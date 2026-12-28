package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.renderer.boundingbox.BlockOutlineRenderer;
import ganymedes01.etfuturum.tileentities.TileEntityStructureArea;
import ganymedes01.etfuturum.tileentities.TileEntityTestInstance;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * Draws the outline of the structure, for players in creative mode. The edges along the axes at the first corner have the colors red, green and blue.
 */
public class TileEntityStructureAreaRenderer extends TileEntitySpecialRenderer {

	private static final int X_COLOR = 0xE56A6A;
	private static final int Y_COLOR = 0x6AE56A;
	private static final int Z_COLOR = 0x6A6AE5;
	private static final int AIR_COLOR = 0x7F7FFF;
	private static final int VOID_COLOR = 0xFFBFBF;
	private static final int BARRIER_COLOR = 0xFF0000;
	private static final int LIGHT_COLOR = 0xFFFF00;
	private static final double AIR_SIZE = 0.1D;
	private static final double MARKER_SIZE = 0.05D;
	private static final float FULL_BRIGHTNESS = 240;

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		TileEntityStructureArea structure = (TileEntityStructureArea) tile;
		float[] beamColor = structure instanceof TileEntityTestInstance ? ((TileEntityTestInstance) structure).getBeamColor() : null;
		if (beamColor != null) {
			bindTexture(BeaconBeamRenderer.TEXTURE);
			BeaconBeamRenderer.render(x, y, z, BeaconBeamRenderer.getTime(tile.getWorldObj(), partialTicks), 0, BeaconBeamRenderer.ENDLESS, beamColor);
		}
		int color = structure.getOutlineColor();
		int[] area = structure.getArea();
		if (color < 0 || area == null || !Minecraft.getMinecraft().thePlayer.capabilities.isCreativeMode) {
			return;
		}
		GL11.glPushMatrix();
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LINE_BIT | GL11.GL_CURRENT_BIT);
		GL11.glTranslated(x, y, z);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_FOG);
		GL11.glLineWidth(BlockOutlineRenderer.getLineWidth());
		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, FULL_BRIGHTNESS, FULL_BRIGHTNESS);

		if (structure.showsInvisibleBlocks()) {
			drawInvisibleBlocks(tile, area);
		}
		RenderGlobal.drawOutlinedBoundingBox(AxisAlignedBB.getBoundingBox(area[0], area[1], area[2], area[3] + 1, area[4] + 1, area[5] + 1), color);
		drawLine(area, area[3] + 1, area[1], area[2], X_COLOR);
		drawLine(area, area[0], area[4] + 1, area[2], Y_COLOR);
		drawLine(area, area[0], area[1], area[5] + 1, Z_COLOR);

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
		GL11.glPopAttrib();
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glPopMatrix();
	}

	private static void drawLine(int[] start, double endX, double endY, double endZ, int color) {
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawing(GL11.GL_LINES);
		tessellator.setColorOpaque_I(color);
		tessellator.addVertex(start[0], start[1], start[2]);
		tessellator.addVertex(endX, endY, endZ);
		tessellator.draw();
	}

	private static void drawInvisibleBlocks(TileEntity tile, int[] area) {
		World world = tile.getWorldObj();
		for (int y = area[1]; y <= area[4]; y++) {
			for (int z = area[2]; z <= area[5]; z++) {
				for (int x = area[0]; x <= area[3]; x++) {
					Block block = world.getBlock(tile.xCoord + x, tile.yCoord + y, tile.zCoord + z);
					if (block.isAir(world, tile.xCoord + x, tile.yCoord + y, tile.zCoord + z)) {
						drawMarker(x, y, z, AIR_SIZE, AIR_COLOR);
					} else if (block == ModBlocks.STRUCTURE_VOID.get()) {
						drawMarker(x, y, z, MARKER_SIZE, VOID_COLOR);
					} else if (block == ModBlocks.BARRIER.get()) {
						drawMarker(x, y, z, MARKER_SIZE, BARRIER_COLOR);
					} else if (block == ModBlocks.LIGHT.get()) {
						drawMarker(x, y, z, MARKER_SIZE, LIGHT_COLOR);
					}
				}
			}
		}
	}

	private static void drawMarker(int x, int y, int z, double size, int color) {
		RenderGlobal.drawOutlinedBoundingBox(AxisAlignedBB.getBoundingBox(x + 0.5D - size, y + 0.5D - size, z + 0.5D - size, x + 0.5D + size, y + 0.5D + size, z + 0.5D + size), color);
	}
}
