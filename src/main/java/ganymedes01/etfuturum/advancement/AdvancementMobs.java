package ganymedes01.etfuturum.advancement;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityCamel;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;

import java.util.HashMap;
import java.util.Map;

/**
 * The names of mobs in newer versions, no matter if they are from vanilla or this mod.
 */
final class AdvancementMobs {

	private static final String PREFIX = Reference.MOD_ID + ".";
	/** Vanilla has some mobs that are several ones in newer versions, those are found by their type */
	private static final Map<String, String> VANILLA = new HashMap<>();
	private static final String[] HORSES = {"horse", "donkey", "mule", "zombie_horse", "skeleton_horse"};

	static {
		String[][] names = {{"Blaze", "blaze"}, {"CaveSpider", "cave_spider"}, {"Chicken", "chicken"}, {"Cow", "cow"}, {"Creeper", "creeper"}, {"EnderDragon", "ender_dragon"},
				{"Enderman", "enderman"}, {"EntityHorse", "horse"}, {"Ghast", "ghast"}, {"LavaSlime", "magma_cube"}, {"MushroomCow", "mooshroom"}, {"Ozelot", "ocelot"},
				{"Pig", "pig"}, {"PigZombie", "zombified_piglin"}, {"Sheep", "sheep"}, {"Silverfish", "silverfish"}, {"Skeleton", "skeleton"}, {"Slime", "slime"},
				{"Spider", "spider"}, {"Witch", "witch"}, {"WitherBoss", "wither"}, {"Wolf", "wolf"}, {"Zombie", "zombie"}};
		for (String[] name : names) {
			VANILLA.put(name[0], name[1]);
		}
	}

	private AdvancementMobs() {
	}

	/**
	 * @return Null if it isn't in newer versions, or if no advancement asks for it
	 */
	static String getName(Entity mob) {
		if (mob instanceof EntityHorse horse && !(mob instanceof EntityCamel)) {
			int type = horse.getHorseType();
			return type >= 0 && type < HORSES.length ? HORSES[type] : null;
		}
		String name = EntityList.getEntityString(mob);
		if (name == null) {
			return null;
		}
		if (name.startsWith(PREFIX)) {
			name = name.substring(PREFIX.length());
			return switch (name) {
				case "villager_zombie" -> "zombie_villager";
				case "brown_mooshroom" -> "mooshroom";
				default -> name;
			};
		}
		name = VANILLA.get(name);
		if ("skeleton".equals(name) && ((EntitySkeleton) mob).getSkeletonType() == 1) {
			return "wither_skeleton";
		}
		return "zombie".equals(name) && ((EntityZombie) mob).isVillager() ? "zombie_villager" : name;
	}

	/**
	 * @return If players can find it in this game
	 */
	static boolean exists(String name) {
		return switch (name) {
			case "wither_skeleton", "zombie_villager", "donkey", "mule" -> true;
			case "zombie_horse" -> ConfigEntities.enableZombieHorses;
			default -> VANILLA.containsValue(name) || EntityList.stringToClassMapping.containsKey(PREFIX + name);
		};
	}
}
