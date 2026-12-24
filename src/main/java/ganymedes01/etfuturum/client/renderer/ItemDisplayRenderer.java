package ganymedes01.etfuturum.client.renderer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.opengl.GL11;

/**
 * Draws the items that lie in or on a block.
 */
@SideOnly(Side.CLIENT)
public final class ItemDisplayRenderer {

	/** The sizes and heights the renderer for item frames has. */
	private static final float FLAT_SIZE = 0.5128205F;
	private static final float FLAT_CENTER = 0.2F;
	private static final float BLOCK_SIZE = 0.3125F;
	private static final float BLOCK_CENTER = 0.0625F;

	private ItemDisplayRenderer() {
	}

	public static boolean isBlock(ItemStack stack) {
		return stack.getItem() instanceof ItemBlock && (MinecraftForgeClient.getItemRenderer(stack, IItemRenderer.ItemRenderType.ENTITY) != null
				|| stack.getItemSpriteNumber() == 0 && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(stack.getItem()).getRenderType()));
	}

	/**
	 * Draws one item with its middle at the origin and its front to positive Z.
	 *
	 * @param flatSize  The size of an item that is a flat picture
	 * @param blockSize The size of an item that looks like a block
	 */
	public static void render(ItemStack stack, float flatSize, float blockSize) {
		boolean block = isBlock(stack);
		ItemStack single = stack.copy();
		single.stackSize = 1;
		EntityItem entity = new EntityItem(Minecraft.getMinecraft().theWorld, 0, 0, 0, single);
		entity.hoverStart = 0;

		GL11.glPushMatrix();
		float scale = block ? blockSize / BLOCK_SIZE : flatSize / FLAT_SIZE;
		GL11.glScalef(scale, scale, scale);
		GL11.glTranslatef(0, block ? -BLOCK_CENTER : -FLAT_CENTER * FLAT_SIZE, 0);
		boolean wasInFrame = RenderItem.renderInFrame;
		RenderItem.renderInFrame = true;
		try {
			RenderManager.instance.renderEntityWithPosYaw(entity, 0, 0, 0, 0, 0);
		} finally {
			RenderItem.renderInFrame = wasInFrame;
		}
		GL11.glPopMatrix();
		GL11.glColor4f(1, 1, 1, 1);
	}
}
