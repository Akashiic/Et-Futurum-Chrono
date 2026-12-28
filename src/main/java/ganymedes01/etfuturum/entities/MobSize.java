package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;

import java.util.HashMap;
import java.util.Map;

/**
 * The sizes that mobs have in newer versions, and how high their eyes are. Only for these exact classes: what another mod derives from
 * them keeps its own size.
 */
public final class MobSize {

	private static final Map<Class<?>, MobSize> SIZES = new HashMap<>();
	private static final float BABY_SCALE = 0.5F;
	private static final float TOLERANCE = 0.01F;

	private static final Box BABY_ZOMBIE = new Box(0.49F, 0.98F, 0.775F);
	private static final Box BABY_COW = new Box(0.45F, 0.7F, 0.69F);
	private static final Box BABY_CAT = new Box(0.3F, 0.35F, 0.34375F);
	private static final Box BABY_HOGLIN = new Box(0.75F, 0.85F, 0.625F);

	/** MixinEntitySkeleton_WitherSize makes it this large. */
	private static final Box WITHER_SKELETON = new Box(0.7F, 2.4F, 2.1F);

	/** What its own code asks for. */
	private final float oldWidth;
	private final float oldHeight;
	private final Box adult;
	private final Box baby;

	private MobSize(float oldWidth, float oldHeight, Box adult, Box baby) {
		this.oldWidth = oldWidth;
		this.oldHeight = oldHeight;
		this.adult = adult;
		this.baby = baby;
	}

	static {
		if (ConfigEntities.enableModernMobSizes) {
			add(EntityBat.class, 0.5F, 0.9F, 0.45F);
			add(EntityBlaze.class, 0.6F, 1.8F, 1.53F);
			add(EntityCaveSpider.class, 0.7F, 0.5F, 0.45F);
			add(EntityChicken.class, 0.3F, 0.7F, new Box(0.4F, 0.7F, 0.644F), new Box(0.3F, 0.4F, 0.28125F));
			add(EntityCow.class, 0.9F, 1.3F, new Box(0.9F, 1.4F, 1.3F), BABY_COW);
			add(EntityCreeper.class, 0.6F, 1.8F, new Box(0.6F, 1.7F, 1.445F), null);
			add(EntityEnderman.class, 0.6F, 2.9F, 2.55F);
			add(EntityGhast.class, 4, 4, 2.6F);
			add(EntityGiantZombie.class, 3.6F, 10.8F, new Box(3.6F, 12, 10.44F), null);
			add(EntityHorse.class, 1.4F, 1.6F, 1.52F);
			add(EntityIronGolem.class, 1.4F, 2.9F, new Box(1.4F, 2.7F, 2.295F), null);
			add(EntityMooshroom.class, 0.9F, 1.3F, new Box(0.9F, 1.4F, 1.3F), BABY_COW);
			add(EntityOcelot.class, 0.6F, 0.8F, new Box(0.6F, 0.7F, 0.595F), BABY_CAT);
			add(EntityPig.class, 0.9F, 0.9F, new Box(0.9F, 0.9F, 0.765F), new Box(0.45F, 0.45F, 0.40625F));
			add(EntitySheep.class, 0.9F, 1.3F, new Box(0.9F, 1.3F, 1.235F), new Box(0.45F, 0.65F, 0.65625F));
			add(EntitySilverfish.class, 0.3F, 0.7F, new Box(0.4F, 0.3F, 0.13F), null);
			add(EntitySkeleton.class, 0.6F, 1.8F, new Box(0.6F, 1.99F, 1.74F), null);
			add(EntitySlime.class, 0.6F, 0.6F, new Box(0.52F, 0.52F, 0.325F), null);
			add(EntitySnowman.class, 0.4F, 1.8F, new Box(0.7F, 1.9F, 1.7F), null);
			add(EntitySpider.class, 1.4F, 0.9F, 0.65F);
			add(EntitySquid.class, 0.95F, 0.95F, new Box(0.8F, 0.8F, 0.4F), new Box(0.5F, 0.5F, 0.37F));
			add(EntityVillager.class, 0.6F, 1.8F, new Box(0.6F, 1.95F, 1.62F), new Box(0.49F, 0.98F, 0.63F));
			add(EntityWitch.class, 0.6F, 1.8F, new Box(0.6F, 1.95F, 1.62F), null);
			add(EntityWither.class, 0.9F, 4, new Box(0.9F, 3.5F, 2.975F), null);
			add(EntityWolf.class, 0.6F, 0.8F, new Box(0.6F, 0.85F, 0.68F), new Box(0.3F, 0.425F, 0.34375F));
			add(EntityZombie.class, 0.6F, 1.8F, new Box(0.6F, 1.95F, 1.74F), BABY_ZOMBIE);
			if (ConfigEntities.enableModernMagmaCubes) {
				add(EntityMagmaCube.class, 0.52F, 0.52F, 0.325F);
			}
		}

		// These are of newer versions anyway, but some of them start out with the size of an old mob
		add(EntityBogged.class, 0.6F, 1.8F, new Box(0.6F, 1.99F, 1.74F), null);
		add(EntityParched.class, 0.6F, 1.8F, new Box(0.6F, 1.99F, 1.74F), null);
		add(EntityStray.class, 0.6F, 1.8F, new Box(0.6F, 1.99F, 1.74F), null);
		add(EntityDrowned.class, 0.6F, 1.8F, new Box(0.6F, 1.95F, 1.74F), BABY_ZOMBIE);
		add(EntityFrostbite.class, 0.6F, 1.8F, new Box(0.6F, 1.95F, 1.74F), BABY_ZOMBIE);
		add(EntityHusk.class, 0.6F, 1.8F, new Box(0.6F, 1.95F, 1.74F), new Box(0.49F, 0.98F, 0.825F));
		add(EntityZombieVillager.class, 0.6F, 1.8F, new Box(0.6F, 1.95F, 1.74F), new Box(0.49F, 0.98F, 0.67F));
		add(EntityBrownMooshroom.class, 0.9F, 1.3F, new Box(0.9F, 1.4F, 1.3F), BABY_COW);
		add(EntityNewSnowGolem.class, 0.4F, 1.8F, new Box(0.7F, 1.9F, 1.7F), null);
		add(EntityCat.class, 0.6F, 0.8F, new Box(0.6F, 0.7F, 0.35F), BABY_CAT);
		add(EntityGoat.class, 0.9F, 1.3F, new Box(0.9F, 1.3F, 1.105F), new Box(0.45F, 0.65F, 0.59375F));
		add(EntityFox.class, 0.6F, 0.7F, new Box(0.6F, 0.7F, 0.4F), new Box(0.36F, 0.42F, 0.34375F));
		add(EntityHoglin.class, 1.3964844F, 1.4F, new Box(1.3964844F, 1.4F, 1.19F), BABY_HOGLIN);
		add(EntityZoglin.class, 1.3964844F, 1.4F, new Box(1.3964844F, 1.4F, 1.19F), BABY_HOGLIN);
		add(EntityLlama.class, 0.9F, 1.87F, 1.7765F);
		add(EntityTraderLlama.class, 0.9F, 1.87F, 1.7765F);
		add(EntityPanda.class, 1.3F, 1.25F, new Box(1.3F, 1.25F, 1.0625F), new Box(0.65F, 0.625F, 0.28125F));
		add(EntityParrot.class, 0.5F, 0.9F, 0.54F);
		add(EntityPolarBear.class, 1.4F, 1.4F, new Box(1.4F, 1.4F, 1.19F), new Box(0.7F, 0.7F, 0.34375F));
		add(EntitySniffer.class, 1.9F, 1.75F, 1.05F);
		add(EntityTadpole.class, 0.4F, 0.3F, 0.195F);
		add(EntityVex.class, 0.4F, 0.8F, 0.51875F);
		add(EntityWanderingTrader.class, 0.6F, 1.95F, 1.62F);
	}

