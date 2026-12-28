package ganymedes01.etfuturum.mixins.early.commandblock;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import ganymedes01.etfuturum.blocks.BlockDirectionalCommandBlock;
import ganymedes01.etfuturum.blocks.BlockOperator;
import ganymedes01.etfuturum.core.utils.helpers.CommandBlocks;
import ganymedes01.etfuturum.tileentities.ICommandBlockTile;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCommandBlock;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(BlockCommandBlock.class)
public class MixinBlockCommandBlock {

	@Inject(method = "onBlockPlacedBy", at = @At("TAIL"))
	private void etfuturum$setFront(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack, CallbackInfo ci) {
		if (world.getBlock(x, y, z) == Blocks.command_block) {
			BlockDirectionalCommandBlock.setImpulseFront(world, x, y, z, BlockPistonBase.determineOrientation(world, x, y, z, placer));
		}
	}

	@Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
	private void etfuturum$openEditor(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(BlockOperator.openEditor(world, x, y, z, player));
	}

	/**
	 * One that is always active only runs when it is set to that.
	 */
	@WrapWithCondition(method = "onNeighborBlockChange", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;scheduleBlockUpdate(IIILnet/minecraft/block/Block;I)V"))
	private boolean etfuturum$needsRedstone(World world, int x, int y, int z, Block block, int delay) {
		return !(world.getTileEntity(x, y, z) instanceof ICommandBlockTile tile) || !tile.isAlwaysActive();
	}

	@Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
	private void etfuturum$checkCondition(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		if (world.isRemote || !(world.getTileEntity(x, y, z) instanceof TileEntityCommandBlock tile) || !((ICommandBlockTile) tile).isConditional()) {
			return;
		}
		ForgeDirection front = BlockDirectionalCommandBlock.getImpulseFront(world.getBlockMetadata(x, y, z));
		ForgeDirection back = front == ForgeDirection.UNKNOWN ? ForgeDirection.SOUTH : front.getOpposite();
		if (!CommandBlocks.wasSuccessful(world, x, y, z, back)) {
			CommandBlocks.resetSuccessCount(tile.func_145993_a());
			tile.markDirty();
			world.func_147453_f/*updateNeighborsAboutBlockChange*/(x, y, z, (Block) (Object) this);
			ci.cancel();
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
