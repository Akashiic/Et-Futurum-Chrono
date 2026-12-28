package ganymedes01.etfuturum.mixins.early.blockshapes.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.blocks.BlockModernSapling;
import ganymedes01.etfuturum.shapes.BlockConnections;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWall;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks {

	@Shadow
	public IBlockAccess blockAccess;

	@Shadow
	public abstract void setRenderBounds(double minX, double minY, double minZ, double maxX, double maxY, double maxZ);

	@Shadow
	public abstract boolean renderStandardBlock(Block block, int x, int y, int z);

	@WrapOperation(method = "renderCrossedSquares", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBlocks;drawCrossedSquares(Lnet/minecraft/util/IIcon;DDDF)V"))
	private void etfuturum$movePlant(RenderBlocks renderer, IIcon icon, double posX, double posY, double posZ, float scale, Operation<Void> original,
									 @Local(argsOnly = true) Block block, @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
		int meta = blockAccess.getBlockMetadata(x, y, z);
		PlantOffset offset = PlantOffset.getForCross(block, meta);
		if (offset != PlantOffset.NONE) {
			posX = x + offset.getX(x, z);
			posY = y + offset.getY(x, z);
			posZ = z + offset.getZ(x, z);
		}
		if (block instanceof BlockModernSapling && (meta & 7) == 0) {
			//The propagule is the only one of these with the shade of its sides, which is the same for all of them
			Tessellator.instance.setColorOpaque_F(0.8F, 0.8F, 0.8F);
		}
		original.call(renderer, icon, posX, posY, posZ, scale);
	}

	@ModifyExpressionValue(method = "renderBlockDoublePlant", at = {@At(value = "CONSTANT", args = "doubleValue=0.3D", ordinal = 0), @At(value = "CONSTANT", args = "doubleValue=0.3D", ordinal = 1)})
	private double etfuturum$moveDoublePlant(double range) {
		return 0.5D;
	}

	/**
	 * With the lower and higher arms of the newest version, see {@link BlockConnections#getWall}
	 */
	@Inject(method = "renderBlockWall", at = @At("HEAD"), cancellable = true)
	private void etfuturum$renderWall(BlockWall wall, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		int state = BlockConnections.getWall(wall, blockAccess, x, y, z);
		boolean post = BlockConnections.hasPost(state);
		if (post) {
			etfuturum$renderBox(wall, x, y, z, 4, 4, 12, 12, 16);
		}
		etfuturum$renderArms(wall, x, y, z, state, 0, post ? 4 : 8);
		//Without a post, the ones to the west and east end at the other two, if there are any
		etfuturum$renderArms(wall, x, y, z, state, 1, post ? 4 : BlockConnections.hasArm(state, 0) ? 5 : 8);
		wall.setBlockBoundsBasedOnState(blockAccess, x, y, z);
		cir.setReturnValue(true);
	}

	@Unique
	private void etfuturum$renderArms(BlockWall wall, int x, int y, int z, int state, int facing, int length) {
		int height = etfuturum$getArmHeight(state, facing);
		int oppositeHeight = etfuturum$getArmHeight(state, facing + 2);
		boolean alongZ = facing == 0;
		if (length == 8 && height == oppositeHeight) {
			etfuturum$renderArm(wall, x, y, z, alongZ, 0, 16, height);
			return;
		}
		etfuturum$renderArm(wall, x, y, z, alongZ, 0, length, alongZ ? height : oppositeHeight);
		etfuturum$renderArm(wall, x, y, z, alongZ, 16 - length, 16, alongZ ? oppositeHeight : height);
	}

	@Unique
	private static int etfuturum$getArmHeight(int state, int facing) {
		return !BlockConnections.hasArm(state, facing) ? 0 : BlockConnections.hasTallArm(state, facing) ? 16 : 14;
	}

	@Unique
	private void etfuturum$renderArm(BlockWall wall, int x, int y, int z, boolean alongZ, int start, int end, int height) {
		if (height == 0) {
			return;
		}
		if (alongZ) {
			etfuturum$renderBox(wall, x, y, z, 5, start, 11, end, height);
		} else {
			etfuturum$renderBox(wall, x, y, z, start, 5, end, 11, height);
		}
	}

	@Unique
	private void etfuturum$renderBox(BlockWall wall, int x, int y, int z, int minX, int minZ, int maxX, int maxZ, int height) {
		setRenderBounds(minX / 16D, 0, minZ / 16D, maxX / 16D, height / 16D, maxZ / 16D);
		renderStandardBlock(wall, x, y, z);
	}

	/**
	 * Gates are lower next to any wall, not only between two of cobblestone.
	 */
	@WrapOperation(method = "renderBlockFenceGate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/IBlockAccess;getBlock(III)Lnet/minecraft/block/Block;"))
	private Block etfuturum$lowerGate(IBlockAccess world, int neighborX, int neighborY, int neighborZ, Operation<Block> original,
									  @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
		return BlockConnections.isGateInWall(world, x, y, z) ? Blocks.cobblestone_wall : Blocks.air;
	}
}
