package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;

/**
 * How high the seats of mobs and vehicles are above their feet, and how far below the seat the feet of a rider are.
 */
public final class RidingHeights {

	private static final double PLAYER_LEGS = 0.6D;
	/** Minecarts are stored higher than where their wheels are. */
	private static final double MINECART_SEAT = -0.25D;

	private RidingHeights() {
	}

	/**
	 * @param original What the game uses, vehicles of this mod and other ones know their own height
	 */
	public static double getSeat(Entity vehicle, double original) {
		if (!ModernMobs.isKnown(vehicle)) {
			return original;
		}
		boolean isChild = vehicle instanceof EntityLivingBase living && living.isChild();
		if (vehicle instanceof EntityMinecart) {
			return MINECART_SEAT;
		} else if (vehicle instanceof EntityChicken) {
			return isChild ? 0.375D : 0.7D;
		} else if (vehicle instanceof EntitySpider) {
			return vehicle.getClass() == EntitySpider.class ? 0.765D : vehicle.height;
		} else if (vehicle instanceof EntityPig) {
			return isChild ? 0.5D : 0.86875D;
		} else if (vehicle instanceof EntityCow) {
			return isChild ? 0.75D : 1.36875D;
		} else if (vehicle instanceof EntitySheep) {
			return isChild ? 0.5625D : 1.2375D;
		} else if (vehicle instanceof EntityWolf) {
			return isChild ? 0.4375D : 0.81875D;
		} else if (vehicle instanceof EntityOcelot) {
			return isChild ? 0.3125D : 0.6375D;
		} else if (vehicle instanceof EntityHoglin || vehicle instanceof EntityZoglin) {
			return isChild ? 0.875D : 1.49375D;
		} else if (vehicle.getClass() == EntityHorse.class) {
			return getHorseSeat(((EntityHorse) vehicle).getHorseType(), isChild);
		}
		return original;
	}

	private static double getHorseSeat(int type, boolean isChild) {
		return switch (type) {
			case 1 -> isChild ? 0.765625D : 1.1125D;
			case 2 -> isChild ? 0.815625D : 1.2125D;
			case 3, 4 -> isChild ? 0.945D : 1.31875D;
			default -> isChild ? 1.0325D : 1.44375D;
		};
	}

	/**
	 * Use it instead of {@link Entity#getYOffset()}.
	 *
	 * @return What to add to the height of the seat for the position of the rider
	 */
	public static double getRiderOffset(Entity rider, Entity vehicle) {
		if (rider instanceof EntityPlayer) {
			return ModernMobs.isKnown(vehicle) ? rider.yOffset - PLAYER_LEGS : rider.getYOffset();
		}
		return ModernMobs.isKnown(rider) ? rider.yOffset - getLegs(rider, vehicle) : rider.getYOffset();
	}

	private static double getLegs(Entity rider, Entity vehicle) {
		boolean isChild = ((rider instanceof EntityLivingBase living) && living.isChild());
		if (rider instanceof EntityZombie || rider instanceof EntityAbstractPiglin) {
			boolean isVillager = rider instanceof EntityZombie zombie && !(rider instanceof EntityPigZombie) && zombie.isVillager();
			return !isChild ? 0.7D : isVillager ? 0.125D : 0.1875D;
		} else if (rider instanceof EntitySkeleton skeleton) {
			return skeleton.getSkeletonType() == 1 ? 0.875D : 0.7D;
		} else if (rider instanceof EntityIllager) {
			return 0.6D;
		} else if (rider instanceof EntitySpider) {
			return vehicle.width > rider.width ? 0 : rider.getClass() == EntitySpider.class ? 0.3125D : 0.21875D;
		} else if (rider instanceof EntityGiantZombie) {
			return 3.75D;
		} else if (rider instanceof EntityGhast || rider instanceof EntityHappyGhast) {
			return -0.5D;
		} else if (rider instanceof EntityVex || rider instanceof EntityAllay) {
			return -0.04D;
		}
		return rider instanceof EntityPhantom ? 0.125D : 0;
	}
}
