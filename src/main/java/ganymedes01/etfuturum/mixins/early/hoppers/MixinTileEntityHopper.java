package ganymedes01.etfuturum.mixins.early.hoppers;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import ganymedes01.etfuturum.core.utils.ChestRules;
import ganymedes01.etfuturum.core.utils.HopperRules;
import ganymedes01.etfuturum.tileentities.ITimedHopper;
import net.minecraft.block.BlockChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.IHopper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TileEntityHopper.class)
public abstract class MixinTileEntityHopper extends TileEntity implements ITimedHopper {

	@Unique
	private static final int etfuturum$NORMAL_COOLDOWN = 8;

	/** The one that is putting something into another inventory at the moment. Only the server does that. */
	@Unique
	private static ITimedHopper etfuturum$source;

	/** The cooldown */
	@Shadow
	private int field_145901_j;

	@Unique
	private long etfuturum$lastUpdate;

	@Inject(method = "updateEntity", at = @At("HEAD"))
	private void rememberTick(CallbackInfo ci) {
		if (worldObj != null) {
			etfuturum$lastUpdate = worldObj.getTotalWorldTime();
		}
	}

	@Override
	public long etfu$getLastUpdate() {
		return etfuturum$lastUpdate;
	}

	@Override
	public int etfu$getCooldown() {
		return field_145901_j;
	}

	@WrapOperation(method = "func_145883_k", at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntityHopper;func_145889_a(Lnet/minecraft/inventory/IInventory;Lnet/minecraft/item/ItemStack;I)Lnet/minecraft/item/ItemStack;"))
	private ItemStack rememberSource(IInventory target, ItemStack stack, int side, Operation<ItemStack> original) {
		etfuturum$source = this;
		try {
			return original.call(target, stack, side);
		} finally {
			etfuturum$source = null;
		}
	}

	@Inject(method = "func_145899_c", at = @At("HEAD"))
	private static void checkIfEmpty(IInventory inventory, ItemStack stack, int slot, int side, CallbackInfoReturnable<ItemStack> cir, @Share("wasEmpty") LocalBooleanRef wasEmpty) {
		wasEmpty.set(inventory instanceof TileEntityHopper && HopperRules.isEmpty(inventory));
	}

	/**
	 * Only hoppers that were empty have to wait when they are given something, and all in a chain wait as long as each other.
	 */
	@WrapOperation(method = "func_145899_c", at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntityHopper;func_145896_c(I)V"))
	private static void waitIfEmpty(TileEntityHopper hopper, int ticks, Operation<Void> original, @Share("wasEmpty") LocalBooleanRef wasEmpty) {
		ITimedHopper target = (ITimedHopper) hopper;
		if (wasEmpty.get() && target.etfu$getCooldown() <= etfuturum$NORMAL_COOLDOWN) {
			boolean hasTicked = etfuturum$source != null && target.etfu$getLastUpdate() >= etfuturum$source.etfu$getLastUpdate();
			original.call(hopper, hasTicked ? ticks - 1 : ticks);
		}
	}

	/**
	 * Tries all items, not only one, and also those that lie in the hopper. Blocks on top keep items away.
	 */
	@Inject(method = "func_145891_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntityHopper;func_145897_a(Lnet/minecraft/world/World;DDD)Lnet/minecraft/entity/item/EntityItem;"), cancellable = true)
	private static void takeAnyItem(IHopper hopper, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(HopperRules.takeItemAbove(hopper));
	}

	/**
	 * Hoppers in minecarts looked for chests in minecarts beside them.
	 */
	@WrapOperation(method = "func_145893_b", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/AxisAlignedBB;getBoundingBox(DDDDDD)Lnet/minecraft/util/AxisAlignedBB;"))
	private static AxisAlignedBB lookAroundMiddle(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, Operation<AxisAlignedBB> original) {
		double offset = HopperRules.isBlock(minX, minY, minZ) ? 0 : 0.5D;
		return original.call(minX - offset, minY, minZ - offset, maxX - offset, maxY, maxZ - offset);
	}

	@WrapOperation(method = "func_145893_b", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockChest;func_149951_m(Lnet/minecraft/world/World;III)Lnet/minecraft/inventory/IInventory;"))
	private static IInventory reachIntoClosedChest(BlockChest block, World world, int x, int y, int z, Operation<IInventory> original) {
		IInventory inventory = original.call(block, world, x, y, z);
		return inventory == null ? ChestRules.getInventoryOfClosed(block, world, x, y, z) : inventory;
	}
}
