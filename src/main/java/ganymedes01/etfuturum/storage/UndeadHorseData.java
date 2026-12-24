package ganymedes01.etfuturum.storage;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

/**
 * What the skeleton and zombie horses of newer versions know in addition to the ones of this version.
 */
public final class UndeadHorseData implements IExtendedEntityProperties {
	private static final String PROPERTIES_NAME = Reference.MOD_ID + ":undead_horse";

	private static final String TAG_TRAP = "SkeletonTrap";
	private static final String TAG_TRAP_TIME = "SkeletonTrapTime";
	private static final String TAG_DESPAWNS = "Despawns";

	private boolean trap;
	private int trapTime;
	private boolean despawns;

	private UndeadHorseData() {
	}

	/** Only while the horse is constructed. */
	public static void register(EntityHorse horse) {
		horse.registerExtendedProperties(PROPERTIES_NAME, new UndeadHorseData());
	}

	/** @return null if the horse was made before the mod could add it */
	public static UndeadHorseData get(EntityHorse horse) {
		return (UndeadHorseData) horse.getExtendedProperties(PROPERTIES_NAME);
	}

	public boolean isTrap() {
		return trap;
	}

	public void setTrap(boolean trap) {
		this.trap = trap;
		trapTime = 0;
	}

	/** @return For how many ticks it has been waiting, with this one */
	public int waitAsTrap() {
		return ++trapTime;
	}

	/** Horses that came by themselves vanish like monsters, until a player touches them. */
	public boolean despawns() {
		return despawns;
	}

	public void setDespawns(boolean despawns) {
		this.despawns = despawns;
	}

	@Override
	public void saveNBTData(NBTTagCompound compound) {
		if (!trap && !despawns) {
			return;
		}
		NBTTagCompound tag = new NBTTagCompound();
		tag.setBoolean(TAG_TRAP, trap);
		tag.setInteger(TAG_TRAP_TIME, trapTime);
		tag.setBoolean(TAG_DESPAWNS, despawns);
		compound.setTag(PROPERTIES_NAME, tag);
	}

	@Override
	public void loadNBTData(NBTTagCompound compound) {
		NBTTagCompound tag = compound.getCompoundTag(PROPERTIES_NAME);
		trap = tag.getBoolean(TAG_TRAP);
		trapTime = tag.getInteger(TAG_TRAP_TIME);
		despawns = tag.getBoolean(TAG_DESPAWNS);
	}

	@Override
	public void init(Entity entity, World world) {
		// NO-OP
	}
}
