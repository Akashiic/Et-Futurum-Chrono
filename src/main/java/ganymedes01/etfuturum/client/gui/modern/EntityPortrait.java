package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

/**
 * The entity in a box of the screen, looking at the mouse, with the place and the light that it has in newer versions.
 */
public final class EntityPortrait {

	private static final FloatBuffer LIGHT = GLAllocation.createDirectFloatBuffer(4);
	private static final IntBuffer OLD_CLIP = GLAllocation.createDirectIntBuffer(16);

	private EntityPortrait() {
	}

	/**
	 * @param offset How much above the middle of the entity the middle of the box is, in blocks
	 */
	public static void draw(int left, int top, int right, int bottom, int size, float offset, float mouseX, float mouseY, int screenHeight, EntityLivingBase entity) {
		float feet = entity.height / 2F + offset;
		float x = (left + right) / 2F;
		float y = (top + bottom) / 2F;
		boolean wasClipping = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
		if (wasClipping) {
			OLD_CLIP.clear();
			GL11.glGetInteger(GL11.GL_SCISSOR_BOX, OLD_CLIP);
		}
		MenuBackground.startClipping(left, top, right - left, bottom - top, screenHeight);
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y + feet * size, 0F);
		GuiInventory.func_147046_a/*drawEntityOnScreen*/(0, 0, size, x - mouseX, y + (feet - getEyeHeight(entity)) * size - mouseY, entity);
		GL11.glPopMatrix();
		if (wasClipping) {
			GL11.glScissor(OLD_CLIP.get(0), OLD_CLIP.get(1), OLD_CLIP.get(2), OLD_CLIP.get(3));
		} else {
			MenuBackground.stopClipping();
		}
	}

	/**
	 * The position of the player of this client is the one of their eyes, and their eye height counts from close to there.
	 */
	private static float getEyeHeight(EntityLivingBase entity) {
		float height = entity.getEyeHeight();
		return entity instanceof EntityPlayer ? entity.yOffset + height - ((EntityPlayer) entity).getDefaultEyeHeight() : height;
	}

	/**
	 * Moves the lights of {@code RenderHelper} to in front of the entity. They are dimmer there in 1.7.10.
	 */
	public static void moveLights() {
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		setLight(GL11.GL_LIGHT0, 0.2F, -1F, 1F);
		setLight(GL11.GL_LIGHT1, -0.2F, -1F, 0F);
		GL11.glPopMatrix();
	}

	private static void setLight(int light, float x, float y, float z) {
		float length = (float) Math.sqrt(x * x + y * y + z * z);
		LIGHT.clear();
		LIGHT.put(x / length).put(y / length).put(z / length).put(0F).flip();
		GL11.glLight(light, GL11.GL_POSITION, LIGHT);
	}
}
