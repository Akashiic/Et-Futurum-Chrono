package ganymedes01.etfuturum.world.raid;

import cpw.mods.fml.common.eventhandler.Event;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.ducks.IShotRocket;
import ganymedes01.etfuturum.entities.EntityRaider;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.network.RaidBarMessage;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * Waves of illagers attack a village until all of them, or all of its villagers, are dead.
 */
public class Raid {

	/** What the bar on the screen says. */
	public enum Status {
		ONGOING, VICTORY, LOSS, STOPPED;

		private static final Status[] VALUES = values();

		public static Status byId(int id) {
			return id >= 0 && id < VALUES.length ? VALUES[id] : STOPPED;
		}
	}

	private static final int MAX_OMEN_LEVEL = 5;
	private static final int WAVE_COOLDOWN = 300;
	private static final int TIMEOUT = 48000;
	private static final int TIME_BEFORE_VICTORY = 40;
	private static final int CELEBRATION_TIME = 600;
	private static final int HERO_TIME = 48000;
	private static final int REMOVAL_DISTANCE = 112;
	private static final int VILLAGE_SEARCH_RANGE = 40;
	private static final int SLOW_INTERVAL = 20;
	private static final int BAR_INTERVAL = 5;
	private static final int VILLAGER_INTERVAL = 10;
	private static final int VILLAGER_RANGE = 48;
	/** The last ones are counted next to the name. */
	private static final int FEW_RAIDERS = 2;
	/** How many seconds before a wave it may also appear in the village. */
	private static final int LATE = 7;
	private static final int MAX_HEIGHT_DIFFERENCE = 96;
	/** Mobs don't move closer to chunks that aren't loaded. */
	private static final int LOADED_RADIUS = 32;
	private static final int HORN_RANGE = 64;
	private static final double HORN_DISTANCE = 13;
	private static final float[] ENCHANTMENT_CHANCES = {0, 0, 0.1F, 0.25F, 0.5F, 0.75F};
	private static final int NORMAL_WAVES = 5;
	private static final int HARD_WAVES = 7;

	private final int id;
	private final int waves;
	private final Random random = new Random();
	private final Set<RaidMember> members = new HashSet<>();
	private final Set<EntityPlayerMP> viewers = new HashSet<>();
	private final Set<UUID> heroes = new HashSet<>();

	private ChunkCoordinates center;
	private Status status = Status.ONGOING;
	private boolean isActive = true;
	private int omenLevel;
	private int spawnedWaves;
	private int cooldown = WAVE_COOLDOWN;
	private int ticksActive;
	private int ticksWon;
	private int celebrationTicks;
	private float totalHealth;
	private ChunkCoordinates spawnPos;
	private RaidBarMessage bar;

	Raid(int id, ChunkCoordinates center, int waves) {
		this.id = id;
		this.center = center;
		this.waves = waves;
	}

	Raid(NBTTagCompound nbt) {
		id = nbt.getInteger("Id");
		waves = nbt.getInteger("Waves");
		center = new ChunkCoordinates(nbt.getInteger("X"), nbt.getInteger("Y"), nbt.getInteger("Z"));
		status = Status.byId(nbt.getByte("Status"));
		omenLevel = nbt.getInteger("OmenLevel");
		spawnedWaves = nbt.getInteger("SpawnedWaves");
		totalHealth = nbt.getFloat("TotalHealth");
		cooldown = nbt.getInteger("Cooldown");
		ticksActive = nbt.getInteger("TicksActive");
		ticksWon = nbt.getInteger("TicksWon");
		celebrationTicks = nbt.getInteger("CelebrationTicks");
		NBTTagList list = nbt.getTagList("Heroes", 8);
		for (int i = 0; i < list.tagCount(); i++) {
			try {
				heroes.add(UUID.fromString(list.getStringTagAt(i)));
			} catch (IllegalArgumentException e) {
				//Someone changed the file
			}
		}
	}

