package ganymedes01.etfuturum.mixins.early.gamerules;

import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTNT;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * TNT stays a block while it can't explode.
 */
@Mixin(BlockTNT.class)
public class MixinBlockTNT {

	@Inject(method = "onBlockAdded", at = @At("HEAD"), cancellable = true)
	private void ignorePower(World world, int x, int y, int z, CallbackInfo ci) {
		etfuturum$cancel(world, ci);
	}

	@Inject(method = "onNeighborBlockChange", at = @At("HEAD"), cancellable = true)
	private void ignoreNewPower(World world, int x, int y, int z, Block neighbor, CallbackInfo ci) {
		etfuturum$cancel(world, ci);
	}

	@Inject(method = "onBlockDestroyedByExplosion", at = @At("HEAD"), cancellable = true)
	private void ignoreExplosion(World world, int x, int y, int z, Explosion explosion, CallbackInfo ci) {
		etfuturum$cancel(world, ci);
	}

	@Inject(method = "func_150114_a", at = @At("HEAD"), cancellable = true)
	private void dontPrime(World world, int x, int y, int z, int meta, EntityLivingBase igniter, CallbackInfo ci) {
		etfuturum$cancel(world, ci);
	}

	@Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"), cancellable = true)
	private void ignoreArrow(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
		etfuturum$cancel(world, ci);
	}

	@Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
	private void ignoreFlintAndSteel(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
		if (!world.isRemote && !ModernGameRule.TNT_EXPLODES.isEnabled(world)) {
			//The client doesn't know the rule and has removed the block
			world.markBlockForUpdate(x, y, z);
			cir.setReturnValue(false);
		}
	}

	@Unique
	private static void etfuturum$cancel(World world, CallbackInfo ci) {
		if (!world.isRemote && !ModernGameRule.TNT_EXPLODES.isEnabled(world)) {
			ci.cancel();
		}
	}
}
