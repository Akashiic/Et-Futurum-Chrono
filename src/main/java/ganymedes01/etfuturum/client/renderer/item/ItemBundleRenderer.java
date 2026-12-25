package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.items.BundleContents;
import ganymedes01.etfuturum.items.ItemBundle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/**
 * In slots, the item that is selected looks out of the open bundle.
 */
public class ItemBundleRenderer implements IItemRenderer {

	private final RenderItem itemRenderer = new RenderItem();

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type == ItemRenderType.INVENTORY && BundleContents.hasSelection(stack);
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return false;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		Minecraft mc = Minecraft.getMinecraft();
		ItemBundle bundle = (ItemBundle) stack.getItem();
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		drawIcon(mc, bundle.getOpenIcon(stack, false));
		ItemStack selected = new BundleContents(stack).getSelectedItem();
		if (selected != null) {
			RenderHelper.enableGUIStandardItemLighting();
			GL11.glEnable(GL11.GL_DEPTH_TEST);
			itemRenderer.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), selected, 0, 0);
		}
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		drawIcon(mc, bundle.getOpenIcon(stack, true));
		GL11.glEnable(GL11.GL_DEPTH_TEST);
	}

	private void drawIcon(Minecraft mc, IIcon icon) {
		mc.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
		GL11.glColor4f(1, 1, 1, 1);
		itemRenderer.renderIcon(0, 0, icon, 16, 16);
	}
}
