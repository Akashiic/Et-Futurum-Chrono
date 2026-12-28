package ganymedes01.etfuturum.client.options;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Portals and nausea turn the world around. 1.7.10 only has one strength for both of them, so the end of the nausea looks like a portal.
 */
public final class ScreenDistortion {

	private static final ResourceLocation NAUSEA = new ResourceLocation("textures/misc/nausea.png");
	private static final float PORTAL_START = 0.0125F;
	private static final float PORTAL_END = 0.05F;
	private static final float NAUSEA_START = 1 / 150F;
	private static final float NAUSEA_END = 1 / 20F;
	/** When it begins to stop, in ticks before the end of the effect */
	private static final int NAUSEA_END_TIME = 60;
	private static final float PORTAL_SPEED = 20;
	private static final float NAUSEA_SPEED = 7;

	private static float portal, prevPortal;
	private static float nausea, prevNausea;
	private static float angle;
	private static float speed;

	private ScreenDistortion() {
	}

	public static void tick(EntityPlayerSP player, boolean isInPortal) {
		prevPortal = portal;
		prevNausea = nausea;
		portal = clamp(portal + (isInPortal ? PORTAL_START : -PORTAL_END));
		PotionEffect effect = player.getActivePotionEffect(Potion.confusion);
		nausea = effect == null ? 0 : clamp(nausea + (effect.getDuration() > NAUSEA_END_TIME ? NAUSEA_START : -NAUSEA_END));
		if (portal > 0 || nausea > 0) {
			speed = (portal * PORTAL_SPEED + nausea * NAUSEA_SPEED) / (portal + nausea);
			angle += speed;
		} else {
			speed = 0;
		}
	}

	private static float clamp(float strength) {
		return Math.max(0, Math.min(1, strength));
	}

	public static float getPortal(float partialTicks) {
		return prevPortal + (portal - prevPortal) * partialTicks;
	}

	private static float getNausea(float partialTicks) {
		return prevNausea + (nausea - prevNausea) * partialTicks;
	}

	/**
	 * @return How much the world is distorted
	 */
	public static float getStrength(float partialTicks) {
		float scale = ModernOption.DISTORTION.getScale();
		return Math.max(getPortal(partialTicks), getNausea(partialTicks)) * scale * scale;
	}

	public static float getAngle(float partialTicks) {
		return angle + speed * partialTicks;
	}

	/**
	 * What there is instead of the distortion if it was reduced.
	 */
	public static void drawNausea(int width, int height, float partialTicks) {
		float strength = getNausea(partialTicks) * (1 - ModernOption.DISTORTION.getScale());
		if (strength <= 0 || getPortal(partialTicks) > 0) {
			return;
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(NAUSEA);
		GL11.glPushMatrix();
		float size = 2 - strength;
		GL11.glTranslatef(width / 2F, height / 2F, 0);
		GL11.glScalef(size, size, 1);
		GL11.glTranslatef(-width / 2F, -height / 2F, 0);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDepthMask(false);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
		GL11.glColor4f(0.2F * strength, 0.4F * strength, 0.2F * strength, 1);
		for (int i = 0; i < 2; i++) {
			Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(0, 0, 0, 0, width, height, width, height);
		}
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glPopMatrix();
	}
}
