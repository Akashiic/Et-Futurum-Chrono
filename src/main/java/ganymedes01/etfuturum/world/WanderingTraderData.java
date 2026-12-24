package ganymedes01.etfuturum.world;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/**
 * When the next wandering trader may come to a world, and how likely.
 */
public class WanderingTraderData extends WorldSavedData {

	private static final String NAME = Reference.MOD_ID + "_wandering_trader";

	private int spawnDelay = WanderingTraderSpawner.SPAWN_DELAY;
	private int spawnChance = WanderingTraderSpawner.MIN_CHANCE;

	/**
	 * The game creates it like this.
	 */
	public WanderingTraderData(String name) {
		super(name);
	}

	public static WanderingTraderData get(World world) {
		WanderingTraderData data = (WanderingTraderData) world.mapStorage.loadData(WanderingTraderData.class, NAME);
		if (data == null) {
			data = new WanderingTraderData(NAME);
			world.mapStorage.setData(NAME, data);
		}
		return data;
	}

	public int getSpawnDelay() {
		return spawnDelay;
	}

	public void setSpawnDelay(int ticks) {
		spawnDelay = ticks;
		markDirty();
	}

	public int getSpawnChance() {
		return spawnChance;
	}

	public void setSpawnChance(int percent) {
		spawnChance = percent;
		markDirty();
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		spawnDelay = nbt.getInteger("spawn_delay");
		spawnChance = nbt.getInteger("spawn_chance");
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		nbt.setInteger("spawn_delay", spawnDelay);
		nbt.setInteger("spawn_chance", spawnChance);
	}
}
