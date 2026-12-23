package ganymedes01.etfuturum.client.particle;

import ganymedes01.etfuturum.client.OpenGLHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * A glowing particle that does not turn towards the player.
 */
public abstract class OrientedFX extends EtFuturumFXParticle {

	private static final float[][] CORNERS = {{1, -1}, {1, 1}, {-1, 1}, {-1, -1}};

	protected OrientedFX(World world, double x, double y, double z, int maxAge, String texture) {
		super(world, x, y, z, 0, 0, 0, maxAge, 1.0F, 0xFFFFFFFF, texture, 1);
		motionX = motionY = motionZ = 0;
	}

	/**
	 * Has to call {@link #addQuad} for both sides
	 */
	protected abstract void addQuads(Tessellator tessellator, double x, double y, double z, float partialTicks);

	@Override
	public void renderParticle(Tessellator tessellator, float partialTicks, float rx, float rxz, float rz, float ryz, float rxy) {
		int prevTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		Minecraft.getMinecraft().getTextureManager().bindTexture(resourceLocations[0]);
		OpenGLHelper.enableBlend();
		OpenGLHelper.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

		tessellator.startDrawingQuads();
		tessellator.setBrightness(getBrightnessForRender(partialTicks));
		addQuads(tessellator, prevPosX + (posX - prevPosX) * partialTicks - EntityFX.interpPosX, prevPosY + (posY - prevPosY) * partialTicks - EntityFX.interpPosY,
				prevPosZ + (posZ - prevPosZ) * partialTicks - EntityFX.interpPosZ, partialTicks);
		tessellator.draw();

		OpenGLHelper.disableBlend();
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
	}

	/**
	 * Adds a square that is first turned around its own Y axis by the roll, then around the X axis by the pitch and around the Y axis by the yaw, all in radians.
	 */
	protected static void addQuad(Tessellator tessellator, double x, double y, double z, float size, float yaw, float pitch, float roll, double minV, double maxV) {
		float sinYaw = MathHelper.sin(yaw);
		float cosYaw = MathHelper.cos(yaw);
		float sinPitch = MathHelper.sin(pitch);
		float cosPitch = MathHelper.cos(pitch);
		float sinRoll = MathHelper.sin(roll);
		float cosRoll = MathHelper.cos(roll);
		for (float[] corner : CORNERS) {
			float cornerX = corner[0] * cosRoll;
			float rolledZ = -corner[0] * sinRoll;
			float cornerY = corner[1] * cosPitch - rolledZ * sinPitch;
			float cornerZ = corner[1] * sinPitch + rolledZ * cosPitch;
			tessellator.addVertexWithUV(x + (cornerX * cosYaw + cornerZ * sinYaw) * size, y + cornerY * size, z + (cornerZ * cosYaw - cornerX * sinYaw) * size,
					corner[0] > 0 ? 1 : 0, corner[1] > 0 ? minV : maxV);
		}
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return 0xF000F0;
	}

	@Override
	public float getBrightness(float partialTicks) {
		return 1.0F;
	}
}
