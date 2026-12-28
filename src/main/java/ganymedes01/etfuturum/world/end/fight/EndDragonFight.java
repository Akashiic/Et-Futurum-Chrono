package ganymedes01.etfuturum.world.end.fight;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.api.event.DragonSummonedEvent;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.EntityPlacedEndCrystal;
import ganymedes01.etfuturum.entities.dragon.DragonBrain;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.network.DragonFightMessage;
import ganymedes01.etfuturum.world.end.dimension.WorldProviderEFREnd;
import ganymedes01.etfuturum.world.end.gen.WorldGenEndGateway;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The fight against the dragon, which the End remembers: if there has to be a dragon, where the way home is, which gateways are left and how far a
 * summoning is.
 */
public final class EndDragonFight extends WorldSavedData {

	static final int DRAGON_Y = 128;

	private static final String NAME = Reference.MOD_ID + "_dragon_fight";
	private static final double PLAYER_RANGE_SQ = 192 * 192;
	private static final int PLAYER_INTERVAL = 20;
	private static final int REPEAT_INTERVALS = 5;
	private static final int MAX_TICKS_WITHOUT_DRAGON = 1200;
	/** When the place where the dragon was last gets loaded, if it isn't there. */
	private static final int TICKS_BEFORE_SEARCH = 20;
	private static final int ARENA_RADIUS = 4;
	/** Dragons of 1.7.10 leave their portal where they die. */
	private static final int SCAN_RADIUS = 8;
	private static final long MAX_LOAD_TIME = 5_000_000;
	private static final int MIN_PORTAL_Y = 63;
	private static final int MAX_PODIUMS = 64;
	private static final int FIRST_XP = 12000;
	private static final int XP = 500;
	private static final int TAG_COMPOUND = 10;

	/** The chunks around the middle, the closest ones first. */
	private static final List<int[]> CHUNKS = new ArrayList<>();
	private static final Map<World, EndDragonFight> LOADED = new WeakHashMap<>();

	static {
		for (int x = -SCAN_RADIUS; x <= SCAN_RADIUS; x++) {
			for (int z = -SCAN_RADIUS; z <= SCAN_RADIUS; z++) {
				CHUNKS.add(new int[]{x, z});
			}
		}
		CHUNKS.sort(Comparator.comparingInt(chunk -> chunk[0] * chunk[0] + chunk[1] * chunk[1]));
	}

	private boolean needsScan = true;
	private boolean isDragonKilled;
	private boolean wasEverKilled;
	private UUID dragon;
	private int dragonChunkX;
	private int dragonChunkZ;
	private ChunkCoordinates portal;
	/** The one that comes next is the last. null until they are needed. */
	private List<Integer> gateways;
	private RespawnStage stage;
	private int stageTime;
	private final List<UUID> ritualCrystals = new ArrayList<>();

	private boolean hasPlayers;
	private int playerTicks = PLAYER_INTERVAL;
	private int ticksWithoutDragon;
	private float dragonHealth = 1;
	private String dragonName = "";
	/** What each player in the End was told last */
	private final Map<EntityPlayerMP, DragonFightMessage> told = new WeakHashMap<>();
	private int intervalsToRepeat;

	/**
	 * The game creates it like this.
	 */
	public EndDragonFight(String name) {
		super(name);
	}

	/**
	 * @return If the dragon, the podium and the gateways of this world belong to the fight. Never on clients, nor in the End of another mod.
	 */
	public static boolean isActive(World world) {
		if (!ConfigMechanics.enableDragonFight || world.isRemote || world.provider.dimensionId != 1 || ModsList.HARDCORE_ENDER_EXPANSION.isLoaded()) {
			return false;
		}
		Class<?> provider = world.provider.getClass();
		return provider == WorldProviderEnd.class || provider == WorldProviderEFREnd.class;
	}

	/**
	 * @return null where it isn't active
	 */
	public static EndDragonFight get(World world) {
		if (!isActive(world)) {
			return null;
		}
		EndDragonFight fight = LOADED.get(world);
		if (fight == null) {
			fight = (EndDragonFight) world.perWorldStorage.loadData(EndDragonFight.class, NAME);
			if (fight == null) {
				fight = new EndDragonFight(NAME);
				fight.markDirty();
				world.perWorldStorage.setData(NAME, fight);
			}
			LOADED.put(world, fight);
		}
		return fight;
	}

	/* Every tick */

