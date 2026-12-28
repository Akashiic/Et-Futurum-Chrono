package ganymedes01.etfuturum.mixins.early.blockmodels.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.client.renderer.block.BlockVariants;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.IconFlipped;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Turns or mirrors the blocks that have several models in the newest version.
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
	private IIcon etfuturum$mirrorBottom(IIcon icon) {
		return etfuturum$mirror(icon, 0);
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
