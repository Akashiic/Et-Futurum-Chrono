package ganymedes01.etfuturum.client.hand;

import org.lwjgl.opengl.GL11;

/**
 * The left hand is drawn like the right one, but as a mirror image. The faces of everything look the other way then.
 */
public final class HandMirror {

	private static boolean isMirrored;

	private HandMirror() {
	}

	public static boolean isMirrored() {
		return isMirrored;
	}

	/**
	 * Everything that is drawn after this is a mirror image, until the matrix is restored and {@link #setMirrored(boolean)} is called.
	 */
	public static void mirror() {
		GL11.glScalef(-1, 1, 1);
		setMirrored(true);
	}

	/**
	 * To be called when the matrix has become a mirror image, or is none anymore.
	 */
	public static void setMirrored(boolean mirrored) {
		if (mirrored != isMirrored) {
			isMirrored = mirrored;
			GL11.glFrontFace(mirrored ? GL11.GL_CW : GL11.GL_CCW);
		}
	}

	/**
	 * Draws something that has its middle at x = 0 and would look wrong as a mirror image, like blocks.
	 */
	public static void drawUnmirrored(Runnable draw) {
		if (!isMirrored) {
			draw.run();
			return;
		}
		GL11.glPushMatrix();
		GL11.glScalef(-1, 1, 1);
		setMirrored(false);
		try {
			draw.run();
		} finally {
			setMirrored(true);
			GL11.glPopMatrix();
		}
	}
}
