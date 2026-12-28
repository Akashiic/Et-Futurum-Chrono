package ganymedes01.etfuturum.mixins.early.pickblock;

import ganymedes01.etfuturum.blocks.BlockSilkedMushroom;
import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Some blocks can't be picked in creative mode, or give another block or an item that doesn't stack with the usual one.
 */
@Mixin(Block.class)
public class MixinBlock {

	@Inject(method = "getPickBlock(Lnet/minecraft/util/MovingObjectPosition;Lnet/minecraft/world/World;IIILnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;", at = @At("HEAD"), cancellable = true, remap = false)
	private void pickItself(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		Block block = (Block) (Object) this;
		if (block == Blocks.dragon_egg || block == Blocks.mob_spawner || block == Blocks.farmland || block == Blocks.lapis_ore) {
			cir.setReturnValue(new ItemStack(block));
		} else if (block == Blocks.brown_mushroom_block || block == Blocks.red_mushroom_block) {
			cir.setReturnValue(etfuturum$getMushroomBlock(block, world.getBlockMetadata(x, y, z)));
		}
	}

	@Unique
	private static ItemStack etfuturum$getMushroomBlock(Block block, int meta) {
		ModBlocks modBlock = meta == 10 || meta == BlockSilkedMushroom.STEM ? ModBlocks.MUSHROOM_STEM : block == Blocks.red_mushroom_block ? ModBlocks.RED_MUSHROOM : ModBlocks.BROWN_MUSHROOM;
		return modBlock.isEnabled() ? modBlock.newItemStack() : new ItemStack(block);
	}
}
