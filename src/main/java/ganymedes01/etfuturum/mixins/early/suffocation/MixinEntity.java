package ganymedes01.etfuturum.mixins.early.suffocation;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.shapes.Suffocation;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class MixinEntity {

	@Shadow
	public World worldObj;

	@WrapOperation(method = "isEntityInsideOpaqueBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isNormalCube()Z"))
	private boolean etfuturum$isSuffocating(Block block, Operation<Boolean> original, @Local(ordinal = 1) int x, @Local(ordinal = 2) int y, @Local(ordinal = 3) int z) {
		return Suffocation.isSuffocating(block, worldObj, x, y, z, original.call(block));
	}
}
