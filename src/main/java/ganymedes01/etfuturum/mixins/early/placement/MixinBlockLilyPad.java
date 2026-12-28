package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.shapes.BlockSupport;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLilyPad;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockLilyPad.class)
public class MixinBlockLilyPad {

	@ModifyReturnValue(method = "canPlaceBlockOn", at = @At("RETURN"))
	private boolean etfuturum$placeOnIce(boolean original, Block ground) {
		return original || BlockSupport.isThinIce(ground);
	}

	@ModifyReturnValue(method = "canBlockStay", at = @At("RETURN"))
	private boolean etfuturum$stayOnIce(boolean original, World world, int x, int y, int z) {
		return original || BlockSupport.isThinIce(world.getBlock(x, y - 1, z));
	}
}
