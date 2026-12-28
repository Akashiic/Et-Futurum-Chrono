package ganymedes01.etfuturum.mixins.early.biomecolors.client;

import ganymedes01.etfuturum.client.BiomeBlend;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockLiquid.class)
public class MixinBlockLiquid_Blend {

	@Inject(method = "colorMultiplier", at = @At("HEAD"), cancellable = true)
	private void blendMoreBiomes(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Integer> cir) {
		if (((Block) (Object) this).getMaterial() == Material.water) {
			cir.setReturnValue(BiomeBlend.getColor(world, x, y, z, (biome, blockX, blockY, blockZ) -> biome.getWaterColorMultiplier()));
		}
	}
}
