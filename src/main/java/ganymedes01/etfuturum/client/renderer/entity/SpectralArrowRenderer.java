package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.entities.EntityTippedArrow;
import net.minecraft.client.renderer.entity.RenderArrow;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.ResourceLocation;

/**
 * Also for the arrows of crossbows, which can be of any kind.
 */
public class SpectralArrowRenderer extends RenderArrow {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/arrow_spectral.png");

	@Override
	protected ResourceLocation getEntityTexture(EntityArrow arrow) {
		return arrow instanceof EntityTippedArrow tippedArrow && tippedArrow.isSpectral() ? TEXTURE : super.getEntityTexture(arrow);
	}
}
