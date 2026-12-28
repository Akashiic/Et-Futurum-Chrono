package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.client.OpenGLHelper;
import ganymedes01.etfuturum.client.model.WolfBoxes;
import ganymedes01.etfuturum.client.renderer.TintedTextures;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.handlers.WolfArmorHandler;
import ganymedes01.etfuturum.items.ItemWolfArmor;
import net.minecraft.client.Minecraft;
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
		WolfBoxes.replace(model, 0.2F, ConfigFunctions.enableNewTextures);
		model.isChild = false;
		return model;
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
