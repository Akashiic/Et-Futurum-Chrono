package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.entities.EntityRaider;
import ganymedes01.etfuturum.gamerule.DoRaids;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.world.raid.Raid;
import ganymedes01.etfuturum.world.raid.RaidMember;
import ganymedes01.etfuturum.world.raid.RaidTasks;
import ganymedes01.etfuturum.world.raid.Raids;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.WorldEvent;

/**
 * Lets raids start, and tells raiders about them.
 */
public class RaidEventHandler {

	public static final RaidEventHandler INSTANCE = new RaidEventHandler();

	private static final String OMEN_TAG = "etfuturum_raid_omen";
	private static final int OMEN_TIME = 600;
	private static final int VILLAGE_CHECK_INTERVAL = 10;
	private static final int JOIN_INTERVAL = 20;

	private RaidEventHandler() {
	}

	/** Also while raids are turned off, so that what is saved doesn't get lost. */
	@SubscribeEvent
	public void onConstructing(EntityEvent.EntityConstructing event) {
		if (RaidMember.canBe(event.entity)) {
			RaidMember.register((EntityCreature) event.entity);
		}
	}

	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event) {
		if (ConfigMechanics.enableRaids) {
			DoRaids.registerGamerule(event.world);
		}
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		if (ConfigMechanics.enableRaids && event.phase == TickEvent.Phase.END && !event.world.isRemote) {
			Raids.get(event.world).tick(event.world);
		}
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || ModPotions.raidOmen == null || !(event.player instanceof EntityPlayerMP player) || player instanceof FakePlayer) {
			return;
		}
		PotionEffect omen = player.getActivePotionEffect(ModPotions.raidOmen);
		if (omen != null) {
			if (omen.getDuration() <= 1) {
				startRaid(player, omen.getAmplifier() + 1);
			}
		} else if (player.ticksExisted % VILLAGE_CHECK_INTERVAL == 0) {
			PotionEffect badOmen = player.getActivePotionEffect(ModPotions.badOmen);
			if (badOmen != null) {
				bringOmenToVillage(player, badOmen);
			}
		}
	}

	private void bringOmenToVillage(EntityPlayerMP player, PotionEffect badOmen) {
		World world = player.worldObj;
		int x = MathHelper.floor_double(player.posX);
		int y = MathHelper.floor_double(player.boundingBox.minY);
		int z = MathHelper.floor_double(player.posZ);
		if (world.difficultySetting == EnumDifficulty.PEACEFUL || SpectatorMode.isSpectator(player) || !Raids.isVillage(world, x, y, z)) {
			return;
		}
		Raid raid = Raids.getRaidOf(player);
		if (raid != null && !raid.canGetWorse()) {
			return;
		}
		NBTTagCompound pos = new NBTTagCompound();
		pos.setInteger("X", x);
		pos.setInteger("Y", y);
		pos.setInteger("Z", z);
		pos.setInteger("Dimension", player.dimension);
		player.getEntityData().setTag(OMEN_TAG, pos);
		player.removePotionEffect(ModPotions.badOmen.id);
		player.addPotionEffect(new PotionEffect(ModPotions.raidOmen.id, OMEN_TIME, badOmen.getAmplifier()));
	}

	private void startRaid(EntityPlayerMP player, int level) {
		NBTTagCompound pos = player.getEntityData().getCompoundTag(OMEN_TAG);
		player.getEntityData().removeTag(OMEN_TAG);
		if (!pos.hasNoTags() && pos.getInteger("Dimension") == player.dimension && !SpectatorMode.isSpectator(player)) {
			Raids.get(player.worldObj).start(player.worldObj, pos.getInteger("X"), pos.getInteger("Y"), pos.getInteger("Z"), level);
		}
	}

	@SubscribeEvent
	public void onJoinWorld(EntityJoinWorldEvent event) {
		RaidMember member = event.world.isRemote || !ConfigMechanics.enableRaids ? null : RaidMember.get(event.entity);
		if (member != null) {
			RaidTasks.add((EntityCreature) event.entity, member);
			member.returnToRaid();
		}
	}

	/** Patrols that are close help. */
	@SubscribeEvent
	public void onUpdate(LivingEvent.LivingUpdateEvent event) {
		if (ConfigMechanics.enableRaids && event.entity instanceof EntityRaider && !event.entity.worldObj.isRemote && (event.entity.ticksExisted + event.entity.getEntityId()) % JOIN_INTERVAL == 0) {
			RaidMember.get(event.entity).joinNearbyRaid();
		}
	}

	@SubscribeEvent
	public void onDespawn(LivingSpawnEvent.AllowDespawn event) {
		RaidMember member = RaidMember.get(event.entity);
		if (member != null && member.getRaid() != null) {
			event.setResult(Event.Result.DENY);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeath(LivingDeathEvent event) {
		RaidMember member = event.entity.worldObj.isRemote ? null : RaidMember.get(event.entity);
		if (member != null) {
			member.onDeath(event.source.getEntity() instanceof EntityPlayer player ? player : null);
		}
	}
}
