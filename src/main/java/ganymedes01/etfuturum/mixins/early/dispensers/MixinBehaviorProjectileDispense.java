package ganymedes01.etfuturum.mixins.early.dispensers;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.dispenser.EntityBlockSource;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.dispenser.PositionImpl;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Projectiles start a bit higher and fly straight on, while in 1.7.10 they were aimed a bit up.
 */
@Mixin(BehaviorProjectileDispense.class)
public class MixinBehaviorProjectileDispense {

	@Unique
	private static final double ETFUTURUM$HEIGHT = 0.1D;

	@ModifyExpressionValue(method = "dispenseStack", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockDispenser;func_149939_a(Lnet/minecraft/dispenser/IBlockSource;)Lnet/minecraft/dispenser/IPosition;"))
	private IPosition etfuturum$startHigher(IPosition position, IBlockSource source, ItemStack stack) {
		return source instanceof EntityBlockSource ? position : new PositionImpl(position.getX(), position.getY() + ETFUTURUM$HEIGHT, position.getZ());
	}

	@ModifyConstant(method = "dispenseStack", constant = @Constant(floatValue = 0.1F))
	private float etfuturum$flyStraight(float up) {
		return 0;
	}
}
