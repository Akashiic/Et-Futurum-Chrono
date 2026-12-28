package ganymedes01.etfuturum.client.renderer.entity;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * Draws leads like the newer versions, with a rope that is lit from one end to the other.
 */
public class LeashRenderer {

	private static final int SEGMENTS = 24;
	private static final double WIDTH = 0.05D;
	private static final float DARK_SEGMENT = 0.7F;
	private static final int FULL_BLOCK_LIGHT = 15 << 4;

	private LeashRenderer() {
	}

	/**
	 * @param x Where the entity is drawn
	 */
	public static void render(Entity entity, Entity holder, double x, double y, double z, float partialTicks) {
		Vec3 position = LeashPoints.getPosition(entity, partialTicks);
		Vec3 holderPosition = LeashPoints.getPosition(holder, partialTicks);
		int startLight = getLight(entity, position);
		int endLight = getLight(holder, holderPosition);
		float yaw = LeashPoints.getBodyYaw(entity, partialTicks);
		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;

		GL11.glPushMatrix();
		GL11.glTranslated(x, y - entity.yOffset + entity.ySize, z);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glShadeModel(GL11.GL_FLAT);
		if (LeashPoints.hasFour(entity, holder)) {
			Vec3[] starts = LeashPoints.getFour(entity);
			Vec3[] ends = LeashPoints.getFourOfHolder(holder);
			float holderYaw = LeashPoints.getBodyYaw(holder, partialTicks);
			for (int i = 0; i < starts.length; i++) {
				starts[i].rotateAroundY(-yaw);
				ends[i].rotateAroundY(-holderYaw);
				drawRope(starts[i], position.subtract(holderPosition.addVector(ends[i].xCoord, ends[i].yCoord, ends[i].zCoord)), false, startLight, endLight);
			}
		} else {
			Vec3 start = LeashPoints.getStart(entity);
			start.rotateAroundY(-yaw);
			drawRope(start, position.subtract(LeashPoints.getHeldEnd(holder, partialTicks)), true, startLight, endLight);
		}
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_CULL_FACE);
		//The rope leaves its own color and light behind
		GL11.glColor4f(1, 1, 1, 1);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
		GL11.glPopMatrix();
	}

	/**
	 * @param end     Seen from the entity, like the start
	 * @param isSlack If it hangs down from its higher end
	 */
	private static void drawRope(Vec3 start, Vec3 end, boolean isSlack, int startLight, int endLight) {
		double x = end.xCoord - start.xCoord;
		double y = end.yCoord - start.yCoord;
		double z = end.zCoord - start.zCoord;
		double length = Math.sqrt(x * x + z * z);
		double sideX = length == 0 ? 0 : z / length * WIDTH / 2;
		double sideZ = length == 0 ? 0 : x / length * WIDTH / 2;
		GL11.glPushMatrix();
		GL11.glTranslated(start.xCoord, start.yCoord, start.zCoord);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawing(GL11.GL_TRIANGLE_STRIP);
		for (int i = 0; i <= SEGMENTS; i++) {
			double progress = (double) i / SEGMENTS;
			prepare(tessellator, i % 2 == 0, startLight, endLight, progress);
			double height = getHeight(y, progress, isSlack);
			tessellator.addVertex(x * progress - sideX, height + WIDTH, z * progress + sideZ);
			tessellator.addVertex(x * progress + sideX, height, z * progress - sideZ);
		}
		for (int i = SEGMENTS; i >= 0; i--) {
			double progress = (double) i / SEGMENTS;
			prepare(tessellator, i % 2 == 1, startLight, endLight, progress);
			double height = getHeight(y, progress, isSlack);
			tessellator.addVertex(x * progress - sideX, height, z * progress + sideZ);
			tessellator.addVertex(x * progress + sideX, height + WIDTH, z * progress - sideZ);
		}
		tessellator.draw();
		GL11.glPopMatrix();
	}

	private static double getHeight(double end, double progress, boolean isSlack) {
		if (!isSlack) {
			return end * progress;
		}
		return end > 0 ? end * progress * progress : end - end * (1 - progress) * (1 - progress);
	}

	private static void prepare(Tessellator tessellator, boolean isDark, int startLight, int endLight, double progress) {
		float shade = isDark ? DARK_SEGMENT : 1;
		tessellator.setColorOpaque_F(0.5F * shade, 0.4F * shade, 0.3F * shade);
		tessellator.setBrightness(mix(startLight >> 16, endLight >> 16, progress) << 16 | mix(startLight & 0xFFFF, endLight & 0xFFFF, progress));
	}

	/**
	 * The light only has whole levels.
	 */
	private static int mix(int start, int end, double progress) {
		return (int) ((start >> 4) + ((end >> 4) - (start >> 4)) * progress) << 4;
	}

	private static int getLight(Entity entity, Vec3 position) {
		World world = entity.worldObj;
		int x = MathHelper.floor_double(position.xCoord);
		int y = MathHelper.floor_double(position.yCoord + LeashPoints.getEyeHeight(entity));
		int z = MathHelper.floor_double(position.zCoord);
		int light = world.blockExists(x, 0, z) ? world.getLightBrightnessForSkyBlocks(x, y, z, 0) : 0;
		return entity.isBurning() ? light & 0xFFFF0000 | FULL_BLOCK_LIGHT : light;
	}
}
