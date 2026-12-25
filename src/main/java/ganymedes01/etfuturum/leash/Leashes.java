package ganymedes01.etfuturum.leash;

import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Leads of mobs and boats. Mobs keep theirs where 1.7.10 has it, boats have a {@link BoatLeash}.
 */
public class Leashes {

	public static final double MAX_DISTANCE = 12;
	private static final double SEARCH_RANGE = 16;

	private Leashes() {
	}

	/**
	 * @return What the other end of the lead is tied to, or null
	 */
	public static Entity getHolder(Entity entity) {
		if (entity instanceof EntityLiving living) {
			return living.getLeashed() ? living.getLeashedToEntity() : null;
		}
		return entity instanceof EntityNewBoat boat ? boat.getLeash().getHolder() : null;
	}

	/**
	 * @return If it is something that can have a lead at all
	 */
	public static boolean isLeashable(Entity entity) {
		if (entity.isDead) {
			return false;
		}
		return entity instanceof EntityNewBoat || entity instanceof EntityLiving living && !(living instanceof IMob) && (living.getLeashed() || living.allowLeashing());
	}

	public static void tie(Entity entity, Entity holder) {
		Entity previous = getHolder(entity);
		if (entity instanceof EntityLiving living) {
			living.setLeashedToEntity(holder, true);
		} else if (entity instanceof EntityNewBoat boat) {
			boat.getLeash().setHolder(holder);
		}
		if (entity.ridingEntity != null) {
			entity.mountEntity(null);
		}
		removeUnusedKnot(previous);
	}

	/**
	 * @param dropLead If the lead is dropped as an item
	 */
	public static void untie(Entity entity, boolean dropLead) {
		Entity previous = getHolder(entity);
		if (entity instanceof EntityLiving living) {
			living.clearLeashed(true, dropLead);
		} else if (entity instanceof EntityNewBoat boat) {
			boat.getLeash().clear(dropLead);
		}
		removeUnusedKnot(previous);
	}

	private static void removeUnusedKnot(Entity holder) {
		if (holder instanceof EntityLeashKnot && !holder.isDead && getTiedTo(holder).isEmpty()) {
			holder.setDead();
		}
	}

	/**
	 * @return All mobs and boats close to the holder that are tied to it
	 */
	public static List<Entity> getTiedTo(Entity holder) {
		List<Entity> tied = new ArrayList<>();
		for (Object entity : holder.worldObj.getEntitiesWithinAABBExcludingEntity(holder, holder.boundingBox.expand(SEARCH_RANGE, SEARCH_RANGE, SEARCH_RANGE))) {
			if (getHolder((Entity) entity) == holder) {
				tied.add((Entity) entity);
			}
		}
		return tied;
	}

	/**
	 * Ties everything that is tied to one entity to another one.
	 *
	 * @return If there was anything
	 */
	public static boolean move(Entity from, Entity to) {
		boolean moved = false;
		for (Entity entity : getTiedTo(from)) {
			if (entity != to && getDistance(entity, to) <= MAX_DISTANCE) {
				tie(entity, to);
				moved = true;
			}
		}
		return moved;
	}

	/**
	 * Ties everything the holder has to the fence.
	 */
	public static boolean moveToFence(Entity holder, World world, int x, int y, int z) {
		EntityLeashKnot knot = EntityLeashKnot.getKnotForBlock(world, x, y, z);
		boolean isNew = knot == null;
		if (getTiedTo(holder).isEmpty()) {
			return false;
		}
		if (isNew) {
			knot = EntityLeashKnot.func_110129_a/*createKnot*/(world, x, y, z);
		}
		boolean moved = move(holder, knot);
		if (moved && !isNew) {
			playSound(knot, "item.lead.tied");
		} else if (!moved && isNew) {
			knot.setDead();
		}
		return moved;
	}

	public static double getDistance(Entity entity, Entity holder) {
		double x = holder.posX - entity.posX;
		double y = holder.boundingBox.minY + holder.height / 2 - entity.boundingBox.minY - entity.height / 2;
		double z = holder.posZ - entity.posZ;
		return Math.sqrt(x * x + y * y + z * z);
	}

	/**
	 * @return The mob, player or boat that held a lead when the game was saved, if it is back
	 */
	public static Entity findHolder(Entity entity, UUID uuid) {
		for (Object holder : entity.worldObj.getEntitiesWithinAABBExcludingEntity(entity, entity.boundingBox.expand(SEARCH_RANGE, SEARCH_RANGE, SEARCH_RANGE))) {
			if ((holder instanceof EntityLivingBase || holder instanceof EntityNewBoat) && ((Entity) holder).getUniqueID().equals(uuid)) {
				return (Entity) holder;
			}
		}
		return null;
	}

	static void playSound(Entity entity, String sound) {
		if (ConfigSounds.leashSounds) {
			entity.playSound(Reference.MCAssetVer + ":" + sound, 1, 1);
		}
	}
}
