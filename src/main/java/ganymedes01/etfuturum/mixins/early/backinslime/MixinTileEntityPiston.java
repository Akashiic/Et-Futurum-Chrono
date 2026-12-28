package ganymedes01.etfuturum.mixins.early.backinslime;

import ganymedes01.etfuturum.ducks.IMovedNoteBlock;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityNote;
import net.minecraft.tileentity.TileEntityPiston;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityPiston.class)
public class MixinTileEntityPiston extends TileEntity implements IMovedNoteBlock {

	@Unique
	private byte etfuturum$note;

	@Override
	public void etfuturum$setNote(byte note) {
		etfuturum$note = note;
	}

	@Inject(method = {"clearPistonTileEntity", "updateEntity"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;notifyBlockOfNeighborChange(IIILnet/minecraft/block/Block;)V"))
	private void etfuturum$keepNote(CallbackInfo ci) {
		if (etfuturum$note != 0 && worldObj.getTileEntity(xCoord, yCoord, zCoord) instanceof TileEntityNote tile) {
			tile.note = etfuturum$note;
		}
	}

	@Inject(method = "readFromNBT", at = @At("TAIL"))
	private void etfuturum$read(NBTTagCompound compound, CallbackInfo ci) {
		etfuturum$note = compound.getByte("etfuturum:note");
	}

	@Inject(method = "writeToNBT", at = @At("TAIL"))
	private void etfuturum$write(NBTTagCompound compound, CallbackInfo ci) {
		if (etfuturum$note != 0) {
			compound.setByte("etfuturum:note", etfuturum$note);
		}
	}
}
