package ganymedes01.etfuturum.world.portal;

import ganymedes01.etfuturum.api.event.EnterEndGatewayEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

import java.util.List;

/**
 * How entities get from one End gateway to another, in the same world.
 */
public final class GatewayTravel {

	private static final float PEARL_DAMAGE = 5;

	private GatewayTravel() {
	}

	/**
	 * Moves an entity together with everyone on it.
	 *
	 * @param y Of the feet
	 */
	public static void travel(Entity entity, double x, double y, double z) {
		List<Entity> riders = PortalRide.dismount(entity);
		entity.timeUntilPortal = entity.getPortalCooldown();
		entity.fallDistance = 0;
		if (entity instanceof EntityPlayerMP player) {
			player.setPositionAndUpdate(x, y, z);
			MinecraftForge.EVENT_BUS.post(new EnterEndGatewayEvent(player));
		} else {
			entity.setLocationAndAngles(x, y, z, entity.rotationYaw, entity.rotationPitch);
			entity.worldObj.updateEntityWithOptionalForce(entity, false);
		}
		for (Entity rider : riders) {
			travel(rider, x, y, z);
		}
		if (!riders.isEmpty()) {
			PortalRide.addArrived(entity, riders);
		}
	}

	/**
	 * Whoever has thrown the pearl comes out as if it had landed there.
	 */
	public static void travel(EntityEnderPearl pearl, double x, double y, double z) {
		if (pearl.getThrower() instanceof EntityPlayerMP player && player.isEntityAlive() && player.worldObj == pearl.worldObj
				&& player.playerNetServerHandler.func_147362_b/*getNetworkManager*/().isChannelOpen()) {
			EnderTeleportEvent event = new EnderTeleportEvent(player, x, y, z, PEARL_DAMAGE);
			if (!MinecraftForge.EVENT_BUS.post(event)) {
				if (player.isRiding()) {
					player.mountEntity(null);
				}
				player.setPositionAndUpdate(event.targetX, event.targetY, event.targetZ);
				player.fallDistance = 0;
				player.attackEntityFrom(DamageSource.fall, event.attackDamage);
				MinecraftForge.EVENT_BUS.post(new EnterEndGatewayEvent(player));
			}
		}
		pearl.setDead();
	}
}
