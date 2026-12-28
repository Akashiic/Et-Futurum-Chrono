package ganymedes01.etfuturum.mixins.early.vibrations;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntitySnowman.class)
public class MixinEntitySnowman {

	@WrapOperation(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;)Z"))
	private boolean emitPlace(World world, int x, int y, int z, Block snow, Operation<Boolean> original) {
		boolean isPlaced = original.call(world, x, y, z, snow);
		if (isPlaced) {
			VibrationManager.emit(world, VibrationEvent.BLOCK_PLACE, x, y, z, (EntitySnowman) (Object) this, snow);
		}
		return isPlaced;
	}

	@Dynamic("Servers with Bukkit place it like this")
	@ModifyExpressionValue(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lorg/bukkit/block/BlockState;update(Z)Z", remap = false), require = 0, expect = 0)
	private boolean emitPlaceWithBukkit(boolean isPlaced, @Local(ordinal = 0) int x, @Local(ordinal = 1) int y, @Local(ordinal = 2) int z) {
		if (isPlaced) {
			EntitySnowman golem = (EntitySnowman) (Object) this;
			VibrationManager.emit(golem.worldObj, VibrationEvent.BLOCK_PLACE, x, y, z, golem, Blocks.snow_layer);
		}
		return isPlaced;
	}
}
