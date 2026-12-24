package ganymedes01.etfuturum.client.renderer.item;

import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/**
 * Maces are held like other tools, but they are larger.
 */
public class ItemMaceRenderer implements IItemRenderer {

	private static final float PIXEL = 0.0625F;

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return false;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		GL11.glPushMatrix();
		HandTransforms.undoForgeTransform();
		if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
			HandTransforms.moveToFirstPersonHand();
			GL11.glTranslatef(0, 3 * PIXEL, 0.8F * PIXEL);
			GL11.glRotatef(-90, 0, 1, 0);
			GL11.glRotatef(25, 0, 0, 1);
			GL11.glScalef(0.9F, 0.9F, 0.9F);
		} else {
			HandTransforms.moveToHand();
			GL11.glTranslatef(0, 4 * PIXEL, PIXEL);
			GL11.glRotatef(-90, 0, 1, 0);
			GL11.glRotatef(55, 0, 0, 1);
		}
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F + 8.5F * PIXEL);
		ItemCrossbowRenderer.renderIcon(stack, stack.getIconIndex());
		GL11.glPopMatrix();
	}
}
