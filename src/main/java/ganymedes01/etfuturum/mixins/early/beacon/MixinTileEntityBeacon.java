package ganymedes01.etfuturum.mixins.early.beacon;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.BeaconBeam;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The effects last longer with a bigger pyramid, and the beam passes everything that is not opaque, and bedrock.
 */
@Mixin(TileEntityBeacon.class)
public class MixinTileEntityBeacon {

	@Shadow
	private int levels;

	@WrapOperation(method = "func_146003_y", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;canBlockSeeTheSky(III)Z"))
	private boolean etfuturum$isBeamFree(World world, int x, int y, int z, Operation<Boolean> original) {
		return original.call(world, x, y, z) || BeaconBeam.isFree(world, x, y, z);
	}

	@ModifyConstant(method = "func_146000_x", constant = @Constant(intValue = 180))
	private int etfuturum$changeDuration(int ticks) {
		return (9 + levels * 2) * 20;
	}
}
