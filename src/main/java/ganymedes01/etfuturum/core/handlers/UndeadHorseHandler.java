package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.BlockLightningRod;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.entities.EntityVisualLightning;
import ganymedes01.etfuturum.entities.ai.EntityAIRiddenByMob;
import ganymedes01.etfuturum.storage.UndeadHorseData;
import ganymedes01.etfuturum.world.RegionalDifficulty;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import net.minecraft.block.Block;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import java.util.List;
import java.util.Random;

/**
 * Gives the skeleton and zombie horses of this version, which only commands can spawn, the life they have in newer ones.
 */
public final class UndeadHorseHandler {

	public static final UndeadHorseHandler INSTANCE = new UndeadHorseHandler();

	public static final int ZOMBIE_HORSE = 3;
	public static final int SKELETON_HORSE = 4;

	private static final int ZOMBIE_ID = 54;

	/** How many of the chunks that a player is in get lightning per tick of a thunderstorm. */
	private static final float LIGHTNING_CHANCE = 1 / 100000F;
	private static final int LIGHTNING_RADIUS = 7;
	private static final int LIGHTNING_CHUNKS = (LIGHTNING_RADIUS * 2 + 1) * (LIGHTNING_RADIUS * 2 + 1);
	private static final float TRAP_CHANCE = 0.01F;
	private static final int TRAP_RANGE = 10;
	private static final int TRAP_LIFE = 18000;
	private static final int TRAP_RIDERS = 3;
	private static final double TRAP_PUSH = 1.1485D;
	private static final int INVULNERABLE_TICKS = 60;

	/** One horse in 5 of about 515 weights, against four zombies in 100. */
	private static final float ZOMBIE_HORSE_CHANCE = 0.0125F;
	private static final double ZOMBIE_CHARGE_SPEED = 1.4D;
	private static final double SKELETON_CHARGE_SPEED = 1;
	private static final double WANDER_SPEED = 0.7D;
	private static final int DESPAWN_INTERVAL = 20;
	private static final int DESPAWN_CHANCE = 40;
	private static final int INSTANT_DESPAWN_DISTANCE = 128;
	private static final int DESPAWN_DISTANCE = 32;
	private static final int BURN_SECONDS = 8;
	private static final int ARMOR_SLOT = 1;
	private static final float MUSHROOM_HEALTH = 3;
	private static final int MUSHROOM_TEMPER = 3;

	private UndeadHorseHandler() {
	}

	public void register() {
		MinecraftForge.EVENT_BUS.register(this);
		if (ConfigEntities.enableSkeletonHorseTraps) {
			FMLCommonHandler.instance().bus().register(this);
		}
	}

	/** Only the horses of vanilla, camels and llamas are something else. */
	private static int getUndeadType(Entity entity) {
		if (entity == null || entity.getClass() != EntityHorse.class) {
			return 0;
		}
		int type = ((EntityHorse) entity).getHorseType();
		return type == ZOMBIE_HORSE && ConfigEntities.enableZombieHorses || type == SKELETON_HORSE && ConfigEntities.enableSkeletonHorseTraps ? type : 0;
	}

	@SubscribeEvent
	public void onConstruct(EntityEvent.EntityConstructing event) {
		if (event.entity.getClass() == EntityHorse.class) {
			UndeadHorseData.register((EntityHorse) event.entity);
		}
	}

	/** Tasks are not saved, so they are added whenever a horse comes into a world. */
	@SubscribeEvent
	public void onJoinWorld(EntityJoinWorldEvent event) {
		int type = event.world.isRemote ? 0 : getUndeadType(event.entity);
		if (type == 0) {
			return;
		}
		EntityHorse horse = (EntityHorse) event.entity;
		removePanic(horse);
		horse.tasks.addTask(0, new EntityAIRiddenByMob(horse, type == ZOMBIE_HORSE ? ZOMBIE_CHARGE_SPEED : SKELETON_CHARGE_SPEED, WANDER_SPEED));
		if (type == ZOMBIE_HORSE) {
			horse.tasks.addTask(3, new EntityAITempt(horse, 1.25D, Item.getItemFromBlock(Blocks.red_mushroom), false));
		}
	}

	private static void removePanic(EntityHorse horse) {
		for (Object entry : horse.tasks.taskEntries.toArray()) {
			EntityAIBase task = ((EntityAITasks.EntityAITaskEntry) entry).action;
			if (task instanceof EntityAIPanic) {
				horse.tasks.removeTask(task);
			}
		}
	}

