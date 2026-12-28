package ganymedes01.etfuturum.mixins.early.blockshapes.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.shapes.PlantOffset;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderBlocks.class)
public class MixinRenderBlocks {

	@Shadow
	public IBlockAccess blockAccess;

	@WrapOperation(method = "renderCrossedSquares", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBlocks;drawCrossedSquares(Lnet/minecraft/util/IIcon;DDDF)V"))
	private void etfuturum$movePlant(RenderBlocks renderer, IIcon icon, double posX, double posY, double posZ, float scale, Operation<Void> original,
									 @Local(argsOnly = true) Block block, @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
		PlantOffset offset = PlantOffset.getForCross(block, blockAccess.getBlockMetadata(x, y, z));
		if (offset != PlantOffset.NONE) {
			posX = x + offset.getX(x, z);
			posY = y + offset.getY(x, z);
			posZ = z + offset.getZ(x, z);
		}
		original.call(renderer, icon, posX, posY, posZ, scale);
	}

	@ModifyExpressionValue(method = "renderBlockDoublePlant", at = {@At(value = "CONSTANT", args = "doubleValue=0.3D", ordinal = 0), @At(value = "CONSTANT", args = "doubleValue=0.3D", ordinal = 1)})
	private double etfuturum$moveDoublePlant(double range) {
		return 0.5D;
	}
}
