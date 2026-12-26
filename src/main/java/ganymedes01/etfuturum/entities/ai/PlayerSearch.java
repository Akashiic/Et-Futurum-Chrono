package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import java.util.List;
import java.util.function.Predicate;

/**
 * Finds the nearest player that a mob would attack. Unlike the one of the world, it goes on to the next player if the nearest one does not match.
 */
public final class PlayerSearch {

	private PlayerSearch() {
	}

	/**
	 * @param filter Only gets those that are in range, so it may check if the mob sees them
	 */
	@SuppressWarnings("unchecked")
	public static EntityPlayer findNearest(Entity mob, double range, Predicate<EntityPlayer> filter) {
		EntityPlayer nearest = null;
		double nearestDistance = Double.MAX_VALUE;
		for (EntityPlayer player : (List<EntityPlayer>) mob.worldObj.playerEntities) {
			if (!isAttackable(player)) {
				continue;
			}
			double distance = mob.getDistanceSqToEntity(player);
			double visibleRange = range * getVisibility(player);
			if (distance < nearestDistance && distance < visibleRange * visibleRange && filter.test(player)) {
				nearest = player;
				nearestDistance = distance;
			}
		}
		return nearest;
	}

	public static boolean isAttackable(EntityPlayer player) {
		return player.isEntityAlive() && !player.capabilities.disableDamage;
	}

	private static double getVisibility(EntityPlayer player) {
		double visibility = player.isSneaking() ? 0.8D : 1;
		if (player.isInvisible()) {
			visibility *= 0.7D * Math.max(0.1F, player.getArmorVisibility());
		}
		return visibility;
	}
}
