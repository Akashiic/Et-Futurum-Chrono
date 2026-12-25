package ganymedes01.etfuturum.mixins.early.signs;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.ducks.IModernSign;
import ganymedes01.etfuturum.network.HangingSignOpenMessage;
import ganymedes01.etfuturum.tileentities.SignContents;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Signs that nobody has dyed, waxed or written on the back of are saved and sent like before.
 */
@Mixin(TileEntitySign.class)
public abstract class MixinTileEntitySign extends TileEntity implements IModernSign, SignContents.Owner {

	@Unique
	private static final int etfuturum$PACKET_TYPE = 9;

	@Shadow
	public String[] signText;
	@Shadow
	private boolean field_145916_j/*isEditable*/;

	@Unique
	private SignContents etfuturum$contents;
	@Unique
	private boolean etfuturum$isChanged;

	@Shadow
	public abstract void func_145912_a/*setPlayer*/(EntityPlayer player);

	@Override
	public SignContents etfuturum$getContents() {
		if (etfuturum$contents == null) {
			etfuturum$contents = new SignContents(this, this);
		}
		return etfuturum$contents;
	}

	@Override
	public String[] getFrontText() {
		return signText;
	}

	@Override
	public String getSoundName() {
		return "sign";
	}

	@Override
	public boolean isEditable() {
		return ConfigFunctions.enableSignEditing;
	}

	/**
	 * The front goes through the packet of 1.7.10, so that mods and plugins that check the text of signs see it.
	 */
	@Override
	public boolean isTextSetByGame(int side) {
		return side == SignContents.FRONT;
	}

	@Override
	public void openEditor(EntityPlayerMP player, int side) {
		if (side == SignContents.FRONT) {
			field_145916_j = true;
			func_145912_a(player);
		}
		EtFuturum.networkWrapper.sendTo(new HangingSignOpenMessage(this, etfuturum$getContents(), side), player);
	}

	@Override
	public void onWaxed() {
		field_145916_j = false;
		func_145912_a(null);
	}

	@Override
	public void onContentsChanged() {
		etfuturum$isChanged = true;
		markDirty();
		worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}

	@Inject(method = "writeToNBT", at = @At("TAIL"))
	private void writeContents(NBTTagCompound nbt, CallbackInfo ci) {
		if (etfuturum$isChanged) {
			etfuturum$getContents().writeToNBT(nbt);
		}
	}

	@Inject(method = "readFromNBT", at = @At("TAIL"))
	private void readContents(NBTTagCompound nbt, CallbackInfo ci) {
		if (SignContents.isIn(nbt)) {
			etfuturum$isChanged = true;
			etfuturum$getContents().readFromNBT(nbt, false);
		}
	}

	@Inject(method = "getDescriptionPacket", at = @At("HEAD"), cancellable = true)
	private void sendContents(CallbackInfoReturnable<Packet> cir) {
		if (etfuturum$isChanged) {
			NBTTagCompound nbt = new NBTTagCompound();
			etfuturum$getContents().writeToNBT(nbt);
			cir.setReturnValue(new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, etfuturum$PACKET_TYPE, nbt));
		}
	}

	@Override
	public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
		if (packet.func_148853_f/*getTileEntityType*/() == etfuturum$PACKET_TYPE) {
			etfuturum$isChanged = true;
			etfuturum$getContents().readFromNBT(packet.func_148857_g/*getNbtCompound*/(), true);
		}
	}
}
