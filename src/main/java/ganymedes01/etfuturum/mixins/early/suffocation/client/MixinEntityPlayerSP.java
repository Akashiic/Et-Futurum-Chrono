package ganymedes01.etfuturum.mixins.early.suffocation.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.shapes.Suffocation;
import net.minecraft.block.Block;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP extends Entity {

	private MixinEntityPlayerSP(World world) {
		super(world);
	}

	/**
	 * Such blocks push the player out
	 */
	@WrapOperation(method = "isBlockTranslucent", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isNormalCube()Z"))
	private boolean etfuturum$isSuffocating(Block block, Operation<Boolean> original, int x, int y, int z) {
		return Suffocation.isSuffocating(block, worldObj, x, y, z, original.call(block));
	}
}
