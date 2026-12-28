package ganymedes01.etfuturum.mixins.early.placement;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import ganymedes01.etfuturum.blocks.BlockMultiface;
import ganymedes01.etfuturum.shapes.PlacedFacing;
import ganymedes01.etfuturum.shapes.WallAttachment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDeadBush;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.BlockVine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemBlock.class)
public class MixinItemBlock extends Item {

	@Shadow
	@Final
	public Block field_150939_a;

	/**
	 * Grass and similar blocks are not replaced by the same block. It is placed next to them instead.
	 */
	@Unique
	private boolean etfuturum$isSame(World world, int x, int y, int z, ItemStack stack) {
		return !(field_150939_a instanceof BlockMultiface) && !(field_150939_a instanceof BlockVine) && world.getBlock(x, y, z) == field_150939_a && world.getBlockMetadata(x, y, z) == getMetadata(stack.getItemDamage());
	}

	@ModifyExpressionValue(method = {"onItemUse", "func_150936_a"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isReplaceable(Lnet/minecraft/world/IBlockAccess;III)Z", remap = false))
	private boolean etfuturum$keepSameBlock(boolean original, @Local(argsOnly = true) World world, @Local(argsOnly = true) ItemStack stack,
											@Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
		return original && !etfuturum$isSame(world, x, y, z, stack);
	}

	@ModifyExpressionValue(method = {"onItemUse", "func_150936_a"}, at = @At(value = "FIELD", target = "Lnet/minecraft/init/Blocks;tallgrass:Lnet/minecraft/block/BlockTallGrass;"))
	private BlockTallGrass etfuturum$keepSameGrass(BlockTallGrass original, @Local(argsOnly = true) World world, @Local(argsOnly = true) ItemStack stack,
												   @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
		return etfuturum$isSame(world, x, y, z, stack) ? null : original;
	}

	@ModifyExpressionValue(method = {"onItemUse", "func_150936_a"}, at = @At(value = "FIELD", target = "Lnet/minecraft/init/Blocks;deadbush:Lnet/minecraft/block/BlockDeadBush;"))
	private BlockDeadBush etfuturum$keepSameBush(BlockDeadBush original, @Local(argsOnly = true) World world, @Local(argsOnly = true) ItemStack stack,
												 @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
		return etfuturum$isSame(world, x, y, z, stack) ? null : original;
	}

	@Inject(method = "placeBlockAt", at = @At("HEAD"), cancellable = true, remap = false)
	private void etfuturum$attach(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int metadata, CallbackInfoReturnable<Boolean> cir,
								  @Local(argsOnly = true, ordinal = 4) LocalIntRef newMetadata) {
		int attached = WallAttachment.getMetadata(field_150939_a, world, x, y, z, side, metadata, player);
		if (attached < 0) {
			cir.setReturnValue(false);
		} else {
			newMetadata.set(PlacedFacing.getMetadata(field_150939_a, world, x, y, z, side, attached, player));
		}
	}
}
