package ganymedes01.etfuturum.mixins.early.blockshapes.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.renderer.boundingbox.BlockOutlineRenderer;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderGlobal.class)
public class MixinRenderGlobal {

	@WrapOperation(method = "drawSelectionBox", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderGlobal;drawOutlinedBoundingBox(Lnet/minecraft/util/AxisAlignedBB;I)V"))
	private void etfuturum$drawShape(AxisAlignedBB box, int color, Operation<Void> original, @Local(argsOnly = true) EntityPlayer player, @Local(argsOnly = true) MovingObjectPosition target, @Local(argsOnly = true) float partialTicks) {
		BlockOutlineRenderer.renderLines(() -> {
			if (!BlockOutlineRenderer.render(player, target, partialTicks)) {
				original.call(box, color);
			}
		});
	}
}
