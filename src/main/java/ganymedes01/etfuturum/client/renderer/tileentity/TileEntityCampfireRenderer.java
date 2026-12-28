package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.client.renderer.ItemDisplayRenderer;
import ganymedes01.etfuturum.tileentities.TileEntityCampfire;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

/**
 * Renders the food on the fire.
 */
public class TileEntityCampfireRenderer extends TileEntitySpecialRenderer {

	private static final float ITEM_SIZE = 0.375F;
	private static final float HEIGHT = 0.44921875F;

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		TileEntityCampfire campfire = (TileEntityCampfire) tile;
		for (int slot = 0; slot < TileEntityCampfire.SIZE; slot++) {
			ItemStack stack = campfire.getItem(slot);
			if (stack == null) {
				continue;
			}
			GL11.glPushMatrix();
			GL11.glTranslated(x + 0.5D, y + HEIGHT, z + 0.5D);
			GL11.glRotatef(180 - (tile.getBlockMetadata() + slot & 3) * 90, 0, 1, 0);
			GL11.glRotatef(90, 1, 0, 0);
			GL11.glTranslatef(-TileEntityCampfire.ITEM_OFFSET, -TileEntityCampfire.ITEM_OFFSET, 0);
			ItemDisplayRenderer.render(stack, ItemDisplayRenderer.FIXED, ITEM_SIZE, ITEM_SIZE, ITEM_SIZE / 2);
			GL11.glPopMatrix();
		}
	}
}
