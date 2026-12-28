package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.shapes.BlockSupport;
import net.minecraft.block.Block;
import net.minecraft.block.BlockVine;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockVine.class)
public abstract class MixinBlockVine {

	@Shadow
	private boolean func_150093_a(Block block) {
		throw new AssertionError();
	}

	@ModifyReturnValue(method = "func_150093_a", at = @At("RETURN"))
	private boolean etfuturum$holdOnToGlass(boolean original, Block block) {
		return original || BlockSupport.isAlwaysFull(block);
	}

	@ModifyReturnValue(method = "canPlaceBlockOnSide", at = @At("RETURN"))
	private boolean etfuturum$placeUnderBlock(boolean original, World world, int x, int y, int z, int side) {
		return original || side == 0 && func_150093_a(world.getBlock(x, y + 1, z));
	}
}
