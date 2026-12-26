package ganymedes01.etfuturum.world.nether.spawn;

import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.world.nether.biome.utils.NetherBiomeManager;
import ganymedes01.etfuturum.world.nether.dimension.DimensionProviderEFRNether;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingPackSizeEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.WorldEvent;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * The rules of 26.4.1 for what spawns naturally in the Nether. Only uses events, because other mods like Hodgepodge replace the spawner of vanilla.
 */
public final class NetherSpawnHandler {

	public static final NetherSpawnHandler INSTANCE = new NetherSpawnHandler();

	/** The spawner tries this many groups at a place. They have the same height, and are hardly ever further away from each other than this. */
	private static final int GROUPS = 3;
	private static final int MAX_GROUP_DISTANCE = 24;
	private static final int MAX_LIGHT = 7;

	private final Method addRandomArmor = ReflectionHelper.findMethod(EntityLiving.class, null, new String[]{"func_82164_bB", "addRandomArmor"});
	private final Method enchantEquipment = ReflectionHelper.findMethod(EntityLiving.class, null, new String[]{"func_82162_bC", "enchantEquipment"});

	/* What the spawner is doing, it handles one place after the other. */
	private World world;
	private int tick;
	private int startX, startY, startZ;
	private int groups;
	/** How many mobs the groups of this place have. */
	private int spawned;
	private boolean isPlaceFull;

	/* The current group. */
	private EnumCreatureType type;
	private int groupX, groupZ;
	private BiomeGenBase biome;
	private List<SpawnListEntry> list;
	/** Unknown until the first mob is there. */
	private int size;
	private int attempts;
	private EntityLiving candidate;

	private NetherSpawnHandler() {
	}

	/**
	 * The spawner calls this for each group, before it chooses a mob.
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onGroupStart(WorldEvent.PotentialSpawns event) {
		if (!(event.world.provider instanceof WorldProviderHell)) {
			return;
		}
		if (!isCurrent(event.world, event.y) || type != event.type || groups >= GROUPS || Math.abs(event.x - startX) > MAX_GROUP_DISTANCE || Math.abs(event.z - startZ) > MAX_GROUP_DISTANCE) {
			world = event.world;
			tick = getTick();
			startX = event.x;
			startY = event.y;
			startZ = event.z;
			groups = 0;
			spawned = 0;
			isPlaceFull = false;
		}
		groups++;
		groupX = event.x;
		groupZ = event.z;
		type = event.type;
		biome = event.world.getBiomeGenForCoords(event.x, event.z);
		list = event.list;
		size = -1;
		attempts = 0;
		candidate = null;
	}

	/**
	 * Not the time of the world, because nothing guarantees that it goes on.
	 */
	static int getTick() {
		return MinecraftServer.getServer().getTickCounter();
	}

	private boolean isCurrent(World newWorld, int y) {
		return world == newWorld && tick == getTick() && startY == y;
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
		if (!(event.world.provider instanceof WorldProviderHell) || event.world.isRemote || !(event.entityLiving instanceof EntityLiving mob)) {
			return;
		}
		int x = MathHelper.floor_double(event.x);
		int y = MathHelper.floor_double(event.y);
		int z = MathHelper.floor_double(event.z);
		//Hoglins and piglins do this themselves
		if (mob instanceof EntityPigZombie && event.world.getBlock(x, y - 1, z) == ModBlocks.NETHER_WART.get() && event.world.getBlockMetadata(x, y - 1, z) == 0) {
			event.setResult(Result.DENY);
		}
		if (!DimensionProviderEFRNether.isEnabled() || !isCurrent(event.world, y) || list == null) {
			return;
		}
		candidate = null;
		if (type == EnumCreatureType.monster && !(hasRoom(mob) && belongsHere(mob, x, y, z)) || event.getResult() == Result.DENY) {
			event.setResult(Result.DENY);
			return;
		}
		//Most skeletons of a fortress become wither skeletons, but not before they have spawned
		if (!(mob instanceof EntitySkeleton && isFortress(list)) && !NetherSpawnCosts.INSTANCE.canSpawn(mob, x, y, z)) {
			event.setResult(Result.DENY);
			return;
		}
		candidate = mob;
		if (event.getResult() == Result.DEFAULT && ignoresDimLight(mob) && isDarkEnough(mob, x, y, z)) {
			event.setResult(Result.ALLOW);
		}
	}