	NBTTagCompound save() {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("Id", id);
		nbt.setInteger("Waves", waves);
		nbt.setInteger("X", center.posX);
		nbt.setInteger("Y", center.posY);
		nbt.setInteger("Z", center.posZ);
		nbt.setByte("Status", (byte) status.ordinal());
		nbt.setInteger("OmenLevel", omenLevel);
		nbt.setInteger("SpawnedWaves", spawnedWaves);
		nbt.setFloat("TotalHealth", totalHealth);
		nbt.setInteger("Cooldown", cooldown);
		nbt.setInteger("TicksActive", ticksActive);
		nbt.setInteger("TicksWon", ticksWon);
		nbt.setInteger("CelebrationTicks", celebrationTicks);
		NBTTagList list = new NBTTagList();
		for (UUID hero : heroes) {
			list.appendTag(new NBTTagString(hero.toString()));
		}
		nbt.setTag("Heroes", list);
		return nbt;
	}

	static int getWaves(EnumDifficulty difficulty) {
		return switch (difficulty) {
			case PEACEFUL -> 0;
			case EASY -> 3;
			case NORMAL -> NORMAL_WAVES;
			case HARD -> HARD_WAVES;
		};
	}

	int getId() {
		return id;
	}

	public ChunkCoordinates getCenter() {
		return center;
	}

	public Status getStatus() {
		return status;
	}

	public boolean isStopped() {
		return status == Status.STOPPED;
	}

	public boolean isOngoing() {
		return status == Status.ONGOING;
	}

	/**
	 * @return If its village is loaded
	 */
	public boolean isActive() {
		return isActive;
	}

	public int getOmenLevel() {
		return omenLevel;
	}

	public boolean canGetWorse() {
		return omenLevel < MAX_OMEN_LEVEL;
	}

	void addOmen(int level) {
		omenLevel = MathHelper.clamp_int(omenLevel + level, 0, MAX_OMEN_LEVEL);
	}

	public int getSpawnedWaves() {
		return spawnedWaves;
	}

	public int getRaiderCount() {
		return members.size();
	}

	double getDistanceSq(double x, double y, double z) {
		double distanceX = center.posX - x;
		double distanceY = center.posY - y;
		double distanceZ = center.posZ - z;
		return distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ;
	}

	/* Every tick */

	void stop() {
		status = Status.STOPPED;
		isActive = false;
		for (RaidMember member : new ArrayList<>(members)) {
			remove(member);
		}
		for (EntityPlayerMP viewer : viewers) {
			hideBar(viewer);
		}
		viewers.clear();
	}

	void tick(World world) {
		if (isOngoing()) {
			tickFight(world);
		} else if (++celebrationTicks >= CELEBRATION_TIME) {
			stop();
		} else {
			isActive = true;
			if (celebrationTicks % SLOW_INTERVAL == 0) {
				checkMembers(world);
			}
			if (status == Status.VICTORY && celebrationTicks % VILLAGER_INTERVAL == 0) {
				celebrate(world);
			}
		}
		if (!isStopped()) {
			updateBar(world);
		}
	}

	private void tickFight(World world) {
		if (world.difficultySetting == EnumDifficulty.PEACEFUL) {
			stop();
			return;
		}
		isActive = world.blockExists(center.posX, 64, center.posZ);
		if (!isActive) {
			return;
		}
		if (++ticksActive >= TIMEOUT) {
			stop();
			return;
		}
		if (ticksActive % SLOW_INTERVAL == 0) {
			checkMembers(world);
			if (!findVillage(world)) {
				if (spawnedWaves > 0) {
					status = Status.LOSS;
				} else {
					stop();
				}
				return;
			}
		}
		if (ticksActive % VILLAGER_INTERVAL == 0) {
			frightenVillagers(world);
		}
		if (!members.isEmpty()) {
			return;
		}
		if (hasMoreWaves()) {
			prepareWave(world);
		} else if (++ticksWon >= TIME_BEFORE_VICTORY) {
			win(world);
		}
	}

	private boolean findVillage(World world) {
		if (Raids.isVillage(world, center.posX, center.posY, center.posZ)) {
			return true;
		}
		ChunkCoordinates other = Raids.findNearbyVillage(world, center, VILLAGE_SEARCH_RANGE);
		if (other != null) {
			center = other;
		}
		return other != null;
	}

	/** There is one more if the omen was bad. */
	private boolean hasMoreWaves() {
		return spawnedWaves < (omenLevel > 1 ? waves + 1 : waves);
	}

