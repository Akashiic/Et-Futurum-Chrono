package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * The items next to the names in the lists of the superflat worlds.
 */
final class ItemSlots {

	private static final RenderItem ITEM_RENDER = new RenderItem();
	private static final int SIZE = 18;

	private ItemSlots() {
	}

	/**
	 * @param stack Null for an empty slot
	 */
	static void draw(Minecraft mc, ItemStack stack, int x, int y) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.draw("container/slot", x, y, SIZE, SIZE);
		if (stack != null) {
			GL11.glEnable(GL12.GL_RESCALE_NORMAL);
			RenderHelper.enableGUIStandardItemLighting();
			ITEM_RENDER.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x + 1, y + 1);
			RenderHelper.disableStandardItemLighting();
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
			GL11.glDisable(GL11.GL_DEPTH_TEST);
		}
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}
}