	@SubscribeEvent
	public void onUpdate(LivingEvent.LivingUpdateEvent event) {
		int type = event.entity.worldObj.isRemote ? 0 : getUndeadType(event.entity);
		if (type == 0 || !event.entityLiving.isEntityAlive()) {
			return;
		}
		EntityHorse horse = (EntityHorse) event.entity;
		UndeadHorseData data = UndeadHorseData.get(horse);
		if (type == ZOMBIE_HORSE) {
			if (horse.horseChest.getStackInSlot(ARMOR_SLOT) == null && burnsInTheSun(horse)) {
				horse.setFire(BURN_SECONDS);
			}
			if (data != null && data.despawns()) {
				updateDespawning(horse);
			}
		} else if (data != null && data.isTrap()) {
			if (data.waitAsTrap() >= TRAP_LIFE) {
				horse.setDead();
			} else if (isPlayerNear(horse)) {
				springTrap(horse);
			}
		}
	}

	private static boolean burnsInTheSun(EntityHorse horse) {
		if (!horse.worldObj.isDaytime() || horse.isWet()) {
			return false;
		}
		float brightness = horse.getBrightness(1);
		return brightness > 0.5F && horse.getRNG().nextFloat() * 30 < (brightness - 0.4F) * 2
				&& horse.worldObj.canBlockSeeTheSky(MathHelper.floor_double(horse.posX), MathHelper.floor_double(horse.posY), MathHelper.floor_double(horse.posZ));
	}

	private static void updateDespawning(EntityHorse horse) {
		if (horse.isTame() || horse.getLeashed() || horse.hasCustomNameTag() || horse.riddenByEntity instanceof EntityPlayer) {
			UndeadHorseData.get(horse).setDespawns(false);
			return;
		}
		if (horse.ticksExisted % DESPAWN_INTERVAL != 0) {
			return;
		}
		EntityPlayer player = horse.worldObj.getClosestPlayerToEntity(horse, -1);
		double distance = player == null ? 0 : player.getDistanceSqToEntity(horse);
		if (distance > INSTANT_DESPAWN_DISTANCE * INSTANT_DESPAWN_DISTANCE
				|| distance > DESPAWN_DISTANCE * DESPAWN_DISTANCE && horse.riddenByEntity == null && horse.getRNG().nextInt(DESPAWN_CHANCE) == 0) {
			horse.setDead();
		}
	}

	private static boolean isPlayerNear(EntityHorse horse) {
		for (Object object : horse.worldObj.playerEntities) {
			EntityPlayer player = (EntityPlayer) object;
			if (player.isEntityAlive() && !(player instanceof FakePlayer) && !SpectatorMode.isSpectator(player) && player.getDistanceSqToEntity(horse) < TRAP_RANGE * TRAP_RANGE) {
				return true;
			}
		}
		return false;
	}

	/** Four riders come out of one horse. */
	private static void springTrap(EntityHorse horse) {
		World world = horse.worldObj;
		Random random = horse.getRNG();
		UndeadHorseData.get(horse).setTrap(false);
		horse.setHorseTamed(true);
		horse.setGrowingAge(0);
		world.addWeatherEffect(new EntityVisualLightning(world, horse.posX, horse.posY, horse.posZ));
		addSkeleton(horse);
		for (int i = 0; i < TRAP_RIDERS; i++) {
			EntityHorse other = createHorse(world, SKELETON_HORSE, horse.posX, horse.posY, horse.posZ, horse.rotationYaw);
			other.setHorseTamed(true);
			other.func_110163_bv();
			other.hurtResistantTime = INVULNERABLE_TICKS;
			other.addVelocity((random.nextDouble() - random.nextDouble()) * TRAP_PUSH, 0, (random.nextDouble() - random.nextDouble()) * TRAP_PUSH);
			if (world.spawnEntityInWorld(other)) {
				addSkeleton(other);
			}
		}
	}

	private static void addSkeleton(EntityHorse horse) {
		EntitySkeleton skeleton = new EntitySkeleton(horse.worldObj);
		skeleton.setLocationAndAngles(horse.posX, horse.posY, horse.posZ, horse.rotationYaw, 0);
		skeleton.onSpawnWithEgg(null);
		skeleton.hurtResistantTime = INVULNERABLE_TICKS;
		skeleton.func_110163_bv();
		if (skeleton.getEquipmentInSlot(4) == null) {
			skeleton.setCurrentItemOrArmor(4, new ItemStack(Items.iron_helmet));
		}
		enchant(skeleton, 0);
		enchant(skeleton, 4);
		if (horse.worldObj.spawnEntityInWorld(skeleton)) {
			skeleton.mountEntity(horse);
		}
	}

