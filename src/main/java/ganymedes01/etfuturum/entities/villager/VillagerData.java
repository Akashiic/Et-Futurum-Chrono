package ganymedes01.etfuturum.entities.villager;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.network.VillagerLookMessage;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.IExtendedEntityProperties;
import net.minecraftforge.common.util.Constants;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * The job of a villager, what it learned and what it thinks of players. Villagers with a profession from another mod don't use it.
 */
public final class VillagerData implements IExtendedEntityProperties {

	public static final int MAX_LEVEL = 5;

	private static final String PROPERTIES_NAME = Reference.MOD_ID + ":villager";
	private static final String TAG = "EtFuturumVillager";
	private static final int[] LEVEL_EXPERIENCE = {0, 10, 70, 150, 250};
	/** For the trades of other mods, which have none of their own. */
	private static final int[] TRADE_EXPERIENCE = {1, 5, 10, 15, 30};
	private static final int DAY = 24000;
	private static final int CHECK_INTERVAL = 20;
	private static final int WORK_INTERVAL = 300;
	private static final int WORK_START = 2000;
	private static final int WORK_END = 9000;
	private static final double WORK_DISTANCE = 1.73D;
	private static final int RESTOCKS_PER_DAY = 2;
	private static final int RESTOCK_INTERVAL = 2400;
	private static final int GOSSIP_INTERVAL = 1200;
	private static final int GOSSIP_COUNT = 10;
	private static final double GOSSIP_DISTANCE = 3;
	private static final int RUMOR_OF_TRADE = 2;
	private static final int REGENERATION_TICKS = 200;
	private static final int UNHAPPY_TICKS = 40;

	private EntityVillager villager;
	private VillagerJob job;
	private int level = 1;
	private int experience;
	private String biome;
	/** Whether it ever had a place to work, without which it neither loses its first job nor needs a place for it. */
	private boolean hadWorkSite;
	private ChunkCoordinates workSite;
	private final Gossips gossips = new Gossips();
	private int restocks;
	private long lastRestock;
	private long lastRestockDay = -1;
	private long lastWork;
	private long lastGossip;
	private long lastDecay;
	private int unhappyUntil;

	private VillagerData() {
	}

	/** Only while the villager is constructed. */
	public static void register(EntityVillager villager) {
		villager.registerExtendedProperties(PROPERTIES_NAME, new VillagerData());
	}

	/**
	 * @return null if the entity has no job, also if its profession is from another mod or the jobs are turned off
	 */
	public static VillagerData get(Entity entity) {
		VillagerData data = entity instanceof EntityVillager ? (VillagerData) entity.getExtendedProperties(PROPERTIES_NAME) : null;
		return data == null || !ConfigMechanics.enableVillagerJobs || data.isFromOtherMod() ? null : data;
	}

	private boolean isFromOtherMod() {
		int profession = villager.getProfession();
		return profession < 0 || profession >= VillagerJob.PROFESSIONS;
	}

	@Override
	public void init(Entity entity, World world) {
		villager = (EntityVillager) entity;
	}

	/* What it looks like */

	/**
	 * @return Never null. Villagers from before there were jobs get one that fits their profession.
	 */
	public VillagerJob getJob() {
		if (villager.worldObj.isRemote) {
			return job == null ? VillagerJob.NONE : job;
		}
		if (job == null || job.isEmployed() && job.getProfession() != villager.getProfession()) {
			job = VillagerJob.choose(villager.getProfession(), villager.getRNG());
			MerchantRecipeList offers = getOffers();
			if (offers != null && !offers.isEmpty()) {
				level = Math.min((offers.size() + 1) / 2, MAX_LEVEL);
				experience = Math.max(experience, LEVEL_EXPERIENCE[level - 1] + 1);
			}
			sendLook(false);
		}
		return job;
	}

	/**
	 * @return false on the client if the server didn't tell
	 */
	public boolean hasLook() {
		return job != null;
	}

	/**
	 * It forgets its trades and starts from the beginning.
	 */
	public void setJob(VillagerJob newJob) {
		job = newJob;
		level = 1;
		experience = 0;
		if (newJob.isEmployed()) {
			villager.setProfession(newJob.getProfession());
		}
		((VillagerAccess) villager).etfuturum$setOffers(null);
		sendLook(false);
	}