	/**
	 * In 1.7.10, groups ignore the size in the list, and the limit counts groups instead of mobs.
	 */
	private boolean hasRoom(EntityLiving mob) {
		if (size < 0) {
			size = Integer.MAX_VALUE;
			for (SpawnListEntry entry : list) {
				if (entry.entityClass == mob.getClass()) {
					size = entry.minGroupCount + mob.worldObj.rand.nextInt(Math.max(0, entry.maxGroupCount - entry.minGroupCount) + 1);
					break;
				}
			}
		}
		return !isPlaceFull && ++attempts <= size;
	}

	/**
	 * In 1.7.10, only the place where a group starts matters. Its mobs can't leave the biomes or the fortress where they are in the list.
	 */
	private boolean belongsHere(EntityLiving mob, int x, int y, int z) {
		List<SpawnListEntry> listHere = getList(x, y, z);
		if (mob instanceof EntitySkeleton && isFortress(list) && !isFortress(listHere)) {
			return false; //In the valley as well, because it can become a wither skeleton
		}
		return isListed(mob, listHere) || !isListed(mob, getList(groupX, y, groupZ)); //Mobs that another mod only added for this group can go anywhere
	}

	@SuppressWarnings("unchecked")
	private List<SpawnListEntry> getList(int x, int y, int z) {
		return world.getChunkProvider().getPossibleCreatures(type, x, y, z);
	}

	private static boolean isListed(EntityLiving mob, List<SpawnListEntry> list) {
		if (list != null) {
			for (SpawnListEntry entry : list) {
				if (entry.entityClass == mob.getClass()) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * These have the normal rule for the light, but the one of the Nether is different: up to 7 is always dark enough, instead of less and less often.
	 */
	private static boolean ignoresDimLight(EntityLiving mob) {
		return mob.getClass() == EntityEnderman.class || mob.getClass() == EntitySkeleton.class;
	}

	private static boolean isDarkEnough(EntityLiving mob, int x, int y, int z) {
		World world = mob.worldObj;
		return world.difficultySetting != EnumDifficulty.PEACEFUL && world.getBlockLightValue(x, y, z) <= MAX_LIGHT && world.checkNoEntityCollision(mob.boundingBox)
				&& world.getCollidingBoundingBoxes(mob, mob.boundingBox).isEmpty() && !world.isAnyLiquid(mob.boundingBox);
	}

	private static boolean isFortress(List<SpawnListEntry> list) {
		if (list != null) {
			for (SpawnListEntry entry : list) {
				if (EntityBlaze.class.isAssignableFrom(entry.entityClass)) {
					return true;
				}
			}
		}
		return false;
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onSpawned(EntityJoinWorldEvent event) {
		if (event.entity != candidate || candidate == null) {
			return;
		}
		if (++spawned >= candidate.getMaxSpawnedInChunk()) {
			isPlaceFull = true;
		}
		if (!(candidate instanceof EntitySkeleton && isFortress(list))) {
			NetherSpawnCosts.INSTANCE.onSpawned(candidate);
		}
		candidate = null;
	}

	/**
	 * Vanilla turns most skeletons of the Nether into wither skeletons, but those of soul sand valleys are normal unless they belong to a fortress.
	 * This is the first event after that.
	 */
	@SubscribeEvent
	public void onSkeletonSpawned(LivingPackSizeEvent event) {
		if (event.entity.getClass() != EntitySkeleton.class || !(event.entity.worldObj.provider instanceof WorldProviderHell)) {
			return;
		}
		EntitySkeleton skeleton = (EntitySkeleton) event.entity;
		if (!isCurrent(skeleton.worldObj, MathHelper.floor_double(skeleton.posY)) || list == null) {
			return;
		}
		if (isFortress(list)) {
			NetherSpawnCosts.INSTANCE.onSpawned(skeleton); //Now it is known if it is a normal one
			return;
		}
		if (skeleton.getSkeletonType() != 1 || biome == null || biome != NetherBiomeManager.soulSandValley) {
			return;
		}
		skeleton.setSkeletonType(0);
		skeleton.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2);
		for (int slot = 0; slot < 5; slot++) {
			skeleton.setCurrentItemOrArmor(slot, null);
		}
		try {
			addRandomArmor.invoke(skeleton);
			enchantEquipment.invoke(skeleton);
		} catch (IllegalAccessException | InvocationTargetException e) {
			Logger.error("Could not equip a skeleton: " + e);
		}
	}

	@SubscribeEvent
	public void onWorldUnload(WorldEvent.Unload event) {
		if (event.world == world) {
			world = null;
			biome = null;
			list = null;
			candidate = null;
			NetherSpawnCosts.INSTANCE.clear();
		}
	}
}
