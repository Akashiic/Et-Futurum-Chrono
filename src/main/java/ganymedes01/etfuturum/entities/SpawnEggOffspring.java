package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.world.RegionalDifficulty;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

/**
 * The babies that appear when the spawn egg of a mob is used on it.
 */
public class SpawnEggOffspring {

	private static final int BABY_AGE = -24000;
	private static final float PICK_UP_CHANCE = 0.55F;

	private SpawnEggOffspring() {
	}

	/**
	 * Eggs that the game would have used on a relative, like those of cows on mooshrooms, do nothing.
	 *
	 * @return Whether the click is over
	 */
	public static boolean use(EntityLiving mob, EntityPlayer player, ItemStack egg) {
		if (!isEggOf(egg, mob) || !hasBabies(mob)) {
			return false;
		}
		if (mob.worldObj.isRemote) {
			return true;
		}
		EntityLiving baby = create(mob, player);
		if (baby == null) {
			return false;
		}
		baby.setLocationAndAngles(mob.posX, mob.boundingBox.minY, mob.posZ, 0, 0);
		if (egg.hasDisplayName()) {
			baby.setCustomNameTag(egg.getDisplayName());
		}
		mob.worldObj.spawnEntityInWorld(baby);
		if (!player.capabilities.isCreativeMode) {
			egg.stackSize--;
		}
		return true;
	}

	/**
	 * @return If the mob itself still has to handle the egg
	 */
	public static boolean isLeftToMob(ItemStack stack) {
		return stack != null && stack.getItem() == Items.spawn_egg && !ConfigEntities.enableModernTagsAndEggs;
	}

	private static boolean hasBabies(EntityLiving mob) {
		return mob instanceof EntityAgeable || mob instanceof EntityZombie || mob instanceof EntityPiglin || mob instanceof EntityZoglin;
	}

	/**
	 * The egg belongs to the closest class with an egg, because some mobs are only another kind of one that has it.
	 */
	private static boolean isEggOf(ItemStack egg, EntityLiving mob) {
		if (mob instanceof EntityHorse horse && mob.getClass() == EntityHorse.class && horse.getHorseType() != 0) {
			return false;
		}
		Class<?> eggType = EntityList.getClassFromID(egg.getItemDamage());
		if (eggType == null) {
			return false;
		}
		Class<?> closest = null;
		for (Object id : EntityList.entityEggs.keySet()) {
			Class<?> type = EntityList.getClassFromID((Integer) id);
			if (type != null && type.isInstance(mob) && (closest == null || closest.isAssignableFrom(type))) {
				closest = type;
			}
		}
		return closest == eggType;
	}

	private static EntityLiving create(EntityLiving mob, EntityPlayer player) {
		if (mob instanceof EntityAgeable parent) {
			EntityAgeable baby = parent.createChild(parent);
			if (baby != null) {
				baby.setGrowingAge(BABY_AGE);
				if (baby instanceof EntityFox fox) {
					fox.trust(player);
				}
			}
			return baby;
		}
		if (!(EntityList.createEntityByName(EntityList.getEntityString(mob), mob.worldObj) instanceof EntityLiving baby)) {
			return null;
		}
		if (baby instanceof EntityZombie zombie) {
			zombie.setChild(true);
			zombie.setCanPickUpLoot(mob.getRNG().nextFloat() < PICK_UP_CHANCE * RegionalDifficulty.getSpecialMultiplier(mob.worldObj, MathHelper.floor_double(mob.posX), MathHelper.floor_double(mob.posZ)));
		} else if (baby instanceof EntityPiglin piglin) {
			piglin.setChild(true);
		} else if (baby instanceof EntityZoglin zoglin) {
			zoglin.setChild(true);
		}
		return baby;
	}
}
