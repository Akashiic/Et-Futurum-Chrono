package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.blocks.BlockBell;
import ganymedes01.etfuturum.client.model.quad.FurnitureModels;
import ganymedes01.etfuturum.client.renderer.block.BlockQuadModelRenderer;
import ganymedes01.etfuturum.tileentities.TileEntityBell;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * Renders the body of the bell, the frame is a normal block.
 */
public class TileEntityBellRenderer extends TileEntitySpecialRenderer {

	private static final int BODY_ICON = 2;
	private static final float PIVOT_Y = 0.75F;

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile.getBlockType() instanceof BlockBell block)) {
			return;
		}
		TileEntityBell bell = (TileEntityBell) tile;
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
		float time = bell.getTime(partialTicks);
		if (time >= 0) {
			float angle = (float) Math.toDegrees(MathHelper.sin(time / (float) Math.PI) / (4 + time / 3));
			GL11.glTranslatef(0.5F, PIVOT_Y, 0.5F);
			switch (bell.getHitSide()) {
				case NORTH -> GL11.glRotatef(-angle, 1, 0, 0);
				case SOUTH -> GL11.glRotatef(angle, 1, 0, 0);
				case EAST -> GL11.glRotatef(-angle, 0, 0, 1);
				case WEST -> GL11.glRotatef(angle, 0, 0, 1);
			}
			GL11.glTranslatef(-0.5F, -PIVOT_Y, -0.5F);
		}
		bindTexture(TextureMap.locationBlocksTexture);
		GL11.glColor4f(1, 1, 1, 1);
		BlockQuadModelRenderer.drawModel(FurnitureModels.BELL_BODY, icon -> block.getModelIcon(BODY_ICON, 0));
		GL11.glPopMatrix();
	}
}
