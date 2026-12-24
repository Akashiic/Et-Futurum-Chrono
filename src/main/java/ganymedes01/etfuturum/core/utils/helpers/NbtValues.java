package ganymedes01.etfuturum.core.utils.helpers;

import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Reads NBT that players write by hand, for example in /summon. Values that make no sense are replaced by the default.
 */
public final class NbtValues {

	private static final int ANY_NUMBER = 99;
	private static final int UUID_INTS = 4;

	private NbtValues() {
	}

	public static float getFloat(NBTTagCompound nbt, String key, float fallback, float min, float max) {
		float value = nbt.hasKey(key, ANY_NUMBER) ? nbt.getFloat(key) : fallback;
		return isFinite(value) ? Math.max(min, Math.min(value, max)) : fallback;
	}

	/**
	 * Commands turn a true without quotation marks into a text.
	 */
	public static boolean getBoolean(NBTTagCompound nbt, String key) {
		return nbt.hasKey(key, 8) ? nbt.getString(key).equalsIgnoreCase("true") : nbt.getBoolean(key);
	}

	/**
	 * Unlike the one of the game it doesn't fail if there is something else.
	 */
	public static NBTTagCompound getCompound(NBTTagCompound nbt, String key) {
		return nbt.getTag(key) instanceof NBTTagCompound compound ? compound : new NBTTagCompound();
	}

	public static int getInt(NBTTagCompound nbt, String key, int fallback) {
		return nbt.hasKey(key, ANY_NUMBER) ? nbt.getInteger(key) : fallback;
	}

	public static boolean isFinite(float value) {
		return !Float.isNaN(value) && !Float.isInfinite(value);
	}

	public static boolean isFinite(double value) {
		return !Double.isNaN(value) && !Double.isInfinite(value);
	}

	/**
	 * Lists that only have whole numbers are read as an array by the parser of commands.
	 *
	 * @return Null if it is not a list of that many finite numbers
	 */
	@Nullable
	public static float[] getFloats(@Nullable NBTBase tag, int length) {
		float[] values = new float[length];
		if (tag instanceof NBTTagIntArray array) {
			int[] ints = array.func_150302_c();
			if (ints.length != length) {
				return null;
			}
			for (int i = 0; i < length; i++) {
				values[i] = ints[i];
			}
			return values;
		}
		if (!(tag instanceof NBTTagList list) || list.tagCount() != length) {
			return null;
		}
		NBTTagList rest = (NBTTagList) list.copy();
		for (int i = 0; i < length; i++) {
			if (!(rest.removeTag(0) instanceof NBTBase.NBTPrimitive number) || !isFinite(number.func_150288_h())) {
				return null;
			}
			values[i] = number.func_150288_h();
		}
		return values;
	}

	/**
	 * For entities that nothing moves. The game itself neither reads a rotation of whole numbers, nor checks the position.
	 */
	public static void readPlace(Entity entity, NBTTagCompound nbt) {
		float[] rotation = getFloats(nbt.getTag("Rotation"), 2);
		entity.rotationYaw = entity.prevRotationYaw = rotation == null ? 0 : rotation[0] % 360;
		entity.rotationPitch = entity.prevRotationPitch = rotation == null ? 0 : rotation[1] % 360;
		if (!isFinite(entity.posX) || !isFinite(entity.posY) || !isFinite(entity.posZ)) {
			entity.setPosition(0, 0, 0);
		}
	}

	public static NBTTagList toList(float... values) {
		NBTTagList list = new NBTTagList();
		for (float value : values) {
			list.appendTag(new NBTTagFloat(value));
		}
		return list;
	}

	/**
	 * Understands the four numbers of newer versions, and the text form.
	 */
	@Nullable
	public static UUID getUuid(@Nullable NBTBase tag) {
		if (tag instanceof NBTTagIntArray array && array.func_150302_c().length == UUID_INTS) {
			int[] ints = array.func_150302_c();
			return new UUID((long) ints[0] << 32 | ints[1] & 0xFFFFFFFFL, (long) ints[2] << 32 | ints[3] & 0xFFFFFFFFL);
		}
		if (tag instanceof NBTTagString string) {
			try {
				return UUID.fromString(string.func_150285_a_());
			} catch (IllegalArgumentException e) {
				return null;
			}
		}
		return null;
	}

	public static NBTTagIntArray toTag(UUID id) {
		long most = id.getMostSignificantBits();
		long least = id.getLeastSignificantBits();
		return new NBTTagIntArray(new int[]{(int) (most >> 32), (int) most, (int) (least >> 32), (int) least});
	}

	/**
	 * The normal format of items, but the id can also be the name of the item, and the count can be left out.
	 *
	 * @return Null if there is no such item
	 */
	@Nullable
	public static ItemStack getItem(NBTTagCompound nbt) {
		ItemStack stack;
		if (nbt.hasKey("id", 8)) {
			Object item = Item.itemRegistry.getObject(nbt.getString("id"));
			if (item == null) {
				return null;
			}
			stack = new ItemStack((Item) item, 1, nbt.getShort("Damage"));
			if (nbt.hasKey("tag", 10)) {
				stack.setTagCompound((NBTTagCompound) nbt.getCompoundTag("tag").copy());
			}
		} else {
			stack = ItemStack.loadItemStackFromNBT(nbt);
			if (stack == null || stack.getItem() == null) {
				return null;
			}
		}
		int count = nbt.hasKey("Count", ANY_NUMBER) ? nbt.getByte("Count") : getInt(nbt, "count", 1);
		stack.stackSize = Math.max(1, Math.min(count, stack.getMaxStackSize()));
		return stack;
	}
}
