package ganymedes01.etfuturum.mixins.early.flowerpotfix.client;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.blocks.BaseFlower;
import ganymedes01.etfuturum.blocks.BlockNetherRoots;
import ganymedes01.etfuturum.blocks.IQuadModelBlock;
import ganymedes01.etfuturum.client.renderer.block.PottedPlantRenderer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks {

	@Shadow
	public IBlockAccess blockAccess;

	/**
	 * The roots of the Nether have another texture in a pot. All others need the metadata of the plant, not the one of the pot in the world.
	 */
	@Redirect(method = "renderBlockFlowerpot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBlocks;getBlockIconFromSideAndMetadata(Lnet/minecraft/block/Block;II)Lnet/minecraft/util/IIcon;"))
	private IIcon useProperIcon(RenderBlocks instance, Block block, int side, int meta,
								@Local(ordinal = 0, argsOnly = true) int x, @Local(ordinal = 1, argsOnly = true) int y, @Local(ordinal = 2, argsOnly = true) int z) {
		return block instanceof BlockNetherRoots ? block.getIcon(blockAccess, x, y, z, side) : instance.getBlockIconFromSideAndMetadata(block, side, meta);
	}

	/**
	 * Only blocks with vanilla's render type for crossed squares are drawn in a pot, but some of our flowers have their own renderer.
	 */
	@Redirect(method = "renderBlockFlowerpot", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getRenderType()I"))
	private int drawFlowersWithOwnRenderer(Block block, @Local(ordinal = 0) TileEntity tile) {
		if (PottedPlantRenderer.hasOwnShape(block, ((TileEntityFlowerPot) tile).getFlowerPotData())) {
			return -1;
		}
		return block instanceof BaseFlower && block instanceof IQuadModelBlock ? 1 : block.getRenderType();
	}

	@Inject(method = "renderBlockFlowerpot", at = @At("TAIL"))
	private void drawPlantsWithOwnShape(BlockFlowerPot pot, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (blockAccess.getTileEntity(x, y, z) instanceof TileEntityFlowerPot tile && tile.getFlowerPotItem() != null) {
			PottedPlantRenderer.render((RenderBlocks) (Object) this, pot, x, y, z, tile.getFlowerPotItem(), tile.getFlowerPotData());
		}
	}
}