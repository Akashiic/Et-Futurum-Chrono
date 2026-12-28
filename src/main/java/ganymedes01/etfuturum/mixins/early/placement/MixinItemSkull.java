package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemSkull.class)
public class MixinItemSkull extends Item {

	/** The sides of blocks that someone can see when they look south, west, north and east */
	@Unique
	private static final int[] etfuturum$FACED_SIDE = {2, 5, 3, 4};

	/**
	 * Heads can be placed below a block. They are attached to the block behind them if there is one, and otherwise stand.
	 */
	@Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
	private void etfuturum$placeBelow(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		if (side != 0 || y < 2) {
			return;
		}
		int belowY = y - 1;
		int facing = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
		int wallSide = etfuturum$FACED_SIDE[facing];
		int wallX = x + (wallSide == 4 ? 1 : wallSide == 5 ? -1 : 0);
		int wallZ = z + (wallSide == 2 ? 1 : wallSide == 3 ? -1 : 0);
		if (world.getBlock(wallX, belowY, wallZ).isReplaceable(world, wallX, belowY, wallZ)) {
			//The game takes the block below itself if the clicked one can be replaced
			boolean floats = world.getBlock(x, belowY - 1, z).isReplaceable(world, x, belowY - 1, z);
			cir.setReturnValue(onItemUse(stack, player, world, x, floats ? belowY : belowY - 1, z, 1, hitX, hitY, hitZ));
		} else {
			cir.setReturnValue(onItemUse(stack, player, world, wallX, belowY, wallZ, wallSide, hitX, hitY, hitZ));
		}
	}

	@WrapOperation(method = "onItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/material/Material;isSolid()Z"))
	private boolean etfuturum$placeOnAnything(Material material, Operation<Boolean> original) {
		return true;
	}
}
