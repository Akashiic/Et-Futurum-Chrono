package ganymedes01.etfuturum.mixins.early.chests;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.utils.ChestRules;
import net.minecraft.block.BlockChest;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Chests below slabs, stairs and other blocks that are not full can be opened.
 */
@Mixin(BlockChest.class)
public class MixinBlockChest {

	@WrapOperation(method = "func_149951_m", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isSideSolid(IIILnet/minecraftforge/common/util/ForgeDirection;)Z", remap = false))
	private boolean isBelowFullBlock(World world, int x, int y, int z, ForgeDirection side, Operation<Boolean> original) {
		return ChestRules.isBlockedByBlock(world, x, y - 1, z);
	}
}
