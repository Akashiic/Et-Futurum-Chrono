/**
 * This class was created by <Vazkii>. It's distributed as
 * part of the Quark Mod. Get the Source Code in github:
 * https://github.com/Vazkii/Quark
 * <p>
 * Quark is Open Source and distributed under the
 * [ADD-LICENSE-HERE]
 * <p>
 * File Created @ [21/03/2016, 00:14:23 (GMT)]
 */
package ganymedes01.etfuturum.client.renderer.entity.elytra;

import ganymedes01.etfuturum.items.equipment.ItemArmorElytra;
import ganymedes01.etfuturum.client.renderer.ModernGlint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class LayerBetterElytra {

	private static final ResourceLocation TEXTURE_ELYTRA = new ResourceLocation("textures/entity/elytra.png");
	private static final ModelElytra modelElytra = new ModelElytra();
	private static final ResourceLocation ENCHANTED_ITEM_GLINT_RES = new ResourceLocation("textures/misc/enchanted_item_glint.png");
	private static final float SCALE = 0.0625F;
	private static final float CHILD_SCALE = 0.5F;

	public static void render(EntityLivingBase entity, float partialTicks) {
		ItemStack stack = ItemArmorElytra.getElytra(entity);
		if (stack == null) {
			return;
		}
		ElytraAnimation animation = null;
		if (entity instanceof IElytraAnimated animated) {
			animation = animated.etfuturum$getElytraAnimation();
			animation.update(entity);
		}
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		Minecraft.getMinecraft().renderEngine.bindTexture(getTexture(entity));
		GL11.glPushMatrix();
		GL11.glTranslatef(0, 0, 0.125F);
		if (entity.isChild()) {
			GL11.glScalef(CHILD_SCALE, CHILD_SCALE, CHILD_SCALE);
			GL11.glTranslatef(0, 24 * SCALE, 0);
		}
		modelElytra.setAngles(animation, entity.isSneaking(), partialTicks);
		modelElytra.render(SCALE);
		if (stack.isItemEnchanted()) {
			renderGlint(entity.ticksExisted + partialTicks);
		}
		GL11.glPopMatrix();
		GL11.glPopAttrib();
	}

	/**
	 * Futura 3D finds it by its name, to draw the wings on its models.
	 */
	@SuppressWarnings("unused")
	public static void doRenderLayer(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float scale) {
		render(entity, partialTicks);
	}

	private static ResourceLocation getTexture(EntityLivingBase entity) {
		return entity instanceof AbstractClientPlayer player && player.func_152122_n()/*hasCape*/ && !player.getHideCape() ? player.getLocationCape() : TEXTURE_ELYTRA;
	}

	private static void renderGlint(float ticks) {
		if (ModernGlint.isEnabled()) {
			ModernGlint.ARMOR.render(() -> modelElytra.render(SCALE));
			return;
		}
		Minecraft.getMinecraft().renderEngine.bindTexture(ENCHANTED_ITEM_GLINT_RES);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glDepthFunc(GL11.GL_EQUAL);
		GL11.glDepthMask(false);
		float f1 = 0.5F;
		GL11.glColor4f(f1, f1, f1, 1.0F);

		for (int i = 0; i < 2; ++i) {
			GL11.glDisable(GL11.GL_LIGHTING);
			GL11.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE);
			float f2 = 0.76F;
			GL11.glColor4f(0.5F * f2, 0.25F * f2, 0.8F * f2, 1.0F);
			GL11.glMatrixMode(GL11.GL_TEXTURE);
			GL11.glLoadIdentity();
			float f3 = 0.33333334F;
			GL11.glScalef(f3, f3, f3);
			GL11.glRotatef(30.0F - i * 60.0F, 0.0F, 0.0F, 1.0F);
			GL11.glTranslatef(0.0F, ticks * (0.001F + i * 0.003F) * 20.0F, 0.0F);
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			modelElytra.render(SCALE);
		}

		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glLoadIdentity();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glDepthMask(true);
		GL11.glDepthFunc(GL11.GL_LEQUAL);
		GL11.glDisable(GL11.GL_BLEND);
	}
}
