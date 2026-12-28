package ganymedes01.etfuturum.client.hand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockAmethystCluster;
import ganymedes01.etfuturum.client.hand.HandTransform.Use;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.items.ItemBrush;
import ganymedes01.etfuturum.items.ItemGoatHorn;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import ganymedes01.etfuturum.client.model.quad.ModernModels.DisplayTransform;
import ganymedes01.etfuturum.client.renderer.item.ModernItemModels;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.BlockDaylightDetector;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.util.Map;

/**
 * Moves items from where 1.7.10 holds them in the first person view to where newer versions do.
 */
@SideOnly(Side.CLIENT)
public final class HandPlacer {

	private static final FloatBuffer BUFFER = GLAllocation.createDirectFloatBuffer(16);

	/** Height of the lower side of a pressure plate when 1.7.10 draws it as an item. */
	private static final double PLATE_BOTTOM = 0.375D;
	private static final double PLATE_WIDTH = 14 / 16D;
	private static final double PLATE_HEIGHT = 1 / 4D;

	private static final int RENDER_TYPE_STANDARD = 0;
	private static final int RENDER_TYPE_STAIRS = 10;
	private static final int RENDER_TYPE_PISTON = 16;
	private static final int RENDER_TYPE_FENCE_GATE = 21;
	private static final int RENDER_TYPE_CHEST = 22;
	private static final int RENDER_TYPE_END_PORTAL_FRAME = 26;
	private static final int RENDER_TYPE_LOG = 31;
	private static final int RENDER_TYPE_QUARTZ = 39;

	private static final int NORTH = 2;
	private static final int SOUTH = 3;
	private static final int WEST = 4;
	private static final int EAST = 5;

	private HandPlacer() {
	}

	/**
	 * To be called right before the item is drawn.
	 *
	 * @return If {@link #end(boolean)} has to be called after that
	 */
	public static boolean begin(EntityPlayer player, ItemStack stack, float partialTicks) {
		boolean leftHand = HandMirror.isMirrored();
		IItemRenderer custom = MinecraftForgeClient.getItemRenderer(stack, ItemRenderType.EQUIPPED_FIRST_PERSON);
		if (custom != null && !drawsIcon(custom, stack)) {
			//It has been made for the hand of 1.7.10
			return false;
		}
		Block block = custom == null ? getDrawnBlock(stack) : null;
		HandMatrix matrix = block == null ? placeIcon(player, stack, partialTicks, leftHand) : placeBlock(player, stack, block, partialTicks, leftHand);
		GL11.glPushMatrix();
		//Some things are not scaled evenly
		GL11.glEnable(GL11.GL_NORMALIZE);
		multiply(matrix);
		if (block == null) {
			HandMirror.setMirrored(false);
		}
		return true;
	}

	/**
	 * @param leftHand If everything has been a mirror image before {@link #begin}
	 */
	public static void end(boolean leftHand) {
		HandMirror.setMirrored(leftHand);
		GL11.glDisable(GL11.GL_NORMALIZE);
		GL11.glPopMatrix();
	}

	public static void multiply(HandMatrix matrix) {
		BUFFER.clear();
		BUFFER.put(matrix.toColumns()).flip();
		GL11.glMultMatrix(BUFFER);
	}

