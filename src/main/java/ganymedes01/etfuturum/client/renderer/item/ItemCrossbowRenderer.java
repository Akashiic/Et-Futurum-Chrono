package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.entities.ICrossbowUser;
import ganymedes01.etfuturum.items.ItemCrossbow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Holds the crossbow as newer versions do: level, with the bow at the front.
 */
public class ItemCrossbowRenderer extends ItemBowRenderer {

	private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
	private static final float PIXEL = 0.0625F;

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON || super.handleRenderType(stack, type);
	}

	@Override
	protected IIcon getIcon(ItemStack stack, EntityPlayer player) {
		return stack.getItem().getIcon(stack, 0, player, player.getItemInUse(), player.getItemInUseCount());
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		if (type == ItemRenderType.INVENTORY) {
			super.renderItem(type, stack, data);
			return;
		}
		EntityLivingBase holder = (EntityLivingBase) data[1];
		IIcon icon;
		if (holder instanceof ICrossbowUser user && user.isChargingCrossbow()) {
			icon = ((ItemCrossbow) stack.getItem()).getPullingIcon(user.getCrossbowCharge(1));
		} else {
			icon = holder instanceof EntityPlayer player ? getIcon(stack, player) : stack.getIconIndex();
		}
		GL11.glPushMatrix();
		undoForgeTransform();
		if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
			applyFirstPersonTransform(stack, (EntityPlayer) holder);
		} else {
			applyThirdPersonTransform();
		}
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F + 8.5F * PIXEL);
		renderIcon(stack, icon);
		GL11.glPopMatrix();
	}

	/**
	 * That of ForgeHooksClient.renderEquippedItem.
	 */
	private static void undoForgeTransform() {
		GL11.glTranslatef(0.9375F, 0.0625F, 0);
		GL11.glRotatef(-335, 0, 0, 1);
		GL11.glRotatef(-50, 0, 1, 0);
		GL11.glScalef(1 / 1.5F, 1 / 1.5F, 1 / 1.5F);
		GL11.glTranslatef(0, 0.3F, 0);
	}

	/**
	 * Undoes what the renderers of players and mobs do for tools, back to the arm.
	 */
	private static void applyThirdPersonTransform() {
		GL11.glRotatef(-45, 0, 1, 0);
		GL11.glRotatef(100, 1, 0, 0);
		GL11.glScalef(1.6F, -1.6F, 1.6F);
		GL11.glTranslatef(PIXEL, -0.625F, -PIXEL);

		GL11.glRotatef(-90, 1, 0, 0);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glTranslatef(PIXEL, 0.125F, -0.625F);
		GL11.glTranslatef(2 * PIXEL, 0.1F * PIXEL, -3 * PIXEL);
		GL11.glRotatef(-90, 1, 0, 0);
		GL11.glRotatef(-60, 0, 0, 1);
		GL11.glScalef(0.9F, 0.9F, 0.9F);
	}

	private static void applyFirstPersonTransform(ItemStack stack, EntityPlayer player) {
		GL11.glScalef(2.5F, 2.5F, 2.5F);
		GL11.glRotatef(-45, 0, 1, 0);

		boolean using = player.getItemInUse() == stack;
		float ticks = stack.getMaxItemUseDuration() - (player.getItemInUseCount() - Minecraft.getMinecraft().timer.renderPartialTicks + 1);
		float charge = ticks / ItemCrossbow.getChargeTicks(stack);
		if (using && charge < 1) {
			GL11.glTranslatef(-0.4785682F, -0.094387F, 0.05731531F);
			GL11.glRotatef(-11.935F, 1, 0, 0);
			GL11.glRotatef(65.3F, 0, 1, 0);
			GL11.glRotatef(-9.785F, 0, 0, 1);
			if (charge > 0.1F) {
				GL11.glTranslatef(0, MathHelper.sin((ticks - 0.1F) * 1.3F) * (charge - 0.1F) * 0.004F, 0);
			}
			GL11.glTranslatef(0, 0, charge * 0.04F);
			GL11.glScalef(1, 1, 1 + charge * 0.2F);
			GL11.glRotatef(-45, 0, 1, 0);
		} else if ((using || ItemCrossbow.isCharged(stack)) && player.getSwingProgress(1) < 0.001F) {
			GL11.glTranslatef(-0.641864F, 0, 0);
			GL11.glRotatef(10, 0, 1, 0);
		}

		GL11.glTranslatef(1.13F * PIXEL, 3.2F * PIXEL, 1.13F * PIXEL);
		GL11.glRotatef(-90, 1, 0, 0);
		GL11.glRotatef(-55, 0, 0, 1);
		GL11.glScalef(0.68F, 0.68F, 0.68F);
	}

	private static void renderIcon(ItemStack stack, IIcon icon) {
		TextureManager textures = Minecraft.getMinecraft().getTextureManager();
		ResourceLocation atlas = textures.getResourceLocation(stack.getItemSpriteNumber());
		textures.bindTexture(atlas);
		TextureUtil.func_152777_a/*setTextureBlurMipmap*/(false, false, 1);
		ItemRenderer.renderItemIn2D(Tessellator.instance, icon.getMinU(), icon.getMinV(), icon.getMaxU(), icon.getMaxV(), icon.getIconWidth(), icon.getIconHeight(), PIXEL);
		TextureUtil.func_147945_b/*restoreLastBlurMipmap*/();
		if (stack.hasEffect(0)) {
			renderGlint(textures);
			textures.bindTexture(atlas);
		}
	}

	private static void renderGlint(TextureManager textures) {
		GL11.glDepthFunc(GL11.GL_EQUAL);
		GL11.glDisable(GL11.GL_LIGHTING);
		textures.bindTexture(GLINT);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);
		GL11.glColor4f(0.38F, 0.19F, 0.608F, 1);
		renderGlintLayer(3000, 1, -50);
		renderGlintLayer(4873, -1, 10);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDepthFunc(GL11.GL_LEQUAL);
	}

	private static void renderGlintLayer(long period, int direction, float angle) {
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPushMatrix();
		GL11.glScalef(0.125F, 0.125F, 0.125F);
		GL11.glTranslatef(direction * (Minecraft.getSystemTime() % period) / (float) period * 8, 0, 0);
		GL11.glRotatef(angle, 0, 0, 1);
		ItemRenderer.renderItemIn2D(Tessellator.instance, 0, 0, 1, 1, 256, 256, PIXEL);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
	}
}
