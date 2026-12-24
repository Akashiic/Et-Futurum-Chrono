package ganymedes01.etfuturum.client.renderer.item;

import org.lwjgl.opengl.GL11;

/**
 * Brings item renderers to where newer versions start to draw an item in the hand, so that the numbers of its model can be used.
 */
final class HandTransforms {

	private static final float PIXEL = 0.0625F;

	private HandTransforms() {
	}

	/**
	 * That of ForgeHooksClient.renderEquippedItem.
	 */
	static void undoForgeTransform() {
		GL11.glTranslatef(0.9375F, 0.0625F, 0);
		GL11.glRotatef(-335, 0, 0, 1);
		GL11.glRotatef(-50, 0, 1, 0);
		GL11.glScalef(1 / 1.5F, 1 / 1.5F, 1 / 1.5F);
		GL11.glTranslatef(0, 0.3F, 0);
	}

	/**
	 * Undoes what the renderers of players and mobs do for tools, back to the arm, and moves on to the hand.
	 */
	static void moveToHand() {
		GL11.glRotatef(-45, 0, 1, 0);
		GL11.glRotatef(100, 1, 0, 0);
		GL11.glScalef(1.6F, -1.6F, 1.6F);
		GL11.glTranslatef(PIXEL, -0.625F, -PIXEL);

		GL11.glRotatef(-90, 1, 0, 0);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glTranslatef(PIXEL, 0.125F, -0.625F);
	}

	/**
	 * Undoes what ItemRenderer does after it has moved to the hand.
	 */
	static void moveToFirstPersonHand() {
		GL11.glScalef(2.5F, 2.5F, 2.5F);
		GL11.glRotatef(-45, 0, 1, 0);
	}
}
