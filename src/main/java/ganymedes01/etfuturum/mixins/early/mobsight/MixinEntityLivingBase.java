package ganymedes01.etfuturum.mixins.early.mobsight;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityLivingBase.class)
public class MixinEntityLivingBase {

	/**
	 * Only blocks that stop a body also stop the eyes: grass, flowers, crops and torches don't.
	 */
	@WrapOperation(method = "canEntityBeSeen", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;rayTraceBlocks(Lnet/minecraft/util/Vec3;Lnet/minecraft/util/Vec3;)Lnet/minecraft/util/MovingObjectPosition;"))
	private MovingObjectPosition etfuturum$seeThroughPlants(World world, Vec3 from, Vec3 to, Operation<MovingObjectPosition> original) {
		return world.func_147447_a/*rayTraceBlocks*/(from, to, false, true, false);
	}
}
