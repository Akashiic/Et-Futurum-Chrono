package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.tileentities.TileEntityBanner;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class ItemBannerRenderer implements IItemRenderer {

	private final TileEntityBanner banner = new TileEntityBanner();

	@Override
	public boolean handleRenderType(ItemStack item, ItemRenderType type) {
		return type != ItemRenderType.FIRST_PERSON_MAP;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return type != ItemRenderType.INVENTORY;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		banner.setItemValues(stack);
		banner.isStanding = true;

		switch (type) {
			case ENTITY:
				renderBanner(-0.5F, -0.75F, -0.5F, 90, 1);
				break;
			case EQUIPPED:
				renderBanner(-1, -1.1F, -.25F, 0, 130, 270, 1);
				break;
			case EQUIPPED_FIRST_PERSON:
				renderBanner(-.25F, 0.0625F, -1F, 225F, 1);
				break;
			case INVENTORY:
				renderInSlot();
				break;
			default:
				break;
		}
	}

	private void renderInSlot() {
		GL11.glPushMatrix();
		ItemLight.FRONT.moveLights();
		HandTransforms.startSlot(30, 20, 0, 0, -3.25F, 0, 0.5325F);
		TileEntityRendererDispatcher.instance.renderTileEntityAt(banner, 0, 0, 0, 0);
		GL11.glPopMatrix();
		HandTransforms.endSlot();
		ItemLight.BLOCK.moveLights();
	}

	private void renderBanner(float x, float y, float z, float angle, float scale) {
		renderBanner(x, y, z, 0, angle, 0, scale);
	}

	private void renderBanner(float x, float y, float z, float angleX, float angleY, float angleZ, float scale) {
		OpenGLHelper.pushMatrix();
		OpenGLHelper.rotate(angleX, 1, 0, 0);
		OpenGLHelper.rotate(angleY, 0, 1, 0);
		OpenGLHelper.rotate(angleZ, 0, 0, 1);
		OpenGLHelper.scale(scale, scale, scale);
		OpenGLHelper.translate(x, y, z);

		TileEntityRendererDispatcher.instance.renderTileEntityAt(banner, 0, 0, 0, 0);

		OpenGLHelper.popMatrix();
	}
}