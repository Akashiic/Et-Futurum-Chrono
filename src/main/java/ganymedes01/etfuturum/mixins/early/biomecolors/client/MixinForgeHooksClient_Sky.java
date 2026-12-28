package ganymedes01.etfuturum.mixins.early.biomecolors.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ForgeHooksClient.class, remap = false)
public class MixinForgeHooksClient_Sky {

	@Unique
	private static final float HOT = 2;

	/**
	 * The sky has the same color at all heights. Savannas are as hot as deserts now.
	 */
	@WrapOperation(method = "getSkyBlendColour", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/BiomeGenBase;getFloatTemperature(III)F", remap = true))
	private static float ignoreHeight(BiomeGenBase biome, int x, int y, int z, Operation<Float> original) {
		return biome.temperature >= 1 && biome.rainfall == 0 ? HOT : biome.temperature;
	}
}
