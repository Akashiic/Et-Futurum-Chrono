package ganymedes01.etfuturum.mixins.early.vibrations;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBucket;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemBucket.class)
public class MixinItemBucket {

	@WrapOperation(method = "onItemRightClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockToAir(III)Z"))
	private boolean etfuturum$emitPickup(World world, int x, int y, int z, Operation<Boolean> original, @Local(argsOnly = true) EntityPlayer player) {
		boolean removed = original.call(world, x, y, z);
		if (removed) {
			VibrationManager.emit(world, VibrationEvent.FLUID_PICKUP, x, y, z, player, null);
		}
		return removed;
	}

	@WrapOperation(method = "onItemRightClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemBucket;tryPlaceContainedLiquid(Lnet/minecraft/world/World;III)Z"))
	private boolean etfuturum$emitPlace(ItemBucket bucket, World world, int x, int y, int z, Operation<Boolean> original, @Local(argsOnly = true) EntityPlayer player) {
		boolean placed = original.call(bucket, world, x, y, z);
		if (placed) {
			VibrationManager.emit(world, VibrationEvent.FLUID_PLACE, x, y, z, player, null);
		}
		return placed;
	}
}
