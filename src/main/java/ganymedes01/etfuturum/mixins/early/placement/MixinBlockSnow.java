package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockSnow.class)
public class MixinBlockSnow {

	@ModifyReturnValue(method = "canPlaceBlockAt", at = @At("RETURN"))
	private boolean etfuturum$canLieOn(boolean original, World world, int x, int y, int z) {
		Block ground = world.getBlock(x, y - 1, z);
		if (ground == Blocks.ice || ground == ModBlocks.BARRIER.get()) {
			return false;
		}
		return original || ground.isSideSolid(world, x, y - 1, z, ForgeDirection.UP) || ground == Blocks.soul_sand || ground == ModBlocks.HONEY_BLOCK.get()
				|| ground == ModBlocks.MUD.get();
	}
}
