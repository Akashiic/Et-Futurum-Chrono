package ganymedes01.etfuturum.mixins.early.plants;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.blocks.BlockBeetroot;
import ganymedes01.etfuturum.blocks.BlockTorchflowerCrop;
import ganymedes01.etfuturum.core.utils.PlantRules;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockCrops;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Applied after AppleCore, which replaces updateTick.
 */
@Mixin(value = BlockCrops.class, priority = 1100)
public class MixinBlockCrops extends BlockBush {

	@WrapOperation(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockLightValue(III)I"))
	private int growAtNight(World world, int x, int y, int z, Operation<Integer> original) {
		return PlantRules.getLightForCrops(world, x, y, z);
	}

	/**
	 * Crops of other mods may be meant for dark places.
	 */
	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		Block crop = this;
		boolean needsLight = crop == Blocks.wheat || crop == Blocks.carrots || crop == Blocks.potatoes || crop instanceof BlockBeetroot || crop instanceof BlockTorchflowerCrop;
		return super.canBlockStay(world, x, y, z) && (!needsLight || PlantRules.hasLightToStay(world, x, y, z));
	}
}
