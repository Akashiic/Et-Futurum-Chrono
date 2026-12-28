package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.client.renderer.ItemDisplayRenderer;
import ganymedes01.etfuturum.tileentities.TileEntitySuspicious;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

/**
 * Shows the item that comes out of a suspicious block while it is brushed.
 */
public class TileEntitySuspiciousRenderer extends TileEntitySpecialRenderer {

	private static final float ITEM_SIZE = 0.5F;
	private static final float BLOCK_SIZE = 0.25F;
	private static final float ROTATION = 86;

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		TileEntitySuspicious suspicious = (TileEntitySuspicious) tile;
		ForgeDirection side = suspicious.getHitSide();
		int dusted = tile.getBlockMetadata();
		if (side == null || dusted <= 0 || suspicious.getItem() == null) {
			return;
		}
		float offset = dusted / 10F * 0.75F;
		//The newer version has different numbers for the sides too
		float distance = (side == ForgeDirection.WEST || side == ForgeDirection.NORTH || side == ForgeDirection.UP ? 0.25F : 0.23F) + offset;
		int light = tile.getWorldObj().getLightBrightnessForSkyBlocks(tile.xCoord + side.offsetX, tile.yCoord + side.offsetY, tile.zCoord + side.offsetZ, 0);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 65535, light >> 16);
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D + side.offsetX * distance, y + 0.5D + side.offsetY * distance, z + 0.5D + side.offsetZ * distance);
		GL11.glRotatef(side.offsetX == 0 ? ROTATION : ROTATION + 90, 0, 1, 0);
		ItemDisplayRenderer.render(suspicious.getItem(), ItemDisplayRenderer.FIXED, ITEM_SIZE, ITEM_SIZE, BLOCK_SIZE);
		GL11.glPopMatrix();
	}
}
