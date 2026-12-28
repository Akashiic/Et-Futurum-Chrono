package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.api.MultiBlockSoundRegistry;
import ganymedes01.etfuturum.api.mappings.BasicMultiBlockSound;
import ganymedes01.etfuturum.api.mappings.MultiBlockSoundContainer;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.client.sound.ModernSoundEvents;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.entities.EntityCamel;
import ganymedes01.etfuturum.entities.EntityCat;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.PlaySoundAtEntityEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;

/**
 * Gives mobs the sounds that newer versions have for them. The server picks what a mob sounds like, so this has to run there too.
 */
public class MobSoundHandler {

	public static final MobSoundHandler INSTANCE = new MobSoundHandler();

	private static final String[] CAT_VARIANTS = {"cat", "cat_royal"};
	private static final String[] CHICKEN_VARIANTS = {"chicken", "chicken_picky"};
	private static final String[] COW_VARIANTS = {"cow", "cow_moody"};
	private static final String[] PIG_VARIANTS = {"pig", "pig_big", "pig_mini"};
	private static final String[] WOLF_VARIANTS = {"wolf", "wolf_angry", "wolf_big", "wolf_cute", "wolf_grumpy", "wolf_puglin", "wolf_sad"};

	private static final int BEGGING_INTERVAL = 100;
	/**
	 * An iron golem looks more cracked below each of these parts of its health.
	 */
	private static final float[] CRACK_LEVELS = {0.75F, 0.5F, 0.25F};

	private static final int HORSE = 0;
	private static final int DONKEY = 1;
	private static final int MULE = 2;
	private static final int ZOMBIE_HORSE = 3;
	private static final int SKELETON_HORSE = 4;

	private MobSoundHandler() {
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onPlaySoundAtEntity(PlaySoundAtEntityEvent event) {
		if (event.name == null || event.entity == null || event.entity.worldObj == null) {
			return;
		}
		if (ConfigSounds.newBlockSounds && event.entity instanceof EntityLivingBase) {
			String fallSound = getFallSound(event.entity, event.name, event.pitch);
			if (fallSound != null) {
				event.name = fallSound;
				return;
			}
		}
		if (event.entity.worldObj.isRemote) {
			return;
		}
		String sound = getMobSound(event.entity, event.name);
		if (sound != null) {
			event.name = Reference.MCAssetVer + ":entity." + sound;
		}
	}

	/**
	 * Falling on a block plays its step sound, only at another pitch.
	 *
	 * @return null if the sound is not the one of a fall, or if the block doesn't have a different sound for it
	 */
	private static String getFallSound(Entity entity, String name, float pitch) {
		int x = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.posY - 0.20000000298023224D - entity.yOffset);
		int z = MathHelper.floor_double(entity.posZ);
		Block block = entity.worldObj.getBlock(x, y, z);
		Block.SoundType type = block.stepSound;
		if (type == null || pitch != type.getPitch() * 0.75F || !name.equals(type.getStepResourcePath())) {
			return null;
		}
		MultiBlockSoundContainer container = MultiBlockSoundRegistry.multiBlockSounds.get(block);
		if (container instanceof BasicMultiBlockSound sounds) {
			Block.SoundType other = sounds.getSoundType(entity.worldObj, x, y, z);
			if (other != null) {
				type = other;
			}
		}
		String sound = ModSounds.getFallSound(type);
		return sound.equals(name) ? null : sound;
	}

	/**
	 * @return the name of the event after "entity.", or null to keep the sound
	 */
	private static String getMobSound(Entity entity, String name) {
		if (entity instanceof EntityOcelot ocelot) {
			return getCatSound(ocelot, name);
		}
		if (entity instanceof EntityWolf wolf) {
			return getWolfSound(wolf, name);
		}
		if (entity instanceof EntityPig pig) {
			return getPigSound(pig, name);
		}
		if (entity instanceof EntityChicken chicken) {
			return getChickenSound(chicken, name);
		}
		if (entity instanceof EntityCow cow) {
			return getCowSound(cow, name);
		}
		if (entity instanceof EntityHorse horse && !(horse instanceof EntityCamel)) {
			return getHorseSound(horse, name);
		}
		if (entity instanceof EntityCamel camel) {
			return name.equals("mob.horse.land") && isBabyWithSounds(camel) ? "baby_horse.land" : null;
		}
		if (entity instanceof EntityIronGolem golem && ConfigSounds.mobInteractionSounds && name.equals("mob.irongolem.hit") && hasCracked(golem)) {
			golem.playSound(Reference.MCAssetVer + ":entity.iron_golem.damage", 1.0F, 1.0F);
		}
		return null;
	}