	public int getLevel() {
		return level;
	}

	public int getExperience() {
		return experience;
	}

	/**
	 * @return The experience at which a level starts
	 */
	public static int getLevelExperience(int level) {
		return LEVEL_EXPERIENCE[Math.max(Math.min(level, MAX_LEVEL), 1) - 1];
	}

	public String getBiome() {
		if (biome == null) {
			biome = VillagerBiome.get(villager);
		}
		return biome == null ? VillagerBiome.DEFAULT : biome;
	}

	/**
	 * A child looks like where it was born, or like one of its parents.
	 */
	public static void inheritBiome(EntityVillager child, EntityVillager parent, EntityVillager partner) {
		VillagerData data = get(child);
		VillagerData from = child.getRNG().nextBoolean() ? null : get(child.getRNG().nextBoolean() ? parent : partner);
		if (data != null) {
			data.biome = from == null ? null : from.getBiome();
		}
	}

	/**
	 * On the client, as told by the server.
	 */
	public void setLook(VillagerJob newJob, int newLevel, String newBiome, boolean isUnhappy) {
		job = newJob;
		level = newLevel;
		biome = newBiome;
		if (isUnhappy) {
			unhappyUntil = villager.ticksExisted + UNHAPPY_TICKS;
		}
	}

	/**
	 * @return If it shakes its head, on the client
	 */
	public boolean isUnhappy() {
		return villager.ticksExisted < unhappyUntil;
	}

	public VillagerLookMessage createLookMessage(boolean isUnhappy) {
		return new VillagerLookMessage(villager.getEntityId(), getJob(), level, getBiome(), isUnhappy);
	}

	private void sendLook(boolean isUnhappy) {
		if (villager.worldObj instanceof WorldServer world && villager.addedToChunk) {
			world.getEntityTracker().func_151247_a/*sendToTrackers*/(villager, EtFuturum.networkWrapper.getPacketFrom(new VillagerLookMessage(villager.getEntityId(), job, level, getBiome(), isUnhappy)));
		}
	}

	/**
	 * It has nothing to trade.
	 */
	public void refuse() {
		getJob();
		villager.playSound("mob.villager.no", 1, villager.isChild() ? 1.5F : 1);
		sendLook(true);
	}

	/* Trades */

	private MerchantRecipeList getOffers() {
		return ((VillagerAccess) villager).etfuturum$getOffers();
	}

	/**
	 * Replaces how this version chooses new trades.
	 */
	@SuppressWarnings("unchecked")
	public void addOffers() {
		VillagerJob current = getJob();
		MerchantRecipeList offers = getOffers();
		if (offers == null) {
			offers = new MerchantRecipeList();
			((VillagerAccess) villager).etfuturum$setOffers(offers);
		}
		if (!current.isEmployed()) {
			return;
		}
		offers.addAll(VillagerTrades.create(current, level, getBiome(), villager.getRNG()));

		//One of those that other mods have for the profession
		MerchantRecipeList others = new MerchantRecipeList();
		((VillagerAccess) villager).etfuturum$collectOtherOffers(others);
		Collections.shuffle(others, villager.getRNG());
		for (MerchantRecipe other : (List<MerchantRecipe>) others) {
			if (other.getItemToBuy() != null && other.getItemToSell() != null) {
				offers.add(other);
				break;
			}
		}
		adoptOffers(offers);
	}

	/**
	 * Lets the prices of trades from other mods and from before change like the others.
	 */
	@SuppressWarnings("unchecked")
	private void adoptOffers(MerchantRecipeList offers) {
		for (MerchantRecipe offer : (List<MerchantRecipe>) offers) {
			if (!((VillagerOffer) offer).etfuturum$isModern()) {
				((VillagerOffer) offer).etfuturum$init(TRADE_EXPERIENCE[level - 1], VillagerOffer.LOW_DISCOUNT, false);
			}
		}
	}

