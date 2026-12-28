package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.network.AnimalVariantMessage;
import ganymedes01.etfuturum.storage.AnimalVariant;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome.Climate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenMesa;
import net.minecraft.world.biome.BiomeGenMutated;
import net.minecraft.world.biome.BiomeGenTaiga;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.List;

/**
 * Gives the animals of this version the looks they have in newer ones, by where they spawn or by their parents. Only those exact
 * classes: what another mod derives from them keeps its own look.
 */
public class AnimalVariantEvents {

	public static final AnimalVariantEvents INSTANCE = new AnimalVariantEvents();

	private static final float WARM_TEMPERATURE = 0.95F;
	private static final float COLD_TEMPERATURE = 0.3F;
	private static final int MUTATED = 128;
	private static final int BRED = 6000;
	private static final double MATE_RANGE = 3;

	private AnimalVariantEvents() {
	}

	private static boolean canHaveVariant(Class<?> type) {
		return type == EntityCow.class || type == EntityPig.class || type == EntityChicken.class || type == EntityWolf.class;
	}

	public static boolean isEnabled(Entity animal) {
		Class<?> type = animal.getClass();
		return type == EntityCow.class && ConfigEntities.enableCowVariants || type == EntityPig.class && ConfigEntities.enablePigVariants
				|| type == EntityChicken.class && ConfigEntities.enableChickenVariants || type == EntityWolf.class && ConfigEntities.enableWolfVariants;
	}

