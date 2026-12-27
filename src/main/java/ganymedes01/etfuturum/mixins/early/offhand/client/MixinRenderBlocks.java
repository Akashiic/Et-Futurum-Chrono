package ganymedes01.etfuturum.mixins.early.offhand.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.client.hand.HandMirror;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderBlocks.class)
public class MixinRenderBlocks {

	@WrapMethod(method = "renderBlockAsItem")
	private void dontMirrorTextures(Block block, int meta, float brightness, Operation<Void> original) {
		HandMirror.drawUnmirrored(() -> original.call(block, meta, brightness));
	}
}
