package ganymedes01.etfuturum.client.renderer.entity;

import com.mojang.authlib.GameProfile;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.renderer.item.HeldItemPose;
import ganymedes01.etfuturum.tileentities.TileEntityBanner;
import net.minecraft.block.Block;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.opengl.GL11;

/**
 * Draws items on the head and in the hand of mobs that are not a biped model, but have the same head and arms.
 */
public final class MobEquipmentRenderer {

	private static final float PIXEL = 0.0625F;

	private static final TileEntityBanner BANNER = new TileEntityBanner();

	private MobEquipmentRenderer() {
	}

	private static boolean isBlock3D(ItemStack stack) {
		if (!(stack.getItem() instanceof ItemBlock)) {
			return false;
		}
		IItemRenderer renderer = MinecraftForgeClient.getItemRenderer(stack, ItemRenderType.EQUIPPED);
		return renderer != null && renderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED, stack, ItemRendererHelper.BLOCK_3D)
				|| RenderBlocks.renderItemIn3d(Block.getBlockFromItem(stack.getItem()).getRenderType());
	}

	/**
	 * Draws banners, blocks and skulls.
	 */
	public static void renderOnHead(EntityLivingBase entity, ItemStack stack, ModelRenderer head) {
		if (stack == null || stack.getItem() == null) {
			return;
		}
		GL11.glPushMatrix();
		GL11.glColor3f(1, 1, 1);
		head.postRender(PIXEL);
		if (ModBlocks.BANNER.isEnabled() && stack.getItem() == ModBlocks.BANNER.getItem()) {
			renderBanner(stack);
		} else if (stack.getItem() instanceof ItemBlock) {
			if (isBlock3D(stack)) {
				GL11.glTranslatef(0, -0.25F, 0);
				GL11.glRotatef(90, 0, 1, 0);
				GL11.glScalef(0.625F, -0.625F, -0.625F);
			}
			renderItem(entity, stack);
		} else if (stack.getItem() == Items.skull) {
			GL11.glScalef(1.0625F, -1.0625F, -1.0625F);
			TileEntitySkullRenderer.field_147536_b/*instance*/.func_152674_a/*renderSkull*/(-0.5F, 0, -0.5F, 1, 180, stack.getItemDamage(), getSkullOwner(stack));
		}
		GL11.glPopMatrix();
	}

	private static GameProfile getSkullOwner(ItemStack stack) {
		NBTTagCompound tag = stack.getTagCompound();
		if (tag == null) {
			return null;
		} else if (tag.hasKey("SkullOwner", 10)) {
			return NBTUtil.func_152459_a/*readGameProfileFromNBT*/(tag.getCompoundTag("SkullOwner"));
		}
		String name = tag.getString("SkullOwner");
		return name.isEmpty() ? null : new GameProfile(null, name);
	}

	/**
	 * The way newer versions do it, it stands on the head.
	 */
	private static void renderBanner(ItemStack stack) {
		BANNER.setItemValues(stack);
		BANNER.isStanding = true;
		GL11.glTranslatef(0, -0.25F, 0);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glScalef(0.625F, -0.625F, -0.625F);
		GL11.glTranslatef(0, 1, 7 * PIXEL);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glScalef(1.5F, 1.5F, 1.5F);
		TileEntityRendererDispatcher.instance.renderTileEntityAt(BANNER, -0.5D, -0.5D, -0.5D, 0);
	}

	/**
	 * Draws a flat item in front of the folded arms of villagers.
	 */
	public static void renderInCrossedArms(EntityLivingBase entity, ItemStack stack, ModelRenderer arms) {
		if (stack == null || stack.getItem() == null) {
			return;
		}
		GL11.glPushMatrix();
		arms.postRender(PIXEL);
		GL11.glRotatef(0.75F * 180 / (float) Math.PI, 1, 0, 0);
		GL11.glScalef(1.07F, 1.07F, 1.07F);
		GL11.glTranslatef(0, 0.13F, -0.34F);
		GL11.glRotatef(180, 1, 0, 0);
		GL11.glTranslatef(0, 0.125F, 0);
		GL11.glScalef(0.5F, 0.5F, 0.5F);
		GL11.glTranslatef(-0.5F, -0.5F, PIXEL / 2);
		//Undoes what the item renderer does to put an item into a hand
		GL11.glTranslatef(0.9375F, 0.0625F, 0);
		GL11.glRotatef(-335, 0, 0, 1);
		GL11.glRotatef(-50, 0, 1, 0);
		GL11.glScalef(1 / 1.5F, 1 / 1.5F, 1 / 1.5F);
		GL11.glTranslatef(0, 0.3F, 0);
		renderItem(entity, stack);
		GL11.glPopMatrix();
	}

	public static void renderInHand(EntityLivingBase entity, ItemStack stack, ModelRenderer arm) {
		GL11.glPushMatrix();
		arm.postRender(PIXEL);
		renderInHand(entity, stack);
		GL11.glPopMatrix();
	}

	/**
	 * The current position has to be the shoulder of an arm that is 12 pixels long.
	 */
	public static void renderInHand(EntityLivingBase entity, ItemStack stack) {
		if (stack == null || stack.getItem() == null) {
			return;
		}
		Item item = stack.getItem();
		GL11.glPushMatrix();
		GL11.glTranslatef(-PIXEL, 0.4375F, PIXEL);
		if (isBlock3D(stack)) {
			GL11.glTranslatef(0, 0.1875F, -0.3125F);
			GL11.glRotatef(20, 1, 0, 0);
			GL11.glRotatef(45, 0, 1, 0);
			GL11.glScalef(-0.375F, -0.375F, 0.375F);
		} else if (item == Items.bow) {
			GL11.glTranslatef(0, 0.125F, 0.3125F);
			GL11.glRotatef(-20, 0, 1, 0);
			renderLikeTool();
		} else if (item.isFull3D()) {
			if (item.shouldRotateAroundWhenRendering()) {
				GL11.glRotatef(180, 0, 0, 1);
				GL11.glTranslatef(0, -0.125F, 0);
			}
			if (stack.getItemUseAction() == EnumAction.block && entity instanceof EntityPlayer player && player.isBlocking()) {
				GL11.glTranslatef(0.05F, 0, -0.1F);
				GL11.glRotatef(-50, 0, 1, 0);
				GL11.glRotatef(-10, 1, 0, 0);
				GL11.glRotatef(-60, 0, 0, 1);
			}
			GL11.glTranslatef(0, 0.1875F, 0);
			renderLikeTool();
		} else {
			GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
			GL11.glScalef(0.375F, 0.375F, 0.375F);
			GL11.glRotatef(60, 0, 0, 1);
			GL11.glRotatef(-90, 1, 0, 0);
			GL11.glRotatef(20, 0, 0, 1);
		}
		HeldItemPose.draw(stack, () -> renderItem(entity, stack));
		GL11.glPopMatrix();
	}

	private static void renderLikeTool() {
		GL11.glScalef(0.625F, -0.625F, 0.625F);
		GL11.glRotatef(-100, 1, 0, 0);
		GL11.glRotatef(45, 0, 1, 0);
	}

	private static void renderItem(EntityLivingBase entity, ItemStack stack) {
		int passes = stack.getItem().requiresMultipleRenderPasses() ? stack.getItem().getRenderPasses(stack.getItemDamage()) : 1;
		for (int pass = 0; pass < passes; pass++) {
			int color = stack.getItem().getColorFromItemStack(stack, pass);
			GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
			RenderManager.instance.itemRenderer.renderItem(entity, stack, pass);
		}
	}
}
