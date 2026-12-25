package ganymedes01.etfuturum.mixins.early.cartography;

import ganymedes01.etfuturum.ducks.ILockableMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.MapData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapData.class)
public class MixinMapData implements ILockableMap {

	@Unique
	private boolean etfuturum$locked;

	@Override
	public boolean etfuturum$isLocked() {
		return etfuturum$locked;
	}

	@Override
	public void etfuturum$setLocked(boolean locked) {
		etfuturum$locked = locked;
	}

	@Inject(method = "readFromNBT", at = @At("RETURN"))
	private void readLocked(NBTTagCompound nbt, CallbackInfo ci) {
		etfuturum$locked = nbt.getBoolean("locked");
	}

	@Inject(method = "writeToNBT", at = @At("RETURN"))
	private void writeLocked(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$locked) {
			nbt.setBoolean("locked", true);
		}
	}
}
