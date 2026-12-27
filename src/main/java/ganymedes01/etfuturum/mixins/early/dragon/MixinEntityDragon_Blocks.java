package ganymedes01.etfuturum.mixins.early.dragon;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.dragon.DragonBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityDragon.class)
public class MixinEntityDragon_Blocks {

	@WrapOperation(method = "destroyBlocksInAABB", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isAir(Lnet/minecraft/world/IBlockAccess;III)Z", remap = false), require = 0)
	private boolean flyThrough(Block block, IBlockAccess world, int x, int y, int z, Operation<Boolean> original) {
		return DragonBlocks.isTransparent(block) || original.call(block, world, x, y, z);
	}

	@WrapOperation(method = "destroyBlocksInAABB", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;canEntityDestroy(Lnet/minecraft/world/IBlockAccess;IIILnet/minecraft/entity/Entity;)Z", remap = false), require = 0)
	private boolean keep(Block block, IBlockAccess world, int x, int y, int z, Entity dragon, Operation<Boolean> original) {
		return !DragonBlocks.isImmune(block) && original.call(block, world, x, y, z, dragon);
	}
}
