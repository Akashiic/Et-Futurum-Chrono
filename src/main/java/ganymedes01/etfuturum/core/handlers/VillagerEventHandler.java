package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.EntityZombieVillager;
import ganymedes01.etfuturum.entities.villager.EntityAIFindWork;
import ganymedes01.etfuturum.entities.villager.EntityAIGiveGift;
import ganymedes01.etfuturum.entities.villager.EntityAIWork;
import ganymedes01.etfuturum.entities.villager.Gossips;
import ganymedes01.etfuturum.entities.villager.VillagerData;
import ganymedes01.etfuturum.entities.villager.routine.VillagerMind;
import ganymedes01.etfuturum.entities.villager.routine.VillagerTasks;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockDirectional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.Direction;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * Lets villagers learn jobs and remember what players do. Only that exact class: what another mod derives from it works like before.
 */
public class VillagerEventHandler {

	public static final VillagerEventHandler INSTANCE = new VillagerEventHandler();

	private static final int WORK_PRIORITY = 4;
	private static final int GIFT_PRIORITY = 3;
	private static final int ANGER = 25;
	private static final double WITNESS_DISTANCE = 16;

	private VillagerEventHandler() {
	}

	/** Also while jobs are turned off, so that those which are saved don't get lost. */
	@SubscribeEvent
	public void onConstructing(EntityEvent.EntityConstructing event) {
		if (event.entity.getClass() == EntityVillager.class) {
			VillagerData.register((EntityVillager) event.entity);
			VillagerMind.register((EntityVillager) event.entity);
		}
	}

	@SubscribeEvent
	public void onJoinWorld(EntityJoinWorldEvent event) {
		if (!event.world.isRemote && ConfigMechanics.enableVillagerJobs && event.entity.getClass() == EntityVillager.class) {
			EntityVillager villager = (EntityVillager) event.entity;
			if (ConfigMechanics.enableVillagerRoutine) {
				VillagerTasks.replace(villager);
			} else {
				villager.tasks.addTask(WORK_PRIORITY, new EntityAIFindWork(villager));
				villager.tasks.addTask(WORK_PRIORITY, new EntityAIWork(villager));
			}
			if (ModPotions.heroOfTheVillage != null) {
				villager.tasks.addTask(GIFT_PRIORITY, new EntityAIGiveGift(villager));
			}
		} else if (!event.world.isRemote && ConfigMechanics.enableVillagerRoutine && event.entity.getClass() == EntityIronGolem.class) {
			VillagerTasks.replace((EntityIronGolem) event.entity);
		}
	}

	/**
	 * A player who wants to use the bed of a villager wakes it up first.
	 */
	@SubscribeEvent
	public void onUseBed(PlayerInteractEvent event) {
		if (event.world.isRemote || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || !ConfigMechanics.enableVillagerRoutine
				|| !(event.world.getBlock(event.x, event.y, event.z) instanceof BlockBed)) {
			return;
		}
		int x = event.x;
		int z = event.z;
		int meta = event.world.getBlockMetadata(x, event.y, z);
		if (!BlockBed.isBlockHeadOfBed(meta)) {
			int direction = BlockDirectional.getDirection(meta);
			x += Direction.offsetX[direction];
			z += Direction.offsetZ[direction];
		}
		VillagerMind sleeper = VillagerMind.findSleeper(event.world, x, event.y, z);
		if (sleeper != null) {
			sleeper.wakeUp();
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public void onStruckByLightning(EntityStruckByLightningEvent event) {
		World world = event.entity.worldObj;
		VillagerMind mind = world.isRemote || world.difficultySetting == EnumDifficulty.PEACEFUL ? null : VillagerMind.get(event.entity);
		if (mind == null || event.entity.isDead) {
			return;
		}
		EntityVillager villager = (EntityVillager) event.entity;
		EntityWitch witch = new EntityWitch(world);
		witch.setLocationAndAngles(villager.posX, villager.posY, villager.posZ, villager.rotationYaw, villager.rotationPitch);
		witch.onSpawnWithEgg(null);
		witch.func_110163_bv/*enablePersistence*/();
		if (villager.hasCustomNameTag()) {
			witch.setCustomNameTag(villager.getCustomNameTag());
			witch.setAlwaysRenderNameTag(villager.getAlwaysRenderNameTag());
		}
		if (world.spawnEntityInWorld(witch)) {
			VillagerData data = VillagerData.get(villager);
			if (data != null) {
				data.leaveWorkSite();
			}
			mind.onDeath();
			villager.setDead();
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public void onStartTracking(PlayerEvent.StartTracking event) {
		if (!(event.entityPlayer instanceof EntityPlayerMP player) || player instanceof FakePlayer) {
			return;
		}
		VillagerData data = VillagerData.get(event.target);
		if (data != null) {
			EtFuturum.networkWrapper.sendTo(data.createLookMessage(false), player);
		} else if (event.target instanceof EntityZombieVillager zombie && zombie.getJob() != null) {
			EtFuturum.networkWrapper.sendTo(zombie.createLookMessage(), player);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onHurt(LivingHurtEvent event) {
		VillagerMind mind = event.entity.worldObj.isRemote ? null : VillagerMind.get(event.entity);
		if (mind != null) {
			mind.onHurt(event.source);
		}
		VillagerData data = event.entity.worldObj.isRemote ? null : VillagerData.get(event.entity);
		if (data != null && event.source.getEntity() instanceof EntityPlayer player) {
			data.addGossip(player.getUniqueID(), Gossips.Type.MINOR_NEGATIVE, ANGER);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeath(LivingDeathEvent event) {
		VillagerMind mind = event.entity.worldObj.isRemote ? null : VillagerMind.get(event.entity);
		if (mind != null) {
			mind.onDeath();
		}
		VillagerData data = event.entity.worldObj.isRemote ? null : VillagerData.get(event.entity);
		if (data == null) {
			return;
		}
		data.leaveWorkSite();
		if (event.source.getEntity() instanceof EntityPlayer player) {
			for (Object entity : event.entity.worldObj.getEntitiesWithinAABB(EntityVillager.class, event.entity.boundingBox.expand(WITNESS_DISTANCE, WITNESS_DISTANCE, WITNESS_DISTANCE))) {
				VillagerData witness = VillagerData.get((Entity) entity);
				if (witness != null && witness != data && ((EntityVillager) entity).canEntityBeSeen(event.entity)) {
					witness.addGossip(player.getUniqueID(), Gossips.Type.MAJOR_NEGATIVE, ANGER);
				}
			}
		}
	}
}
