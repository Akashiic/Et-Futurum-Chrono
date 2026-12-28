package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.renderer.TintedTextures;
import ganymedes01.etfuturum.core.handlers.WolfArmorHandler;
import ganymedes01.etfuturum.items.ItemWolfArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelWolf;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Draws the armor over a wolf, with its color and its cracks.
 */
public final class WolfArmorRenderer {

	private static final ResourceLocation TEXTURE = AnimatedMobRenderer.getTexture("wolf_armor");
	private static final ResourceLocation DYED_TEXTURE = AnimatedMobRenderer.getTexture("wolf_armor_dyed");
	private static final ResourceLocation[] CRACKS = {AnimatedMobRenderer.getTexture("wolf_armor_crackiness_low"),
			AnimatedMobRenderer.getTexture("wolf_armor_crackiness_medium"), AnimatedMobRenderer.getTexture("wolf_armor_crackiness_high")};
	private static final float SCALE = 0.0625F;
	private static final int WHITE = 0xFFFFFF;
	private static final ModelWolf MODEL = createModel();

	private WolfArmorRenderer() {
	}

	/**
	 * The wolf of vanilla with boxes that are a bit bigger.
	 */
	private static ModelWolf createModel() {
		ModelWolf model = new ModelWolf();
		float grow = 0.2F;
		ModelRenderer head = clear(model, 0);
		head.setTextureOffset(0, 0).addBox(-3, -3, -2, 6, 6, 4, grow);
		head.setTextureOffset(16, 14).addBox(-3, -5, 0, 2, 2, 1, grow);
		head.setTextureOffset(16, 14).addBox(1, -5, 0, 2, 2, 1, grow);
		head.setTextureOffset(0, 10).addBox(-1.5F, 0, -5, 3, 3, 4, grow);
		clear(model, 1).setTextureOffset(18, 14).addBox(-4, -2, -3, 6, 9, 6, grow);
		clear(model, 2).setTextureOffset(21, 0).addBox(-4, -3, -3, 8, 6, 7, grow);
		for (int i = 3; i < 7; i++) {
			clear(model, i).setTextureOffset(0, 18).addBox(-1, 0, -1, 2, 8, 2, grow);
		}
		clear(model, 7).setTextureOffset(9, 18).addBox(-1, 0, -1, 2, 8, 2, grow);
		model.isChild = false;
		return model;
	}

	private static ModelRenderer clear(ModelWolf model, int part) {
		ModelRenderer renderer = (ModelRenderer) model.boxList.get(part);
		renderer.cubeList.clear();
		return renderer;
	}

	/**
	 * Call it while the wolf is drawn, with everything still in its place.
	 */
	public static void render(EntityWolf wolf, float partialTicks) {
		ItemStack armor = WolfArmorHandler.getArmor(wolf);
		if (armor == null || wolf.isChild() || wolf.isInvisible()) {
			return;
		}
		draw(wolf, partialTicks, TEXTURE);
		int color = ItemWolfArmor.getColor(armor);
		if (color != ItemWolfArmor.NO_COLOR) {
			draw(wolf, partialTicks, DYED_TEXTURE, color);
			GL11.glColor3f(1, 1, 1);
		}
		int cracks = WolfArmorHandler.getCracks(armor);
		if (cracks > 0) {
			GL11.glEnable(GL11.GL_BLEND);
			OpenGLHelper.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glDepthMask(false);
			draw(wolf, partialTicks, CRACKS[cracks - 1]);
			GL11.glDepthMask(true);
			GL11.glDisable(GL11.GL_BLEND);
		}
	}

	private static void draw(EntityWolf wolf, float partialTicks, ResourceLocation texture) {
		draw(wolf, partialTicks, texture, WHITE);
	}

	private static void draw(EntityWolf wolf, float partialTicks, ResourceLocation texture, int color) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		TintedTextures.dye(color);
		float amount = Math.min(1, wolf.prevLimbSwingAmount + (wolf.limbSwingAmount - wolf.prevLimbSwingAmount) * partialTicks);
		float swing = wolf.limbSwing - wolf.limbSwingAmount * (1 - partialTicks);
		float headYaw = interpolate(wolf.prevRotationYawHead, wolf.rotationYawHead, partialTicks) - interpolate(wolf.prevRenderYawOffset, wolf.renderYawOffset, partialTicks);
		float headPitch = wolf.prevRotationPitch + (wolf.rotationPitch - wolf.prevRotationPitch) * partialTicks;
		MODEL.setLivingAnimations(wolf, swing, amount, partialTicks);
		MODEL.render(wolf, swing, amount, wolf.getTailRotation(), headYaw, headPitch, SCALE);
	}

	private static float interpolate(float previous, float current, float partialTicks) {
		return previous + MathHelper.wrapAngleTo180_float(current - previous) * partialTicks;
	}
}
