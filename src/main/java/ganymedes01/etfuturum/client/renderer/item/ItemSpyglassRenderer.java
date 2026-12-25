package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.client.renderer.ModelGlint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * It is a sprite in inventories and on the ground, and a model in hands.
 */
public class ItemSpyglassRenderer implements IItemRenderer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/items/spyglass_model.png");

	@Override
	public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
		return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
		return false;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
		if (type == ItemRenderType.EQUIPPED && data[1] instanceof EntityPlayer player && player.getItemInUse() == stack) {
			//See SpyglassView
			return;
		}
		GL11.glPushMatrix();
		HandTransforms.undoForgeTransform();
		if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
			HandTransforms.moveToFirstPersonHand();
			HandTransforms.display(0, 0, 0, 0, 0, 0, 1);
		} else {
			HandTransforms.moveToHand();
			HandTransforms.display(0, 0, 0, 0, -2, 0, 1);
		}
		renderModel(stack);
		GL11.glPopMatrix();
	}

	static void renderModel(ItemStack stack) {
		boolean rescale = GL11.glIsEnabled(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
		GL11.glColor4f(1, 1, 1, 1);
		renderBoxes();
		if (stack.isItemEnchanted()) {
			ModelGlint.render(ItemSpyglassRenderer::renderBoxes);
		}
		if (!rescale) {
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		}
	}

	private static void renderBoxes() {
		renderBox(7, 8.5F, 9, 13.5F, 2, 7, 0, 0);
		renderBox(6.9F, 2.4F, 9.1F, 8.6F, 7, 13, 5, 13);
	}

	/**
	 * A box with the same sides all around, in pixels.
	 *
	 * @param sideV   Where the texture of the sides starts, and where it ends
	 * @param bottomV 0 for none, as nobody sees it
	 */
	private static void renderBox(float min, float minY, float max, float maxY, int sideV, int sideEndV, int topV, int bottomV) {
		Tessellator tessellator = Tessellator.instance;
		float[][] corners = {{max, min}, {min, min}, {min, max}, {max, max}, {max, min}};
		int[][] normals = {{0, -1}, {-1, 0}, {0, 1}, {1, 0}};
		for (int i = 0; i < 4; i++) {
			float[] left = corners[i];
			float[] right = corners[i + 1];
			tessellator.startDrawingQuads();
			tessellator.setNormal(normals[i][0], 0, normals[i][1]);
			addVertex(tessellator, left[0], maxY, left[1], 0, sideV);
			addVertex(tessellator, left[0], minY, left[1], 0, sideEndV);
			addVertex(tessellator, right[0], minY, right[1], 2, sideEndV);
			addVertex(tessellator, right[0], maxY, right[1], 2, sideV);
			tessellator.draw();
		}
		tessellator.startDrawingQuads();
		tessellator.setNormal(0, 1, 0);
		addVertex(tessellator, min, maxY, min, 0, topV);
		addVertex(tessellator, min, maxY, max, 0, topV + 2);
		addVertex(tessellator, max, maxY, max, 2, topV + 2);
		addVertex(tessellator, max, maxY, min, 2, topV);
		tessellator.draw();
		if (bottomV > 0) {
			tessellator.startDrawingQuads();
			tessellator.setNormal(0, -1, 0);
			addVertex(tessellator, min, minY, max, 0, bottomV);
			addVertex(tessellator, min, minY, min, 0, bottomV + 2);
			addVertex(tessellator, max, minY, min, 2, bottomV + 2);
			addVertex(tessellator, max, minY, max, 2, bottomV);
			tessellator.draw();
		}
	}

	private static void addVertex(Tessellator tessellator, float x, float y, float z, float u, float v) {
		tessellator.addVertexWithUV(x / 16, y / 16, z / 16, u / 16, v / 16);
	}
}
