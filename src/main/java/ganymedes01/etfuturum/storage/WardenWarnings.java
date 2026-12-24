package ganymedes01.etfuturum.storage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

/**
 * How often sculk shriekers have warned a player lately. The last warning is a warden.
 */
public final class WardenWarnings {

	public static final int MAX_LEVEL = 4;
	private static final int COOLDOWN = 200;
	private static final int DECREASE_TIME = 12000;

	private static final String TAG_LEVEL = "warning_level";
	private static final String TAG_COOLDOWN = "cooldown_ticks";
	private static final String TAG_TIME = "ticks_since_last_warning";

	private int level;
	private int cooldown;
	private int time;

	WardenWarnings() {
	}

	public int getLevel() {
		return level;
	}

	public boolean isOnCooldown() {
		return cooldown > 0;
	}

	public void warn(int newLevel) {
		level = Math.min(newLevel, MAX_LEVEL);
		cooldown = COOLDOWN;
		time = 0;
	}

	public void tick() {
		if (cooldown > 0) {
			cooldown--;
		}
		if (level > 0 && ++time >= DECREASE_TIME) {
			level--;
			time = 0;
		}
	}

	boolean isEmpty() {
		return level == 0 && cooldown == 0;
	}

	NBTTagCompound write() {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setInteger(TAG_LEVEL, level);
		tag.setInteger(TAG_COOLDOWN, cooldown);
		tag.setInteger(TAG_TIME, time);
		return tag;
	}

	void read(NBTTagCompound tag) {
		level = MathHelper.clamp_int(tag.getInteger(TAG_LEVEL), 0, MAX_LEVEL);
		cooldown = tag.getInteger(TAG_COOLDOWN);
		time = tag.getInteger(TAG_TIME);
	}
}
