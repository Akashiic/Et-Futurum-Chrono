package ganymedes01.etfuturum.entities.villager;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * What a villager heard about players.
 */
public final class Gossips {

	public enum Type {

		MAJOR_NEGATIVE(-5, 100, 10, 10),
		MINOR_NEGATIVE(-1, 200, 20, 20),
		MINOR_POSITIVE(1, 25, 1, 5),
		MAJOR_POSITIVE(5, 20, 0, 20),
		TRADING(1, 25, 2, 20);

		private static final Type[] VALUES = values();

		private final int weight;
		private final int max;
		private final int decayPerDay;
		private final int decayPerTransfer;

		Type(int weight, int max, int decayPerDay, int decayPerTransfer) {
			this.weight = weight;
			this.max = max;
			this.decayPerDay = decayPerDay;
			this.decayPerTransfer = decayPerTransfer;
		}
	}

	private static final int FORGOTTEN = 2;
	private static final String TAG_PLAYER_MOST = "TargetMost";
	private static final String TAG_PLAYER_LEAST = "TargetLeast";
	private static final String TAG_VALUES = "Values";

	private final Map<UUID, int[]> values = new HashMap<>();

	public void add(UUID player, Type type, int amount) {
		int[] about = values.computeIfAbsent(player, id -> new int[Type.VALUES.length]);
		about[type.ordinal()] = Math.min(about[type.ordinal()] + amount, type.max);
		forget();
	}

	public int getReputation(UUID player) {
		int[] about = values.get(player);
		int reputation = 0;
		if (about != null) {
			for (Type type : Type.VALUES) {
				reputation += about[type.ordinal()] * type.weight;
			}
		}
		return reputation;
	}

	public void decay() {
		for (int[] about : values.values()) {
			for (Type type : Type.VALUES) {
				about[type.ordinal()] -= type.decayPerDay;
			}
		}
		forget();
	}

	private void forget() {
		values.values().removeIf(about -> {
			boolean isEmpty = true;
			for (int i = 0; i < about.length; i++) {
				if (about[i] < FORGOTTEN) {
					about[i] = 0;
				}
				isEmpty &= about[i] == 0;
			}
			return isEmpty;
		});
	}

	/**
	 * Hears some of what the other one knows. Rumors with more weight are more likely.
	 *
	 * @return If there was anything to hear
	 */
	public boolean hear(Gossips other, Random random, int count) {
		List<UUID> players = new ArrayList<>();
		List<Type> types = new ArrayList<>();
		List<Integer> ends = new ArrayList<>();
		int total = 0;
		for (Map.Entry<UUID, int[]> entry : other.values.entrySet()) {
			for (Type type : Type.VALUES) {
				int value = entry.getValue()[type.ordinal()];
				if (value > 0) {
					total += Math.abs(value * type.weight);
					players.add(entry.getKey());
					types.add(type);
					ends.add(total);
				}
			}
		}
		if (total == 0) {
			return false;
		}
		boolean[] isHeard = new boolean[ends.size()];
		for (int i = 0; i < count; i++) {
			int chosen = random.nextInt(total);
			int index = 0;
			while (ends.get(index) <= chosen) {
				index++;
			}
			isHeard[index] = true;
		}
		for (int i = 0; i < isHeard.length; i++) {
			Type type = types.get(i);
			int value = isHeard[i] ? other.values.get(players.get(i))[type.ordinal()] - type.decayPerTransfer : 0;
			if (value >= FORGOTTEN) {
				int[] about = values.computeIfAbsent(players.get(i), id -> new int[Type.VALUES.length]);
				about[type.ordinal()] = Math.max(about[type.ordinal()], value);
			}
		}
		return true;
	}

	NBTTagList writeToNBT() {
		NBTTagList list = new NBTTagList();
		for (Map.Entry<UUID, int[]> entry : values.entrySet()) {
			NBTTagCompound nbt = new NBTTagCompound();
			nbt.setLong(TAG_PLAYER_MOST, entry.getKey().getMostSignificantBits());
			nbt.setLong(TAG_PLAYER_LEAST, entry.getKey().getLeastSignificantBits());
			nbt.setIntArray(TAG_VALUES, entry.getValue());
			list.appendTag(nbt);
		}
		return list;
	}

	void readFromNBT(NBTTagCompound parent, String name) {
		values.clear();
		NBTTagList list = parent.getTagList(name, Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound nbt = list.getCompoundTagAt(i);
			int[] about = nbt.getIntArray(TAG_VALUES);
			if (about.length == Type.VALUES.length) {
				values.put(new UUID(nbt.getLong(TAG_PLAYER_MOST), nbt.getLong(TAG_PLAYER_LEAST)), about.clone());
			}
		}
	}
}
