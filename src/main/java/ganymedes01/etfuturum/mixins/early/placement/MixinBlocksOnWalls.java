package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.shapes.WallAttachment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.block.BlockVine;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BlockButton.class, BlockLever.class, BlockTripWireHook.class, BlockVine.class})
public class MixinBlocksOnWalls {

	/**
	 * They don't have to be attached to the clicked block, see {@link MixinItemBlock}.
	 */
	@ModifyReturnValue(method = "canPlaceBlockOnSide", at = @At("RETURN"))
	private boolean etfuturum$attachToAnySide(boolean original, World world, int x, int y, int z, int side) {
		return original || WallAttachment.canAttachAnywhere((Block) (Object) this, world, x, y, z);
	}
}
