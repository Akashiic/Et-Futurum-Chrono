package ganymedes01.etfuturum.mixins.early.blockmodels.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockAmethystCluster;
import ganymedes01.etfuturum.client.renderer.item.ModernItemModels;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(RenderItem.class)
public class MixinRenderItem {

	@Unique
	private static final String ETFUTURUM$RENDER_DROPPED_ITEM = "renderDroppedItem(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V";
	@Unique
	private static final float ETFUTURUM$SPREAD = 0.15F;
	@Unique
	private static final float ETFUTURUM$THICKNESS = 0.0625F;
	/** Between the copies of a flat item, in the scale they are drawn with. */
	@Unique
	private static final float ETFUTURUM$DISTANCE = 1.5F * ETFUTURUM$THICKNESS;

	/**
	 * The newer version does not use the smaller textures for items in inventories.
	 */
	@WrapOperation(method = "renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V", remap = false,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderBlockAsItem(Lnet/minecraft/block/Block;IF)V", remap = true))
	private void etfuturum$renderModernModel(RenderBlocks renderer, Block block, int damage, float brightness, Operation<Void> original) {
		TextureUtil.func_152777_a(false, false, 1);
		if (!ModernItemModels.render(block, damage, renderer.useInventoryTint)) {
			original.call(renderer, block, damage, brightness);
		}
		//Chests have their own texture
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
		TextureUtil.func_147945_b();
	}

	@WrapOperation(method = "doRender(Lnet/minecraft/entity/item/EntityItem;DDDFF)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderBlockAsItem(Lnet/minecraft/block/Block;IF)V"))
	private void etfuturum$renderModernModelInWorld(RenderBlocks renderer, Block block, int damage, float brightness, Operation<Void> original) {
		int type = block.getRenderType();
		//As in the method
		float scale = type == 1 || type == 19 || type == 12 || type == 2 ? 0.5F : 0.25F;
		ModernItemModels.renderInWorld(block, damage, RenderItem.renderInFrame ? ModernItemModels.Place.FRAME : ModernItemModels.Place.GROUND, scale,
				() -> original.call(renderer, block, damage, brightness));
	}

	/**
	 * The copies of a stack are closer to each other.
	 */
	@ModifyConstant(method = "doRender(Lnet/minecraft/entity/item/EntityItem;DDDFF)V", constant = @Constant(floatValue = 0.2F))
	private float etfuturum$spreadBlocks(float spread) {
		return ETFUTURUM$SPREAD;
	}

	@ModifyReturnValue(method = {"getMiniBlockCount", "getMiniItemCount"}, at = @At("RETURN"), remap = false)
	private byte etfuturum$countCopies(byte count, ItemStack stack, byte original) {
		int size = stack.stackSize;
		return (byte) (size <= 1 ? 1 : size <= 16 ? 2 : size <= 32 ? 3 : size <= 48 ? 4 : 5);
	}

	/**
	 * Flat items hover above the ground, and are not partly in it.
	 */
	@WrapOperation(method = ETFUTURUM$RENDER_DROPPED_ITEM, remap = false, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", ordinal = 0))
	private void etfuturum$raiseItem(float x, float y, float z, Operation<Void> original, @Local(argsOnly = true) EntityItem item) {
		if (RenderItem.renderInFrame) {
			original.call(x, y, z);
		} else {
			int copies = ((RenderItem) (Object) this).getMiniItemCount(item.getEntityItem(), (byte) 1);
			original.call(x, 0.125F, ETFUTURUM$THICKNESS / 2 - (copies - 1) * ETFUTURUM$DISTANCE / 2);
		}
	}

	@WrapOperation(method = ETFUTURUM$RENDER_DROPPED_ITEM, remap = false, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", ordinal = 1))
	private void etfuturum$spreadItem(float x, float y, float z, Operation<Void> original, @Share("x") LocalFloatRef lastX, @Share("y") LocalFloatRef lastY) {
		float newX = x / 4;
		float newY = y / 4;
		original.call(newX - lastX.get(), newY - lastY.get(), ETFUTURUM$DISTANCE);
		lastX.set(newX);
		lastY.set(newY);
	}

	/**
	 * This is for the first copy, or for all of them if they are not spread.
	 */
	@WrapOperation(method = ETFUTURUM$RENDER_DROPPED_ITEM, remap = false, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", ordinal = 2))
	private void etfuturum$moveItem(float x, float y, float z, Operation<Void> original, @Share("isNext") LocalBooleanRef isNext) {
		original.call(x, y, RenderItem.renderInFrame ? z : isNext.get() ? ETFUTURUM$DISTANCE : 0);
		isNext.set(true);
	}

	/**
	 * The buds are drawn higher than in their texture.
	 */
	@ModifyArg(method = "renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V", remap = false,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RenderItem;renderIcon(IILnet/minecraft/util/IIcon;II)V", remap = true), index = 1)
	private int etfuturum$raiseBud(int y, @Local(argsOnly = true) ItemStack stack) {
		return stack.getItem() instanceof ItemBlockAmethystCluster item && item.isBud(stack) ? y - 2 : y;
	}
}
