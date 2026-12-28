package ganymedes01.etfuturum.mixins.early.spawnground;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.SpawnGround;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityAnimal.class)
public class MixinEntityAnimal {

	@WrapOperation(method = "getCanSpawnHere", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;"))
	private Block spawnOnMoreBlocks(World world, int x, int y, int z, Operation<Block> original) {
		Block ground = original.call(world, x, y, z);
		return SpawnGround.isLikeGrass((Entity) (Object) this, ground, world.getBlockMetadata(x, y, z)) ? Blocks.grass : ground;
	}
}
