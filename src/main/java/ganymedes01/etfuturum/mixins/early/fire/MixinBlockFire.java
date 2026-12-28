package ganymedes01.etfuturum.mixins.early.fire;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.compat.CompatWater;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(BlockFire.class)
public abstract class MixinBlockFire extends Block {

	protected MixinBlockFire(Material material) {
		super(material);
	}

	/**
	 * Fire waits while nobody is around, instead of burning down everything in chunks that are kept loaded.
	 */
	@Inject(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;isFireSource(Lnet/minecraft/world/World;IIILnet/minecraftforge/common/util/ForgeDirection;)Z", remap = false), cancellable = true)
	private void etfuturum$waitForPlayers(World world, int x, int y, int z, Random random, CallbackInfo ci) {
		if (!etfuturum$isPlayerClose(world, x, y, z)) {
			world.scheduleBlockUpdate(x, y, z, this, tickRate(world) + random.nextInt(10));
			ci.cancel();
		}
	}

	@Unique
	private static boolean etfuturum$isPlayerClose(World world, int x, int y, int z) {
		double radius = ConfigFunctions.fireSpreadRadiusAroundPlayers;
		if (radius < 0) {
			return true;
		}
		for (Object entity : world.playerEntities) {
			EntityPlayer player = (EntityPlayer) entity;
			if (player.getDistanceSq(x, y, z) < radius * radius && !SpectatorMode.isSpectator(player)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Rain puts fire out sooner or later, the older the fire the sooner.
	 */
	@WrapOperation(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isRaining()Z", ordinal = 0))
	private boolean etfuturum$rainNeedsTime(World world, Operation<Boolean> original, World worldIn, int x, int y, int z, Random random) {
		return original.call(world) && random.nextFloat() < 0.2F + world.getBlockMetadata(x, y, z) * 0.03F;
	}

	@ModifyReturnValue(method = "canCatchFire(Lnet/minecraft/world/IBlockAccess;IIILnet/minecraftforge/common/util/ForgeDirection;)Z", at = @At("RETURN"), remap = false)
	private boolean etfuturum$wetBlocksDoNotCatchFire(boolean flammable, IBlockAccess world, int x, int y, int z, ForgeDirection face) {
		return flammable && !CompatWater.isWaterlogged(world, x, y, z);
	}

	@ModifyReturnValue(method = "getChanceToEncourageFire(Lnet/minecraft/world/IBlockAccess;IIIILnet/minecraftforge/common/util/ForgeDirection;)I", at = @At("RETURN"), remap = false)
	private int etfuturum$wetBlocksDoNotEncourageFire(int chance, IBlockAccess world, int x, int y, int z, int oldChance, ForgeDirection face) {
		return chance > oldChance && CompatWater.isWaterlogged(world, x, y, z) ? oldChance : chance;
	}

	@WrapOperation(method = "tryCatchFire(Lnet/minecraft/world/World;IIIILjava/util/Random;ILnet/minecraftforge/common/util/ForgeDirection;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getFlammability(Lnet/minecraft/world/IBlockAccess;IIILnet/minecraftforge/common/util/ForgeDirection;)I", remap = false), remap = false)
	private int etfuturum$wetBlocksDoNotBurn(Block block, IBlockAccess world, int x, int y, int z, ForgeDirection face, Operation<Integer> original) {
		int flammability = original.call(block, world, x, y, z, face);
		return flammability > 0 && CompatWater.isWaterlogged(world, x, y, z) ? 0 : flammability;
	}
}
