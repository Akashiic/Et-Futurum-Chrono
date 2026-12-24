package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.client.model.SpearPose;
import ganymedes01.etfuturum.items.ItemSpear;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/**
 * Spears look longer in the hand than in the inventory.
 */
public class ItemSpearRenderer implements IItemRenderer {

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
		ItemSpear spear = (ItemSpear) stack.getItem();
		EntityLivingBase holder = (EntityLivingBase) data[1];
		float partialTicks = Minecraft.getMinecraft().timer.renderPartialTicks;
		GL11.glPushMatrix();
		HandTransforms.undoForgeTransform();
		if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
			HandTransforms.moveToFirstPersonHand();
			SpearPose.transformInOwnHand(holder, spear.getType(), partialTicks);
			GL11.glTranslatef(3.13F * PIXEL, 2 * PIXEL, 0.13F * PIXEL);
			GL11.glRotatef(-20, 1, 0, 0);
			GL11.glRotatef(90, 0, 1, 0);
			GL11.glRotatef(-35, 0, 0, 1);
			GL11.glScalef(1.36F, 1.36F, 0.68F);
		} else {
			HandTransforms.moveToHand();
			SpearPose.transformInHand(holder, spear.getType(), partialTicks);
			GL11.glTranslatef(0, 2 * PIXEL, 2 * PIXEL);
			GL11.glRotatef(5, 1, 0, 0);
			GL11.glRotatef(270, 0, 1, 0);
			GL11.glRotatef(-40, 0, 0, 1);
			GL11.glScalef(1.7F, 1.7F, 0.85F);
		}
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F + 8.5F * PIXEL);
		ItemCrossbowRenderer.renderIcon(stack, spear.getHandIcon());
		GL11.glPopMatrix();
	}
}
