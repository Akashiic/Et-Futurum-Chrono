package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.shapes.WallAttachment;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({BlockPistonBase.class, BlockDispenser.class})
public class MixinBlocksFacingPlayers {

	@WrapOperation(method = "onBlockPlacedBy", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockPistonBase;determineOrientation(Lnet/minecraft/world/World;IIILnet/minecraft/entity/EntityLivingBase;)I"))
	private int etfuturum$faceLook(World world, int x, int y, int z, EntityLivingBase placer, Operation<Integer> original) {
		return WallAttachment.isLookUsed(placer) ? WallAttachment.getSideTowards(placer) : original.call(world, x, y, z, placer);
	}
}
