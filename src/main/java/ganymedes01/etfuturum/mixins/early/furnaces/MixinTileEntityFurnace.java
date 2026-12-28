package ganymedes01.etfuturum.mixins.early.furnaces;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import ganymedes01.etfuturum.core.utils.FurnaceRules;
import ganymedes01.etfuturum.tileentities.IExperienceStorage;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityFurnace.class)
public abstract class MixinTileEntityFurnace extends TileEntity implements IExperienceStorage {

	@Unique
	private static final int etfuturum$FUEL_SLOT = 1;

	@Shadow
	private ItemStack[] furnaceItemStacks;
	@Shadow
	public int furnaceBurnTime;
	@Shadow
	public int furnaceCookTime;

	@Unique
	private float etfuturum$experience;

	@Inject(method = "updateEntity", at = @At("HEAD"))
	private void rememberProgress(CallbackInfo ci, @Share("progress") LocalIntRef progress) {
		progress.set(furnaceCookTime);
	}

	/**
	 * With Bukkit the progress is already lost here.
	 */
	@Inject(method = "updateEntity", at = @At("TAIL"))
	private void coolDown(CallbackInfo ci, @Share("progress") LocalIntRef progress) {
		if (!worldObj.isRemote && FurnaceRules.coolsDown(furnaceBurnTime, furnaceItemStacks)) {
			furnaceCookTime = FurnaceRules.coolDown(progress.get());
		}
	}

	@Inject(method = "setInventorySlotContents", at = @At("HEAD"))
	private void startAgain(int slot, ItemStack stack, CallbackInfo ci) {
		if (slot == 0 && worldObj != null && !worldObj.isRemote && FurnaceRules.startsAgain(furnaceItemStacks[0], stack)) {
			furnaceCookTime = 0;
		}
	}

	@WrapMethod(method = "smeltItem")
	private void storeExperience(Operation<Void> original) {
		ItemStack ingredient = furnaceItemStacks[0];
		if (ingredient == null) {
			original.call();
			return;
		}
		ItemStack[] before = {ingredient.copy(), furnaceItemStacks[etfuturum$FUEL_SLOT]};
		ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(ingredient);
		original.call();
		boolean hasSmelted = furnaceItemStacks[0] == null || furnaceItemStacks[0].stackSize < before[0].stackSize;
		if (hasSmelted && result != null) {
			etfuturum$experience += FurnaceRecipes.smelting().func_151398_b/*getSmeltingExperience*/(result) * result.stackSize;
			FurnaceRules.fillBucket(before);
			furnaceItemStacks[etfuturum$FUEL_SLOT] = before[etfuturum$FUEL_SLOT];
		}
	}

	@Inject(method = "readFromNBT", at = @At("TAIL"))
	private void readExperience(NBTTagCompound nbt, CallbackInfo ci) {
		etfuturum$experience = FurnaceRules.readExperience(nbt, furnaceItemStacks[2], FurnaceRecipes.smelting()::func_151398_b/*getSmeltingExperience*/);
	}

	@Inject(method = "writeToNBT", at = @At("TAIL"))
	private void writeExperience(NBTTagCompound nbt, CallbackInfo ci) {
		FurnaceRules.writeExperience(nbt, etfuturum$experience);
	}

	@ModifyReturnValue(method = "isItemValidForSlot", at = @At("RETURN"))
	private boolean takeBucket(boolean isValid, @Local(argsOnly = true) int slot, @Local(argsOnly = true) ItemStack stack) {
		return isValid || slot == etfuturum$FUEL_SLOT && FurnaceRules.canAddBucket(furnaceItemStacks[slot], stack);
	}

	@ModifyReturnValue(method = "canExtractItem", at = @At("RETURN"))
	private boolean giveWaterBucket(boolean canExtract, @Local(argsOnly = true) ItemStack stack) {
		return canExtract || FurnaceRules.canTakeFuel(stack);
	}

	/**
	 * Other mods that extend this can have their own way to smelt.
	 */
	@Override
	public boolean etfu$storesExperience() {
		return (Object) this.getClass() == TileEntityFurnace.class;
	}

	@Override
	public float etfu$takeExperience() {
		float taken = etfuturum$experience;
		etfuturum$experience = 0;
		return taken;
	}
}
