package ganymedes01.etfuturum.mixins.early.commandblock;

import ganymedes01.etfuturum.core.utils.helpers.CommandBlocks;
import ganymedes01.etfuturum.tileentities.ICommandBlockTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityCommandBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The metadata of the normal command block has no space for these settings. The ones that extend it have their own way to save them.
 */
@Mixin(TileEntityCommandBlock.class)
public abstract class MixinTileEntityCommandBlock extends TileEntity implements ICommandBlockTile {

	@Unique
	private boolean etfuturum$alwaysActive;
	@Unique
	private boolean etfuturum$conditional;

	@Override
	public boolean isAlwaysActive() {
		return etfuturum$alwaysActive;
	}

	@Override
	public void setAlwaysActive(boolean alwaysActive) {
		etfuturum$alwaysActive = alwaysActive;
	}

	@Override
	public boolean isConditional() {
		return etfuturum$conditional;
	}

	@Override
	public void setConditional(boolean conditional) {
		etfuturum$conditional = conditional;
	}

	@Override
	public Editor getEditor() {
		return Editor.COMMAND_BLOCK;
	}

	@Override
	public NBTTagCompound getEditorData() {
		return CommandBlocks.getEditorData((TileEntityCommandBlock) (Object) this);
	}

	@Override
	public void applyEditorData(EntityPlayer player, String action, NBTTagCompound data) {
		CommandBlocks.applyEditorData((TileEntityCommandBlock) (Object) this, player, data);
	}

	@Inject(method = "writeToNBT", at = @At("TAIL"))
	private void etfuturum$writeSettings(NBTTagCompound nbt, CallbackInfo ci) {
		nbt.setBoolean("auto", etfuturum$alwaysActive);
		nbt.setBoolean("conditional", etfuturum$conditional);
	}

	@Inject(method = "readFromNBT", at = @At("TAIL"))
	private void etfuturum$readSettings(NBTTagCompound nbt, CallbackInfo ci) {
		etfuturum$alwaysActive = nbt.getBoolean("auto");
		boolean conditional = nbt.getBoolean("conditional");
		if (conditional != etfuturum$conditional) {
			etfuturum$conditional = conditional;
			if (worldObj != null && worldObj.isRemote) {
				worldObj.markBlockForUpdate(xCoord, yCoord, zCoord); //It has a different texture
			}
		}
	}
}
