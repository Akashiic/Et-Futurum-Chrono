package ganymedes01.etfuturum.client.combat;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.client.skins.ClientSkinOptions;
import ganymedes01.etfuturum.combat.AttackCharge;
import ganymedes01.etfuturum.combat.AttackCooldown;
import ganymedes01.etfuturum.combat.AttackIndicatorPosition;
import ganymedes01.etfuturum.combat.AttackSpeeds;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

/**
 * Shows how far the attack of the player has recharged, below the crosshair or next to the hotbar.
 */
public final class AttackIndicator {

	public static final AttackIndicator INSTANCE = new AttackIndicator();

	private static final ResourceLocation CROSSHAIR_FULL = getSprite("crosshair_attack_indicator_full");
	private static final ResourceLocation CROSSHAIR_BACKGROUND = getSprite("crosshair_attack_indicator_background");
	private static final ResourceLocation CROSSHAIR_PROGRESS = getSprite("crosshair_attack_indicator_progress");
	private static final ResourceLocation HOTBAR_BACKGROUND = getSprite("hotbar_attack_indicator_background");
	private static final ResourceLocation HOTBAR_PROGRESS = getSprite("hotbar_attack_indicator_progress");
	private static final int CROSSHAIR_WIDTH = 16;
	private static final int CROSSHAIR_HEIGHT = 4;
	private static final int HOTBAR_SIZE = 18;
	/** Only weapons that are slower than the hand show that they are ready. */
	private static final float HAND_DELAY = 5;
	private static final float HAND_SPEED = 0.4F;

	private float delay = HAND_DELAY;

	private AttackIndicator() {
	}

	private static ResourceLocation getSprite(String name) {
		return new ResourceLocation("textures/gui/sprites/hud/" + name + ".png");
	}

	/**
	 * @return Null if attacks don't recharge on this server
	 */
	private static AttackCharge getCharge() {
		Minecraft mc = Minecraft.getMinecraft();
		return mc.thePlayer == null ? null : AttackCooldown.getCharge(mc.thePlayer);
	}

	/**
	 * The player has attacked, missed or stopped to break a block.
	 */
	public static void restart() {
		AttackCharge charge = getCharge();
		if (charge != null) {
			charge.reset();
		}
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.player == Minecraft.getMinecraft().thePlayer) {
			AttackCooldown.tick(event.player);
			delay = AttackSpeeds.getDelay(event.player);
		}
	}

	/**
	 * The hand goes down after an attack and comes back while it recharges.
	 *
	 * @param height Of the last tick, from 0 to 1
	 */
	public static float getHandHeight(float height) {
		AttackCharge charge = getCharge();
		float strength = charge == null ? 1 : charge.getStrength(1, INSTANCE.delay);
		return height + MathHelper.clamp_float(strength * strength * strength - height, -HAND_SPEED, HAND_SPEED);
	}

	@SubscribeEvent
	public void onOverlay(RenderGameOverlayEvent.Post event) {
		boolean crosshair = event.type == ElementType.CROSSHAIRS && ConfigMechanics.attackIndicator == AttackIndicatorPosition.CROSSHAIR;
		if (!crosshair && (event.type != ElementType.HOTBAR || ConfigMechanics.attackIndicator != AttackIndicatorPosition.HOTBAR)) {
			return;
		}
		AttackCharge charge = getCharge();
		if (charge == null) {
			return;
		}
		int width = event.resolution.getScaledWidth();
		int height = event.resolution.getScaledHeight();
		float strength = charge.getStrength(0, delay);
		if (crosshair) {
			drawAtCrosshair(strength, width / 2 - 8, height / 2 + 9);
		} else if (strength < 1) {
			drawAtHotbar(strength, width / 2 + (ClientSkinOptions.isLeftHanded(Minecraft.getMinecraft().thePlayer) ? -113 : 97), height - 20);
		}
	}

	private void drawAtCrosshair(float strength, int x, int y) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.gameSettings.thirdPersonView != 0 || mc.gameSettings.showDebugInfo) {
			return;
		}
		boolean ready = strength >= 1;
		if (ready && (delay <= HAND_DELAY || !(mc.pointedEntity instanceof EntityLivingBase) || !mc.pointedEntity.isEntityAlive())) {
			return;
		}
		//Inverts what is behind it, like the crosshair
		begin(GL11.GL_ONE_MINUS_DST_COLOR, GL11.GL_ONE_MINUS_SRC_COLOR);
		if (ready) {
			draw(CROSSHAIR_FULL, x, y, 0, CROSSHAIR_WIDTH, CROSSHAIR_WIDTH, CROSSHAIR_WIDTH, CROSSHAIR_WIDTH);
		} else {
			draw(CROSSHAIR_BACKGROUND, x, y, 0, CROSSHAIR_WIDTH, CROSSHAIR_HEIGHT, CROSSHAIR_WIDTH, CROSSHAIR_HEIGHT);
			draw(CROSSHAIR_PROGRESS, x, y, 0, (int) (strength * (CROSSHAIR_WIDTH + 1)), CROSSHAIR_HEIGHT, CROSSHAIR_WIDTH, CROSSHAIR_HEIGHT);
		}
		end();
	}

	private static void drawAtHotbar(float strength, int x, int y) {
		int progress = (int) (strength * (HOTBAR_SIZE + 1));
		begin(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		draw(HOTBAR_BACKGROUND, x, y, 0, HOTBAR_SIZE, HOTBAR_SIZE, HOTBAR_SIZE, HOTBAR_SIZE);
		draw(HOTBAR_PROGRESS, x, y + HOTBAR_SIZE - progress, HOTBAR_SIZE - progress, HOTBAR_SIZE, progress, HOTBAR_SIZE, HOTBAR_SIZE);
		end();
	}

	private static void begin(int source, int destination) {
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(source, destination, 1, 0);
	}

	private static void end() {
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
		GL11.glDisable(GL11.GL_BLEND);
		//What is drawn next expects it
		Minecraft.getMinecraft().getTextureManager().bindTexture(Gui.icons);
	}

	private static void draw(ResourceLocation sprite, int x, int y, int v, int width, int height, int spriteWidth, int spriteHeight) {
		if (width > 0 && height > 0) {
			Minecraft.getMinecraft().getTextureManager().bindTexture(sprite);
			Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(x, y, 0, v, width, height, spriteWidth, spriteHeight);
		}
	}
}
