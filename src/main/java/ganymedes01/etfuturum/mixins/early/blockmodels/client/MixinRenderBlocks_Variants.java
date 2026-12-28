package ganymedes01.etfuturum.mixins.early.blockmodels.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.client.renderer.block.BlockVariants;
import ganymedes01.etfuturum.client.renderer.block.UpsideDownIcon;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.IconFlipped;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Puts the textures on the sides of the blocks like the newest version, and turns or mirrors the blocks that have several models there.
 */
@Mixin(value = RenderBlocks.class, priority = 900)
public abstract class MixinRenderBlocks_Variants {

	@Shadow
	public IBlockAccess blockAccess;
	@Shadow
	public int uvRotateEast;
	@Shadow
	public int uvRotateWest;
	@Shadow
	public int uvRotateSouth;
	@Shadow
	public int uvRotateNorth;
	@Shadow
	public int uvRotateTop;
	@Shadow
	public int uvRotateBottom;

	/** 0 if the block that is drawn has no variants */
	@Unique
	private int etfuturum$faces;

	@Shadow
	public abstract boolean hasOverrideBlockTexture();

	@WrapMethod(method = "renderStandardBlock")
	private boolean etfuturum$pickVariant(Block block, int x, int y, int z, Operation<Boolean> original) {
		int[] variants = hasOverrideBlockTexture() ? null : BlockVariants.get(block, blockAccess.getBlockMetadata(x, y, z));
		if (variants == null) {
			return original.call(block, x, y, z);
		}
		int faces = variants[BlockVariants.pick(x, y, z, variants.length)];
		int previousFaces = etfuturum$faces;
		int bottom = uvRotateBottom;
		int top = uvRotateTop;
		int east = uvRotateEast;
		int west = uvRotateWest;
		int north = uvRotateNorth;
		int south = uvRotateSouth;
		etfuturum$faces = faces;
		//The names of the directions are wrong in this version
		uvRotateBottom = BlockVariants.getRotation(faces, 0);
		uvRotateTop = BlockVariants.getRotation(faces, 1);
		uvRotateEast = BlockVariants.getRotation(faces, 2);
		uvRotateWest = BlockVariants.getRotation(faces, 3);
		uvRotateNorth = BlockVariants.getRotation(faces, 4);
		uvRotateSouth = BlockVariants.getRotation(faces, 5);
		try {
			return original.call(block, x, y, z);
		} finally {
			etfuturum$faces = previousFaces;
			uvRotateBottom = bottom;
			uvRotateTop = top;
			uvRotateEast = east;
			uvRotateWest = west;
			uvRotateNorth = north;
			uvRotateSouth = south;
		}
	}

	@Unique
	private IIcon etfuturum$mirror(IIcon icon, int side) {
		return etfuturum$faces != 0 && icon != null && BlockVariants.isMirrored(etfuturum$faces, side) ? new IconFlipped(icon, true, false) : icon;
	}

	@ModifyVariable(method = "renderFaceYNeg", at = @At("HEAD"), argsOnly = true)
	private IIcon etfuturum$mirrorBottom(IIcon icon, Block block) {
		if (etfuturum$faces == 0 && uvRotateBottom == 0 && icon != null && !hasOverrideBlockTexture() && BlockVariants.isModern(block)) {
			return new UpsideDownIcon(icon); //The bottom is upside down in this version
		}
		return etfuturum$mirror(icon, 0);
	}

	/**
	 * This version starts from the wrong end of the texture at two sides of blocks that are not full, except for the ones that set this field.
	 */
	@ModifyExpressionValue(method = {"renderFaceZNeg", "renderFaceXPos"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/RenderBlocks;field_152631_f:Z", opcode = Opcodes.GETFIELD))
	private boolean etfuturum$startAtRightEnd(boolean original, Block block) {
		return original || !hasOverrideBlockTexture() && BlockVariants.isModern(block);
	}

	@ModifyVariable(method = "renderFaceYPos", at = @At("HEAD"), argsOnly = true)
	private IIcon etfuturum$mirrorTop(IIcon icon) {
		return etfuturum$mirror(icon, 1);
	}

	@ModifyVariable(method = "renderFaceZNeg", at = @At("HEAD"), argsOnly = true)
	private IIcon etfuturum$mirrorNorth(IIcon icon) {
		return etfuturum$mirror(icon, 2);
	}

	@ModifyVariable(method = "renderFaceZPos", at = @At("HEAD"), argsOnly = true)
	private IIcon etfuturum$mirrorSouth(IIcon icon) {
		return etfuturum$mirror(icon, 3);
	}

	@ModifyVariable(method = "renderFaceXNeg", at = @At("HEAD"), argsOnly = true)
	private IIcon etfuturum$mirrorWest(IIcon icon) {
		return etfuturum$mirror(icon, 4);
	}

	@ModifyVariable(method = "renderFaceXPos", at = @At("HEAD"), argsOnly = true)
	private IIcon etfuturum$mirrorEast(IIcon icon) {
		return etfuturum$mirror(icon, 5);
	}
}
