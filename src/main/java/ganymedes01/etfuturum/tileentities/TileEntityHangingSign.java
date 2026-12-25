package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.HangingSignOpenMessage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Arrays;

/**
 * A sign with text on both sides.
 */
public class TileEntityHangingSign extends TileEntitySynced implements SignContents.Owner {

	public static final int FRONT = SignContents.FRONT;
	public static final int BACK = SignContents.BACK;
	public static final int LINES = SignContents.LINES;
	public static final int MAX_LINE_LENGTH = SignContents.MAX_LINE_LENGTH;

	private final String[] frontText = new String[LINES];
	private final SignContents contents = new SignContents(this, this);

	public TileEntityHangingSign() {
		Arrays.fill(frontText, "");
	}

	public SignContents getContents() {
		return contents;
	}

	public String[] getText(int side) {
		return contents.getText(side);
	}

	/**
	 * @return The same number as for wool
	 */
	public int getColor(int side) {
		return contents.getColor(side);
	}

	/**
	 * @return If a glow ink sac was used on the text
	 */
	public boolean isGlowing(int side) {
		return contents.isGlowing(side);
	}

	/**
	 * Called when a player clicks on the sign.
	 */
	public boolean use(EntityPlayer player, int side) {
		return worldObj.isRemote || contents.use(player, side);
	}

	public void startEditing(EntityPlayer player, int side) {
		contents.startEditing(player, side);
	}

	/**
	 * Called when a player has finished editing.
	 */
	public void setText(EntityPlayer player, int side, String[] lines) {
		contents.setText(player, side, lines);
	}

	@Override
	public String[] getFrontText() {
		return frontText;
	}

	@Override
	public String getSoundName() {
		return "hanging_sign";
	}

	@Override
	public boolean isEditable() {
		return true;
	}

	@Override
	public boolean isTextSetByGame(int side) {
		return false;
	}

	@Override
	public void openEditor(EntityPlayerMP player, int side) {
		EtFuturum.networkWrapper.sendTo(new HangingSignOpenMessage(this, contents, side), player);
	}

	@Override
	public void onWaxed() {
	}

	@Override
	public void onContentsChanged() {
		markForSync();
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		contents.writeToNBT(nbt);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		contents.readFromNBT(nbt, true);
	}
}
