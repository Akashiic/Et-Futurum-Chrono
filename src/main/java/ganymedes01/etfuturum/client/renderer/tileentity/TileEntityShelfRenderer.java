package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.client.renderer.ItemDisplayRenderer;
import ganymedes01.etfuturum.tileentities.TileEntityShelf;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class TileEntityShelfRenderer extends TileEntitySpecialRenderer {

	private static final float ITEM_SIZE = 0.25F;
	private static final float ITEM_DISTANCE = 0.3125F;

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		TileEntityShelf shelf = (TileEntityShelf) tile;
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 0.5D, z + 0.5D);
		GL11.glRotatef(180 - (tile.getBlockMetadata() & 3) * 90, 0, 1, 0);
		for (int slot = 0; slot < TileEntityShelf.SIZE; slot++) {
			ItemStack stack = shelf.getStackInSlot(slot);
			if (stack != null) {
				GL11.glPushMatrix();
				GL11.glTranslatef((slot - 1) * ITEM_DISTANCE, 0, -0.25F);
				ItemDisplayRenderer.render(stack, ItemDisplayRenderer.ON_SHELF, ITEM_SIZE, ITEM_SIZE, ITEM_SIZE);
				GL11.glPopMatrix();
			}
		}
		GL11.glPopMatrix();
	}
}
