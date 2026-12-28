package ganymedes01.etfuturum.tileentities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.blocks.BlockTrialSpawner;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.core.utils.LineOfSight;
import ganymedes01.etfuturum.core.utils.helpers.EntityIds;
import ganymedes01.etfuturum.core.utils.helpers.LootCategory;
import ganymedes01.etfuturum.entities.EntityOminousItemSpawner;
import ganymedes01.etfuturum.entities.TrialEquipment;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import ganymedes01.etfuturum.world.StructureLoot;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * Spawns a number of mobs that depends on the number of players, and gives each of them a reward after all are dead. Then it has to cool down.
 * Players with bad omen make it ominous. The tags have the names of newer versions, except for the entities: {@code SpawnData} is the tag of the
 * entity with its {@code id}, and {@code spawn_potentials} is a list of tags with a {@code weight} and the {@code entity}.
 */
public class TileEntityTrialSpawner extends TileEntitySynced {

	private static final int DETECTION_INTERVAL = 20;
	private static final int DETECTION_DELAY = 40;
	private static final int OPEN_DELAY = 40;
	private static final int EJECTION_INTERVAL = 30;
	private static final int TRACKING_RANGE = 47;
	private static final int TRACKING_INTERVAL = 5;
	private static final int TRIAL_OMEN_DURATION = 18000;
	private static final int EVENT_MOB_SPAWNER_FLAMES = 2004;
	private static final int PARTICLES = 20;
	private static final int DETECTION_PARTICLES = 30;
	private static final double PARTICLE_SPREAD = 0.02D;
	private static final float AMBIENT_SOUND_CHANCE = 0.02F;
	private static final int KEY_WEIGHT_OMINOUS = 3;
	private static final int REWARD_WEIGHT_OMINOUS = 10;

	private static final int ITEM_SPAWNER_INTERVAL = 160;
	/** Spawners in the same part of the world drop the same items. */
	private static final int LOOT_REGION_WIDTH = 30;
	private static final int LOOT_REGION_HEIGHT = 20;

	private static final int EVENT_SPAWN = 1;
	private static final int EVENT_DETECT = 2;
	private static final int EVENT_EJECT = 3;
	private static final int EVENT_OMINOUS = 4;

	private static final String ENTITY_ID = "id";

	private int spawnRange = 4;
	private float totalMobs = 6;
	private float simultaneousMobs = 2;
	private float totalMobsPerPlayer = 2;
	private float simultaneousMobsPerPlayer = 1;
	private int ticksBetweenSpawn = 40;
	private int cooldownLength = 36000;
	private int playerRange = 14;
	private NBTTagList spawnPotentials = new NBTTagList();

	private NBTTagCompound spawnData = new NBTTagCompound();
	private final Set<UUID> players = new LinkedHashSet<>();
	private final Set<UUID> mobs = new LinkedHashSet<>();
	private int spawnedMobs;
	private long nextSpawnTime;
	/** While it is active, this is when it can drop the next ominous item. */
	private long cooldownEnd;
	/** The loot for all players, or an empty string if it isn't chosen yet. */
	private String rewardLoot = "";

	/** What falls on players and mobs while it is ominous, each as often as it is likely. */
	private List<ItemStack> ominousItems;

	private Entity displayEntity;
	private double spin;
	private double lastSpin;

