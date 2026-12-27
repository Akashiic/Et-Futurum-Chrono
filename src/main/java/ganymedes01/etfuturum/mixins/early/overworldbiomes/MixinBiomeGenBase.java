package ganymedes01.etfuturum.mixins.early.overworldbiomes;

import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BiomeGenBase.class)
public class MixinBiomeGenBase {

	/**
	 * The method is final, so the new biomes can't override it.
	 */
	@Inject(method = "getFloatTemperature", at = @At("HEAD"), cancellable = true)
	private void getModernTemperature(int x, int y, int z, CallbackInfoReturnable<Float> cir) {
		if ((Object) this instanceof OverworldBiome biome) {
			cir.setReturnValue(biome.getTemperatureAt(x, y, z));
		}
	}
}
