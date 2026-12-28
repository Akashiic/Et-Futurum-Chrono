package ganymedes01.etfuturum.mixins.early.biomecolors.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BiomeGenBase.class)
public class MixinBiomeGenBase_Colors {

	@Shadow
	public float temperature;

	/**
	 * Plants have the same color at all heights.
	 */
	@WrapOperation(method = {"getBiomeGrassColor", "getBiomeFoliageColor"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/BiomeGenBase;getFloatTemperature(III)F"))
	private float ignoreHeight(BiomeGenBase biome, int x, int y, int z, Operation<Float> original) {
		return temperature;
	}
}
