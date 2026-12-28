package ganymedes01.etfuturum.mixins.early.redstone;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(World.class)
public class MixinWorld {

	/**
	 * Blocks such as targets give power and pass it on
	 */
	@ModifyExpressionValue(method = "getIndirectPowerLevelTo", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlockPowerInput(III)I"))
	private int etfuturum$addOwnPower(int power, int x, int y, int z, int side, @Local Block block) {
		return power < 15 && (block.canProvidePower() || block == Blocks.jukebox) ? Math.max(power, block.isProvidingWeakPower((World) (Object) this, x, y, z, side)) : power;
	}
}
