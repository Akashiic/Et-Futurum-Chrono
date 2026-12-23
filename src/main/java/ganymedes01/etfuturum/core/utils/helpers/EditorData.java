package ganymedes01.etfuturum.core.utils.helpers;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.MathHelper;

/**
 * Reads what a player wrote in the GUI of a {@link ganymedes01.etfuturum.tileentities.IEditableTile}.
 */
public final class EditorData {

	private EditorData() {
	}

	/**
	 * @param current The value it keeps if it isn't a number
	 */
	public static int getInteger(NBTTagCompound data, String key, int current, int min, int max) {
		return (int) MathHelper.clamp_double(getNumber(data, key, current), min, max);
	}

	public static float getFloat(NBTTagCompound data, String key, float current, float min, float max) {
		return (float) MathHelper.clamp_double(getNumber(data, key, current), min, max);
	}

	private static double getNumber(NBTTagCompound data, String key, double current) {
		NBTBase tag = data.getTag(key);
		if (tag instanceof NBTBase.NBTPrimitive primitive) {
			return primitive.func_150286_g/*getDouble*/();
		}
		if (tag instanceof NBTTagString string) {
			try {
				double number = Double.parseDouble(string.func_150285_a_/*getString*/().trim());
				return Double.isNaN(number) ? current : number;
			} catch (NumberFormatException e) {
				return current;
			}
		}
		return current;
	}

	public static long getLong(NBTTagCompound data, String key, long current) {
		try {
			return Long.parseLong(data.getString(key).trim());
		} catch (NumberFormatException e) {
			return current;
		}
	}

	public static String getString(NBTTagCompound data, String key, int maxLength) {
		String text = data.getString(key);
		return text.length() > maxLength ? text.substring(0, maxLength) : text;
	}
}
