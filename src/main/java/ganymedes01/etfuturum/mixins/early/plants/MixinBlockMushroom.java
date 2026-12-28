package ganymedes01.etfuturum.mixins.early.plants;

import ganymedes01.etfuturum.core.utils.PlantRules;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockMushroom;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mushrooms that are there stay in any light, and can be placed in it. Where they are not yet, the old rule is kept, because spreading and the generation of the world
 * ask for it.
 */
@Mixin(BlockMushroom.class)
public class MixinBlockMushroom extends BlockBush {

	@Inject(method = "canBlockStay", at = @At("HEAD"), cancellable = true)
	private void stayInLight(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (world.getBlock(x, y, z) == (Block) this) {
			cir.setReturnValue(PlantRules.canMushroomStay(world, x, y, z));
		}
	}

	@Inject(method = "canPlaceBlockAt", at = @At("HEAD"), cancellable = true)
	private void placeInLight(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(world.getBlock(x, y, z).isReplaceable(world, x, y, z) && PlantRules.canMushroomStay(world, x, y, z));
	}
}
