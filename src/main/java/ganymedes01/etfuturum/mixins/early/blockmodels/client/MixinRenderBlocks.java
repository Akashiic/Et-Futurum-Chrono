package ganymedes01.etfuturum.mixins.early.blockmodels.client;

import ganymedes01.etfuturum.client.renderer.block.ModernBeds;
import ganymedes01.etfuturum.client.renderer.block.ModernModelRenderer;
import ganymedes01.etfuturum.compat.CompatConnectedTextures;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRedstoneComparator;
import net.minecraft.block.BlockRedstoneRepeater;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.init.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderBlocks.class)
public class MixinRenderBlocks {

	@Inject(method = "renderBlockPane", at = @At("HEAD"), cancellable = true)
	private void renderModernPane(BlockPane block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		etfuturum$renderPane(block, x, y, z, cir);
	}

	@Inject(method = "renderBlockStainedGlassPane", at = @At("HEAD"), cancellable = true)
	private void renderModernStainedPane(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		etfuturum$renderPane(block, x, y, z, cir);
	}

	/**
	 * MCPatcher draws the panes that a resource pack connects.
	 */
	@Unique
	private void etfuturum$renderPane(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (!CompatConnectedTextures.isConnected(block) && ModernModelRenderer.renderPane((RenderBlocks) (Object) this, block, x, y, z)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "renderStandardBlock", at = @At("RETURN"))
	private void renderInsideOfSpawner(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (block == Blocks.mob_spawner) {
			ModernModelRenderer.renderSpawnerInside((RenderBlocks) (Object) this, block, x, y, z);
		}
	}

	@Inject(method = "renderBlockLever", at = @At("HEAD"), cancellable = true)
	private void renderModernLever(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (ModernModelRenderer.renderLever((RenderBlocks) (Object) this, block, x, y, z)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "renderBlockTripWireSource", at = @At("HEAD"), cancellable = true)
	private void renderModernTripwireHook(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (ModernModelRenderer.renderTripwireHook((RenderBlocks) (Object) this, block, x, y, z)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "renderBlockMinecartTrack", at = @At("HEAD"), cancellable = true)
	private void renderModernRail(BlockRailBase block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (ModernModelRenderer.renderRail((RenderBlocks) (Object) this, block, x, y, z)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "renderBlockBed", at = @At("HEAD"), cancellable = true)
	private void renderModernBed(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (ModernBeds.renderInWorld((RenderBlocks) (Object) this, block, x, y, z)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "renderBlockCocoa", at = @At("HEAD"), cancellable = true)
	private void renderModernCocoa(BlockCocoa block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (ModernModelRenderer.renderCocoa((RenderBlocks) (Object) this, block, x, y, z)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "renderBlockLadder", at = @At("HEAD"), cancellable = true)
	private void renderModernLadder(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (ModernModelRenderer.renderLadder((RenderBlocks) (Object) this, block, x, y, z)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "renderBlockTorch", at = @At("HEAD"), cancellable = true)
	private void renderModernTorch(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (ModernModelRenderer.renderRedstoneTorch((RenderBlocks) (Object) this, block, x, y, z)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "renderBlockRepeater", at = @At("HEAD"), cancellable = true)
	private void renderModernRepeater(BlockRedstoneRepeater block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (ModernModelRenderer.renderRepeater((RenderBlocks) (Object) this, block, x, y, z)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "renderBlockRedstoneComparator", at = @At("HEAD"), cancellable = true)
	private void renderModernComparator(BlockRedstoneComparator block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (ModernModelRenderer.renderComparator((RenderBlocks) (Object) this, block, x, y, z)) {
			cir.setReturnValue(true);
		}
	}
}
