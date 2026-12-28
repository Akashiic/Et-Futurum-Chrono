package ganymedes01.etfuturum.entities.ai.walking;

import ganymedes01.etfuturum.entities.EntityAbstractPiglin;
import ganymedes01.etfuturum.entities.EntityBreeze;
import ganymedes01.etfuturum.entities.EntityCopperGolem;
import ganymedes01.etfuturum.entities.EntityCreaking;
import ganymedes01.etfuturum.entities.EntityDrowned;
import ganymedes01.etfuturum.entities.EntityFox;
import ganymedes01.etfuturum.entities.EntityFrog;
import ganymedes01.etfuturum.entities.EntityFrostbite;
import ganymedes01.etfuturum.entities.EntityGoat;
import ganymedes01.etfuturum.entities.EntityLlama;
import ganymedes01.etfuturum.entities.EntityRavager;
import ganymedes01.etfuturum.entities.EntitySniffer;
import ganymedes01.etfuturum.entities.EntityTurtle;
import ganymedes01.etfuturum.entities.EntityWarden;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;

/**
 * What the mobs of newer versions think of the places they can walk to.
 */
final class WalkingCosts {

	private static final float NEVER = -1;
	private static final float RELUCTANTLY = 8;
	private static final float VERY_RELUCTANTLY = 16;

	private WalkingCosts() {
	}

	/**
	 * How far ways can be if it sees less than that.
	 */
	static float getMinRange(EntityLiving mob) {
		if (mob instanceof EntityVillager || mob instanceof EntityCopperGolem) {
			return 48;
		} else if (mob instanceof EntityLlama) {
			return 40;
		}
		return mob instanceof EntityFox ? 32 : 16;
	}

	static void fill(float[] costs, EntityLiving mob) {
		for (GroundType type : GroundType.VALUES) {
			costs[type.ordinal()] = type.cost;
		}
		if (mob instanceof EntityAnimal || mob instanceof EntityVillager || mob instanceof EntityAbstractPiglin || mob instanceof EntityCopperGolem) {
			set(costs, GroundType.FIRE_IN_NEIGHBOR, VERY_RELUCTANTLY);
			set(costs, GroundType.FIRE, NEVER);
		}
		if (mob instanceof EntityAnimal) {
			fillForAnimal(costs, (EntityAnimal) mob);
		} else {
			fillForOthers(costs, mob);
		}
	}

	private static void fillForAnimal(float[] costs, EntityAnimal animal) {
		if (animal instanceof EntityChicken || animal instanceof EntityTurtle) {
			set(costs, GroundType.WATER, 0);
		} else if (animal instanceof EntityFox) {
			set(costs, GroundType.DAMAGING_IN_NEIGHBOR, 0);
			set(costs, GroundType.DAMAGING, 0);
		} else if (animal instanceof EntityWolf || animal instanceof EntityGoat) {
			set(costs, GroundType.ON_TOP_OF_POWDER_SNOW, NEVER);
		} else if (animal instanceof EntityFrog) {
			set(costs, GroundType.WATER, 4);
			set(costs, GroundType.DROP_DOWN, NEVER);
		} else if (animal instanceof EntitySniffer) {
			set(costs, GroundType.WATER, animal.isBurning() || animal.isInWater() ? 0 : NEVER);
			set(costs, GroundType.ON_TOP_OF_POWDER_SNOW, NEVER);
			set(costs, GroundType.DAMAGE_CAUTIOUS, NEVER);
		}
		//They stop to avoid it while they follow their owner or burn
		if ((animal instanceof EntityWolf || animal instanceof EntityOcelot) && !((EntityTameable) animal).getNavigator().getAvoidsWater()) {
			set(costs, GroundType.WATER, 0);
		}
	}

	private static void fillForOthers(float[] costs, EntityLiving mob) {
		if (mob instanceof EntityEnderman) {
			set(costs, GroundType.WATER, NEVER);
		} else if (mob instanceof EntityBlaze) {
			set(costs, GroundType.WATER, NEVER);
			set(costs, GroundType.LAVA, RELUCTANTLY);
			fillForFireproof(costs);
		} else if (mob instanceof EntityPigZombie || mob instanceof EntitySkeleton && ((EntitySkeleton) mob).getSkeletonType() == 1) {
			set(costs, GroundType.LAVA, RELUCTANTLY);
		} else if (mob instanceof EntityWarden || mob instanceof EntityCreaking) {
			set(costs, GroundType.DAMAGING, RELUCTANTLY);
			set(costs, GroundType.POWDER_SNOW, RELUCTANTLY);
			set(costs, GroundType.LAVA, RELUCTANTLY);
			fillForFireproof(costs);
			if (mob instanceof EntityWarden) {
				set(costs, GroundType.UNPASSABLE_RAIL, 0);
			}
		} else if (mob instanceof EntityCopperGolem) {
			set(costs, GroundType.DAMAGING_IN_NEIGHBOR, VERY_RELUCTANTLY);
		} else if (mob instanceof EntityDrowned) {
			set(costs, GroundType.WATER, 0);
		} else if (mob instanceof EntityFrostbite) {
			set(costs, GroundType.POWDER_SNOW, 0);
		} else if (mob instanceof EntityBreeze) {
			set(costs, GroundType.ON_TOP_OF_DROP_DOWN, NEVER);
			set(costs, GroundType.FIRE, NEVER);
		} else if (mob instanceof EntityRavager) {
			set(costs, GroundType.LEAVES, 0);
		}
	}

	private static void fillForFireproof(float[] costs) {
		set(costs, GroundType.FIRE_IN_NEIGHBOR, 0);
		set(costs, GroundType.FIRE, 0);
	}

	private static void set(float[] costs, GroundType type, float cost) {
		costs[type.ordinal()] = cost;
	}
}
