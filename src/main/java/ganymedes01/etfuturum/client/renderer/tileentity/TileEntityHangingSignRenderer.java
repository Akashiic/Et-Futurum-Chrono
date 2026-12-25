package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.blocks.BlockHangingSign;
import ganymedes01.etfuturum.tileentities.TileEntityHangingSign;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

/**
 * Only renders the text, the sign itself is a normal block.
 */
public class TileEntityHangingSignRenderer extends TileEntitySpecialRenderer {

	public static final int MAX_LINE_WIDTH = 60;
	public static final int LINE_HEIGHT = 9;
	private static final float SCALE = 0.0140625F;

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile.getBlockType() instanceof BlockHangingSign block)) {
			return;
		}
		TileEntityHangingSign sign = (TileEntityHangingSign) tile;
		for (int side = TileEntityHangingSign.FRONT; side <= TileEntityHangingSign.BACK; side++) {
			GL11.glPushMatrix();
			GL11.glTranslated(x + 0.5D, y + 0.625D, z + 0.5D);
			GL11.glRotatef(-block.getRotation(tile.getBlockMetadata()) * 22.5F + side * 180, 0, 1, 0);
			GL11.glTranslatef(0, -0.32F, 0.073F);
			GL11.glScalef(SCALE, -SCALE, SCALE);
			GL11.glNormal3f(0, 0, -SCALE);
			GL11.glDepthMask(false);
			SignTextRenderer.drawSide(func_147498_b()/*getFontRenderer*/, sign.getContents(), side, LINE_HEIGHT);
			GL11.glDepthMask(true);
			GL11.glPopMatrix();
		}
		GL11.glColor4f(1, 1, 1, 1);
	}
}