	private static String getCatSound(EntityOcelot cat, String name) {
		if (!cat.isTamed() && !(cat instanceof EntityCat)) {
			if (!ConfigSounds.mobInteractionSounds) {
				return null;
			}
			//Wild ocelots play an empty sound
			if (name.isEmpty()) {
				return "ocelot.ambient";
			}
			return name.equals("mob.cat.hitt") ? isDying(cat) ? "ocelot.death" : "ocelot.hurt" : null;
		}
		String action = switch (name) {
			case "mob.cat.meow" -> "ambient";
			case "mob.cat.purreow" -> "purreow";
			case "mob.cat.purr" -> "purr";
			case "mob.cat.hiss" -> "hiss";
			case "mob.cat.hitt" -> isDying(cat) ? "death" : "hurt";
			default -> null;
		};
		String sound = getAnimalSound(cat, "baby_cat", CAT_VARIANTS, action);
		//They sound the same when they die in vanilla
		return sound == null && ConfigSounds.mobInteractionSounds && "death".equals(action) ? "cat.death" : sound;
	}

	private static String getWolfSound(EntityWolf wolf, String name) {
		String action = switch (name) {
			case "mob.wolf.bark" -> "ambient";
			case "mob.wolf.growl" -> "growl";
			case "mob.wolf.panting" -> "pant";
			case "mob.wolf.whine" -> "whine";
			case "mob.wolf.hurt" -> "hurt";
			case "mob.wolf.death" -> "death";
			case "mob.wolf.step" -> "step";
			default -> null;
		};
		return getAnimalSound(wolf, "baby_wolf", WOLF_VARIANTS, action);
	}

	private static String getPigSound(EntityPig pig, String name) {
		String action = switch (name) {
			case "mob.pig.say" -> pig.hurtTime > 0 && pig.hurtTime == pig.maxHurtTime ? "hurt" : "ambient";
			case "mob.pig.death" -> "death";
			case "mob.pig.step" -> "step";
			default -> null;
		};
		return getAnimalSound(pig, "baby_pig", PIG_VARIANTS, action);
	}

	private static String getChickenSound(EntityChicken chicken, String name) {
		String action = switch (name) {
			case "mob.chicken.say" -> "ambient";
			case "mob.chicken.hurt" -> isDying(chicken) ? "death" : "hurt";
			case "mob.chicken.step" -> "step";
			default -> null;
		};
		return getAnimalSound(chicken, "baby_chicken", CHICKEN_VARIANTS, action);
	}

	private static String getCowSound(EntityCow cow, String name) {
		if (cow instanceof EntityMooshroom) {
			return null;
		}
		String action = switch (name) {
			case "mob.cow.say" -> "ambient";
			case "mob.cow.hurt" -> isDying(cow) ? "death" : "hurt";
			case "mob.cow.step" -> "step";
			default -> null;
		};
		return getAnimalSound(cow, null, COW_VARIANTS, action);
	}

	private static String getHorseSound(EntityHorse horse, String name) {
		int type = horse.getHorseType();
		if (name.equals("eating")) {
			if (!ConfigSounds.horseEatCowMilk) {
				return null;
			}
			return switch (type) {
				case DONKEY -> "donkey.eat";
				case MULE -> "mule.eat";
				case ZOMBIE_HORSE -> "zombie_horse.eat";
				default -> type == HORSE && isBabyWithSounds(horse) ? "baby_horse.eat" : "horse.eat";
			};
		}
		if (type != HORSE && isBabyWithSounds(horse)) {
			switch (name) {
				case "mob.horse.land":
					return "baby_horse.land";
				case "mob.horse.soft":
					if (type != SKELETON_HORSE || !horse.isInWater()) {
						return "baby_horse.step";
					}
				default:
			}
		}
		if (type == SKELETON_HORSE && ConfigSounds.mobInteractionSounds && horse.isInWater()) {
			return switch (name) {
				case "mob.horse.skeleton.idle" -> horse.isInsideOfMaterial(Material.water) ? "skeleton_horse.ambient_water" : null;
				case "mob.horse.gallop" -> "skeleton_horse.gallop_water";
				case "mob.horse.wood", "mob.horse.soft" -> "skeleton_horse.step_water";
				case "mob.horse.jump" -> "skeleton_horse.jump_water";
				case "game.neutral.swim" -> horse.onGround ? "skeleton_horse.step_water" : "skeleton_horse.swim";
				default -> null;
			};
		}
		if ((type == DONKEY || type == MULE) && ConfigSounds.mobInteractionSounds) {
			String animal = type == DONKEY ? "donkey" : "mule";
			if (name.equals("mob.horse.jump")) {
				return animal + ".jump";
			}
			//The donkey's is the old one
			return type == MULE && name.equals("mob.chickenplop") ? "mule.chest" : null;
		}
		if (type != HORSE || !isBabyWithSounds(horse)) {
			return null;
		}
		return switch (name) {
			case "mob.horse.idle" -> "baby_horse.ambient";
			case "mob.horse.angry" -> "baby_horse.angry";
			case "mob.horse.breathe" -> "baby_horse.breathe";
			case "mob.horse.hit" -> "baby_horse.hurt";
			case "mob.horse.death" -> "baby_horse.death";
			case "mob.horse.land" -> "baby_horse.land";
			case "mob.horse.soft" -> "baby_horse.step";
			default -> null;
		};
	}

