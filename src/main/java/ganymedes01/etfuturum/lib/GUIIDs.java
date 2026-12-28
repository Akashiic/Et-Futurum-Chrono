package ganymedes01.etfuturum.lib;

public class GUIIDs {

	public static final int ENCHANTING_TABLE = 0;
	public static final int ANVIL = 1;
	public static final int BREWING_STAND = 2;
	public static final int BARREL = 3;
	public static final int SMOKER = 4;
	public static final int BLAST_FURNACE = 5;
	public static final int SHULKER_BOX = 6;
	public static final int SMITHING_TABLE = 7;
	public static final int GRINDSTONE = 8;
	public static final int LECTERN = 9;
	public static final int CRAFTER = 10;
	public static final int LLAMA = 11;
	public static final int NAUTILUS = 12;
	public static final int STONECUTTER = 13;
	public static final int CARTOGRAPHY_TABLE = 14;
	public static final int LOOM = 15;

	private static final int TYPE_SHIFT = 8;

	/**
	 * For blocks with inventories of several sizes: the client has to know it even if it doesn't have the block yet.
	 */
	public static int withType(int id, Enum<?> type) {
		return id | type.ordinal() << TYPE_SHIFT;
	}

	public static int getId(int idWithType) {
		return idWithType & (1 << TYPE_SHIFT) - 1;
	}

	public static int getType(int idWithType) {
		return idWithType >> TYPE_SHIFT;
	}
}