package ganymedes01.etfuturum.inventory;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.world.World;

/**
 * A table where the player picks one of many results.
 */
public abstract class ContainerSelectionTable extends ContainerTable {

	public static final int NONE = -1;

	private int selected = NONE;
	private int sentSelected = NONE;

	protected ContainerSelectionTable(World world, int x, int y, int z, Block block, int inputs, String takeSound) {
		super(world, x, y, z, block, inputs, takeSound);
	}

	public abstract int getOptionCount();

	protected abstract void updateResult();

	public final int getSelected() {
		return selected;
	}

	protected final void setSelected(int option) {
		selected = option;
	}

	/**
	 * What the buttons of the screen send.
	 */
	@Override
	public boolean enchantItem(EntityPlayer player, int option) {
		if (option < 0 || option >= getOptionCount()) {
			return false;
		}
		if (option != selected) {
			selected = option;
			updateResult();
		}
		return true;
	}

	@Override
	public void addCraftingToCrafters(ICrafting player) {
		super.addCraftingToCrafters(player);
		player.sendProgressBarUpdate(this, 0, selected);
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		if (sentSelected != selected) {
			for (Object player : crafters) {
				((ICrafting) player).sendProgressBarUpdate(this, 0, selected);
			}
			sentSelected = selected;
		}
	}

	@Override
	public void updateProgressBar(int id, int value) {
		if (id == 0) {
			selected = value;
		}
	}
}