	private void prepareWave(World world) {
		if (cooldown <= 0) {
			cooldown = WAVE_COOLDOWN;
			return;
		}
		if ((spawnPos == null || !isLoaded(world, spawnPos.posX, spawnPos.posZ)) && cooldown % 5 == 0) {
			spawnPos = findSpawnPos(world, 8);
		}
		if (--cooldown > 0) {
			return;
		}
		if (spawnPos == null) {
			spawnPos = findSpawnPos(world, 100);
		}
		if (spawnPos == null) {
			stop();
			return;
		}
		spawnWave(world, spawnPos);
		playHorn(world, spawnPos);
		spawnPos = null;
	}

	private static boolean isLoaded(World world, int x, int z) {
		return world.checkChunksExist(x - LOADED_RADIUS, 0, z - LOADED_RADIUS, x + LOADED_RADIUS, 0, z + LOADED_RADIUS);
	}

	/**
	 * They appear closer to the village the longer it takes to find a place.
	 */
	private ChunkCoordinates findSpawnPos(World world, int tries) {
		int seconds = cooldown / 20;
		float distance = 0.22F * seconds - 0.24F;
		float start = random.nextFloat() * (float) Math.PI * 2;
		for (int i = 0; i < tries; i++) {
			float angle = start + (float) Math.PI * i / 8;
			int x = center.posX + MathHelper.floor_float(MathHelper.cos(angle) * 32 * distance) + random.nextInt(3) * MathHelper.floor_float(distance);
			int z = center.posZ + MathHelper.floor_float(MathHelper.sin(angle) * 32 * distance) + random.nextInt(3) * MathHelper.floor_float(distance);
			if (!isLoaded(world, x, z)) {
				continue;
			}
			int y = world.getTopSolidOrLiquidBlock(x, z);
			if (Math.abs(y - center.posY) <= MAX_HEIGHT_DIFFERENCE && (seconds <= LATE || !Raids.isVillage(world, x, y, z)) && canStandAt(world, x, y, z)) {
				return new ChunkCoordinates(x, y, z);
			}
		}
		return null;
	}

	private static boolean canStandAt(World world, int x, int y, int z) {
		return isFree(world.getBlock(x, y, z)) && isFree(world.getBlock(x, y + 1, z)) && World.doesBlockHaveSolidTopSurface(world, x, y - 1, z);
	}

	private static boolean isFree(Block block) {
		return !block.isNormalCube() && !block.getMaterial().isLiquid();
	}

	private void spawnWave(World world, ChunkCoordinates pos) {
		int wave = spawnedWaves + 1;
		boolean isBonusWave = wave > waves;
		boolean hasLeader = false;
		totalHealth = 0;
		for (RaiderType type : RaiderType.VALUES) {
			if (!type.isEnabled()) {
				continue;
			}
			int count = type.getCount(isBonusWave ? waves : wave) + type.getBonusCount(random, wave, world.difficultySetting, isBonusWave);
			for (int i = 0; i < count; i++) {
				EntityCreature raider = type.create(world);
				if (!hasLeader && raider instanceof EntityRaider leader && leader.canBeLeader()) {
					leader.setPatrolLeader(true);
					hasLeader = true;
				}
				if (!spawn(world, raider, wave, pos) || type != RaiderType.RAVAGER) {
					continue;
				}
				RaiderType riderType = wave == NORMAL_WAVES ? RaiderType.PILLAGER : wave < HARD_WAVES ? null : i == 0 ? RaiderType.EVOKER : RaiderType.VINDICATOR;
				if (riderType != null && riderType.isEnabled()) {
					EntityCreature rider = riderType.create(world);
					if (spawn(world, rider, wave, pos)) {
						rider.mountEntity(raider);
					}
				}
			}
		}
		spawnedWaves = wave;
	}

