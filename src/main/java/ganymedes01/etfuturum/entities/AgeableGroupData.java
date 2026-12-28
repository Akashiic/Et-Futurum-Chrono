package ganymedes01.etfuturum.entities;

import com.google.common.collect.ImmutableSet;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;

import java.util.Set;

/**
 * Remembers how many animals of a group have spawned, because the first one is never a baby.
 */
public class AgeableGroupData implements IEntityLivingData {

	private static final int BABY_AGE = -24000;
	private static final float DEFAULT_BABY_CHANCE = 0.05F;
	/** Those that don't bring data of their own. */
	private static final Set<Class<? extends EntityAgeable>> DEFAULT_ANIMALS = ImmutableSet.of(EntityCow.class, EntityMooshroom.class, EntityPig.class, EntitySheep.class, EntityChicken.class,
			EntityWolf.class, EntityBee.class, EntityArmadillo.class, EntityTurtle.class, EntityNautilus.class);

	private final float babyChance;
	private int size;

	protected AgeableGroupData(float babyChance) {
		this.babyChance = babyChance;
	}

	/**
	 * For all animals at the start of onSpawnWithEgg.
	 *
	 * @return The group, if the animal doesn't have to join one by itself
	 */
	public static IEntityLivingData joinByType(EntityAgeable animal, IEntityLivingData group) {
		if (animal.getClass() == EntityOcelot.class) {
			return join(animal, group, 1);
		}
		return DEFAULT_ANIMALS.contains(animal.getClass()) ? join(animal, group, DEFAULT_BABY_CHANCE) : group;
	}

	/**
	 * Adds an animal to its group, and makes it a baby by chance. Call it at the end of onSpawnWithEgg.
	 *
	 * @param group      The group the animal belongs to, or null if it is the first one
	 * @param babyChance How likely each animal after the first one is a baby
	 * @return What onSpawnWithEgg has to return
	 */
	public static IEntityLivingData join(EntityAgeable animal, IEntityLivingData group, float babyChance) {
		AgeableGroupData data = group instanceof AgeableGroupData ageableGroup ? ageableGroup : new AgeableGroupData(babyChance);
		if (data.size > 0 && animal.getRNG().nextFloat() <= data.babyChance) {
			animal.setGrowingAge(BABY_AGE);
		}
		data.size++;
		return data;
	}
}