	/**
	 * @return false if there is nothing to trade
	 */
	public boolean prepareTrades(EntityPlayer customer) {
		getJob();
		MerchantRecipeList offers = villager.getRecipes(customer);
		if (offers == null || offers.isEmpty()) {
			return false;
		}
		adoptOffers(offers);
		updatePrices(customer);
		return true;
	}

	@SuppressWarnings("unchecked")
	private void updatePrices(EntityPlayer customer) {
		PotionEffect hero = customer == null || ModPotions.heroOfTheVillage == null ? null : customer.getActivePotionEffect(ModPotions.heroOfTheVillage);
		double heroDiscount = hero == null ? 0 : 0.3D + 0.0625D * hero.getAmplifier();
		int reputation = customer == null ? 0 : gossips.getReputation(customer.getUniqueID());
		MerchantRecipeList offers = getOffers();
		if (offers != null) {
			for (VillagerOffer offer : (List<VillagerOffer>) offers) {
				offer.etfuturum$updatePrice(reputation, heroDiscount);
			}
		}
	}

	/**
	 * Everybody has other prices.
	 */
	public void endTrades() {
		updatePrices(null);
	}

	public void onTrade(MerchantRecipe trade, EntityPlayer customer) {
		int reward = 3 + villager.getRNG().nextInt(4);
		experience += ((VillagerOffer) trade).etfuturum$getExperience();
		if (level < MAX_LEVEL && experience >= LEVEL_EXPERIENCE[level]) {
			level++;
			addOffers();
			villager.addPotionEffect(new PotionEffect(Potion.regeneration.id, REGENERATION_TICKS, 0));
			reward += 5;
			sendLook(false);
		}
		World world = villager.worldObj;
		world.spawnEntityInWorld(new EntityXPOrb(world, villager.posX, villager.posY + 0.5D, villager.posZ, reward));
		if (customer != null) {
			gossips.add(customer.getUniqueID(), Gossips.Type.TRADING, RUMOR_OF_TRADE);
			world.setEntityState(villager, (byte) 14);
			updatePrices(customer);
		}
	}

