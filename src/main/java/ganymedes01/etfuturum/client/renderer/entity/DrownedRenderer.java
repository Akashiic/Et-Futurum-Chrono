package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.EntityDrowned;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class DrownedRenderer extends ClothedZombieRenderer {

	private ItemStack nautilusShell;

	public DrownedRenderer() {
		super("drowned", true);
	}

	@Override
	protected boolean isShaking(EntityLivingBase entity) {
		return ((EntityDrowned) entity).isTurningIntoZombie();
	}

	@Override
	protected void renderEquippedItems(EntityLiving entity, float partialTicks) {
		super.renderEquippedItems(entity, partialTicks);
		if (((EntityDrowned) entity).hasNautilusShell() && ModItems.NAUTILUS_SHELL.isEnabled()) {
			renderNautilusShell(entity);
		}
	}

	private void renderNautilusShell(EntityLiving entity) {
		if (nautilusShell == null) {
			nautilusShell = ModItems.NAUTILUS_SHELL.newItemStack();
		}
		GL11.glPushMatrix();
		modelBipedMain.bipedLeftArm.postRender(0.0625F);
		GL11.glTranslatef(entity.isChild() ? -0.0625F : 0.0625F, 0.4375F, 0.0625F);
		GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
		GL11.glScalef(0.375F, 0.375F, 0.375F);
		GL11.glRotatef(60, 0, 0, 1);
		GL11.glRotatef(-90, 1, 0, 0);
		GL11.glRotatef(20, 0, 0, 1);
		renderManager.itemRenderer.renderItem(entity, nautilusShell, 0);
		GL11.glPopMatrix();
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
		super.rotateCorpse(entity, age, yaw, partialTicks);
		float swimAmount = ((EntityDrowned) entity).getSwimAmount(partialTicks);
		if (swimAmount > 0) {
			float pitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks;
			GL11.glTranslatef(0, entity.height / 2, 0);
			GL11.glRotatef((-10 - pitch) * swimAmount, 1, 0, 0);
			GL11.glTranslatef(0, -entity.height / 2, 0);
		}
	}
}
