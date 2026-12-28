package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.villager.Gossips;
import ganymedes01.etfuturum.entities.villager.VillagerBiome;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import ganymedes01.etfuturum.entities.villager.VillagerJob;
import ganymedes01.etfuturum.network.VillagerLookMessage;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import java.util.UUID;

public class EntityZombieVillager extends EntityZombie {

	/** The professions of the game and one without a profession. */
	private static final int TYPES = 6;

	/** What the villager sold, empty if nobody asked for it. */
	private final NBTTagCompound trades = new NBTTagCompound();

	/* Told by the server */
	private VillagerJob job;
	private int level = 1;
	private String biome;

	/** Who fed it the golden apple. */
	private UUID curer;

	public EntityZombieVillager(World world) {
		super(world);
	}

	public int getType() {
		return getDataWatcher().getWatchableObjectInt(15);
	}

	public void setType(int type) {
		getDataWatcher().updateObject(15, type);
	}

	/**
	 * @return null if jobs are turned off or the server didn't tell yet
	 */
	public VillagerJob getJob() {
		if (worldObj.isRemote || !ConfigMechanics.enableVillagerJobs) {
			return job;
		}
		if (VillagerData.getJob(trades) == null) {
			VillagerData.create(trades, getType() < VillagerJob.PROFESSIONS ? VillagerJob.choose(getType(), rand) : VillagerJob.NITWIT);
		}
		return VillagerData.getJob(trades);
	}

	public int getLevel() {
		return level;
	}

	/**
	 * @return null if the server didn't tell
	 */
	public String getBiome() {
		return biome;
	}

	/**
	 * On the client, as told by the server.
	 */
	public void setLook(VillagerJob newJob, int newLevel, String newBiome) {
		job = newJob;
		level = newLevel;
		biome = newBiome;
	}

	public VillagerLookMessage createLookMessage() {
		String from = VillagerData.getBiome(trades);
		if (from == null) {
			from = VillagerBiome.get(this);
		}
		return new VillagerLookMessage(getEntityId(), getJob(), VillagerData.getLevel(trades), from == null ? VillagerBiome.DEFAULT : from, false);
	}

	private void chooseRandomType() {
		if (ConfigMechanics.enableVillagerJobs) {
			VillagerJob random = VillagerJob.byId(rand.nextInt(VillagerJob.values().length));
			setType(random.isEmployed() ? random.getProfession() : TYPES - 1);
			VillagerData.create(trades, random);
		} else {
			setType(rand.nextInt(TYPES));
		}
	}

	@Override
	public boolean interact(EntityPlayer player) {
		boolean wasConverting = isConverting();
		boolean result = super.interact(player);
		if (!worldObj.isRemote && !wasConverting && isConverting()) {
			curer = player.getUniqueID();
		}
		return result;
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		getDataWatcher().addObject(15, 0);
	}

	@Override
	public boolean isVillager() {
		return true;
	}

	/**
	 * A zombie of the game that became a villager, with everything it has.
	 */
	public static void replace(EntityZombie zombie) {
		EntityZombieVillager villager = new EntityZombieVillager(zombie.worldObj);
		villager.copyDataFrom(zombie, true);
		villager.rotationYawHead = zombie.rotationYawHead;
		villager.renderYawOffset = zombie.renderYawOffset;
		Entity mount = zombie.ridingEntity;
		if (mount != null) {
			zombie.mountEntity(null);
			villager.setLocationAndAngles(mount.posX, mount.posY, mount.posZ, zombie.rotationYaw, zombie.rotationPitch);
		}
		zombie.setDead();
		if (zombie.worldObj.spawnEntityInWorld(villager) && mount != null) {
			villager.mountEntity(mount);
		}
	}

	/**
	 * Takes over what makes this villager different from others, so it can get it back.
	 */
	public void copyFromVillager(EntityVillager villager) {
		setType(villager.getProfession());
		setChild(villager.isChild());
		if (villager.hasCustomNameTag()) {
			setCustomNameTag(villager.getCustomNameTag());
			setAlwaysRenderNameTag(villager.getAlwaysRenderNameTag());
		}
		NBTTagCompound nbt = new NBTTagCompound();
		villager.writeEntityToNBT(nbt);
		copyTrades(nbt, trades);
		VillagerData data = VillagerData.get(villager);
		if (data != null) {
			data.copyTo(trades);
		}
	}