	private boolean needsRestock() {
		MerchantRecipeList offers = getOffers();
		if (offers != null) {
			for (Object offer : offers) {
				if (((VillagerOffer) offer).etfuturum$getUses() > 0) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * @param restocksPerDay Two at a place to work, and one for those that never had one
	 */
	private void restock(int restocksPerDay) {
		long time = villager.worldObj.getTotalWorldTime();
		long day = villager.worldObj.getWorldTime() / DAY;
		if (time > lastRestock + DAY / 2 || lastRestockDay >= 0 && day > lastRestockDay) {
			//Demand goes down for the restocks it had no need for
			if (restocks < RESTOCKS_PER_DAY) {
				resetUses();
				for (int i = restocks; i < RESTOCKS_PER_DAY; i++) {
					updateDemand();
				}
				resendOffers();
			}
			restocks = 0;
			lastRestock = time;
		}
		lastRestockDay = day;
		if ((restocks == 0 || restocks < restocksPerDay && time > lastRestock + RESTOCK_INTERVAL) && needsRestock()) {
			updateDemand();
			resetUses();
			resendOffers();
			lastRestock = time;
			restocks++;
		}
	}

	private void resendOffers() {
		updatePrices(villager.getCustomer());
		if (villager.getCustomer() instanceof EntityPlayerMP player) {
			ContainerModernMerchant.sendOffers(player);
		}
	}

	private void updateDemand() {
		MerchantRecipeList offers = getOffers();
		if (offers != null) {
			adoptOffers(offers);
			for (Object offer : offers) {
				((VillagerOffer) offer).etfuturum$updateDemand();
			}
		}
	}

	private void resetUses() {
		MerchantRecipeList offers = getOffers();
		if (offers != null) {
			for (Object offer : offers) {
				((VillagerOffer) offer).etfuturum$resetUses();
			}
		}
	}

	/* Work */

	public ChunkCoordinates getWorkSite() {
		return workSite;
	}

	public boolean needsWorkSite() {
		return workSite == null && !villager.isChild() && getJob() != VillagerJob.NITWIT;
	}

	/**
	 * Once it traded, a villager keeps its job.
	 */
	public boolean canWorkAs(VillagerJob other) {
		VillagerJob current = getJob();
		return current == VillagerJob.NONE || current == other || current.isEmployed() && experience == 0 && level == 1;
	}

	/**
	 * It arrived at a place that is reserved for it.
	 */
	public void startWork(ChunkCoordinates site, VillagerJob siteJob) {
		workSite = site;
		hadWorkSite = true;
		villager.worldObj.setEntityState(villager, (byte) 14);
		if (getJob() != siteJob) {
			setJob(siteJob);
		}
	}

	private void checkWorkSite() {
		World world = villager.worldObj;
		VillagePlaces places = VillagePlaces.get(world);
		if (workSite != null && (!places.claim(VillagePlaces.Kind.WORK, workSite, villager) || world.blockExists(workSite.posX, workSite.posY, workSite.posZ)
				&& VillagerJob.byBlock(world.getBlock(workSite.posX, workSite.posY, workSite.posZ)) != getJob())) {
			leaveWorkSite();
		}
		if (workSite == null && hadWorkSite && getJob().isEmployed() && experience == 0 && level == 1 && !villager.isTrading()) {
			setJob(VillagerJob.NONE);
		}
	}

	public void leaveWorkSite() {
		if (workSite != null) {
			VillagePlaces.get(villager.worldObj).release(workSite, villager);
			workSite = null;
		}
	}

	public boolean isWorkTime() {
		long time = villager.worldObj.getWorldTime() % DAY;
		return time >= WORK_START && time < WORK_END;
	}

	private boolean isAtWork() {
		return workSite != null && villager.getDistanceSq(workSite.posX + 0.5D, workSite.posY + 0.5D, workSite.posZ + 0.5D) < WORK_DISTANCE * WORK_DISTANCE;
	}

	/**
	 * It is at its place to work and uses it.
	 */
	public void work() {
		villager.playSound(Reference.MCAssetVer + ":entity.villager.work_" + getJob().getName(), 1, villager.isChild() ? 1.5F : 1);
		restock(RESTOCKS_PER_DAY);
	}

	private void checkWork() {
		long time = villager.worldObj.getTotalWorldTime();
		if (isWorkTime() && Math.abs(time - lastWork) >= WORK_INTERVAL) {
			if (!ConfigMechanics.enableVillagerRoutine && isAtWork()) {
				lastWork = time;
				if (villager.getRNG().nextBoolean()) {
					villager.getLookHelper().setLookPosition(workSite.posX + 0.5D, workSite.posY + 0.5D, workSite.posZ + 0.5D, 30, 30);
					work();
				}
			} else if (!hadWorkSite) {
				//Villages of this version have no places to work at
				lastWork = time;
				restock(1);
			}
		}
	}

	/* What it thinks of players */

	public void addGossip(UUID player, Gossips.Type type, int amount) {
		gossips.add(player, type, amount);
	}

	public int getReputation(EntityPlayer player) {
		return gossips.getReputation(player.getUniqueID());
	}

	/**
	 * Both hear some of what the other one knows.
	 */
	public void exchangeGossips(VillagerData other) {
		gossips.hear(other.gossips, villager.getRNG(), GOSSIP_COUNT);
		other.gossips.hear(gossips, villager.getRNG(), GOSSIP_COUNT);
	}

	private void forget() {
		long time = villager.worldObj.getTotalWorldTime();
		if (lastDecay == 0 || time < lastDecay) {
			lastDecay = time;
		} else if (time >= lastDecay + DAY) {
			gossips.decay();
			lastDecay = time;
		}
	}

	private void talk() {
		long time = villager.worldObj.getTotalWorldTime();
		if (Math.abs(time - lastGossip) < GOSSIP_INTERVAL || villager.getRNG().nextInt(5) != 0) {
			return;
		}
		for (Object other : villager.worldObj.getEntitiesWithinAABB(EntityVillager.class, villager.boundingBox.expand(GOSSIP_DISTANCE, 1, GOSSIP_DISTANCE))) {
			VillagerData data = other == villager ? null : get((Entity) other);
			if (data != null && Math.abs(time - data.lastGossip) >= GOSSIP_INTERVAL) {
				lastGossip = time;
				data.lastGossip = time;
				exchangeGossips(data);
				return;
			}
		}
	}

	/**
	 * Every tick on the server.
	 */
	public void update() {
		if ((villager.ticksExisted + villager.getEntityId()) % CHECK_INTERVAL != 0) {
			return;
		}
		checkWorkSite();
		if (!villager.isChild()) {
			checkWork();
		}
		forget();
		if (!ConfigMechanics.enableVillagerRoutine) {
			talk();
		}
	}

	/* Saving */

	@Override
	public void saveNBTData(NBTTagCompound compound) {
		if (isFromOtherMod() || job == null) {
			return;
		}
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setString("Job", job.getName());
		nbt.setInteger("Level", level);
		nbt.setInteger("Xp", experience);
		if (biome != null) {
			nbt.setString("Biome", biome);
		}
		nbt.setBoolean("HadWorkSite", hadWorkSite);
		if (workSite != null) {
			nbt.setIntArray("WorkSite", new int[]{workSite.posX, workSite.posY, workSite.posZ});
		}
		nbt.setTag("Gossips", gossips.writeToNBT());
		nbt.setInteger("RestocksToday", restocks);
		nbt.setLong("LastRestock", lastRestock);
		nbt.setLong("LastRestockDay", lastRestockDay);
		nbt.setLong("LastGossipDecay", lastDecay);
		compound.setTag(TAG, nbt);
	}

	@Override
	public void loadNBTData(NBTTagCompound compound) {
		if (!compound.hasKey(TAG, Constants.NBT.TAG_COMPOUND)) {
			return;
		}
		NBTTagCompound nbt = compound.getCompoundTag(TAG);
		job = VillagerJob.byName(nbt.getString("Job"));
		level = Math.max(Math.min(nbt.getInteger("Level"), MAX_LEVEL), 1);
		experience = nbt.getInteger("Xp");
		biome = nbt.hasKey("Biome") ? nbt.getString("Biome") : null;
		hadWorkSite = nbt.getBoolean("HadWorkSite");
		int[] site = nbt.getIntArray("WorkSite");
		workSite = site.length == 3 ? new ChunkCoordinates(site[0], site[1], site[2]) : null;
		gossips.readFromNBT(nbt, "Gossips");
		restocks = nbt.getInteger("RestocksToday");
		lastRestock = nbt.getLong("LastRestock");
		lastRestockDay = nbt.hasKey("LastRestockDay") ? nbt.getLong("LastRestockDay") : -1;
		lastDecay = nbt.getLong("LastGossipDecay");
	}

	/**
	 * Zombie villagers keep this, but not the place to work at.
	 */
	public void copyTo(NBTTagCompound nbt) {
		getJob();
		saveNBTData(nbt);
		nbt.getCompoundTag(TAG).removeTag("WorkSite");
	}

	public static void copy(NBTTagCompound from, NBTTagCompound to) {
		if (from.hasKey(TAG, Constants.NBT.TAG_COMPOUND)) {
			to.setTag(TAG, from.getCompoundTag(TAG).copy());
		}
	}

	/**
	 * For those that never were a villager.
	 */
	public static void create(NBTTagCompound to, VillagerJob job) {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setString("Job", job.getName());
		nbt.setInteger("Level", 1);
		to.setTag(TAG, nbt);
	}

	/**
	 * @return null if it isn't known
	 */
	public static String getBiome(NBTTagCompound nbt) {
		NBTTagCompound data = nbt.getCompoundTag(TAG);
		return data.hasKey("Biome") ? data.getString("Biome") : null;
	}

	/**
	 * @return null if it isn't known
	 */
	public static VillagerJob getJob(NBTTagCompound nbt) {
		return VillagerJob.byName(nbt.getCompoundTag(TAG).getString("Job"));
	}

	public static int getLevel(NBTTagCompound nbt) {
		return Math.max(nbt.getCompoundTag(TAG).getInteger("Level"), 1);
	}
}