	/** Also while the looks are turned off, so that those which are saved don't get lost. */
	@SubscribeEvent
	public void onConstructing(EntityEvent.EntityConstructing event) {
		if (canHaveVariant(event.entity.getClass())) {
			AnimalVariant.register(event.entity);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onJoinWorld(EntityJoinWorldEvent event) {
		if (event.world.isRemote || !isEnabled(event.entity)) {
			return;
		}
		AnimalVariant variant = AnimalVariant.get(event.entity);
		if (variant != null && !variant.isChosen()) {
			String inherited = getInherited((EntityAgeable) event.entity);
			variant.setName(inherited == null ? getForBiome(event.entity) : inherited);
		}
	}

	/**
	 * @return null if it has no parents
	 */
	private static String getInherited(EntityAgeable child) {
		if (child.getGrowingAge() >= 0) {
			return null;
		}
		Entity parent = null;
		Entity mate = null;
		double mateDistance = MATE_RANGE * MATE_RANGE;
		for (EntityAgeable other : child.worldObj.getEntitiesWithinAABB(child.getClass(), child.boundingBox.expand(MATE_RANGE, MATE_RANGE, MATE_RANGE))) {
			if (other == child || other.isDead || other.isChild() || AnimalVariant.get(other) == null) {
				continue;
			}
			if (parent == null && isAtSamePlace(child, other)) {
				parent = other;
			} else if (other.getGrowingAge() == BRED && other.getDistanceSqToEntity(child) <= mateDistance) {
				mate = other;
				mateDistance = other.getDistanceSqToEntity(child);
			}
		}
		if (parent != null) {
			boolean isOfMate = mate != null && ((EntityAgeable) parent).getGrowingAge() == BRED && child.getRNG().nextBoolean();
			return AnimalVariant.get(isOfMate ? mate : parent).getName();
		}
		return child instanceof EntityChicken && isFromEgg(child) ? AnimalVariant.DEFAULT : null;
	}

	private static boolean isFromEgg(Entity chicken) {
		for (EntityEgg egg : chicken.worldObj.getEntitiesWithinAABB(EntityEgg.class, chicken.boundingBox.expand(1, 1, 1))) {
			if (isAtSamePlace(chicken, egg)) {
				return true;
			}
		}
		return false;
	}

	/** What makes a child puts it exactly there. */
	private static boolean isAtSamePlace(Entity child, Entity other) {
		return child.posX == other.posX && child.posY == other.posY && child.posZ == other.posZ;
	}

	private static BiomeGenBase getBiome(Entity animal) {
		return animal.worldObj.getBiomeGenForCoords((int) Math.floor(animal.posX), (int) Math.floor(animal.posZ));
	}

	private static String getForBiome(Entity animal) {
		return animal instanceof EntityWolf ? getWolfForBiome(getBiome(animal)) : getClimate(animal);
	}

	/**
	 * @return The variant that farm animals have where it is
	 */
	public static String getClimate(Entity animal) {
		World world = animal.worldObj;
		BiomeGenBase biome = getBiome(animal);
		if (biome instanceof OverworldBiome own) {
			return own.getAnimalClimate() == Climate.COLD ? AnimalVariant.COLD : own.getAnimalClimate() == Climate.WARM ? AnimalVariant.WARM : AnimalVariant.DEFAULT;
		}
		if (world.provider instanceof WorldProviderEnd || biome.getEnableSnow() || biome.temperature <= COLD_TEMPERATURE) {
			return AnimalVariant.COLD;
		}
		return biome.temperature >= WARM_TEMPERATURE || BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE) ? AnimalVariant.WARM : AnimalVariant.DEFAULT;
	}

	private static String getWolfForBiome(BiomeGenBase biome) {
		if (biome instanceof OverworldBiome own) {
			return own.name.equals("grove") ? AnimalVariant.SNOWY : own.name.equals("bamboo_jungle") ? AnimalVariant.RUSTY : AnimalVariant.DEFAULT;
		}
		if (biome == BiomeGenBase.megaTaiga || biome == BiomeGenBase.megaTaigaHills) {
			return AnimalVariant.BLACK;
		}
		BiomeGenBase normal = getNormalBiome(biome);
		if (normal == BiomeGenBase.megaTaiga || normal == BiomeGenBase.megaTaigaHills) {
			//The ones with spruces
			return AnimalVariant.CHESTNUT;
		}
		if (BiomeDictionary.isBiomeOfType(normal, Type.MESA)) {
			return AnimalVariant.STRIPED;
		}
		if (BiomeDictionary.isBiomeOfType(normal, Type.SAVANNA)) {
			return AnimalVariant.SPOTTED;
		}
		if (BiomeDictionary.isBiomeOfType(normal, Type.JUNGLE)) {
			return AnimalVariant.RUSTY;
		}
		boolean isTaiga = BiomeDictionary.isBiomeOfType(normal, Type.CONIFEROUS);
		if (normal.getEnableSnow()) {
			return isTaiga ? AnimalVariant.ASHEN : AnimalVariant.SNOWY;
		}
		return !isTaiga && BiomeDictionary.isBiomeOfType(normal, Type.FOREST) ? AnimalVariant.WOODS : AnimalVariant.DEFAULT;
	}

	/** @return The biome that this one of Minecraft is a rare variant of, which has no types of its own */
	private static BiomeGenBase getNormalBiome(BiomeGenBase biome) {
		int normal = biome.biomeID - MUTATED;
		return normal >= 0 && (biome instanceof BiomeGenMutated || biome instanceof BiomeGenTaiga || biome instanceof BiomeGenMesa) ? BiomeGenBase.getBiome(normal) : biome;
	}

	@SubscribeEvent
	public void onStartTracking(PlayerEvent.StartTracking event) {
		if (isEnabled(event.target) && event.entityPlayer instanceof EntityPlayerMP player && player.playerNetServerHandler != null && !(player instanceof FakePlayer)) {
			AnimalVariant variant = AnimalVariant.get(event.target);
			if (variant != null && !variant.getName().equals(AnimalVariant.DEFAULT)) {
				EtFuturum.networkWrapper.sendTo(new AnimalVariantMessage(event.target.getEntityId(), variant.getName()), player);
			}
		}
	}

	/** Lays the egg of another color just before the chicken would lay a normal one. */
	@SubscribeEvent
	public void onUpdate(LivingUpdateEvent event) {
		if (!ConfigEntities.enableChickenVariants || event.entity.worldObj.isRemote || event.entity.getClass() != EntityChicken.class) {
			return;
		}
		EntityChicken chicken = (EntityChicken) event.entity;
		if (chicken.timeUntilNextEgg > 1 || chicken.isChild() || chicken.func_152116_bZ/*isChickenJockey*/() || !chicken.isEntityAlive()) {
			return;
		}
		Item egg = getEgg(AnimalVariant.get(chicken));
		if (egg != null) {
			chicken.playSound("mob.chicken.plop", 1.0F, (chicken.getRNG().nextFloat() - chicken.getRNG().nextFloat()) * 0.2F + 1.0F);
			chicken.dropItem(egg, 1);
			chicken.timeUntilNextEgg = chicken.getRNG().nextInt(6000) + 6000;
		}
	}

	private static Item getEgg(AnimalVariant variant) {
		if (variant == null) {
			return null;
		}
		return switch (variant.getName()) {
			case AnimalVariant.WARM -> ModItems.BROWN_EGG.get();
			case AnimalVariant.COLD -> ModItems.BLUE_EGG.get();
			default -> null;
		};
	}
}
