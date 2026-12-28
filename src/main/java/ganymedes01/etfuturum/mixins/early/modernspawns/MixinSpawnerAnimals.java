package ganymedes01.etfuturum.mixins.early.modernspawns;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.SpawnerAnimals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpawnerAnimals.class)
public class MixinSpawnerAnimals {

	/**
	 * Groups can start at any block that is not solid, like snow layers and tall grass. Whether there is room for the mobs is checked later.
	 */
	@WrapOperation(method = "findChunksForSpawning", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getMaterial()Lnet/minecraft/block/material/Material;"), require = 0)
	private Material startInsidePlantsAndSnow(Block block, Operation<Material> original) {
		Material material = original.call(block);
		return material == Material.snow || material == Material.plants || material == Material.vine || material == Material.carpet || material == Material.circuits ? Material.air : material;
	}
}
