package ganymedes01.etfuturum.mixins.early.overworldbiomes;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntitySlime.class)
public class MixinEntitySlime {

	/**
	 * Slimes appear on the surface of mangrove swamps, like in other swamps.
	 */
	@ModifyExpressionValue(method = "getCanSpawnHere", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;"))
	private BiomeGenBase treatMangroveSwampAsSwamp(BiomeGenBase original) {
		return original instanceof OverworldBiome biome && biome.name.equals("mangrove_swamp") ? BiomeGenBase.swampland : original;
	}
}
