package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.client.model.quad.QuadModel;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

import java.util.List;

/**
 * The shape of a sign with the light of a block. In newer versions signs are blocks, so each side has a fixed shade.
 */
public final class SignShape {

	private static final int ROTATIONS = 16;
	private static final int TEXTURE_WIDTH = 64;
	/** The textures are half as high as wide. */
	private static final int V_SCALE = 2;

	private static final QuadModel BOARD = new QuadModel().entityBox(0, TEXTURE_WIDTH, 0, 0, -12, -14, -1, 24, 12, 2, 0);
	private static final QuadModel STICK = new QuadModel().entityBox(0, TEXTURE_WIDTH, 0, 14, -1, -2, -1, 2, 14, 2, 0);
	private static final float[][] BOARD_SHADES = getShades(BOARD);
	private static final float[][] STICK_SHADES = getShades(STICK);

	private SignShape() {
	}

	private static float[][] getShades(QuadModel model) {
		float[][] shades = new float[ROTATIONS][];
		for (int i = 0; i < ROTATIONS; i++) {
			List<QuadModel.Quad> quads = model.turned(0).rotateX(180, 0, 0).rotateY(-22.5D * i, 0, 0, false).getQuads();
			shades[i] = new float[quads.size()];
			for (int j = 0; j < shades[i].length; j++) {
				shades[i][j] = quads.get(j).getShade();
			}
		}
		return shades;
	}

	/**
	 * Takes the place of {@link net.minecraft.client.model.ModelSign#renderSign()}, everything has to be moved and rotated in the same way.
	 *
	 * @param standing If it has a stick
	 * @param meta     Metadata of the sign
	 */
	public static void render(boolean standing, int meta) {
		int rotation = standing ? meta & 15 : getWallRotation(meta);
		boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_LIGHTING);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		addQuads(tessellator, BOARD, BOARD_SHADES[rotation]);
		if (standing) {
			addQuads(tessellator, STICK, STICK_SHADES[rotation]);
		}
		tessellator.draw();
		GL11.glColor4f(1, 1, 1, 1);
		if (lighting) {
			GL11.glEnable(GL11.GL_LIGHTING);
		}
	}

	private static int getWallRotation(int meta) {
		return switch (meta) {
			case 2 -> 8;
			case 4 -> 4;
			case 5 -> 12;
			default -> 0;
		};
	}

	private static void addQuads(Tessellator tessellator, QuadModel model, float[] shades) {
		int index = 0;
		for (QuadModel.Quad quad : model.getQuads()) {
			float shade = shades[index++];
			tessellator.setColorOpaque_F(shade, shade, shade);
			for (int i = 0; i < 4; i++) {
				tessellator.addVertexWithUV(quad.getX(i) / 16, quad.getY(i) / 16, quad.getZ(i) / 16, quad.getU(i) / 16, quad.getV(i) / 16 * V_SCALE);
			}
		}
	}
}