	private static boolean drawsIcon(IItemRenderer renderer, ItemStack stack) {
		return ConfigFunctions.flatItemRenderers.contains(renderer.getClass().getName())
				&& !renderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED_FIRST_PERSON, stack, ItemRendererHelper.EQUIPPED_BLOCK);
	}

	/**
	 * @return null if the game draws its icon
	 */
	private static Block getDrawnBlock(ItemStack stack) {
		if (stack.getItemSpriteNumber() == 0 && stack.getItem() instanceof ItemBlock) {
			Block block = Block.getBlockFromItem(stack.getItem());
			return RenderBlocks.renderItemIn3d(block.getRenderType()) ? block : null;
		}
		return null;
	}

	private static HandMatrix placeIcon(EntityPlayer player, ItemStack stack, float partialTicks, boolean leftHand) {
		Use use = getUse(player, stack);
		return HandTransform.icon(getIconDisplay(player, stack), leftHand, use, player.getSwingProgress(partialTicks), getUsedTicks(player, stack, partialTicks),
				stack.getItem().shouldRotateAroundWhenRendering());
	}

	private static Use getUse(EntityPlayer player, ItemStack stack) {
		if (player.getItemInUseCount() <= 0) {
			EtFuturumPlayer data = EtFuturumPlayer.get(player);
			return data != null && data.isSpinAttacking() ? Use.SPIN : Use.NOTHING;
		}
		if (stack.getItem() instanceof ItemBrush) {
			return Use.BRUSH;
		}
		EnumAction action = stack.getItemUseAction();
		return action == EnumAction.block ? Use.BLOCK : action == EnumAction.bow ? Use.BOW : Use.HOLD;
	}

	private static double getUsedTicks(EntityPlayer player, ItemStack stack, float partialTicks) {
		return player.getItemInUseCount() > 0 ? stack.getMaxItemUseDuration() - (player.getItemInUseCount() - partialTicks + 1) : 0;
	}

	private static ItemDisplay getIconDisplay(EntityPlayer player, ItemStack stack) {
		Item item = stack.getItem();
		if (item.shouldRotateAroundWhenRendering()) {
			return ItemDisplay.ROD;
		}
		if (item instanceof ItemGoatHorn && player.getItemInUseCount() > 0) {
			return ItemDisplay.TOOTING_HORN;
		}
		Block block = item instanceof ItemBlock ? Block.getBlockFromItem(item) : null;
		if (block instanceof BlockAmethystCluster) {
			boolean isYoung = stack.getItemDamage() < 6;
			if (block == ModBlocks.AMETHYST_CLUSTER_1.get()) {
				return isYoung ? ItemDisplay.SMALL_AMETHYST_BUD : ItemDisplay.AMETHYST_BUD;
			}
			return isYoung ? ItemDisplay.AMETHYST_BUD : ItemDisplay.GENERATED;
		}
		if (block != null) {
			if (block == ModBlocks.POINTED_DRIPSTONE.get() || block == ModBlocks.SULFUR_SPIKE.get() || block == ModBlocks.ICICLE.get()) {
				return ItemDisplay.SPIKE;
			}
			if (block == ModBlocks.HANGING_ROOTS.get()) {
				return ItemDisplay.HANGING_ROOTS;
			}
		}
		return item.isFull3D() || item instanceof ItemBow ? ItemDisplay.HANDHELD : ItemDisplay.GENERATED;
	}

	private static HandMatrix placeBlock(EntityPlayer player, ItemStack stack, Block block, float partialTicks, boolean leftHand) {
		if (ConfigFunctions.enableNewTextures) {
			Map<String, DisplayTransform> displays = ModernItemModels.getDisplays(block, stack.getItemDamage());
			if (displays != null) {
				return HandTransform.block(ItemDisplay.of(displays), leftHand, getUse(player, stack), player.getSwingProgress(partialTicks), getUsedTicks(player, stack, partialTicks), 0);
			}
		}
		boolean isPlate = block instanceof BlockBasePressurePlate;
		boolean isThin = isPlate || block instanceof BlockCarpet || block instanceof BlockTrapDoor || block instanceof BlockSnow || block instanceof BlockDaylightDetector;
		ItemDisplay display = isThin ? ItemDisplay.THIN_BLOCK : ItemDisplay.BLOCK;
		//Between the model and what the game draws
		double yaw = 0;
		switch (block.getRenderType()) {
			case RENDER_TYPE_STANDARD, RENDER_TYPE_PISTON, RENDER_TYPE_END_PORTAL_FRAME, RENDER_TYPE_LOG, RENDER_TYPE_QUARTZ -> {
				yaw = 90;
				if (!isThin && hasFront(block, stack.getItemDamage())) {
					//The front of the model is in the north, the one of the old item in the south
					display = ItemDisplay.BLOCK_WITH_FRONT;
					yaw = 270;
				}
			}
			case RENDER_TYPE_STAIRS -> yaw = 90;
			case RENDER_TYPE_FENCE_GATE -> yaw = -90;
			case RENDER_TYPE_CHEST -> {
				display = ItemDisplay.CHEST;
				yaw = 90;
			}
			default -> {
			}
		}
		HandMatrix matrix = HandTransform.block(display, leftHand, getUse(player, stack), player.getSwingProgress(partialTicks), getUsedTicks(player, stack, partialTicks), yaw);
		if (isPlate) {
			matrix.translate(0, -0.5D, 0).scale(PLATE_WIDTH, PLATE_HEIGHT, PLATE_WIDTH).translate(0, 0.5D - PLATE_BOTTOM, 0);
		} else if (isThin) {
			//Some are drawn in the middle of their block and not at its floor
			block.setBlockBoundsForItemRender();
			matrix.translate(0, -block.getBlockBoundsMinY(), 0);
		}
		return matrix;
	}

	private static boolean hasFront(Block block, int meta) {
		try {
			IIcon front = block.getIcon(SOUTH, meta);
			return front != block.getIcon(NORTH, meta) && front != block.getIcon(WEST, meta) && front != block.getIcon(EAST, meta);
		} catch (RuntimeException e) {
			//Blocks of other mods don't expect every value
			return false;
		}
	}
}
