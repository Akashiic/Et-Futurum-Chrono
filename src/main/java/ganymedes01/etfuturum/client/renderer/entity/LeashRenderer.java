package ganymedes01.etfuturum.client.renderer.entity;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * Draws leads the game doesn't draw or whose end it puts next to the hand of a player.
 */
public class LeashRenderer {

	private static final int SEGMENTS = 24;
	private static final double THICKNESS = 0.025D;
	private static final double HAND_FORWARD = 0.5D;
	private static final double HAND_SIDE = 0.35D;

	private LeashRenderer() {
	}

	/**
	 * @param x       Where the entity is drawn
	 * @param height  How far above its feet the lead starts
	 * @param forward How far in front of its middle the lead starts
	 */
	public static void render(Entity entity, Entity holder, double x, double y, double z, double height, double forward, float partialTicks) {
		double yaw = Math.toRadians(entity.prevRotationYaw + MathHelper.wrapAngleTo180_float(entity.rotationYaw - entity.prevRotationYaw) * partialTicks);
		double startX = -Math.sin(yaw) * forward;
		double startZ = Math.cos(yaw) * forward;
		double endX = interpolate(holder.prevPosX, holder.posX, partialTicks) - interpolate(entity.prevPosX, entity.posX, partialTicks) - startX;
		double endY = interpolate(holder.prevPosY, holder.posY, partialTicks) - interpolate(entity.prevPosY, entity.posY, partialTicks) - height - holder.yOffset + entity.yOffset;
		double endZ = interpolate(holder.prevPosZ, holder.posZ, partialTicks) - interpolate(entity.prevPosZ, entity.posZ, partialTicks) - startZ;
		if (holder instanceof EntityPlayer player) {
			double playerYaw = Math.toRadians(player.prevRotationYaw + MathHelper.wrapAngleTo180_float(player.rotationYaw - player.prevRotationYaw) * partialTicks);
			endX += -Math.sin(playerYaw) * HAND_FORWARD - Math.cos(playerYaw) * HAND_SIDE;
			endY += player.height * 0.55D;
			endZ += Math.cos(playerYaw) * HAND_FORWARD - Math.sin(playerYaw) * HAND_SIDE;
		} else if (!(holder instanceof EntityHanging)) {
			endY += holder.height * 0.7D;
		}

		GL11.glPushMatrix();
		GL11.glTranslated(x + startX, y + height, z + startZ);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		drawStrip(endX, endY, endZ, 0, THICKNESS);
		drawStrip(endX, endY, endZ, THICKNESS, 0);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
	}

	private static void drawStrip(double endX, double endY, double endZ, double firstY, double secondY) {
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawing(GL11.GL_TRIANGLE_STRIP);
		for (int i = 0; i <= SEGMENTS; i++) {
			if (i % 2 == 0) {
				tessellator.setColorRGBA_F(0.5F, 0.4F, 0.3F, 1);
			} else {
				tessellator.setColorRGBA_F(0.35F, 0.28F, 0.21F, 1);
			}
			double progress = (double) i / SEGMENTS;
			//It hangs from the higher end
			double y = endY > 0 ? endY * progress * progress : endY - endY * (1 - progress) * (1 - progress);
			tessellator.addVertex(endX * progress, y + firstY, endZ * progress);
			tessellator.addVertex(endX * progress + THICKNESS, y + secondY, endZ * progress + THICKNESS);
		}
		tessellator.draw();
	}

	private static double interpolate(double previous, double current, float partialTicks) {
		return previous + (current - previous) * partialTicks;
	}
}
