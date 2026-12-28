package ganymedes01.etfuturum.mixins.early.hoppers;

import ganymedes01.etfuturum.core.utils.HopperRules;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.tileentity.IHopper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityMinecartHopper.class)
public abstract class MixinEntityMinecartHopper implements IHopper {

	/**
	 * They take something on every tick.
	 */
	@ModifyConstant(method = "onUpdate", constant = @Constant(intValue = 4))
	private int doNotWait(int ticks) {
		return 0;
	}

	@Inject(method = "func_96112_aD", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;selectEntitiesWithinAABB(Ljava/lang/Class;Lnet/minecraft/util/AxisAlignedBB;Lnet/minecraft/command/IEntitySelector;)Ljava/util/List;"), cancellable = true)
	private void takeAnyItem(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(HopperRules.takeItem(this, getWorldObj(), ((EntityMinecartHopper) (Object) this).boundingBox.expand(0.25D, 0, 0.25D)));
	}
}
