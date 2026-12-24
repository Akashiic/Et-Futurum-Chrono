package ganymedes01.etfuturum.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

/**
 * The server pushes players away from mobs and each other, but only the client of the player can move it.
 */
public final class PlayerPushing {

	public static final PlayerPushing INSTANCE = new PlayerPushing();

	private static final double STRENGTH = 0.05D;
	private static final double MIN_DISTANCE = 0.01D;

	private PlayerPushing() {
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		Minecraft mc = Minecraft.getMinecraft();
		EntityPlayer player = mc.thePlayer;
		if (event.phase != TickEvent.Phase.END || player == null || mc.theWorld == null || mc.isGamePaused() || !canBePushed(player)) {
			return;
		}
		for (Object entity : mc.theWorld.getEntitiesWithinAABBExcludingEntity(player, player.boundingBox)) {
			if (entity instanceof EntityLivingBase pusher && canPush(pusher) && getVehicle(pusher) != getVehicle(player)) {
				push(player, pusher);
			}
		}
	}

	private static boolean canBePushed(EntityPlayer player) {
		return player.isEntityAlive() && !player.noClip && !player.isOnLadder() && !player.isPlayerSleeping() && player.riddenByEntity == null
				&& !SpectatorMode.isSpectator(player);
	}

	private static boolean canPush(EntityLivingBase pusher) {
		return pusher.canBePushed() && !pusher.noClip && !(pusher instanceof EntityBat) && !(pusher instanceof EntityPlayer other && SpectatorMode.isSpectator(other));
	}

	private static Entity getVehicle(Entity entity) {
		while (entity.ridingEntity != null) {
			entity = entity.ridingEntity;
		}
		return entity;
	}

	private static void push(EntityPlayer player, Entity pusher) {
		double x = player.posX - pusher.posX;
		double z = player.posZ - pusher.posZ;
		double distance = MathHelper.abs_max(x, z);
		if (distance < MIN_DISTANCE) {
			return;
		}
		double root = Math.sqrt(distance);
		double strength = STRENGTH * Math.min(1, 1 / root) / root;
		player.addVelocity(x * strength, 0, z * strength);
	}
}