	private State getState() {
		return BlockTrialSpawner.getState(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
	}

	private boolean isOminous() {
		return BlockTrialSpawner.isOminous(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
	}

	private void setState(State state, boolean ominous) {
		BlockTrialSpawner.setState(worldObj, xCoord, yCoord, zCoord, state, ominous);
	}

	/**
	 * Makes it spawn something else and starts over.
	 *
	 * @param entity The name of the entity in {@link EntityList}
	 */
	public void setEntity(String entity) {
		spawnPotentials = new NBTTagList();
		spawnData = new NBTTagCompound();
		spawnData.setString(ENTITY_ID, entity);
		mobs.clear();
		resetStatistics();
		setState(State.INACTIVE, isOminous());
		markForSync();
	}

	private void resetStatistics() {
		players.clear();
		spawnedMobs = 0;
		nextSpawnTime = 0;
		cooldownEnd = 0;
	}

	private boolean hasMob() {
		if (!spawnData.hasKey(ENTITY_ID)) {
			chooseNextMob();
		}
		return EntityList.stringToClassMapping.containsKey(spawnData.getString(ENTITY_ID));
	}

	private void chooseNextMob() {
		int weight = 0;
		for (int i = 0; i < spawnPotentials.tagCount(); i++) {
			weight += Math.max(1, spawnPotentials.getCompoundTagAt(i).getInteger("weight"));
		}
		if (weight == 0) {
			return;
		}
		int selected = worldObj.rand.nextInt(weight);
		for (int i = 0; i < spawnPotentials.tagCount(); i++) {
			NBTTagCompound entry = spawnPotentials.getCompoundTagAt(i);
			selected -= Math.max(1, entry.getInteger("weight"));
			if (selected < 0) {
				spawnData = (NBTTagCompound) entry.getCompoundTag("entity").copy();
				break;
			}
		}
		markForSync();
	}

	private boolean canSpawnMobs() {
		return worldObj.difficultySetting != EnumDifficulty.PEACEFUL && worldObj.getGameRules().getGameRuleBooleanValue("doMobSpawning");
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public void updateEntity() {
		if (worldObj.isRemote) {
			updateClient();
			return;
		}
		long time = worldObj.getTotalWorldTime();
		if (!mobs.isEmpty() && time % TRACKING_INTERVAL == 0 && removeLostMobs()) {
			nextSpawnTime = time + ticksBetweenSpawn;
		}
		State state = getState();
		State next = switch (state) {
			case INACTIVE -> hasMob() ? State.WAITING_FOR_PLAYERS : state;
			case WAITING_FOR_PLAYERS -> updateWaiting();
			case ACTIVE -> updateActive(time);
			case WAITING_FOR_REWARD -> updateWaitingForReward(time);
			case EJECTING_REWARD -> updateEjecting(time);
			case COOLDOWN -> updateCooldown(time);
		};
		if (next != state) {
			setState(next, isOminous());
			markForSync();
		}
	}

	private State updateWaiting() {
		if (!canSpawnMobs()) {
			resetStatistics();
			return State.WAITING_FOR_PLAYERS;
		}
		if (!hasMob()) {
			return State.INACTIVE;
		}
		detectPlayers();
		return players.isEmpty() ? State.WAITING_FOR_PLAYERS : State.ACTIVE;
	}

	private State updateActive(long time) {
		if (!canSpawnMobs()) {
			resetStatistics();
			return State.WAITING_FOR_PLAYERS;
		}
		if (!hasMob()) {
			return State.INACTIVE;
		}
		int additionalPlayers = Math.max(0, players.size() - 1);
		detectPlayers();
		if (isOminous() && ConfigEntities.enableBreezes && time >= cooldownEnd) {
			spawnOminousItem(time);
		}
		if (spawnedMobs >= MathHelper.floor_float(totalMobs + totalMobsPerPlayer * additionalPlayers)) {
			if (mobs.isEmpty()) {
				cooldownEnd = time + cooldownLength;
				spawnedMobs = 0;
				nextSpawnTime = 0;
				return State.WAITING_FOR_REWARD;
			}
		} else if (time >= nextSpawnTime && mobs.size() < MathHelper.floor_float(simultaneousMobs + simultaneousMobsPerPlayer * additionalPlayers)) {
			Entity mob = spawnMob();
			if (mob != null) {
				mobs.add(mob.getUniqueID());
				spawnedMobs++;
				nextSpawnTime = time + ticksBetweenSpawn;
				chooseNextMob();
				markForSync();
			}
		}
		return State.ACTIVE;
	}

	private State updateWaitingForReward(long time) {
		if (time < cooldownEnd - cooldownLength + OPEN_DELAY) {
			return State.WAITING_FOR_REWARD;
		}
		playSound("open_shutter");
		return State.EJECTING_REWARD;
	}

	private State updateEjecting(long time) {
		if ((time - cooldownEnd + cooldownLength) % EJECTION_INTERVAL != 0) {
			return State.EJECTING_REWARD;
		}
		if (players.isEmpty()) {
			playSound("close_shutter");
			rewardLoot = "";
			return State.COOLDOWN;
		}
		if (rewardLoot.isEmpty()) {
			rewardLoot = chooseReward();
		}
		List<ItemStack> items = LootCategory.roll(rewardLoot, worldObj.rand);
		if (!items.isEmpty()) {
			items.forEach(this::ejectItem);
			playSound("eject_item");
			sendEvent(EVENT_EJECT, 0);
		}
		Iterator<UUID> player = players.iterator();
		player.next();
		player.remove();
		markDirty();
		return State.EJECTING_REWARD;
	}

	private String chooseReward() {
		if (isOminous()) {
			return worldObj.rand.nextInt(REWARD_WEIGHT_OMINOUS) < KEY_WEIGHT_OMINOUS ? StructureLoot.OMINOUS_TRIAL_KEY : StructureLoot.OMINOUS_TRIAL_CONSUMABLES;
		}
		return worldObj.rand.nextBoolean() ? StructureLoot.TRIAL_KEY : StructureLoot.TRIAL_CONSUMABLES;
	}

	private State updateCooldown(long time) {
		detectPlayers();
		if (!players.isEmpty()) { //It became ominous
			spawnedMobs = 0;
			nextSpawnTime = 0;
			return State.ACTIVE;
		}
		if (time >= cooldownEnd) {
			setState(State.COOLDOWN, false);
			resetStatistics();
			return State.WAITING_FOR_PLAYERS;
		}
		return State.COOLDOWN;
	}

	/**
	 * @return If there are mobs that are dead or too far away now
	 */
	private boolean removeLostMobs() {
		Set<UUID> found = new LinkedHashSet<>();
		for (Entity entity : getMobsInRange()) {
			found.add(entity.getUniqueID());
		}
		return mobs.retainAll(found);
	}

	private List<Entity> getMobsInRange() {
		List<Entity> result = new ArrayList<>();
		AxisAlignedBB range = AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 1, zCoord + 1).expand(TRACKING_RANGE, TRACKING_RANGE, TRACKING_RANGE);
		for (Object entity : worldObj.getEntitiesWithinAABB(EntityLiving.class, range)) {
			EntityLiving mob = (EntityLiving) entity;
			if (mob.isEntityAlive() && mobs.contains(mob.getUniqueID()) && mob.getDistanceSq(xCoord, yCoord, zCoord) <= TRACKING_RANGE * TRACKING_RANGE) {
				result.add(mob);
			}
		}
		return result;
	}

	private void detectPlayers() {
		boolean ominous = isOminous();
		boolean cooldown = getState() == State.COOLDOWN;
		if ((worldObj.getTotalWorldTime() + xCoord + zCoord) % DETECTION_INTERVAL != 0 || cooldown && ominous) {
			return;
		}
		List<EntityPlayer> visible = findPlayers(true);
		boolean becameOminous = false;
		if (!ominous && ModPotions.badOmen != null) {
			EntityPlayer omen = findPlayerWithOmen(visible);
			if (omen != null) {
				becomeOminous(omen);
				becameOminous = true;
			}
		}
		if (cooldown && !becameOminous) {
			return;
		}
		boolean added = false;
		for (EntityPlayer player : players.isEmpty() ? visible : findPlayers(false)) {
			added |= players.add(player.getUniqueID());
			OverworldAdvancement.MINECRAFT_TRIALS_EDITION.award(player);
		}
		if (added) {
			nextSpawnTime = Math.max(worldObj.getTotalWorldTime() + DETECTION_DELAY, nextSpawnTime);
			if (!becameOminous) {
				playSound("detect_player");
				sendEvent(EVENT_DETECT, players.size());
			}
			markForSync();
		}
	}

	private List<EntityPlayer> findPlayers(boolean visible) {
		List<EntityPlayer> result = new ArrayList<>();
		for (Object entity : worldObj.playerEntities) {
			EntityPlayer player = (EntityPlayer) entity;
			if (!player.isDead && !player.capabilities.isCreativeMode && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= playerRange * playerRange
					&& (!visible || isVisibleFrom(player.posX, player.posY + player.getEyeHeight(), player.posZ))) {
				result.add(player);
			}
		}
		return result;
	}

	private boolean isVisibleFrom(double x, double y, double z) {
		MovingObjectPosition hit = LineOfSight.findObstacle(worldObj, Vec3.createVectorHelper(x, y, z), Vec3.createVectorHelper(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D));
		return hit == null || hit.blockX == xCoord && hit.blockY == yCoord && hit.blockZ == zCoord;
	}

	private static EntityPlayer findPlayerWithOmen(List<EntityPlayer> players) {
		EntityPlayer badOmen = null;
		for (EntityPlayer player : players) {
			if (player.isPotionActive(ModPotions.trialOmen)) {
				return player;
			}
			if (player.isPotionActive(ModPotions.badOmen)) {
				badOmen = player;
			}
		}
		return badOmen;
	}

	/**
	 * The mobs that are there disappear and the trial starts over with stronger ones.
	 */
	private void becomeOminous(EntityPlayer player) {
		PotionEffect badOmen = player.getActivePotionEffect(ModPotions.badOmen);
		if (badOmen != null && !player.isPotionActive(ModPotions.trialOmen)) {
			player.removePotionEffect(ModPotions.badOmen.id);
			player.addPotionEffect(new PotionEffect(ModPotions.trialOmen.id, TRIAL_OMEN_DURATION * (badOmen.getAmplifier() + 1), 0, true)); //Ambient, because it lasts long and the particles are in the way
		}
		setState(getState(), true);
		playSound("ominous_activate");
		sendEvent(EVENT_OMINOUS, 0);
		for (Entity mob : getMobsInRange()) {
			worldObj.playAuxSFX(EVENT_MOB_SPAWNER_FLAMES, MathHelper.floor_double(mob.posX), MathHelper.floor_double(mob.posY), MathHelper.floor_double(mob.posZ), 0);
			mob.setDead();
		}
		mobs.clear();
		spawnedMobs = 0;
		nextSpawnTime = worldObj.getTotalWorldTime() + ticksBetweenSpawn;
		cooldownEnd = worldObj.getTotalWorldTime() + ITEM_SPAWNER_INTERVAL;
	}

	private void spawnOminousItem(long time) {
		if (ominousItems == null) {
			ominousItems = chooseOminousItems();
		}
		Random random = worldObj.rand;
		List<EntityPlayer> nearbyPlayers = findPlayers(false);
		nearbyPlayers.removeIf(player -> !players.contains(player.getUniqueID()));
		if (ominousItems.isEmpty() || nearbyPlayers.isEmpty()) {
			return;
		}
		List<? extends Entity> targets = nearbyPlayers;
		if (random.nextBoolean()) {
			targets = getMobsInRange();
			targets.removeIf(mob -> mob.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) > playerRange * playerRange);
		}
		if (targets.isEmpty()) {
			return;
		}
		Entity target = targets.get(random.nextInt(targets.size()));
		double feet = target.boundingBox.minY;
		double top = feet + target.height + 2 + random.nextInt(4);
		MovingObjectPosition hit = LineOfSight.findObstacle(worldObj, Vec3.createVectorHelper(target.posX, feet, target.posZ), Vec3.createVectorHelper(target.posX, top, target.posZ));
		int x = MathHelper.floor_double(target.posX);
		int y = (hit == null ? MathHelper.floor_double(top) : hit.blockY) - 1;
		int z = MathHelper.floor_double(target.posZ);
		if (worldObj.getBlock(x, y, z).getCollisionBoundingBoxFromPool(worldObj, x, y, z) != null) {
			return;
		}
		ItemStack item = ominousItems.get(random.nextInt(ominousItems.size())).copy();
		item.stackSize = 1;
		worldObj.spawnEntityInWorld(new EntityOminousItemSpawner(worldObj, x + 0.5D, y + 0.5D, z + 0.5D, item));
		worldObj.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.trial_spawner.spawn_item_begin", 1, (random.nextFloat() - random.nextFloat()) * 0.2F + 1);
		cooldownEnd = time + ITEM_SPAWNER_INTERVAL;
		markDirty();
	}

	private List<ItemStack> chooseOminousItems() {
		long region = MathHelper.floor_double((double) xCoord / LOOT_REGION_WIDTH) * 341873128712L + MathHelper.floor_double((double) yCoord / LOOT_REGION_HEIGHT) * 42317861L
				+ MathHelper.floor_double((double) zCoord / LOOT_REGION_WIDTH) * 132897987541L;
		Random random = new Random(worldObj.getSeed() + region);
		List<ItemStack> items = LootCategory.roll(StructureLoot.OMINOUS_TRIAL_POTIONS, random);
		items.addAll(LootCategory.roll(StructureLoot.OMINOUS_TRIAL_PROJECTILES, random));
		List<ItemStack> result = new ArrayList<>();
		for (ItemStack item : items) {
			for (int i = 0; i < item.stackSize; i++) {
				result.add(item);
			}
		}
		return result;
	}

	private Entity spawnMob() {
		Random random = worldObj.rand;
		double x = xCoord + (random.nextDouble() - random.nextDouble()) * spawnRange + 0.5D;
		double y = yCoord + random.nextInt(3) - 1;
		double z = zCoord + (random.nextDouble() - random.nextDouble()) * spawnRange + 0.5D;
		if (!isVisibleFrom(x, y, z)) {
			return null;
		}
		Entity entity = createEntity();
		if (entity == null) {
			return null;
		}
		entity.setLocationAndAngles(x, y, z, random.nextFloat() * 360, 0);
		if (!worldObj.checkNoEntityCollision(entity.boundingBox) || !worldObj.getCollidingBoundingBoxes(entity, entity.boundingBox).isEmpty()) {
			return null;
		}
		if (entity instanceof EntityLiving living) {
			if (spawnData.func_150296_c()/*getKeySet*/.size() == 1) {
				living.onSpawnWithEgg(null);
			}
			living.func_110163_bv/*enablePersistence*/();
			if (isOminous()) {
				TrialEquipment.equip(living, random);
			}
		}
		if (!worldObj.spawnEntityInWorld(entity) && !wasReplaced(entity)) {
			return null;
		}
		playSound("spawn_mob");
		sendEvent(EVENT_SPAWN, 0);
		worldObj.playAuxSFX(EVENT_MOB_SPAWNER_FLAMES, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z), 0);
		VibrationManager.emit(worldObj, VibrationEvent.ENTITY_PLACE, x, y, z, null, null);
		return entity;
	}

