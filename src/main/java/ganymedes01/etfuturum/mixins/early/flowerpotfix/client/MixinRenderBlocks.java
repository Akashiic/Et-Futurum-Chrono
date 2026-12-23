package ganymedes01.etfuturum.mixins.early.flowerpotfix.client;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.blocks.BaseFlower;
import ganymedes01.etfuturum.blocks.IQuadModelBlock;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks {

	@Shadow
	public IBlockAccess blockAccess;


	@Redirect(method = "renderBlockFlowerpot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBlocks;getBlockIconFromSideAndMetadata(Lnet/minecraft/block/Block;II)Lnet/minecraft/util/IIcon;"))
	private IIcon useProperIcon(RenderBlocks instance, Block block, int side, int meta,
								@Local(ordinal = 0, argsOnly = true) int x, @Local(ordinal = 1, argsOnly = true) int y, @Local(ordinal = 2, argsOnly = true) int z) {
		return block.getIcon(blockAccess, x, y, z, side);
	}

	/**
	 * Only blocks with vanilla's render type for crossed squares are drawn in a pot, but some of our flowers have their own renderer.
	 */
	@Redirect(method = "renderBlockFlowerpot", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getRenderType()I"))
	private int drawFlowersWithOwnRenderer(Block block) {
		return block instanceof BaseFlower && block instanceof IQuadModelBlock ? 1 : block.getRenderType();
	}
}