	private static void enchant(EntityLiving mob, int slot) {
		ItemStack stack = mob.getEquipmentInSlot(slot);
		if (stack == null) {
			return;
		}
		if (stack.hasTagCompound()) {
			stack.getTagCompound().removeTag("ench");
		}
		float difficulty = mob.worldObj.func_147462_b(mob.posX, mob.posY, mob.posZ);
		EnchantmentHelper.addRandomEnchantment(mob.getRNG(), stack, (int) (5 + difficulty * mob.getRNG().nextInt(18)));
	}

	private static EntityHorse createHorse(World world, int type, double x, double y, double z, float yaw) {
		EntityHorse horse = new EntityHorse(world);
		horse.setLocationAndAngles(x, y, z, yaw, 0);
		horse.renderYawOffset = horse.rotationYawHead = yaw;
		horse.setHorseType(type);
		Random random = horse.getRNG();
		boolean zombie = type == ZOMBIE_HORSE;
		horse.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(zombie ? 25 : 15);
		horse.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(zombie ? (9 + random.nextDouble() + random.nextDouble() + random.nextDouble()) / 42.16D : 0.2D);
		double jump = random.nextDouble() + random.nextDouble() + random.nextDouble();
		horse.getAttributeMap().getAttributeInstanceByName("horse.jumpStrength").setBaseValue(zombie ? 0.5D + jump / 15 : 0.4D + jump * 0.2D);
		horse.setHealth(horse.getMaxHealth());
		return horse;
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		World world = event.world;
		if (event.phase != TickEvent.Phase.END || world.isRemote || !world.isRaining() || !world.isThundering()) {
			return;
		}
		for (int i = 0; i < world.playerEntities.size(); i++) {
			EntityPlayer player = (EntityPlayer) world.playerEntities.get(i);
			if (world.rand.nextFloat() >= LIGHTNING_CHANCE * LIGHTNING_CHUNKS * TRAP_CHANCE * 6.75F || !world.getGameRules().getGameRuleBooleanValue("doMobSpawning")) {
				continue;
			}
			int chunkX = MathHelper.floor_double(player.posX / 16) + world.rand.nextInt(LIGHTNING_RADIUS * 2 + 1) - LIGHTNING_RADIUS;
			int chunkZ = MathHelper.floor_double(player.posZ / 16) + world.rand.nextInt(LIGHTNING_RADIUS * 2 + 1) - LIGHTNING_RADIUS;
			if (!isNearEarlierPlayer(world, i, chunkX, chunkZ)) {
				strike(world, chunkX * 16 + world.rand.nextInt(16), chunkZ * 16 + world.rand.nextInt(16));
			}
		}
	}

	/** A chunk doesn't get more lightning because there are more players around it. */
	private static boolean isNearEarlierPlayer(World world, int index, int chunkX, int chunkZ) {
		for (int i = 0; i < index; i++) {
			EntityPlayer player = (EntityPlayer) world.playerEntities.get(i);
			if (Math.abs(MathHelper.floor_double(player.posX / 16) - chunkX) <= LIGHTNING_RADIUS && Math.abs(MathHelper.floor_double(player.posZ / 16) - chunkZ) <= LIGHTNING_RADIUS) {
				return true;
			}
		}
		return false;
	}

	/** @return The horse that lightning at that place leaves behind, or null */
	public EntityHorse strike(World world, int x, int z) {
		if (!world.blockExists(x, 0, z)) {
			return null;
		}
		int y = world.getPrecipitationHeight(x, z);
		if (!world.canLightningStrikeAt(x, y, z) || world.rand.nextFloat() * 6.75F >= RegionalDifficulty.get(world, x, z) || BlockLightningRod.findStrikePosition(world, x, y, z) != null) {
			return null;
		}
		EntityHorse horse = createHorse(world, SKELETON_HORSE, x + 0.5D, y, z + 0.5D, world.rand.nextFloat() * 360);
		UndeadHorseData.get(horse).setTrap(true);
		world.addWeatherEffect(new EntityVisualLightning(world, x + 0.5D, y, z + 0.5D));
		return world.spawnEntityInWorld(horse) ? horse : null;
	}

