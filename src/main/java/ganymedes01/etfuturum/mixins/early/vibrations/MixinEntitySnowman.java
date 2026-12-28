package ganymedes01.etfuturum.mixins.early.vibrations;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.world.World;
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
}
