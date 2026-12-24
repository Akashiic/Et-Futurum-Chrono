package ganymedes01.etfuturum.world;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import java.util.ArrayList;
import java.util.List;

/**
 * The places of the desert villages of a world that already got their camel.
 */
public class DesertVillageData extends WorldSavedData {

	private static final String NAME = Reference.MOD_ID + "_desert_villages";
	private static final int DISTANCE = 96;

	private final List<ChunkCoordinates> villages = new ArrayList<>();

	/**
	 * The game creates it like this.
	 */
	public DesertVillageData(String name) {
		super(name);
	}

	public static DesertVillageData get(World world) {
		DesertVillageData data = (DesertVillageData) world.perWorldStorage.loadData(DesertVillageData.class, NAME);
		if (data == null) {
			data = new DesertVillageData(NAME);
			world.perWorldStorage.setData(NAME, data);
		}
		return data;
	}

	/**
	 * The center of a village moves when it changes, so places next to a known one count as well.
	 */
	public boolean hasCamel(ChunkCoordinates center) {
		for (ChunkCoordinates village : villages) {
			if (Math.abs(village.posX - center.posX) < DISTANCE && Math.abs(village.posZ - center.posZ) < DISTANCE) {
				return true;
			}
		}
		return false;
	}

	public void add(ChunkCoordinates center) {
		villages.add(new ChunkCoordinates(center));
		markDirty();
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		villages.clear();
		int[] places = nbt.getIntArray("places");
		for (int i = 0; i + 1 < places.length; i += 2) {
			villages.add(new ChunkCoordinates(places[i], 0, places[i + 1]));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		int[] places = new int[villages.size() * 2];
		for (int i = 0; i < villages.size(); i++) {
			places[i * 2] = villages.get(i).posX;
			places[i * 2 + 1] = villages.get(i).posZ;
		}
		nbt.setIntArray("places", places);
	}
}