	/** Some zombies of the plains and savannas come on a horse. */
	@SubscribeEvent(priority = EventPriority.LOW)
	public void onNaturalSpawn(LivingSpawnEvent.SpecialSpawn event) {
		World world = event.world;
		if (!ConfigEntities.enableZombieHorses || event.entity.isDead || EntityList.getEntityID(event.entity) != ZOMBIE_ID || world.rand.nextFloat() >= ZOMBIE_HORSE_CHANCE) {
			return;
		}
		EntityZombie zombie = (EntityZombie) event.entity;
		if (!hasZombieHorses(world.getBiomeGenForCoords(MathHelper.floor_double(zombie.posX), MathHelper.floor_double(zombie.posZ)))) {
			return;
		}
		EntityHorse horse = createHorse(world, ZOMBIE_HORSE, zombie.posX, zombie.posY, zombie.posZ, zombie.rotationYaw);
		if (!world.getCollidingBoundingBoxes(horse, horse.boundingBox).isEmpty()) {
			return;
		}
		event.setCanceled(true);
		zombie.onSpawnWithEgg(null);
		if (zombie.isChild() || zombie.ridingEntity != null) {
			return;
		}
		UndeadHorseData.get(horse).setDespawns(true);
		zombie.setCurrentItemOrArmor(0, ModItems.IRON_SPEAR.isEnabled() ? ModItems.IRON_SPEAR.newItemStack() : new ItemStack(Items.iron_sword));
		if (world.spawnEntityInWorld(horse)) {
			zombie.mountEntity(horse);
		}
	}

	private static boolean hasZombieHorses(BiomeGenBase biome) {
		return !(biome instanceof OverworldBiome)
				&& (BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.PLAINS) || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SAVANNA) || biome == BiomeGenBase.icePlains);
	}

	/**
	 * This version doesn't let anyone touch wild zombie and skeleton horses.
	 */
	@SubscribeEvent
	public void onInteract(EntityInteractEvent event) {
		int type = getUndeadType(event.target);
		if (type == 0 || !event.target.isEntityAlive()) {
			return;
		}
		EntityHorse horse = (EntityHorse) event.target;
		EntityPlayer player = event.entityPlayer;
		ItemStack stack = player.getHeldItem();
		Item item = stack == null ? null : stack.getItem();
		if (!player.worldObj.isRemote && type == ZOMBIE_HORSE && UndeadHorseData.get(horse) != null) {
			UndeadHorseData.get(horse).setDespawns(false);
		}
		boolean handled = false;
		if (item == Items.lead) {
			handled = !horse.getLeashed() && (horse.isTame() || !(horse.riddenByEntity instanceof EntityLiving));
			if (handled && !player.worldObj.isRemote) {
				horse.setLeashedToEntity(player, true);
				consume(player, stack);
			}
		} else if (type == ZOMBIE_HORSE && horse.riddenByEntity == null && !(horse.getLeashed() && horse.getLeashedToEntity() == player)
				&& item != Items.spawn_egg && item != Items.name_tag && !(horse.isTame() && player.isSneaking())) {
			if (item == Item.getItemFromBlock(Blocks.red_mushroom)) {
				handled = true;
				if (!player.worldObj.isRemote) {
					feed(horse, player, stack);
				}
			} else if (!horse.isTame()) {
				handled = true;
				if (item != null) {
					horse.makeHorseRearWithSound();
				} else if (horse.isAdultHorse() && !player.worldObj.isRemote && !(player instanceof FakePlayer)) {
					player.rotationYaw = horse.rotationYaw;
					player.rotationPitch = horse.rotationPitch;
					horse.setEatingHaystack(false);
					horse.setRearing(false);
					player.mountEntity(horse);
				}
			}
		}
		if (handled) {
			event.setCanceled(true);
		}
	}

	private static void feed(EntityHorse horse, EntityPlayer player, ItemStack stack) {
		boolean eats = false;
		if (horse.getHealth() < horse.getMaxHealth()) {
			horse.heal(MUSHROOM_HEALTH);
			eats = true;
		}
		if (!horse.isTame() && horse.getTemper() < horse.getMaxTemper()) {
			horse.increaseTemper(MUSHROOM_TEMPER);
			eats = true;
		}
		if (eats) {
			horse.worldObj.playSoundAtEntity(horse, "eating", 1, 1 + (horse.getRNG().nextFloat() - horse.getRNG().nextFloat()) * 0.2F);
			consume(player, stack);
		}
	}

	private static void consume(EntityPlayer player, ItemStack stack) {
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
		}
	}

	/** Skeleton horses already leave as many bones as they should. */
	@SubscribeEvent
	public void onDrops(LivingDropsEvent event) {
		if (getUndeadType(event.entity) != ZOMBIE_HORSE || event.entityLiving.isChild()) {
			return;
		}
		List<EntityItem> drops = event.drops;
		drops.removeIf(drop -> drop.getEntityItem().getItem() == Items.rotten_flesh);
		Entity horse = event.entity;
		int count = 2 + horse.worldObj.rand.nextInt(2) + (event.lootingLevel > 0 ? Math.round(horse.worldObj.rand.nextFloat() * event.lootingLevel) : 0);
		EntityItem flesh = new EntityItem(horse.worldObj, horse.posX, horse.posY, horse.posZ, new ItemStack(Items.rotten_flesh, count));
		flesh.delayBeforeCanPickup = 10;
		drops.add(flesh);
	}
}
