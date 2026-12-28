package ganymedes01.etfuturum.tileentities;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/**
 * A tile entity with settings that operators can change in a GUI.
 */
public interface IEditableTile {

	/** The action of the button that only saves the settings. */
	String DONE = "done";

	Editor getEditor();

	/**
	 * @return What the GUI shows. The GUI sends it back with the changes, text fields always are strings.
	 */
	NBTTagCompound getEditorData();

	/**
	 * Called on the server, only for players that are allowed to do it. The data comes from the client, so it has to be checked.
	 *
	 * @param action The button that was pressed
	 */
	void applyEditorData(EntityPlayer player, String action, NBTTagCompound data);

	/**
	 * The GUI that is opened on the client.
	 */
	enum Editor {
		COMMAND_BLOCK,
		STRUCTURE_BLOCK,
		JIGSAW,
		TEST_BLOCK,
		TEST_INSTANCE_BLOCK,
		/** An entity instead of a tile entity. */
		COMMAND_MINECART;

		public static final Editor[] VALUES = values();
	}
}
