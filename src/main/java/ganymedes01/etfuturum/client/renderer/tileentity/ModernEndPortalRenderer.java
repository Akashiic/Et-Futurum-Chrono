package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.client.renderer.EndPortalEffect;
import ganymedes01.etfuturum.client.renderer.ShaderPacks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.RenderEndPortal;
import net.minecraft.tileentity.TileEntityEndPortal;

/**
 * The portal to the End, which can also be seen from below.
 */
public class ModernEndPortalRenderer extends RenderEndPortal {

	private static final double BOTTOM = 0.375D;
	private static final double TOP = 0.75D;

	@Override
	public void renderTileEntityAt(TileEntityEndPortal portal, double x, double y, double z, float partialTicks) {
		//Angelica draws it for the shader packs in the renderer of the game
		if (ShaderPacks.isInUse()) {
			super.renderTileEntityAt(portal, x, y, z, partialTicks);
			return;
		}
		EndPortalEffect.draw(EndPortalEffect.PORTAL_LAYERS, EndPortalEffect.getTime(portal.getWorldObj(), partialTicks), () -> {
			Tessellator tessellator = Tessellator.instance;
			tessellator.addVertex(x, y + TOP, z + 1D);
			tessellator.addVertex(x + 1D, y + TOP, z + 1D);
			tessellator.addVertex(x + 1D, y + TOP, z);
			tessellator.addVertex(x, y + TOP, z);
			tessellator.addVertex(x, y + BOTTOM, z);
			tessellator.addVertex(x + 1D, y + BOTTOM, z);
			tessellator.addVertex(x + 1D, y + BOTTOM, z + 1D);
			tessellator.addVertex(x, y + BOTTOM, z + 1D);
		});
	}
}
