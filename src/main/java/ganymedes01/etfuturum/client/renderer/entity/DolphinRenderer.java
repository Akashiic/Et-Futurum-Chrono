package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelDolphin;
import ganymedes01.etfuturum.client.renderer.ItemDisplayRenderer;
import ganymedes01.etfuturum.entities.EntityDolphin;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class DolphinRenderer extends AnimatedMobRenderer<EntityDolphin> {

	private static final ResourceLocation TEXTURE = getTexture("dolphin");
	private static final ResourceLocation BABY_TEXTURE = getTexture("dolphin_baby");
	private static final float ITEM_SIZE = 0.5F;
	private static final float BLOCK_SIZE = 0.25F;

	public DolphinRenderer() {
		super(ModelDolphin.createAdult(), ModelDolphin.createBaby(), 0.7F);
	}

	@Override
	protected ResourceLocation getMobTexture(EntityDolphin dolphin) {
		return dolphin.isChild() ? BABY_TEXTURE : TEXTURE;
	}

	/**
	 * Draws the item in front of the mouth, which goes up and down with the pitch.
	 */
	@Override
	protected void renderEquippedItems(EntityLivingBase dolphin, float partialTicks) {
		ItemStack stack = dolphin.getHeldItem();
		if (stack == null) {
			return;
		}
		float pitch = dolphin.prevRotationPitch + (dolphin.rotationPitch - dolphin.prevRotationPitch) * partialTicks;
		float tilt = Math.abs(pitch) / 60;
		GL11.glPushMatrix();
		GL11.glRotatef(MathHelper.wrapAngleTo180_float(dolphin.rotationYawHead - dolphin.renderYawOffset), 0, 1, 0);
		if (pitch < 0) {
			GL11.glTranslatef(0, 1 - tilt * 0.5F, -1 + tilt * 0.5F);
		} else {
			GL11.glTranslatef(0, 1 + tilt * 0.8F, -1 + tilt * 0.2F);
		}
		GL11.glTranslatef(0, ITEM_SIZE / 4, 0);
		ItemDisplayRenderer.render(stack, ITEM_SIZE, BLOCK_SIZE);
		GL11.glPopMatrix();
	}
}
