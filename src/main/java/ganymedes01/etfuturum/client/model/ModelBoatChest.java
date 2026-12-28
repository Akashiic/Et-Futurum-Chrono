package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;

/**
 * The chest in a boat, which is smaller than the block. It has the same position as the model of the boat.
 */
public class ModelBoatChest extends ModelBase {

	private static final float SCALE = 0.0625F;
	/** How much lower the chest is in a boat than on a raft. */
	private static final float RAFT_HEIGHT = 5.1F;

	private final ModelRenderer[] parts;

	public ModelBoatChest() {
		textureWidth = 128;
		textureHeight = 128;
		parts = new ModelRenderer[]{part(76, 12, 8, 12, -2, -5, -6), part(59, 12, 4, 12, -2, -9, -6), part(59, 2, 4, 1, -1, -6, -1)};
	}

	private ModelRenderer part(int v, int width, int height, int depth, float x, float y, float z) {
		ModelRenderer part = new ModelRenderer(this, 0, v);
		part.addBox(0, 0, 0, width, height, depth);
		part.setRotationPoint(x, y, z);
		part.rotateAngleY = (float) -Math.PI / 2;
		return part;
	}

	public void render(boolean raft) {
		GL11.glPushMatrix();
		GL11.glRotatef(90, 0, 1, 0);
		if (raft) {
			GL11.glTranslatef(0, -RAFT_HEIGHT * SCALE, 0);
		}
		for (ModelRenderer part : parts) {
			part.render(SCALE);
		}
		GL11.glPopMatrix();
	}
}
