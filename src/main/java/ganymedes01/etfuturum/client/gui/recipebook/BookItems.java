package ganymedes01.etfuturum.client.gui.recipebook;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws items on screens and leaves the state of GL ready for flat textures.
 */
public final class BookItems {

	private static final RenderItem RENDERER = new RenderItem();

	private BookItems() {
	}

	public static void draw(ItemStack stack, int x, int y) {
		draw(stack, x, y, false);
	}

	static void draw(ItemStack stack, int x, int y, boolean withAmount) {
		if (stack == null || stack.getItem() == null) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.enableGUIStandardItemLighting();
		RENDERER.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y);
		if (withAmount) {
			FontRenderer font = stack.getItem().getFontRenderer(stack);
			RENDERER.renderItemOverlayIntoGUI(font == null ? mc.fontRenderer : font, mc.getTextureManager(), stack, x, y);
		}
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	@SuppressWarnings("unchecked")
	static List<String> getTooltip(ItemStack stack) {
		Minecraft mc = Minecraft.getMinecraft();
		List<String> lines = new ArrayList<>(stack.getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips));
		for (int i = 0; i < lines.size(); i++) {
			lines.set(i, i == 0 ? stack.getRarity().rarityColor + lines.get(i) : "\u00a77" + lines.get(i));
		}
		return lines;
	}
}