	/**
	 * @param baby what the sounds of the babies start with, or null if they are the same
	 */
	private static String getAnimalSound(EntityAnimal animal, String baby, String[] variants, String action) {
		if (action == null) {
			return null;
		}
		if (baby != null && isBabyWithSounds(animal)) {
			return baby + "." + action;
		}
		if (!ConfigSounds.mobSoundVariants) {
			return null;
		}
		//It isn't stored anywhere, so it also works for the animals that were there before
		int variant = MathHelper.abs_int(animal.getUniqueID().hashCode() % variants.length);
		String sound = variants[variant] + "." + action;
		//The ones that only have some sounds use the ones of the first variant for the rest. That one sounds like in vanilla
		return variant == 0 || !ModernSoundEvents.exists("entity." + sound) ? null : sound;
	}

	private static boolean isBabyWithSounds(EntityAnimal animal) {
		return ConfigSounds.babyMobSounds && animal.isChild();
	}

	private static boolean isDying(EntityLivingBase entity) {
		return entity.getHealth() <= 0;
	}

	private static boolean hasCracked(EntityIronGolem golem) {
		return getCracks(golem, golem.getHealth()) > getCracks(golem, golem.prevHealth);
	}

	private static int getCracks(EntityIronGolem golem, float health) {
		int cracks = 0;
		for (float level : CRACK_LEVELS) {
			if (health / golem.getMaxHealth() < level) {
				cracks++;
			}
		}
		return cracks;
	}

	/**
	 * For animals that got fed by a player.
	 */
	public static void playEatSound(EntityAnimal animal) {
		if (animal.worldObj.isRemote || !ConfigSounds.mobInteractionSounds) {
			return;
		}
		String sound = null;
		if (animal instanceof EntityPig) {
			sound = getPresentVariant(animal, "baby_pig", PIG_VARIANTS, "eat");
		} else if (animal instanceof EntityOcelot cat && (cat.isTamed() || cat instanceof EntityCat)) {
			sound = getPresentVariant(animal, "baby_cat", CAT_VARIANTS, "eat");
		}
		if (sound != null) {
			animal.playSound(Reference.MCAssetVer + ":entity." + sound, 1.0F, 1.0F);
		}
	}

	/**
	 * @return The full name of a sound that vanilla doesn't have, for the variant of this cat
	 */
	public static String getCatSound(EntityCat cat, String action) {
		return Reference.MCAssetVer + ":entity." + getPresentVariant(cat, "baby_cat", CAT_VARIANTS, action);
	}

	public static void playBeggingSound(EntityCat cat) {
		if (ConfigSounds.mobInteractionSounds) {
			cat.playSound(getCatSound(cat, "beg_for_food"), 1.0F, 1.0F);
		}
	}

	private static String getPresentVariant(EntityAnimal animal, String baby, String[] variants, String action) {
		String sound = getAnimalSound(animal, baby, variants, action);
		return sound != null ? sound : variants[0] + "." + action;
	}

	@SubscribeEvent
	public void onLivingUpdate(LivingUpdateEvent event) {
		//Ocelots only sneak while they follow someone who is holding fish
		if (event.entityLiving instanceof EntityOcelot cat && !(cat instanceof EntityCat) && !cat.worldObj.isRemote && ConfigSounds.mobInteractionSounds
				&& cat.ticksExisted % BEGGING_INTERVAL == 0 && !cat.isTamed() && cat.isSneaking()) {
			cat.playSound(Reference.MCAssetVer + ":entity." + getPresentVariant(cat, "baby_cat", CAT_VARIANTS, "beg_for_food"), 1.0F, 1.0F);
		}
	}
}