	private static void copyTrades(NBTTagCompound from, NBTTagCompound to) {
		if (from.hasKey("Offers", Constants.NBT.TAG_COMPOUND)) {
			to.setTag("Offers", from.getCompoundTag("Offers").copy());
			to.setInteger("Riches", from.getInteger("Riches"));
		}
		VillagerData.copy(from, to);
	}

	/**
	 * Once a player has seen the trades, the villager must not vanish.
	 */
	@Override
	protected boolean canDespawn() {
		return super.canDespawn() && !trades.hasKey("Offers");
	}

	@Override
	protected void convertToVillager() {
		EntityVillager villager = new EntityVillager(worldObj);
		villager.copyLocationAndAnglesFrom(this);
		villager.onSpawnWithEgg(null);
		villager.setLookingForHome();
		getJob();
		villager.setProfession(getType());
		VillagerData data = VillagerData.get(villager);
		if (data != null) {
			data.loadNBTData(trades);
			if (curer != null) {
				data.addGossip(curer, Gossips.Type.MAJOR_POSITIVE, 20);
				data.addGossip(curer, Gossips.Type.MINOR_POSITIVE, 25);
			}
		}
		EntityPlayer healer = curer == null ? null : worldObj.func_152378_a(curer);
		if (healer != null) {
			OverworldAdvancement.CURE_ZOMBIE_VILLAGER.award(healer);
		}
		if (trades.hasKey("Offers")) {
			NBTTagCompound nbt = new NBTTagCompound();
			villager.writeEntityToNBT(nbt);
			copyTrades(trades, nbt);
			villager.readEntityFromNBT(nbt);
		}
		if (hasCustomNameTag()) {
			villager.setCustomNameTag(getCustomNameTag());
			villager.setAlwaysRenderNameTag(getAlwaysRenderNameTag());
		}
		if (isChild()) {
			villager.setGrowingAge(-24000);
		}

		// What it picked up from the ground
		for (int slot = 0; slot < equipmentDropChances.length; slot++) {
			ItemStack stack = getEquipmentInSlot(slot);
			if (stack != null && equipmentDropChances[slot] > 1) {
				entityDropItem(stack, 0);
				setCurrentItemOrArmor(slot, null);
			}
		}

		worldObj.removeEntity(this);
		worldObj.spawnEntityInWorld(villager);
		villager.addPotionEffect(new PotionEffect(Potion.confusion.id, 200, 0));
		worldObj.playAuxSFXAtEntity(null, 1017, (int) posX, (int) posY, (int) posZ, 0);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("VillagerType", getType());
		copyTrades(trades, nbt);
		if (curer != null) {
			nbt.setString("ConversionPlayer", curer.toString());
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (nbt.hasKey("VillagerType")) {
			setType(nbt.getInteger("VillagerType"));
		} else {
			// Zombies of the game don't know what kind of villager they were
			chooseRandomType();
		}
		copyTrades(nbt, trades);
		if (nbt.hasKey("ConversionPlayer")) {
			try {
				curer = UUID.fromString(nbt.getString("ConversionPlayer"));
			} catch (IllegalArgumentException e) {
				curer = null;
			}
		}
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		chooseRandomType();
		return super.onSpawnWithEgg(data);
	}

	@Override
	protected String getLivingSound() {
		return Reference.MCAssetVer + ":entity.zombie_villager.ambient";
	}

	@Override
	protected String getHurtSound() {
		return Reference.MCAssetVer + ":entity.zombie_villager.hurt";
	}

	@Override
	protected String getDeathSound() {
		return Reference.MCAssetVer + ":entity.zombie_villager.death";
	}

	/**
	 * Babies have a higher voice than the other ones.
	 */
	@Override
	protected float getSoundPitch() {
		return (rand.nextFloat() - rand.nextFloat()) * 0.2F + (isChild() ? 2 : 1);
	}

	/**
	 * MCP name: {@code playStepSound}
	 */
	@Override
	protected void func_145780_a(int x, int y, int z, Block blockIn) {
		this.playSound(Reference.MCAssetVer + ":entity.zombie_villager.step", 0.15F, 1.0F);
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModEntityList.getEggFromEntity(this);
	}
}