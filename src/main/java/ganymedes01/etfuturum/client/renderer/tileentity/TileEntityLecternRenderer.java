package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.tileentities.TileEntityLectern;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Renders the book.
 */
public class TileEntityLecternRenderer extends TileEntitySpecialRenderer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/enchanting_table_book.png");

	private final ModelBook model = new ModelBook();

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (((TileEntityLectern) tile).getBook() == null) {
			return;
		}
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 1.0625D, z + 0.5D);
		GL11.glRotatef(90 - (tile.getBlockMetadata() & 3) * 90, 0, 1, 0);
		GL11.glRotatef(67.5F, 0, 0, 1);
		GL11.glTranslatef(0, -0.125F, 0);
		bindTexture(TEXTURE);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glColor4f(1, 1, 1, 1);
		model.render(null, 0, 0.1F, 0.9F, 1.2F, 0, 0.0625F);
		GL11.glPopMatrix();
	}
}
