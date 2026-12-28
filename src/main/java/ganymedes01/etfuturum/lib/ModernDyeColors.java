package ganymedes01.etfuturum.lib;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.entity.passive.EntitySheep;

/**
 * The colors that dyes have in newer versions, from white to black like the damage of wool.
 */
public final class ModernDyeColors {

	private static final int[] DYE_COLORS = {0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52, 0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21};
	/** Wool on a sheep is darker than the dye, so it looks like the block. */
	private static final int[] SHEEP_COLORS = {0xE6E6E6, 0xBA6015, 0x953A8D, 0x2B86A3, 0xBEA22D, 0x609517, 0xB6687F, 0x353B3D, 0x757571, 0x107575, 0x66258A, 0x2D337F, 0x623F25, 0x465D10, 0x84221C, 0x151518};

	private static final float[][] SHEEP_TABLE = toTable(SHEEP_COLORS);

	private ModernDyeColors() {
	}

	/**
	 * Puts the colors into the table that the game and other mods use for collars, beacon beams and leather armor.
	 */
	public static void replaceVanillaColors() {
		float[][] table = toTable(DYE_COLORS);
		for (int i = 0; i < table.length; i++) {
			System.arraycopy(table[i], 0, EntitySheep.fleeceColorTable[i], 0, table[i].length);
		}
	}

	/**
	 * @return Red, green and blue from 0 to 1 for each color of wool
	 */
	public static float[][] getSheepColors() {
		return ConfigFunctions.enableModernDyeColors ? SHEEP_TABLE : EntitySheep.fleeceColorTable;
	}

	public static int getDyeColor(int damage) {
		return DYE_COLORS[damage];
	}

	private static float[][] toTable(int[] colors) {
		float[][] table = new float[colors.length][];
		for (int i = 0; i < colors.length; i++) {
			table[i] = new float[]{(colors[i] >> 16 & 255) / 255F, (colors[i] >> 8 & 255) / 255F, (colors[i] & 255) / 255F};
		}
		return table;
	}
}