	void tick(WorldServer world) {
		if (++playerTicks >= PLAYER_INTERVAL) {
			playerTicks = 0;
			List<EntityPlayerMP> players = getPlayers(world);
			hasPlayers = !players.isEmpty();
			tellPlayers(world, players);
		}
		if (!hasPlayers || !loadChunks(world, needsScan ? SCAN_RADIUS : ARENA_RADIUS)) {
			return;
		}
		if (needsScan) {
			scan(world);
			needsScan = false;
			markDirty();
		}
		if (stage != null) {
			List<EntityPlacedEndCrystal> crystals = getRitualCrystals(world);
			if (crystals.isEmpty()) {
				abortRespawn(world);
				return;
			}
			int time = stageTime++;
			stage.tick(world, this, crystals, time);
			markDirty();
		}
		if (!isDragonKilled) {
			ticksWithoutDragon++;
			if (dragon == null || ticksWithoutDragon >= MAX_TICKS_WITHOUT_DRAGON) {
				findOrCreateDragon(world);
				ticksWithoutDragon = 0;
			} else if (ticksWithoutDragon == TICKS_BEFORE_SEARCH) {
				for (int i = -1; i <= 1; i++) {
					for (int k = -1; k <= 1; k++) {
						world.getChunkFromChunkCoords(dragonChunkX + i, dragonChunkZ + k);
					}
				}
			}
		}
	}

	private static List<EntityPlayerMP> getPlayers(World world) {
		List<EntityPlayerMP> players = new ArrayList<>();
		for (Object entity : world.playerEntities) {
			if (entity instanceof EntityPlayerMP player && player.isEntityAlive() && player.getDistanceSq(0, DRAGON_Y, 0) <= PLAYER_RANGE_SQ) {
				players.add(player);
			}
		}
		return players;
	}

	/**
	 * Everyone in the End, also those who don't fight, because clients can't know if the server has this fight. It is repeated now and then in case
	 * someone was away for less than an interval.
	 */
	private void tellPlayers(World world, List<EntityPlayerMP> fighting) {
		told.keySet().retainAll(world.playerEntities);
		if (++intervalsToRepeat >= REPEAT_INTERVALS) {
			intervalsToRepeat = 0;
			told.clear();
		}
		for (Object entity : world.playerEntities) {
			if (entity instanceof EntityPlayerMP player && !(player instanceof FakePlayer) && player.playerNetServerHandler != null) {
				DragonFightMessage message = new DragonFightMessage(!needsScan && !isDragonKilled && fighting.contains(player), dragonHealth, dragonName);
				if (!message.equals(told.put(player, message))) {
					EtFuturum.networkWrapper.sendTo(message, player);
				}
			}
		}
	}

