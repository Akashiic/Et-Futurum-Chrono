package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.opengl.GL11;

/**
 * How players and mobs hold tools and flat items, seen from the outside.
 */
public final class HeldItemPose {

	private HeldItemPose() {
	}

	/**
	 * @param draw calls ItemRenderer, at the place where RenderPlayer and RenderBiped do it
	 */
	public static void draw(ItemStack stack, Runnable draw) {
		if (!ConfigFunctions.enableModernHeldItemPose || !isSprite(stack)) {
			draw.run();
			return;
		}
		GL11.glPushMatrix();
		HandTransforms.correctSpriteInHand(stack);
		draw.run();
		GL11.glPopMatrix();
	}

	/**
	 * Models of other mods are made for the old place.
	 */
	private static boolean isSprite(ItemStack stack) {
		if (MinecraftForgeClient.getItemRenderer(stack, ItemRenderType.EQUIPPED) != null) {
			return false;
		}
		return stack.getItemSpriteNumber() != 0 || !(stack.getItem() instanceof ItemBlock) || !RenderBlocks.renderItemIn3d(Block.getBlockFromItem(stack.getItem()).getRenderType());
	}
}
