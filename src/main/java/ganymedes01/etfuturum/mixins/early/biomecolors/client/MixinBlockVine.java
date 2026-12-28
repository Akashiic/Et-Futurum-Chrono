package ganymedes01.etfuturum.mixins.early.biomecolors.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockVine;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockVine.class)
public class MixinBlockVine {

	/**
	 * The same color as leaves, that is mixed with the ones of the biomes around it. The other leaves would look at the metadata.
	 */
	@WrapOperation(method = "colorMultiplier", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/BiomeGenBase;getBiomeFoliageColor(III)I"))
	private int blendBiomes(BiomeGenBase biome, int x, int y, int z, Operation<Integer> original, IBlockAccess world) {
		return Blocks.leaves2.colorMultiplier(world, x, y, z);
	}
}
