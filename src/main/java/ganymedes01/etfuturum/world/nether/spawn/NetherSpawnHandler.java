package ganymedes01.etfuturum.world.nether.spawn;

import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.world.SpawnGroups;
import ganymedes01.etfuturum.world.nether.biome.utils.NetherBiomeManager;
import ganymedes01.etfuturum.world.nether.dimension.DimensionProviderEFRNether;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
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
 * The rules of 26.4.1 for what spawns naturally in the Nether.
 */
public final class NetherSpawnHandler extends SpawnGroups {

	public static final NetherSpawnHandler INSTANCE = new NetherSpawnHandler();

	private static final int MAX_LIGHT = 7;

	private final Method addRandomArmor = ReflectionHelper.findMethod(EntityLiving.class, null, new String[]{"func_82164_bB", "addRandomArmor"});
	private final Method enchantEquipment = ReflectionHelper.findMethod(EntityLiving.class, null, new String[]{"func_82162_bC", "enchantEquipment"});

	/* The current group. */
	private BiomeGenBase biome;
	private EntityLiving candidate;

	private NetherSpawnHandler() {
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onGroupStart(WorldEvent.PotentialSpawns event) {
		if (!(event.world.provider instanceof WorldProviderHell)) {
			return;
		}
		startGroup(event);
		biome = event.world.getBiomeGenForCoords(event.x, event.z);
		candidate = null;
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
		if (!DimensionProviderEFRNether.isEnabled() || !isCurrent(event.world, y)) {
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

	@Override
	protected boolean belongsHere(EntityLiving mob, int x, int y, int z) {
		if (mob instanceof EntitySkeleton && isFortress(list) && !isFortress(getList(x, y, z))) {
			return false; //In the valley as well, because it can become a wither skeleton
		}
		return super.belongsHere(mob, x, y, z);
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
		countSpawned(candidate);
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
		if (!isCurrent(skeleton.worldObj, MathHelper.floor_double(skeleton.posY))) {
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
		if (forget(event.world)) {
			biome = null;
			candidate = null;
			NetherSpawnCosts.INSTANCE.clear();
		}
	}
}
