package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.entities.EntityParrot;
import ganymedes01.etfuturum.network.ShoulderParrotsMessage;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Parrots that sit on a player are not in the world, they are part of the data of the player until they get off.
 */
public class ParrotShoulderHandler {

	public static final ParrotShoulderHandler INSTANCE = new ParrotShoulderHandler();

	private static final int MIN_RIDE_TICKS = 20;
	private static final int SOUND_CHANCE = 200;
	private static final float MAX_FALL_DISTANCE = 0.5F;

	private ParrotShoulderHandler() {
	}

	public static boolean isSpectating(EntityPlayer player) {
		return ConfigMixins.enableSpectatorMode && SpectatorMode.isSpectator(player);
	}

	public static boolean canCarryParrots(EntityPlayerMP player) {
		return !(player instanceof FakePlayer) && player.isEntityAlive() && player.onGround && !player.capabilities.isFlying && !player.isInWater() && !player.isRiding()
				&& !player.isPlayerSleeping() && !BlockPowderSnow.isInside(player) && !isSpectating(player);
	}

	public static boolean hasFreeShoulder(EntityPlayerMP player) {
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		return data.getShoulderParrot(EtFuturumPlayer.LEFT_SHOULDER) == null || data.getShoulderParrot(EtFuturumPlayer.RIGHT_SHOULDER) == null;
	}

	/**
	 * Takes the parrot out of the world if there is place for it.
	 */
	public static void sitOnShoulder(EntityPlayerMP player, EntityParrot parrot) {
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		int shoulder = data.getShoulderParrot(EtFuturumPlayer.LEFT_SHOULDER) == null ? EtFuturumPlayer.LEFT_SHOULDER : EtFuturumPlayer.RIGHT_SHOULDER;
		NBTTagCompound nbt = new NBTTagCompound();
		if (!hasFreeShoulder(player) || !canCarryParrots(player) || !parrot.writeToNBTOptional(nbt)) {
			return;
		}
		data.setShoulderParrot(shoulder, nbt);
		data.setShoulderTime(player.worldObj.getTotalWorldTime());
		parrot.setDead();
		sendToAll(player);
	}

	/**
	 * Puts the parrots back into the world. One that can't be there stays with the player.
	 */
	private static void release(EntityPlayerMP player) {
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		boolean changed = false;
		for (int shoulder = 0; shoulder < EtFuturumPlayer.SHOULDERS; shoulder++) {
			NBTTagCompound nbt = data.getShoulderParrot(shoulder);
			if (nbt != null && spawn(player, nbt)) {
				data.setShoulderParrot(shoulder, null);
				changed = true;
			}
		}
		data.setShoulderTime(player.worldObj.getTotalWorldTime());
		if (changed) {
			sendToAll(player);
		}
	}

	private static boolean spawn(EntityPlayerMP player, NBTTagCompound nbt) {
		Entity entity = EntityList.createEntityFromNBT(nbt, player.worldObj);
		if (entity == null) {
			return false;
		}
		entity.setLocationAndAngles(player.posX, player.boundingBox.minY + 0.7D, player.posZ, player.rotationYaw, 0);
		entity.motionX = entity.motionY = entity.motionZ = 0;
		entity.fallDistance = 0;
		if (entity instanceof EntityParrot parrot) {
			parrot.setTamed(true);
			parrot.func_152115_b/*setOwnerId*/(player.getUniqueID().toString());
		}
		return player.worldObj.spawnEntityInWorld(entity);
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP player) || !player.isEntityAlive()) {
			return;
		}
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		if (!data.hasShoulderParrots()) {
			return;
		}
		for (int shoulder = 0; shoulder < EtFuturumPlayer.SHOULDERS; shoulder++) {
			if (data.getShoulderParrot(shoulder) != null && player.getRNG().nextInt(SOUND_CHANCE) == 0) {
				EntityParrot.playShoulderSound(player);
			}
		}
		if (player.fallDistance > MAX_FALL_DISTANCE || player.isInWater() || player.capabilities.isFlying || player.isPlayerSleeping() || BlockPowderSnow.isInside(player)) {
			releaseAfterMinimum(player, data);
		}
	}

	private static void releaseAfterMinimum(EntityPlayerMP player, EtFuturumPlayer data) {
		//The time is lower than the last one if the player is in another world now
		long ticks = player.worldObj.getTotalWorldTime() - data.getShoulderTime();
		if (ticks < 0 || ticks >= MIN_RIDE_TICKS) {
			release(player);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onHurt(LivingHurtEvent event) {
		if (event.entityLiving instanceof EntityPlayerMP player) {
			EtFuturumPlayer data = EtFuturumPlayer.get(player);
			if (data.hasShoulderParrots()) {
				releaseAfterMinimum(player, data);
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeath(LivingDeathEvent event) {
		if (event.entityLiving instanceof EntityPlayerMP player && EtFuturumPlayer.get(player).hasShoulderParrots()) {
			release(player);
		}
	}

	/* Clients only know what they are told. A player that comes into view is new to them. */

	private static ShoulderParrotsMessage createMessage(EntityPlayer player) {
		EtFuturumPlayer data = EtFuturumPlayer.get(player);
		return new ShoulderParrotsMessage(player.getEntityId(), getVariant(data.getShoulderParrot(EtFuturumPlayer.LEFT_SHOULDER)), getVariant(data.getShoulderParrot(EtFuturumPlayer.RIGHT_SHOULDER)));
	}

	private static int getVariant(NBTTagCompound parrot) {
		return parrot == null ? EtFuturumPlayer.NO_PARROT : EntityParrot.Variant.byId(parrot.getInteger("Variant")).ordinal();
	}

	private static void sendToAll(EntityPlayerMP player) {
		ShoulderParrotsMessage message = createMessage(player);
		sendTo(message, player);
		for (EntityPlayer watcher : ((WorldServer) player.worldObj).getEntityTracker().getTrackingPlayers(player)) {
			sendTo(message, watcher);
		}
	}

	private static void sendTo(ShoulderParrotsMessage message, EntityPlayer receiver) {
		if (receiver instanceof EntityPlayerMP player && player.playerNetServerHandler != null && !(player instanceof FakePlayer)) {
			EtFuturum.networkWrapper.sendTo(message, player);
		}
	}

	private static void sendToSelf(EntityPlayer player) {
		if (EtFuturumPlayer.get(player).hasShoulderParrots()) {
			sendTo(createMessage(player), player);
		}
	}

	@SubscribeEvent
	public void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.target instanceof EntityPlayer target && EtFuturumPlayer.get(target).hasShoulderParrots()) {
			sendTo(createMessage(target), event.entityPlayer);
		}
	}

	@SubscribeEvent
	public void onLogin(PlayerLoggedInEvent event) {
		sendToSelf(event.player);
	}

	@SubscribeEvent
	public void onRespawn(PlayerRespawnEvent event) {
		sendToSelf(event.player);
	}

	@SubscribeEvent
	public void onChangeDimension(PlayerChangedDimensionEvent event) {
		sendToSelf(event.player);
	}
}
