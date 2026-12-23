package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;

/**
 * The mobs that hatch from blocks. Et Futurum doesn't have them yet, so the config decides which entity takes their place. The blocks stay in their
 * last stage as long as there is none.
 */
public enum HatchedMob {
	TADPOLE,
	TURTLE,
	SNIFFER,
	HAPPY_GHAST;

	private static final int BABY_AGE = -24000;

	private String getEntityName() {
		return switch (this) {
			case TADPOLE -> ConfigEntities.frogspawnMob;
			case TURTLE -> ConfigEntities.turtleEggMob;
			case SNIFFER -> ConfigEntities.snifferEggMob;
			case HAPPY_GHAST -> ConfigEntities.driedGhastMob;
		};
	}

	public boolean isAvailable() {
		return EntityList.stringToClassMapping.containsKey(getEntityName());
	}

	public boolean isInstance(Entity entity) {
		return getEntityName().equals(EntityList.getEntityString(entity));
	}

	/**
	 * Spawns a baby, or a normal one if there are no babies of it.
	 */
	public void spawn(World world, double x, double y, double z, float yaw) {
		Entity entity = EntityList.createEntityByName(getEntityName(), world);
		if (entity == null) {
			return;
		}
		entity.setLocationAndAngles(x, y, z, yaw, 0);
		if (entity instanceof EntityLiving living) {
			living.rotationYawHead = yaw;
			living.renderYawOffset = yaw;
			living.onSpawnWithEgg(null);
			living.func_110163_bv/*enablePersistence*/();
		}
		if (entity instanceof EntityAgeable ageable) {
			ageable.setGrowingAge(BABY_AGE);
		}
		world.spawnEntityInWorld(entity);
	}
}