	private boolean spawn(World world, EntityCreature raider, int wave, ChunkCoordinates pos) {
		raider.setLocationAndAngles(pos.posX + 0.5D, pos.posY, pos.posZ + 0.5D, random.nextFloat() * 360, 0);
		if (ForgeEventFactory.canEntitySpawn(raider, world, pos.posX, pos.posY, pos.posZ) == Event.Result.DENY) {
			return false;
		}
		if (raider instanceof EntityRaider member) {
			member.spawnAsMember();
		}
		raider.onSpawnWithEgg(null);
		if (raider instanceof EntityRaider illager && random.nextFloat() < ENCHANTMENT_CHANCES[omenLevel]) {
			illager.enchantForRaid(wave > NORMAL_WAVES ? 2 : wave > getWaves(EnumDifficulty.EASY) ? 1 : 0);
		}
		RaidMember member = RaidMember.get(raider);
		if (member == null || !world.spawnEntityInWorld(raider)) {
			return false;
		}
		add(member, wave, true);
		return true;
	}

	/**
	 * The players hear it from where the raiders are.
	 */
	private void playHorn(World world, ChunkCoordinates pos) {
		for (Object entity : world.playerEntities) {
			if (!(entity instanceof EntityPlayerMP player) || player instanceof FakePlayer) {
				continue;
			}
			double x = pos.posX + 0.5D - player.posX;
			double z = pos.posZ + 0.5D - player.posZ;
			double distance = Math.sqrt(x * x + z * z);
			if (distance <= HORN_RANGE || viewers.contains(player)) {
				double scale = HORN_DISTANCE / Math.max(distance, 1);
				player.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(Reference.MCAssetVer + ":event.raid.horn", player.posX + x * scale, player.posY, player.posZ + z * scale, 64, 1));
			}
		}
	}

	private void win(World world) {
		status = Status.VICTORY;
		for (UUID hero : heroes) {
			EntityPlayer player = world.func_152378_a(hero);
			if (player != null) {
				OverworldAdvancement.HERO_OF_THE_VILLAGE.award(player);
			}
			if (player != null && !SpectatorMode.isSpectator(player) && ModPotions.heroOfTheVillage != null) {
				player.addPotionEffect(new PotionEffect(ModPotions.heroOfTheVillage.id, HERO_TIME, Math.max(omenLevel - 1, 0), true));
			}
		}
	}

	/* Raiders */

	/**
	 * @param isNew If its health isn't part of what the bar shows yet
	 */
	void add(RaidMember member, int wave, boolean isNew) {
		member.setRaid(this, wave);
		if (members.add(member) && isNew) {
			totalHealth += member.getEntity().getHealth();
		}
	}

	private void remove(RaidMember member) {
		if (members.remove(member)) {
			member.setRaid(null, 0);
		}
	}

	void onDeath(RaidMember member, EntityPlayer killer) {
		if (killer != null && !(killer instanceof FakePlayer)) {
			heroes.add(killer.getUniqueID());
		}
		remove(member);
	}

	private void checkMembers(World world) {
		for (RaidMember member : new ArrayList<>(members)) {
			EntityCreature raider = member.getEntity();
			boolean isGone = raider.isDead || raider.worldObj != world || !raider.addedToChunk || world.getEntityByID(raider.getEntityId()) != raider;
			if (isGone) {
				//If it is not dead, it comes back once it is loaded again
				members.remove(member);
				totalHealth -= raider.isDead ? raider.getHealth() : 0;
			} else if (getDistanceSq(raider.posX, raider.posY, raider.posZ) >= REMOVAL_DISTANCE * REMOVAL_DISTANCE || member.isLost(SLOW_INTERVAL)) {
				totalHealth -= raider.getHealth();
				remove(member);
				member.stayAway();
			}
		}
	}

	/**
	 * @return If someone carries the banner of that wave
	 */
	boolean hasLeader(int wave) {
		for (RaidMember member : members) {
			if (member.getWave() == wave && member.getEntity() instanceof EntityRaider raider && raider.isPatrolLeader() && raider.isEntityAlive()) {
				return true;
			}
		}
		return false;
	}

	/* Villagers */

	@SuppressWarnings("unchecked")
	private List<EntityVillager> getVillagers(World world) {
		return world.getEntitiesWithinAABB(EntityVillager.class, AxisAlignedBB.getBoundingBox(center.posX, center.posY, center.posZ, center.posX + 1, center.posY + 1, center.posZ + 1)
				.expand(VILLAGER_RANGE, VILLAGER_RANGE, VILLAGER_RANGE));
	}

	private void frightenVillagers(World world) {
		if (spawnedWaves > 0) {
			for (EntityVillager villager : getVillagers(world)) {
				if (!world.canBlockSeeTheSky(MathHelper.floor_double(villager.posX), MathHelper.floor_double(villager.boundingBox.maxY), MathHelper.floor_double(villager.posZ))) {
				continue;
			}
			if (random.nextInt(100 / VILLAGER_INTERVAL) == 0) {
					((WorldServer) world).func_147487_a/*spawnParticle*/("splash", villager.posX, villager.posY + 1.5D, villager.posZ, 5, 0.3D, 0.4D, 0.3D, 0.1D);
				}
			}
		}
	}

	private void celebrate(World world) {
		for (EntityVillager villager : getVillagers(world)) {
			if (random.nextInt(100 / VILLAGER_INTERVAL) == 0) {
				villager.playSound(Reference.MCAssetVer + ":entity.villager.celebrate", 1, villager.isChild() ? 1.5F : 1);
			}
			if (random.nextInt(200 / VILLAGER_INTERVAL) == 0) {
				EntityFireworkRocket rocket = new EntityFireworkRocket(world, villager.posX, villager.posY + villager.getEyeHeight(), villager.posZ, createFirework());
				if (rocket instanceof IShotRocket shot) {
					shot.etfuturum$setShooter(villager);
				}
				world.spawnEntityInWorld(rocket);
			}
		}
	}

	private ItemStack createFirework() {
		NBTTagCompound explosion = new NBTTagCompound();
		explosion.setByte("Type", (byte) 4);
		explosion.setIntArray("Colors", new int[]{ItemDye.field_150922_c[random.nextInt(ItemDye.field_150922_c.length)]});
		NBTTagList explosions = new NBTTagList();
		explosions.appendTag(explosion);
		NBTTagCompound fireworks = new NBTTagCompound();
		fireworks.setTag("Explosions", explosions);
		fireworks.setByte("Flight", (byte) random.nextInt(3));
		ItemStack stack = new ItemStack(Items.fireworks);
		stack.setTagInfo("Fireworks", fireworks);
		return stack;
	}

	/* The bar */

	private void updateBar(World world) {
		int time = ticksActive + celebrationTicks;
		boolean isNew = false;
		if (bar == null || time % BAR_INTERVAL == 0) {
			RaidBarMessage newBar = new RaidBarMessage(id, status, getProgress(), members.size() <= FEW_RAIDERS ? members.size() : 0);
			isNew = !newBar.equals(bar);
			bar = newBar;
		}
		if (time % SLOW_INTERVAL == 0) {
			Set<EntityPlayerMP> players = new HashSet<>();
			if (isActive) {
				for (Object entity : world.playerEntities) {
					if (entity instanceof EntityPlayerMP player && !(player instanceof FakePlayer) && player.isEntityAlive()
							&& Raids.get(world).getRaidAt(player.posX, player.posY, player.posZ) == this) {
						players.add(player);
					}
				}
			}
			for (EntityPlayerMP viewer : viewers) {
				if (!players.contains(viewer)) {
					hideBar(viewer);
				}
			}
			for (EntityPlayerMP player : players) {
				if (!viewers.contains(player)) {
					EtFuturum.networkWrapper.sendTo(bar, player);
				}
			}
			viewers.clear();
			viewers.addAll(players);
		}
		if (isNew) {
			for (EntityPlayerMP viewer : viewers) {
				EtFuturum.networkWrapper.sendTo(bar, viewer);
			}
		}
	}

	private void hideBar(EntityPlayerMP viewer) {
		if (viewer.playerNetServerHandler != null && viewer.playerNetServerHandler.netManager.isChannelOpen()) {
			EtFuturum.networkWrapper.sendTo(new RaidBarMessage(id, Status.STOPPED, 0, 0), viewer);
		}
	}

	private float getProgress() {
		if (status == Status.VICTORY) {
			return 0;
		}
		if (members.isEmpty()) {
			return status == Status.LOSS || !hasMoreWaves() ? 0 : (WAVE_COOLDOWN - cooldown) / (float) WAVE_COOLDOWN;
		}
		float health = 0;
		for (RaidMember member : members) {
			health += member.getEntity().getHealth();
		}
		return totalHealth <= 0 ? 0 : MathHelper.clamp_float(health / totalHealth, 0, 1);
	}
}
