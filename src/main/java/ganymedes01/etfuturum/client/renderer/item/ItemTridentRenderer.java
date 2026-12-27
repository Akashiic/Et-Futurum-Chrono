package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.client.renderer.entity.TridentRenderer;
import ganymedes01.etfuturum.entities.ITridentUser;
import ganymedes01.etfuturum.items.ItemTrident;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

/**
 * It is only a sprite in inventories and on the ground, and a model in hands.
 */
public class ItemTridentRenderer implements IItemRenderer {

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
		EntityLivingBase holder = (EntityLivingBase) data[1];
		GL11.glPushMatrix();
		HandTransforms.undoForgeTransform();
		if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
			applyFirstPersonTransform(stack, (EntityPlayer) holder);
		} else {
			HandTransforms.moveToHand();
			if (isThrowing(stack, holder)) {
				GL11.glTranslatef(8 * PIXEL, -17 * PIXEL, 9 * PIXEL);
				GL11.glRotatef(90, 0, 1, 0);
				GL11.glRotatef(180, 0, 0, 1);
			} else {
				GL11.glTranslatef(11 * PIXEL, 17 * PIXEL, -2 * PIXEL);
				GL11.glRotatef(60, 0, 1, 0);
			}
		}
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
		GL11.glScalef(1, -1, -1);
		TridentRenderer.renderModel(stack.isItemEnchanted());
		GL11.glPopMatrix();
	}

	private static boolean isThrowing(ItemStack stack, EntityLivingBase holder) {
		return holder instanceof EntityPlayer player ? player.getItemInUse() == stack : holder instanceof ITridentUser user && user.isAimingTrident();
	}

	private static void applyFirstPersonTransform(ItemStack stack, EntityPlayer player) {
		HandTransforms.moveToFirstPersonHand();
		if (player.getItemInUse() == stack) {
			GL11.glTranslatef(-0.5F, 0.7F, 0.1F);
			GL11.glRotatef(-55, 1, 0, 0);
			GL11.glRotatef(35.3F, 0, 1, 0);
			GL11.glRotatef(-9.785F, 0, 0, 1);
			float ticks = stack.getMaxItemUseDuration() - (player.getItemInUseCount() - Minecraft.getMinecraft().timer.renderPartialTicks + 1);
			float charge = MathHelper.clamp_float(ticks / ItemTrident.THROW_TICKS, 0, 1);
			if (charge > 0.1F) {
				GL11.glTranslatef(0, MathHelper.sin((ticks - 0.1F) * 1.3F) * (charge - 0.1F) * 0.004F, 0);
			}
			GL11.glTranslatef(0, 0, charge * 0.2F);
			GL11.glScalef(1, 1, 1 + charge * 0.2F);
			GL11.glRotatef(-45, 0, 1, 0);
		} else if (EtFuturumPlayer.get(player).isSpinAttacking()) {
			GL11.glTranslatef(-0.4F, 0.8F, 0.3F);
			GL11.glRotatef(65, 0, 1, 0);
			GL11.glRotatef(-85, 0, 0, 1);
		}
		GL11.glTranslatef(-3 * PIXEL, 17 * PIXEL, PIXEL);
		GL11.glRotatef(-90, 0, 1, 0);
		GL11.glRotatef(25, 0, 0, 1);
	}
}
