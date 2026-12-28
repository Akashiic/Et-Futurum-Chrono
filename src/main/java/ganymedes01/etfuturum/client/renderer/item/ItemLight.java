package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.client.renderer.ShaderPacks;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.client.renderer.GLAllocation;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

/**
 * Where the light of items in inventories comes from in the newer version. The directions are relative to the screen, with Y pointing down.
 */
public enum ItemLight {

	/** For blocks and the items that look like them. */
	BLOCK(-0.9334F, -0.2627F, -0.2443F, -0.1036F, -0.9766F, 0.1884F),
	/** For flat items, and the ones that ask for the light from the front in their model. */
	FRONT(-0.2225F, -0.1715F, 0.9597F, -0.215F, -0.9718F, 0.0966F);

	private static final float AMBIENT = 0.4F;
	private static final float DIFFUSE = 0.6F;

	private static final FloatBuffer STATE = GLAllocation.createDirectFloatBuffer(16);

	private final float[] first;
	private final float[] second;
	private final FloatBuffer buffer = GLAllocation.createDirectFloatBuffer(4);

	ItemLight(float firstX, float firstY, float firstZ, float secondX, float secondY, float secondZ) {
		first = new float[]{firstX, firstY, firstZ};
		second = new float[]{secondX, secondY, secondZ};
	}

	/**
	 * Moves the two lights of the standard item lighting. The matrix has to be the one of the screen.
	 */
	public void moveLights() {
		if (!ConfigFunctions.enableNewTextures) {
			return;
		}
		moveLight(GL11.GL_LIGHT0, first);
		moveLight(GL11.GL_LIGHT1, second);
	}

	private void moveLight(int light, float[] direction) {
		buffer.clear();
		buffer.put(direction).put(0).flip();
		GL11.glLight(light, GL11.GL_POSITION, buffer);
	}

	/**
	 * @return How bright something is that faces this direction, from 0 to 1. It does not have to be normalized.
	 */
	public float getShade(double x, double y, double z) {
		double length = Math.sqrt(x * x + y * y + z * z);
		double light = Math.max(0, first[0] * x + first[1] * y + first[2] * z) + Math.max(0, second[0] * x + second[1] * y + second[2] * z);
		return (float) Math.min(1, AMBIENT + DIFFUSE * light / length);
	}

	/**
	 * The lights of vanilla add up to more than the full light on sides that face up. OpenGL limits them only after they are
	 * multiplied by the color, the newer version before.
	 *
	 * @return What a color has to be multiplied with so that it doesn't get too bright, in the matrix and light that are set
	 */
	public static float getLimit(float normalX, float normalY, float normalZ) {
		if (!GL11.glIsEnabled(GL11.GL_LIGHTING) || ShaderPacks.isInUse()) {
			return 1;
		}
		STATE.clear();
		GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, STATE);
		float x = STATE.get(0) * normalX + STATE.get(4) * normalY + STATE.get(8) * normalZ;
		float y = STATE.get(1) * normalX + STATE.get(5) * normalY + STATE.get(9) * normalZ;
		float z = STATE.get(2) * normalX + STATE.get(6) * normalY + STATE.get(10) * normalZ;
		float light = getLight(GL11.GL_LIGHT0, x, y, z) + getLight(GL11.GL_LIGHT1, x, y, z);
		return 1 / Math.max(1, AMBIENT + DIFFUSE * light / (float) Math.sqrt(x * x + y * y + z * z));
	}

	private static float getLight(int light, float x, float y, float z) {
		STATE.clear();
		GL11.glGetLight(light, GL11.GL_POSITION, STATE);
		return Math.max(0, STATE.get(0) * x + STATE.get(1) * y + STATE.get(2) * z);
	}
}
