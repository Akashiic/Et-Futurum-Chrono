package ganymedes01.etfuturum.client.renderer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.renderer.item.ModernItemModels;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.opengl.GL11;

import java.util.Random;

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
	/** How high a new item floats. */
	private static final float HOVER_HEIGHT = 0.1F;

	public static final String FIXED = "fixed";
	public static final String ON_SHELF = "on_shelf";
	public static final String GROUND = "ground";
	private static final float FLAT_SIZE_ON_GROUND = 0.5F;
	private static final float BLOCK_SIZE_ON_GROUND = 0.25F;
	private static final float FLAT_HEIGHT_ON_GROUND = 0.125F;
	private static final float BLOCK_HEIGHT_ON_GROUND = 0.1875F;
	private static final float COPY_SPREAD = 0.15F;
	private static final float FLAT_COPY_DISTANCE = 0.046875F;

	private static final RenderBlocks BLOCKS = new RenderBlocks();

	private ItemDisplayRenderer() {
	}

	public static boolean isBlock(ItemStack stack) {
		return stack.getItem() instanceof ItemBlock && (MinecraftForgeClient.getItemRenderer(stack, IItemRenderer.ItemRenderType.ENTITY) != null
				|| stack.getItemSpriteNumber() == 0 && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(stack.getItem()).getRenderType()));
	}

	/**
	 * Draws an item around the origin, turned and scaled like its model in the newer version is in this place.
	 *
	 * @param display The name that the place has in the model files, such as {@link #FIXED}
	 * @return false if that isn't known
	 */
	public static boolean renderModel(ItemStack stack, String display) {
		IItemRenderer renderer = MinecraftForgeClient.getItemRenderer(stack, IItemRenderer.ItemRenderType.ENTITY);
		if (renderer != null) {
			return renderer instanceof ganymedes01.etfuturum.client.renderer.item.ItemDisplayRenderer modernRenderer && modernRenderer.renderDisplayed(stack, display);
		}
		if (!ConfigFunctions.enableNewTextures || !isBlock(stack)) {
			return false;
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
		Block block = Block.getBlockFromItem(stack.getItem());
		int damage = stack.getItemDamage();
		boolean isLeft = display.endsWith("_lefthand");
		return ModernItemModels.renderDisplayed(block, damage, display, isLeft, () -> BLOCKS.renderBlockAsItem(block, damage, 1));
	}

	/**
	 * Draws one item as in {@link #renderModel}, or where newer versions would have a model without a transform of its own.
	 *
	 * @param scale     The size of what is around it
	 * @param flatSize  The size of an item that is a flat picture, if it isn't known
	 * @param blockSize The size of an item that looks like a block, if it isn't known
	 */
	public static void render(ItemStack stack, String display, float scale, float flatSize, float blockSize) {
		GL11.glPushMatrix();
		GL11.glScalef(scale, scale, scale);
		boolean isDrawn = renderModel(stack, display);
		GL11.glPopMatrix();
		if (isDrawn) {
			return;
		}
		boolean isFlat = !isBlock(stack);
		GL11.glPushMatrix();
		if (display.equals(FIXED) && isFlat) {
			GL11.glRotatef(180, 0, 1, 0);
		} else if (display.equals(GROUND)) {
			GL11.glTranslatef(0, isFlat ? FLAT_HEIGHT_ON_GROUND : BLOCK_HEIGHT_ON_GROUND, 0);
		}
		render(stack, flatSize, blockSize);
		GL11.glPopMatrix();
	}

	/**
	 * Draws a stack like one that lies on the ground, with more items for larger ones. It isn't raised to the ground.
	 */
	public static void renderGroup(ItemStack stack) {
		int size = stack.stackSize;
		int copies = size <= 1 ? 1 : size <= 16 ? 2 : size <= 32 ? 3 : size <= 48 ? 4 : 5;
		boolean isFlat = !isBlock(stack);
		float distance = isFlat ? FLAT_COPY_DISTANCE : 0;
		float spread = isFlat ? COPY_SPREAD / 2 : COPY_SPREAD;
		Random random = new Random(Item.getIdFromItem(stack.getItem()) + stack.getItemDamage());
		GL11.glPushMatrix();
		GL11.glTranslatef(0, 0, -distance * (copies - 1) / 2);
		for (int i = 0; i < copies; i++) {
			GL11.glPushMatrix();
			if (i > 0) {
				GL11.glTranslatef((random.nextFloat() * 2 - 1) * spread, (random.nextFloat() * 2 - 1) * spread, isFlat ? 0 : (random.nextFloat() * 2 - 1) * spread);
			}
			render(stack, GROUND, 1, FLAT_SIZE_ON_GROUND, BLOCK_SIZE_ON_GROUND);
			GL11.glPopMatrix();
			GL11.glTranslatef(0, 0, distance);
		}
		GL11.glPopMatrix();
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
		GL11.glTranslatef(0, -HOVER_HEIGHT - (block ? BLOCK_CENTER : FLAT_CENTER * FLAT_SIZE), 0);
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
