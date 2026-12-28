package ganymedes01.etfuturum.mixins.early.jukebox;

import ganymedes01.etfuturum.core.utils.JukeboxSongs;
import ganymedes01.etfuturum.ducks.IModernJukebox;
import ganymedes01.etfuturum.ducks.IPlaylistContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntityChest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Tells the client which record of a chest was the last one that the jukebox below took.
 */
@Mixin(ContainerChest.class)
public abstract class MixinContainerChest extends Container implements IPlaylistContainer {

	@Unique
	private static final int NO_JUKEBOX = 0;
	/** The position can be -1, and 0 is what the client starts with */
	@Unique
	private static final int FIRST_POSITION = 2;

	@Shadow
	private IInventory lowerChestInventory;

	@Unique
	private int etfuturum$position = NO_JUKEBOX;

	@Override
	public void addCraftingToCrafters(ICrafting player) {
		super.addCraftingToCrafters(player);
		if (etfuturum$position != NO_JUKEBOX) {
			player.sendProgressBarUpdate(this, 0, etfuturum$position);
		}
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		int position = NO_JUKEBOX;
		if (lowerChestInventory instanceof TileEntityChest chest && chest.getWorldObj() != null && !chest.getWorldObj().isRemote
				&& chest.getWorldObj().getTileEntity(chest.xCoord, chest.yCoord - 1, chest.zCoord) instanceof IModernJukebox jukebox) {
			position = jukebox.etfuturum$getPlaylistPosition() + FIRST_POSITION;
		}
		if (position != etfuturum$position) {
			etfuturum$position = position;
			for (Object player : crafters) {
				((ICrafting) player).sendProgressBarUpdate(this, 0, position);
			}
		}
	}

	@Override
	public void updateProgressBar(int id, int value) {
		if (id == 0) {
			etfuturum$position = value;
		} else {
			super.updateProgressBar(id, value);
		}
	}

	@Override
	public int etfuturum$getNextRecord() {
		return etfuturum$position == NO_JUKEBOX ? -1 : JukeboxSongs.findNext(lowerChestInventory, etfuturum$position - FIRST_POSITION);
	}
}
