package ganymedes01.etfuturum.mixins.early.vibrations;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIEatGrass;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityAIEatGrass.class)
public class MixinEntityAIEatGrass {

	@Shadow
	private EntityLiving field_151500_b;

	/**
	 * The grass block isn't broken, it only looks and sounds like that.
	 */
	@WrapOperation(method = "updateTask", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playAuxSFX(IIIII)V"))
	private void playMuted(World world, int id, int x, int y, int z, int data, Operation<Void> original) {
		VibrationManager.runMuted(() -> original.call(world, id, x, y, z, data));
	}

	@Inject(method = "updateTask", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;eatGrassBonus()V"))
	private void emitEat(CallbackInfo ci) {
		VibrationManager.emit(VibrationEvent.EAT, field_151500_b);
	}
}
