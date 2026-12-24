package ganymedes01.etfuturum.world.raid;

import ganymedes01.etfuturum.entities.EntityRaider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

/**
 * What an illager, a ravager or a witch remembers of its raid.
 */
public final class RaidMember implements IExtendedEntityProperties {

	private static final String NAME = "EtFuturumRaid";
	private static final int MAX_TIME_OUTSIDE = 1800;
	private static final int TIME_AWAY = 1200;

	private EntityCreature entity;
	private Raid raid;
	private int raidId;
	private int wave;
	private int timeOutside;
	private long canJoinAt;

	private RaidMember() {
	}

	public static void register(EntityCreature entity) {
		entity.registerExtendedProperties(NAME, new RaidMember());
	}

	public static boolean canBe(Entity entity) {
		return entity instanceof EntityRaider || entity.getClass() == EntityWitch.class;
	}

	/**
	 * @return null if it is nobody who can be in a raid
	 */
	public static RaidMember get(Entity entity) {
		return entity == null ? null : (RaidMember) entity.getExtendedProperties(NAME);
	}

	@Override
	public void init(Entity entity, World world) {
		this.entity = (EntityCreature) entity;
	}

	EntityCreature getEntity() {
		return entity;
	}

	/**
	 * @return null if it is in none
	 */
	public Raid getRaid() {
		return raid;
	}

	/**
	 * @return null if it is in none that still goes on
	 */
	public Raid getOngoingRaid() {
		return raid != null && raid.isActive() && raid.isOngoing() ? raid : null;
	}

	int getWave() {
		return wave;
	}

	void setRaid(Raid newRaid, int newWave) {
		raid = newRaid;
		raidId = newRaid == null ? 0 : newRaid.getId();
		wave = newWave;
		timeOutside = 0;
		if (entity instanceof EntityRaider raider) {
			raider.setRaiding(newRaid != null);
		}
	}

	/** For when it was loaded. */
	public void returnToRaid() {
		Raid saved = raidId == 0 ? null : Raids.get(entity.worldObj).byId(raidId);
		if (saved == null) {
			raidId = 0;
		} else {
			saved.add(this, wave, false);
		}
	}

	public void joinNearbyRaid() {
		if (raid != null || entity.worldObj.getTotalWorldTime() < canJoinAt || !entity.isEntityAlive()) {
			return;
		}
		Raid nearby = Raids.getRaidOf(entity);
		if (nearby != null && nearby.isOngoing()) {
			nearby.add(this, nearby.getSpawnedWaves(), true);
		}
	}

	public void onDeath(EntityPlayer killer) {
		if (raid != null) {
			raid.onDeath(this, killer);
		}
	}

	boolean isInVillage() {
		return Raids.isVillage(entity.worldObj, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posY), MathHelper.floor_double(entity.posZ));
	}

	/**
	 * @return If it can't find the way to the village
	 */
	boolean isLost(int ticks) {
		timeOutside = entity.getAttackTarget() != null || isInVillage() ? 0 : timeOutside + ticks;
		return timeOutside >= MAX_TIME_OUTSIDE;
	}

	void stayAway() {
		canJoinAt = entity.worldObj.getTotalWorldTime() + TIME_AWAY;
	}

	@Override
	public void saveNBTData(NBTTagCompound compound) {
		if (raidId != 0) {
			NBTTagCompound nbt = new NBTTagCompound();
			nbt.setInteger("Id", raidId);
			nbt.setInteger("Wave", wave);
			compound.setTag(NAME, nbt);
		}
	}

	@Override
	public void loadNBTData(NBTTagCompound compound) {
		NBTTagCompound nbt = compound.getCompoundTag(NAME);
		raidId = nbt.getInteger("Id");
		wave = nbt.getInteger("Wave");
	}
}
