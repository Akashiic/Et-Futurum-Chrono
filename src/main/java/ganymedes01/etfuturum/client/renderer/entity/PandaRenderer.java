package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.model.ModelPanda;
import ganymedes01.etfuturum.entities.EntityPanda;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.EnumMap;
import java.util.Map;

public class PandaRenderer extends AnimatedMobRenderer<EntityPanda> {

	private static final Map<EntityPanda.Gene, ResourceLocation> TEXTURES = getTextures("panda_");
	private static final Map<EntityPanda.Gene, ResourceLocation> BABY_TEXTURES = getTextures("panda_baby_");

	private static final int TICKS_PER_QUARTER = 8;
	private static final float ITEM_THICKNESS = 0.0625F;

	public PandaRenderer() {
		super(ModelPanda.createAdult(), ModelPanda.createBaby(), 0.9F);
	}

	private static Map<EntityPanda.Gene, ResourceLocation> getTextures(String prefix) {
		Map<EntityPanda.Gene, ResourceLocation> textures = new EnumMap<>(EntityPanda.Gene.class);
		for (EntityPanda.Gene gene : EntityPanda.Gene.values()) {
			textures.put(gene, getTexture(prefix + gene.getName()));
		}
		return textures;
	}

	@Override
	protected ResourceLocation getMobTexture(EntityPanda panda) {
		return (panda.isChild() ? BABY_TEXTURES : TEXTURES).get(panda.getVariant());
	}

	@Override
	protected void rotateCorpse(EntityLivingBase entity, float age, float bodyYaw, float partialTicks) {
		super.rotateCorpse(entity, age, bodyYaw, partialTicks);
		EntityPanda panda = (EntityPanda) entity;
		boolean baby = panda.isChild();
		float pitch = panda.prevRotationPitch + (panda.rotationPitch - panda.prevRotationPitch) * partialTicks;
		if (panda.getRollTicks() > 0) {
			roll(panda.getRollTicks(), partialTicks, baby ? 0.3F : 0.8F);
		}
		float sitting = panda.getSittingAmount(partialTicks);
		if (sitting > 0) {
			GL11.glTranslatef(0, 0.8F * sitting, 0);
			GL11.glRotatef(pitch + 90 * sitting, 1, 0, 0);
			GL11.glTranslatef(0, -sitting, 0);
			if (panda.isScared()) {
				GL11.glRotatef((float) (Math.cos(age * 1.25F) * Math.PI * 0.05F), 0, 1, 0);
			}
			if (baby) {
				GL11.glTranslatef(0, 0.8F * sitting, 0.55F * sitting);
			}
		}
		float onBack = panda.getOnBackAmount(partialTicks);
		if (onBack > 0) {
			GL11.glTranslatef(0, (baby ? 0.5F : 1.3F) * onBack, 0);
			GL11.glRotatef(pitch + 180 * onBack, 1, 0, 0);
		}
	}

	/**
	 * Turns the panda by a quarter every eight ticks, it rests for the last of them.
	 */
	private static void roll(int ticks, float partialTicks, float height) {
		int quarter = ticks / TICKS_PER_QUARTER;
		int step = ticks % TICKS_PER_QUARTER;
		float progress = step + (step + 1 < TICKS_PER_QUARTER ? partialTicks : 0);
		float turned = progress / (TICKS_PER_QUARTER - 1);
		float y;
		switch (quarter) {
			case 0 -> y = (height + 0.2F) * turned;
			case 1 -> y = height + 0.2F + (height - 0.2F) * turned;
			case 2 -> y = height + height * (1 - turned);
			case 3 -> y = height * (1 - turned);
			default -> {
				return;
			}
		}
		GL11.glTranslatef(0, y, 0);
		GL11.glRotatef(-90 * (quarter + turned), 1, 0, 0);
	}

	@Override
	protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
		super.renderEquippedItems(entity, partialTicks);
		EntityPanda panda = (EntityPanda) entity;
		ItemStack stack = panda.getHeldItem();
		if (stack == null || !panda.isSitting() || panda.isScared()) {
			return;
		}
		float y = 1.4F;
		float z = -0.6F;
		if (panda.isEating()) {
			float chewing = MathHelper.sin((panda.ticksExisted + partialTicks) * 0.6F);
			y -= 0.09F * chewing;
			z -= 0.2F * chewing + 0.2F;
		}
		GL11.glPushMatrix();
		GL11.glTranslatef(0.1F, y, z);
		GL11.glScalef(0.5F, 0.5F, 0.5F);
		GL11.glTranslatef(-0.5F, -0.25F, ITEM_THICKNESS / 2);
		bindTexture(TextureMap.locationItemsTexture);
		for (int pass = 0; pass < stack.getItem().getRenderPasses(stack.getItemDamage()); pass++) {
			IIcon icon = stack.getItem().getIcon(stack, pass);
			if (icon != null) {
				int color = stack.getItem().getColorFromItemStack(stack, pass);
				GL11.glColor3f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
				ItemRenderer.renderItemIn2D(Tessellator.instance, icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(), icon.getIconWidth(), icon.getIconHeight(), ITEM_THICKNESS);
			}
		}
		GL11.glColor3f(1, 1, 1);
		GL11.glPopMatrix();
	}
}