	private static void add(Class<? extends Entity> type, float width, float height, float eyeHeight) {
		add(type, width, height, new Box(width, height, eyeHeight), null);
	}

	private static void add(Class<? extends Entity> type, float oldWidth, float oldHeight, Box adult, Box baby) {
		SIZES.put(type, new MobSize(oldWidth, oldHeight, adult, baby));
	}

	/**
	 * @return The size of a mob that never sets it, or null if it does or keeps the old one
	 */
	public static Box getDefault(Entity mob) {
		MobSize size = SIZES.get(ModernMobs.getType(mob));
		return size != null && size.oldWidth == mob.width && size.oldHeight == mob.height ? size.adult : null;
	}

	/**
	 * @return What to use in place of this size, or null to keep it, like that of a villager that sleeps
	 */
	public static Box get(Entity mob, float width, float height) {
		MobSize size = SIZES.get(ModernMobs.getType(mob));
		if (size == null) {
			return null;
		}
		if (width == WITHER_SKELETON.width && height == WITHER_SKELETON.height && mob instanceof EntitySkeleton) {
			return WITHER_SKELETON;
		}
		float scale = width / size.oldWidth;
		if (Math.abs(height / size.oldHeight - scale) > TOLERANCE) {
			return size.baby != null && width == size.baby.width && height == size.baby.height ? size.baby : null;
		}
		if (size.baby != null && (Math.abs(scale - BABY_SCALE) < TOLERANCE || width == size.baby.width)) {
			return size.baby;
		}
		return Math.abs(scale - 1) < TOLERANCE ? size.adult : new Box(size.adult.width * scale, size.adult.height * scale, size.adult.eyeHeight * scale);
	}

	public static final class Box {

		public final float width;
		public final float height;
		public final float eyeHeight;

		private Box(float width, float height, float eyeHeight) {
			this.width = width;
			this.height = height;
			this.eyeHeight = eyeHeight;
		}
	}
}
