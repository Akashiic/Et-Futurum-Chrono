package ganymedes01.etfuturum.client.renderer.item;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

/**
 * Brings item renderers to where newer versions start to draw an item in the hand, so that the numbers of its model can be used.
 */
public final class HandTransforms {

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
		undoToolTransform();
		moveFromArmToHand();
	}

	/**
	 * The same for items that are neither tools nor blocks.
	 */
	static void moveFlatItemToHand() {
		undoFlatItemTransform();
		moveFromArmToHand();
	}

	/**
	 * The same for blocks, with what ForgeHooksClient.renderEquippedItem does to them.
	 */
	static void moveBlockToHand() {
		GL11.glTranslatef(0.5F, 0.5F, 0.5F);
		moveCenteredBlockToHand();
	}

	/**
	 * The same for blocks that are drawn around the origin.
	 */
	static void moveCenteredBlockToHand() {
		GL11.glScalef(-1 / 0.375F, -1 / 0.375F, 1 / 0.375F);
		GL11.glRotatef(-45, 0, 1, 0);
		GL11.glRotatef(-20, 1, 0, 0);
		GL11.glTranslatef(PIXEL, -0.625F, 0.25F);
		moveFromArmToHand();
	}

	private static void undoToolTransform() {
		undoToolRotation();
		GL11.glTranslatef(0, -0.1875F, 0);
		undoArmTransform();
	}

	private static void undoToolRotation() {
		GL11.glRotatef(-45, 0, 1, 0);
		GL11.glRotatef(100, 1, 0, 0);
		GL11.glScalef(1.6F, -1.6F, 1.6F);
	}

	private static void undoArmTransform() {
		GL11.glTranslatef(PIXEL, -0.4375F, -PIXEL);
	}

	private static void undoFlatItemTransform() {
		GL11.glRotatef(-20, 0, 0, 1);
		GL11.glRotatef(90, 1, 0, 0);
		GL11.glRotatef(-60, 0, 0, 1);
		GL11.glScalef(1 / 0.375F, 1 / 0.375F, 1 / 0.375F);
		GL11.glTranslatef(-0.1875F, -0.625F, 0.125F);
	}

	private static void moveFromArmToHand() {
		GL11.glRotatef(-90, 1, 0, 0);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glTranslatef(PIXEL, 0.125F, -0.625F);
	}

	/**
	 * To be called right before ItemRenderer draws the sprite of an item into the hand of a player or a mob. It ends up where newer
	 * versions hold it, and whatever the arm does, like blocking, still moves it.
	 */
	public static void correctSpriteInHand(ItemStack stack) {
		Item item = stack.getItem();
		if (item == Items.bow) {
			undoToolRotation();
			GL11.glRotatef(20, 0, 1, 0);
			GL11.glTranslatef(0, -0.125F, -0.3125F);
			undoArmTransform();
			moveFromArmToHand();
			display(-80, 260, -40, -1, -2, 2.5F, 0.9F);
		} else if (!item.isFull3D()) {
			moveFlatItemToHand();
			display(0, 0, 0, 0, 3, 1, 0.55F);
		} else if (item.shouldRotateAroundWhenRendering()) {
			undoToolRotation();
			GL11.glTranslatef(0, -0.0625F, 0);
			GL11.glRotatef(180, 0, 0, 1);
			undoArmTransform();
			moveFromArmToHand();
			display(0, 90, 55, 0, 4, 2.5F, 0.85F);
		} else {
			moveToHand();
			display(0, -90, 55, 0, 4, 0.5F, 0.85F);
		}
		//ItemRenderer draws the back of the sprite of newer versions, and moves it before that
		GL11.glTranslatef(1, 0, 7.5F * PIXEL);
		GL11.glRotatef(180, 0, 1, 0);
		undoForgeTransform();
	}

	/**
	 * Undoes what ItemRenderer does after it has moved to the hand.
	 */
	static void moveToFirstPersonHand() {
		GL11.glScalef(2.5F, 2.5F, 2.5F);
		GL11.glRotatef(-45, 0, 1, 0);
	}

	/**
	 * From the corner of a slot to its middle.
	 */
	static void moveToSlot() {
		GL11.glTranslatef(8, 8, 8);
		GL11.glScalef(16, -16, 16);
	}

	/**
	 * Starts to draw a model in a slot, for a renderer that does not ask Forge to turn it.
	 */
	public static void startSlot(float rotationX, float rotationY, float rotationZ, float x, float y, float z, float scale) {
		moveToSlot();
		display(rotationX, rotationY, rotationZ, x, y, z, scale);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
	}

	public static void endSlot() {
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_LIGHTING);
	}

	/**
	 * Undoes what ForgeHooksClient.renderEntityItem does. The rotation and the height of the item are left to it.
	 *
	 * @param minY the lowest part of the model after its transform, which floats one pixel above the ground
	 */
	static void moveToGround(float minY) {
		GL11.glScalef(2, 2, 2);
		GL11.glTranslatef(0, PIXEL - minY, 0);
	}

	/**
	 * The same for an item in a frame.
	 */
	static void moveToFrame() {
		GL11.glScalef(2, 2, 2);
		GL11.glTranslatef(0, 0.09F, 0);
		GL11.glScalef(0.5F, 0.5F, 0.5F);
		//Frames look the other way in newer versions
		GL11.glRotatef(180, 0, 1, 0);
	}

	/**
	 * Undoes what RenderItem does to a block in a frame.
	 */
	static void moveBlockToFrame(float scale) {
		GL11.glScalef(1 / scale, 1 / scale, 1 / scale);
		GL11.glRotatef(90, 0, 1, 0);
		GL11.glTranslatef(0, -0.05F, 0);
		GL11.glScalef(0.8F, 0.8F, 0.8F);
		GL11.glTranslatef(0, 0.09F, 0);
		GL11.glScalef(0.5F, 0.5F, 0.5F);
		GL11.glRotatef(180, 0, 1, 0);
	}

	/**
	 * What the display section of a model says, with the position in pixels.
	 */
	static void display(float rotationX, float rotationY, float rotationZ, float x, float y, float z, float scale) {
		GL11.glTranslatef(x * PIXEL, y * PIXEL, z * PIXEL);
		GL11.glRotatef(rotationX, 1, 0, 0);
		GL11.glRotatef(rotationY, 0, 1, 0);
		GL11.glRotatef(rotationZ, 0, 0, 1);
		GL11.glScalef(scale, scale, scale);
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
	}
}
