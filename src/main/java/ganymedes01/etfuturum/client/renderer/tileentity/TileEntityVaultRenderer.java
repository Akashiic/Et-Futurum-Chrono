package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.client.renderer.ItemDisplayRenderer;
import ganymedes01.etfuturum.tileentities.TileEntityVault;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

/**
 * Shows one of the items that can be in the vault.
 */
public class TileEntityVaultRenderer extends TileEntitySpecialRenderer {

	private static final double HEIGHT = 0.53D;
	private static final float ITEM_SIZE = 0.5F;
	private static final float BLOCK_SIZE = 0.25F;

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		TileEntityVault vault = (TileEntityVault) tile;
		if (vault.getDisplayItem() == null) {
			return;
		}
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + HEIGHT, z + 0.5D);
		GL11.glRotatef(vault.getSpin(partialTicks), 0, 1, 0);
		ItemDisplayRenderer.render(vault.getDisplayItem(), ITEM_SIZE, BLOCK_SIZE);
		GL11.glPopMatrix();
	}
}
