package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDeadBush;
import net.minecraft.init.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockDeadBush.class)
public class MixinBlockDeadBush {

	@ModifyReturnValue(method = "canPlaceBlockOn", at = @At("RETURN"))
	private boolean etfuturum$growOnGrass(boolean original, Block ground) {
		return original || ground == Blocks.grass || ground == Blocks.mycelium || ground == Blocks.farmland;
	}
}
