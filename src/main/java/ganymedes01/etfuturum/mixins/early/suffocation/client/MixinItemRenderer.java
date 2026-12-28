package ganymedes01.etfuturum.mixins.early.suffocation.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.shapes.Suffocation;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemRenderer.class)
public class MixinItemRenderer {

	@Shadow
	private Minecraft mc;

	@WrapOperation(method = "renderOverlays", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isNormalCube()Z", ordinal = 0))
	private boolean etfuturum$isSuffocating(Block block, Operation<Boolean> original, @Local(ordinal = 0) int x, @Local(ordinal = 1) int y, @Local(ordinal = 2) int z) {
		return Suffocation.isSuffocating(block, mc.theWorld, x, y, z, original.call(block));
	}

	@WrapOperation(method = "renderOverlays", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isNormalCube()Z", ordinal = 1))
	private boolean etfuturum$isCornerSuffocating(Block block, Operation<Boolean> original) {
		return Suffocation.isSuffocating(block, original.call(block));
	}
}