	/**
	 * Some of them in each tick, if they aren't there because of the players.
	 *
	 * @return If all are loaded
	 */
	private static boolean loadChunks(WorldServer world, int radius) {
		long start = 0;
		for (int[] chunk : CHUNKS) {
			if (Math.abs(chunk[0]) > radius || Math.abs(chunk[1]) > radius || world.theChunkProviderServer.chunkExists(chunk[0], chunk[1])) {
				continue;
			}
			if (start == 0) {
				start = System.nanoTime();
			} else if (System.nanoTime() - start > MAX_LOAD_TIME) {
				return false;
			}
			world.theChunkProviderServer.loadChunk(chunk[0], chunk[1]);
			if (!world.theChunkProviderServer.chunkExists(chunk[0], chunk[1])) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Finds out what has happened before the fight was remembered.
	 */
	private void scan(World world) {
		boolean isPortalActive = !EndPodium.findPortalBlocks(world, SCAN_RADIUS).isEmpty();
		wasEverKilled = isPortalActive;
		ChunkCoordinates found = EndPodium.find(world, SCAN_RADIUS);
		if (found != null) {
			portal = found;
		} else if (!isPortalActive) {
			placePortal(world, false);
		}
		EntityDragon existing = findDragon(world, null);
		if (existing != null) {
			adopt(existing);
		}
		isDragonKilled = isPortalActive && existing == null;
	}

	/* The dragon */

	private static EntityDragon findDragon(World world, UUID id) {
		for (Object entity : world.loadedEntityList) {
			if (entity instanceof EntityDragon found && !found.isDead && DragonBrain.canHave(found) && (id == null || found.getUniqueID().equals(id))) {
				return found;
			}
		}
		return null;
	}

	private void adopt(EntityDragon newDragon) {
		dragon = newDragon.getUniqueID();
		DragonBrain brain = DragonBrain.get(newDragon);
		if (brain != null) {
			brain.setOrigin(0, 0);
		}
		update(newDragon);
		markDirty();
	}

	private void findOrCreateDragon(World world) {
		EntityDragon existing = findDragon(world, dragon);
		if (existing == null) {
			existing = findDragon(world, null);
		}
		if (existing == null) {
			createDragon(world);
		} else {
			adopt(existing);
		}
	}

	private EntityDragon createDragon(World world) {
		EntityDragon newDragon = new EntityDragon(world);
		newDragon.setLocationAndAngles(0, DRAGON_Y, 0, world.rand.nextFloat() * 360, 0);
		if (!world.spawnEntityInWorld(newDragon)) {
			// It is tried again later
			dragon = newDragon.getUniqueID();
			return null;
		}
		adopt(newDragon);
		return newDragon;
	}

	public boolean isDragon(EntityDragon other) {
		return other.getUniqueID().equals(dragon);
	}

	/**
	 * Has to be called every tick by the dragon.
	 */
	public void update(EntityDragon updated) {
		if (!isDragon(updated)) {
			return;
		}
		ticksWithoutDragon = 0;
		dragonHealth = MathHelper.clamp_float(updated.getHealth() / updated.getMaxHealth(), 0, 1);
		dragonName = updated.getCustomNameTag();
		int chunkX = MathHelper.floor_double(updated.posX) >> 4;
		int chunkZ = MathHelper.floor_double(updated.posZ) >> 4;
		if (chunkX != dragonChunkX || chunkZ != dragonChunkZ) {
			dragonChunkX = chunkX;
			dragonChunkZ = chunkZ;
			markDirty();
		}
	}

	/**
	 * What dragons do from the moment on where they have no health left.
	 *
	 * @return If they don't do what those of this version do
	 */
	public static boolean tickDeath(EntityDragon dying) {
		World world = dying.worldObj;
		if (!ConfigMechanics.enableDragonFight || DragonBrain.get(dying) == null) {
			return false;
		}
		EndDragonFight fight = get(world);
		if (!world.isRemote && fight == null) {
			return false;
		}
		dying.deathTicks++;
		dying.moveEntity(0, 0.1D, 0);
		if (world.isRemote) {
			if (dying.deathTicks >= 180 && dying.deathTicks <= 200) {
				world.spawnParticle("hugeexplosion", dying.posX + (world.rand.nextFloat() - 0.5F) * 8, dying.posY + 2 + (world.rand.nextFloat() - 0.5F) * 4,
						dying.posZ + (world.rand.nextFloat() - 0.5F) * 8, 0, 0, 0);
			}
			return true;
		}
		fight.update(dying);
		int xp = fight.isDragon(dying) && !fight.wasEverKilled ? FIRST_XP : XP;
		if (dying.deathTicks == 1) {
			world.playBroadcastSound(1018, (int) dying.posX, (int) dying.posY, (int) dying.posZ, 0);
		}
		if (dying.deathTicks > 150 && dying.deathTicks <= 200 && dying.deathTicks % 5 == 0) {
			dropXP(dying, MathHelper.floor_float(xp * 0.08F));
		}
		if (dying.deathTicks >= 200) {
			dropXP(dying, MathHelper.floor_float(xp * 0.2F));
			fight.onKilled(dying);
			dying.setDead();
		}
		return true;
	}

	private static void dropXP(EntityDragon dying, int amount) {
		World world = dying.worldObj;
		if (!world.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
			return;
		}
		while (amount > 0) {
			int split = EntityXPOrb.getXPSplit(amount);
			amount -= split;
			world.spawnEntityInWorld(new EntityXPOrb(world, dying.posX, dying.posY, dying.posZ, split));
		}
	}

	private void onKilled(EntityDragon killed) {
		if (!isDragon(killed)) {
			return;
		}
		World world = killed.worldObj;
		placePortal(world, true);
		openGateway(world);
		if (!wasEverKilled) {
			world.setBlock(0, world.getPrecipitationHeight(0, 0), 0, Blocks.dragon_egg);
		}
		wasEverKilled = true;
		isDragonKilled = true;
		dragon = null;
		markDirty();
	}

	/* Portals */

	private void placePortal(World world, boolean isActive) {
		if (portal == null) {
			int y = world.getPrecipitationHeight(0, 0) - 1;
			while (y > MIN_PORTAL_Y && world.getBlock(0, y, 0) == Blocks.bedrock) {
				y--;
			}
			portal = new ChunkCoordinates(0, Math.max(y, 1), 0);
			markDirty();
		}
		EndPodium.place(world, portal, isActive);
	}

	private void openGateway(World world) {
		if (!ModBlocks.END_GATEWAY.isEnabled()) {
			return;
		}
		if (gateways == null) {
			gateways = WorldGenEndGateway.getRingOrder(world);
		}
		while (!gateways.isEmpty()) {
			markDirty();
			ChunkCoordinates pos = WorldGenEndGateway.getRingPosition(gateways.remove(gateways.size() - 1));
			// The ones from before the fight was remembered came in another order
			if (world.getBlock(pos.posX, pos.posY, pos.posZ) != ModBlocks.END_GATEWAY.get()) {
				new WorldGenEndGateway().generate(world, world.rand, pos.posX, pos.posY, pos.posZ);
				S2APacketParticles explosion = new S2APacketParticles("hugeexplosion", pos.posX + 0.5F, pos.posY + 0.5F, pos.posZ + 0.5F, 0, 0, 0, 0, 1);
				for (Object player : world.playerEntities) {
					if (player instanceof EntityPlayerMP playerMP) {
						playerMP.playerNetServerHandler.sendPacket(explosion);
					}
				}
				world.playSoundEffect(pos.posX + 0.5D, pos.posY + 0.5D, pos.posZ + 0.5D, Reference.MCAssetVer + ":block.end_gateway.spawn", 10,
						(1 + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F) * 0.7F);
				return;
			}
		}
	}

	/* Summoning it again */

	/**
	 * Starts if there is a crystal on each side of the podium. Has to be called after one was placed.
	 */
	@SuppressWarnings("unchecked")
	public void tryRespawn(World world) {
		if (needsScan || !isDragonKilled || stage != null) {
			return;
		}
		if (portal == null) {
			portal = EndPodium.find(world, SCAN_RADIUS);
			if (portal == null) {
				placePortal(world, true);
			}
			markDirty();
		}
		List<EntityPlacedEndCrystal> crystals = new ArrayList<>();
		for (int[] side : new int[][]{{0, -3}, {0, 3}, {-3, 0}, {3, 0}}) {
			int x = portal.posX + side[0];
			int z = portal.posZ + side[1];
			List<EntityPlacedEndCrystal> found = world.getEntitiesWithinAABB(EntityPlacedEndCrystal.class, AxisAlignedBB.getBoundingBox(x, portal.posY + 1, z, x + 1, portal.posY + 2, z + 1));
			if (found.isEmpty()) {
				return;
			}
			crystals.addAll(found);
		}
		ChunkCoordinates old = EndPodium.find(world, SCAN_RADIUS);
		for (int i = 0; i < MAX_PODIUMS && old != null; i++) {
			EndPodium.bury(world, old);
			old = EndPodium.find(world, SCAN_RADIUS);
		}
		stage = RespawnStage.START;
		stageTime = 0;
		placePortal(world, false);
		ritualCrystals.clear();
		for (EntityPlacedEndCrystal crystal : crystals) {
			ritualCrystals.add(crystal.getUniqueID());
		}
		markDirty();
	}

	void setStage(World world, RespawnStage newStage) {
		stage = newStage;
		stageTime = 0;
		markDirty();
	}

	void finishRespawn(World world) {
		setStage(world, null);
		ritualCrystals.clear();
		isDragonKilled = false;
		EntityDragon summoned = createDragon(world);
		if (summoned != null) {
			MinecraftForge.EVENT_BUS.post(new DragonSummonedEvent(summoned, getPlayers(world)));
		}
		resetSpikeCrystals(world);
	}

	private void abortRespawn(World world) {
		setStage(world, null);
		ritualCrystals.clear();
		resetSpikeCrystals(world);
		placePortal(world, true);
	}

	private List<EntityPlacedEndCrystal> getRitualCrystals(World world) {
		List<EntityPlacedEndCrystal> crystals = new ArrayList<>();
		for (Object entity : world.loadedEntityList) {
			if (entity instanceof EntityPlacedEndCrystal crystal && !crystal.isDead && ritualCrystals.contains(crystal.getUniqueID())) {
				crystals.add(crystal);
			}
		}
		return crystals;
	}

	private static void resetSpikeCrystals(World world) {
		for (EndSpike spike : EndSpike.getAll(world)) {
			for (EntityEnderCrystal crystal : spike.getCrystals(world)) {
				if (crystal instanceof EntityPlacedEndCrystal placed) {
					placed.setProtected(false);
					placed.setBeamTarget(null);
				}
			}
		}
	}

	/**
	 * Has to be called when something has destroyed a crystal.
	 */
	public void onCrystalDestroyed(EntityEnderCrystal crystal, DamageSource source) {
		World world = crystal.worldObj;
		if (stage != null && ritualCrystals.contains(crystal.getUniqueID())) {
			// It stops in the next tick, after the explosion that would hit the podium
			ritualCrystals.clear();
			markDirty();
			return;
		}
		EntityDragon existing = dragon == null ? null : findDragon(world, dragon);
		DragonBrain brain = existing == null ? null : DragonBrain.get(existing);
		if (brain != null) {
			EntityPlayer player = source.getEntity() instanceof EntityPlayer attacker ? attacker : world.getClosestPlayer(crystal.posX, crystal.posY, crystal.posZ, 64);
			brain.onCrystalDestroyed(player);
		}
	}

	static void growl(World world, ChunkCoordinates pos) {
		world.playSoundEffect(pos.posX + 0.5D, pos.posY + 0.5D, pos.posZ + 0.5D, "mob.enderdragon.growl", 64, 0.8F + world.rand.nextFloat() * 0.3F);
	}

	/* Saving */

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		needsScan = !nbt.hasKey("NeedsStateScanning") || nbt.getBoolean("NeedsStateScanning");
		isDragonKilled = nbt.getBoolean("DragonKilled");
		wasEverKilled = nbt.getBoolean("PreviouslyKilled");
		dragon = nbt.hasKey("DragonMost") ? new UUID(nbt.getLong("DragonMost"), nbt.getLong("DragonLeast")) : null;
		dragonChunkX = nbt.getInteger("DragonChunkX");
		dragonChunkZ = nbt.getInteger("DragonChunkZ");
		portal = nbt.hasKey("PortalX") ? new ChunkCoordinates(nbt.getInteger("PortalX"), nbt.getInteger("PortalY"), nbt.getInteger("PortalZ")) : null;
		gateways = null;
		if (nbt.hasKey("Gateways")) {
			gateways = new ArrayList<>();
			for (int gateway : nbt.getIntArray("Gateways")) {
				gateways.add(gateway);
			}
		}
		stage = RespawnStage.byId(nbt.getString("RespawnStage"));
		stageTime = nbt.getInteger("RespawnTime");
		ritualCrystals.clear();
		NBTTagList crystals = nbt.getTagList("RespawnCrystals", TAG_COMPOUND);
		for (int i = 0; i < crystals.tagCount(); i++) {
			NBTTagCompound crystal = crystals.getCompoundTagAt(i);
			ritualCrystals.add(new UUID(crystal.getLong("Most"), crystal.getLong("Least")));
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		nbt.setBoolean("NeedsStateScanning", needsScan);
		nbt.setBoolean("DragonKilled", isDragonKilled);
		nbt.setBoolean("PreviouslyKilled", wasEverKilled);
		if (dragon != null) {
			nbt.setLong("DragonMost", dragon.getMostSignificantBits());
			nbt.setLong("DragonLeast", dragon.getLeastSignificantBits());
		}
		nbt.setInteger("DragonChunkX", dragonChunkX);
		nbt.setInteger("DragonChunkZ", dragonChunkZ);
		if (portal != null) {
			nbt.setInteger("PortalX", portal.posX);
			nbt.setInteger("PortalY", portal.posY);
			nbt.setInteger("PortalZ", portal.posZ);
		}
		if (gateways != null) {
			int[] left = new int[gateways.size()];
			for (int i = 0; i < left.length; i++) {
				left[i] = gateways.get(i);
			}
			nbt.setIntArray("Gateways", left);
		}
		if (stage != null) {
			nbt.setString("RespawnStage", stage.id);
			nbt.setInteger("RespawnTime", stageTime);
		}
		NBTTagList crystals = new NBTTagList();
		for (UUID id : ritualCrystals) {
			NBTTagCompound crystal = new NBTTagCompound();
			crystal.setLong("Most", id.getMostSignificantBits());
			crystal.setLong("Least", id.getLeastSignificantBits());
			crystals.appendTag(crystal);
		}
		nbt.setTag("RespawnCrystals", crystals);
	}
}
