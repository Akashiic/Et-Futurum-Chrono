package ganymedes01.etfuturum.mixins.early.moblayers.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.entity.EntityBlocks;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderEnderman;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderEnderman.class)
public class MixinRenderEnderman {

	/**
	 * The block is a bit higher, too.
	 */
	@WrapOperation(method = "renderEquippedItems(Lnet/minecraft/entity/monster/EntityEnderman;F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderBlockAsItem(Lnet/minecraft/block/Block;IF)V"))
	private void lightBlock(RenderBlocks renderer, Block block, int metadata, float brightness, Operation<Void> original) {
		GL11.glTranslatef(0, 0.125F, 0);
		EntityBlocks.render(renderer, block, metadata);
	}
}
