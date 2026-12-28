package ganymedes01.etfuturum.mixins.early.commandblock;

import ganymedes01.etfuturum.blocks.BlockDirectionalCommandBlock;
import ganymedes01.etfuturum.shapes.WallAttachment;
import net.minecraft.block.BlockCommandBlock;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(BlockCommandBlock.class)
public class MixinBlockCommandBlock {

	@Inject(method = "onBlockPlacedBy", at = @At("TAIL"))
	private void etfuturum$setFront(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack, CallbackInfo ci) {
		if (world.getBlock(x, y, z) == Blocks.command_block) {
			BlockDirectionalCommandBlock.setImpulseFront(world, x, y, z, WallAttachment.getFacing(world, x, y, z, placer));
		}
	}

	/**
	 * Normal command blocks from older worlds have no direction, so they start the chains on all sides that point away from them.
	 */
	@Inject(method = "updateTick", at = @At("TAIL"))
	private void etfuturum$executeChains(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		if (!world.isRemote) {
			BlockDirectionalCommandBlock.executeChains(world, x, y, z);
		}
	}
}