	/**
	 * When a mob is replaced as it joins the world, like a zombie by a zombie villager, the first one counts as not spawned. The other one has the same ID.
	 */
	private boolean wasReplaced(Entity mob) {
		for (Object entity : worldObj.getEntitiesWithinAABB(EntityLiving.class, mob.boundingBox.expand(1, 1, 1))) {
			if (((Entity) entity).getUniqueID().equals(mob.getUniqueID())) {
				return true;
			}
		}
		return false;
	}

	private Entity createEntity() {
		Entity entity = EntityList.createEntityByName(spawnData.getString(ENTITY_ID), worldObj);
		if (entity != null && spawnData.func_150296_c()/*getKeySet*/.size() > 1) {
			NBTTagCompound nbt = new NBTTagCompound();
			entity.writeToNBTOptional(nbt);
			for (Object key : spawnData.func_150296_c()/*getKeySet*/) {
				nbt.setTag((String) key, spawnData.getTag((String) key).copy());
			}
			UUID id = entity.getUniqueID();
			nbt.setLong("UUIDMost", id.getMostSignificantBits());
			nbt.setLong("UUIDLeast", id.getLeastSignificantBits());
			entity.readFromNBT(nbt);
		}
		return entity;
	}

	private void playSound(String sound) {
		worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":block.trial_spawner." + sound, 1, 0.9F + worldObj.rand.nextFloat() * 0.2F);
	}

	private void sendEvent(int id, int data) {
		worldObj.addBlockEvent(xCoord, yCoord, zCoord, getBlockType(), id, data);
	}

	/**
	 * @return The mob that turns around in the block, or null if there is none now
	 */
	@SideOnly(Side.CLIENT)
	public Entity getDisplayEntity() {
		if (getState().spinSpeed <= 0 || !spawnData.hasKey(ENTITY_ID)) {
			return null;
		}
		if (displayEntity == null) {
			displayEntity = createEntity();
		}
		return displayEntity;
	}

	public float getSpin(float partialTicks) {
		return (float) (lastSpin + (spin - lastSpin) * partialTicks);
	}

	@SideOnly(Side.CLIENT)
	private void updateClient() {
		State state = getState();
		Random random = worldObj.rand;
		if (state.spinSpeed > 0) {
			double delay = Math.max(0, nextSpawnTime - worldObj.getTotalWorldTime());
			lastSpin = spin % 360;
			spin = lastSpin + state.spinSpeed / (delay + 200);
			if (random.nextFloat() <= AMBIENT_SOUND_CHANCE) {
				worldObj.playSound(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":block.trial_spawner." + (isOminous() ? "ambient_ominous" : "ambient"),
						random.nextFloat() * 0.25F + 0.75F, random.nextFloat() + 0.5F, false);
			}
		}
		switch (state) {
			case ACTIVE -> {
				double x = xCoord + random.nextDouble();
				double y = yCoord + random.nextDouble();
				double z = zCoord + random.nextDouble();
				worldObj.spawnParticle("smoke", x, y, z, 0, 0, 0);
				spawnFlame(x, y, z, isOminous(), false, 0);
			}
			case WAITING_FOR_PLAYERS, WAITING_FOR_REWARD, EJECTING_REWARD -> {
				if (random.nextInt(2) == 0) {
					spawnFlame(xCoord + 0.25D + random.nextDouble() * 0.5D, yCoord + 0.25D + random.nextDouble() * 0.5D, zCoord + 0.25D + random.nextDouble() * 0.5D, isOminous(), true, 0);
				}
			}
			case COOLDOWN -> {
				if (random.nextInt(3) == 0) {
					worldObj.spawnParticle("smoke", xCoord + 0.4D + random.nextDouble() * 0.2D, yCoord + 0.4D + random.nextDouble() * 0.2D, zCoord + 0.4D + random.nextDouble() * 0.2D, 0, 0, 0);
				}
				if (worldObj.getTotalWorldTime() % DETECTION_INTERVAL == 0) {
					for (int i = 4 + random.nextInt(16); i > 0; i--) {
						worldObj.spawnParticle("smoke", xCoord + 0.4D + random.nextDouble() * 0.2D, yCoord + 1.05D, zCoord + 0.4D + random.nextDouble() * 0.2D, 0, 0, 0);
					}
				}
			}
			default -> {
			}
		}
	}

	@SideOnly(Side.CLIENT)
	private void spawnFlame(double x, double y, double z, boolean ominous, boolean small, double spread) {
		Random random = worldObj.rand;
		double speedX = random.nextGaussian() * spread;
		double speedY = random.nextGaussian() * spread;
		double speedZ = random.nextGaussian() * spread;
		if (ominous) {
			CustomParticles.spawnSoulFlame(worldObj, x, y, z, speedX, speedY, speedZ);
		} else if (small) {
			CustomParticles.spawnSmallFlame(worldObj, x, y, z, speedX, speedY, speedZ);
		} else {
			worldObj.spawnParticle("flame", x, y, z, speedX, speedY, speedZ);
		}
	}

	@Override
	public boolean receiveClientEvent(int id, int data) {
		if (id < EVENT_SPAWN || id > EVENT_OMINOUS) {
			return false;
		}
		if (worldObj.isRemote) {
			spawnEventParticles(id, data);
		}
		return true;
	}

	@SideOnly(Side.CLIENT)
	private void spawnEventParticles(int id, int data) {
		Random random = worldObj.rand;
		if (id == EVENT_DETECT || id == EVENT_OMINOUS) {
			boolean ominous = id == EVENT_OMINOUS || isOminous();
			for (int i = DETECTION_PARTICLES + Math.min(data, 10) * 5; i > 0; i--) {
				CustomParticles.spawnTrialSpawnerDetection(worldObj, xCoord + 0.5D + (random.nextFloat() * 2 - 1) * 0.65D, yCoord + 0.1D + random.nextFloat() * 0.8D, zCoord + 0.5D + (random.nextFloat() * 2 - 1) * 0.65D, ominous);
			}
		}
		if (id == EVENT_DETECT) {
			return;
		}
		double range = id == EVENT_EJECT ? 0.2D : 2;
		for (int i = 0; i < PARTICLES; i++) {
			double x = xCoord + 0.5D + (random.nextDouble() - 0.5D) * range;
			double y = yCoord + 0.5D + (random.nextDouble() - 0.5D) * range;
			double z = zCoord + 0.5D + (random.nextDouble() - 0.5D) * range;
			if (id == EVENT_OMINOUS) {
				CustomParticles.spawnTrialOmen(worldObj, x, y, z);
			} else {
				worldObj.spawnParticle("smoke", x, y, z, 0, 0, 0);
			}
			spawnFlame(x, y, z, id == EVENT_OMINOUS || isOminous(), id == EVENT_EJECT, id == EVENT_SPAWN ? 0 : PARTICLE_SPREAD);
		}
	}

	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setTag("SpawnData", spawnData);
		nbt.setLong("next_mob_spawns_at", nextSpawnTime);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		NBTTagCompound nbt = packet.func_148857_g();
		NBTTagCompound newData = nbt.getCompoundTag("SpawnData");
		if (!newData.equals(spawnData)) {
			spawnData = newData;
			displayEntity = null;
		}
		nextSpawnTime = nbt.getLong("next_mob_spawns_at");
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		spawnRange = getInteger(nbt, "spawn_range", spawnRange, 1, 128);
		totalMobs = getFloat(nbt, "total_mobs", totalMobs);
		simultaneousMobs = getFloat(nbt, "simultaneous_mobs", simultaneousMobs);
		totalMobsPerPlayer = getFloat(nbt, "total_mobs_added_per_player", totalMobsPerPlayer);
		simultaneousMobsPerPlayer = getFloat(nbt, "simultaneous_mobs_added_per_player", simultaneousMobsPerPlayer);
		ticksBetweenSpawn = getInteger(nbt, "ticks_between_spawn", ticksBetweenSpawn, 0, Integer.MAX_VALUE);
		cooldownLength = getInteger(nbt, "target_cooldown_length", cooldownLength, 0, Integer.MAX_VALUE);
		playerRange = getInteger(nbt, "required_player_range", playerRange, 1, 128);
		spawnPotentials = nbt.getTagList("spawn_potentials", Constants.NBT.TAG_COMPOUND);
		spawnData = nbt.getCompoundTag("SpawnData");
		EntityIds.read(nbt, "registered_players", players);
		EntityIds.read(nbt, "current_mobs", mobs);
		spawnedMobs = nbt.getInteger("total_mobs_spawned");
		nextSpawnTime = nbt.getLong("next_mob_spawns_at");
		cooldownEnd = nbt.getLong("cooldown_ends_at");
		rewardLoot = nbt.getString("ejecting_loot_table");
	}

	private static int getInteger(NBTTagCompound nbt, String key, int defaultValue, int min, int max) {
		return nbt.hasKey(key, Constants.NBT.TAG_ANY_NUMERIC) ? MathHelper.clamp_int(nbt.getInteger(key), min, max) : defaultValue;
	}

	private static float getFloat(NBTTagCompound nbt, String key, float defaultValue) {
		return nbt.hasKey(key, Constants.NBT.TAG_ANY_NUMERIC) ? Math.max(0, nbt.getFloat(key)) : defaultValue;
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setInteger("spawn_range", spawnRange);
		nbt.setFloat("total_mobs", totalMobs);
		nbt.setFloat("simultaneous_mobs", simultaneousMobs);
		nbt.setFloat("total_mobs_added_per_player", totalMobsPerPlayer);
		nbt.setFloat("simultaneous_mobs_added_per_player", simultaneousMobsPerPlayer);
		nbt.setInteger("ticks_between_spawn", ticksBetweenSpawn);
		nbt.setInteger("target_cooldown_length", cooldownLength);
		nbt.setInteger("required_player_range", playerRange);
		nbt.setTag("spawn_potentials", spawnPotentials);
		nbt.setTag("SpawnData", spawnData);
		EntityIds.write(nbt, "registered_players", players);
		EntityIds.write(nbt, "current_mobs", mobs);
		nbt.setInteger("total_mobs_spawned", spawnedMobs);
		nbt.setLong("next_mob_spawns_at", nextSpawnTime);
		nbt.setLong("cooldown_ends_at", cooldownEnd);
		nbt.setString("ejecting_loot_table", rewardLoot);
	}

	public enum State {
		INACTIVE(0, 0, 0),
		WAITING_FOR_PLAYERS(4, 200, 1),
		ACTIVE(8, 1000, 1),
		WAITING_FOR_REWARD(8, 0, 1),
		EJECTING_REWARD(8, 0, 2),
		COOLDOWN(0, 0, 0);

		public static final State[] VALUES = values();

		private final int light;
		private final double spinSpeed;
		private final int model;

		State(int light, double spinSpeed, int model) {
			this.light = light;
			this.spinSpeed = spinSpeed;
			this.model = model;
		}

		public int getLight() {
			return light;
		}

		/**
		 * @return The second index in {@link ganymedes01.etfuturum.client.model.quad.MobBlockModels#TRIAL_SPAWNER}
		 */
		public int getModel() {
			return model;
		}
	}
}
