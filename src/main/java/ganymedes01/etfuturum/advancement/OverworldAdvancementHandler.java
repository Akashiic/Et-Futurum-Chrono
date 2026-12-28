package ganymedes01.etfuturum.advancement;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.api.OffhandAPI;
import ganymedes01.etfuturum.api.OverworldAPI;
import ganymedes01.etfuturum.blocks.BlockCreakingHeart;
import ganymedes01.etfuturum.core.utils.StructureHelper;
import ganymedes01.etfuturum.entities.EntityBreezeWindCharge;
import ganymedes01.etfuturum.entities.EntityCat;
import ganymedes01.etfuturum.entities.EntityCrossbowArrow;
import ganymedes01.etfuturum.entities.EntityFrog;
import ganymedes01.etfuturum.entities.EntityFrostbite;
import ganymedes01.etfuturum.entities.EntityGoat;
import ganymedes01.etfuturum.entities.EntityIceBall;
import ganymedes01.etfuturum.entities.EntityLlama;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.entities.EntityNewBoatSeat;
import ganymedes01.etfuturum.entities.EntityParrot;
import ganymedes01.etfuturum.entities.EntityPhantom;
import ganymedes01.etfuturum.entities.EntityPillager;
import ganymedes01.etfuturum.entities.EntityRaider;
import ganymedes01.etfuturum.entities.EntityThrownTrident;
import ganymedes01.etfuturum.entities.OminousBanner;
import ganymedes01.etfuturum.items.ItemSpyglass;
import ganymedes01.etfuturum.storage.AnimalVariant;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import ganymedes01.etfuturum.trim.ArmorTrim;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockRedstoneComparator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderGenerate;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import static ganymedes01.etfuturum.advancement.OverworldAdvancement.*;

/**
 * Checks when players get the advancements of the pages Minecraft, Adventure and Husbandry. The ones that depend on one block, item or mob are awarded
 * there.
 */
public final class OverworldAdvancementHandler {

	public static final OverworldAdvancementHandler INSTANCE = new OverworldAdvancementHandler();

	private static final int CHECK_INTERVAL = 20;
	private static final int STRONGHOLD_INTERVAL = 100;
	private static final int LOOK_INTERVAL = 5;
	private static final int PORTAL_RANGE = 8;
	private static final double LOOK_DISTANCE = 100;
	private static final double SNIPER_DISTANCE = 50;
	private static final double FROG_RANGE = 12;
	private static final double GOLEM_RANGE = 5;
	private static final double LIGHTNING_RANGE = 30;
	private static final double BYSTANDER_RANGE = 15;
	private static final double CRAFTER_RANGE = 17;
	private static final double WORLD_TOP = 255;
	private static final double WORLD_BOTTOM = 5;
	private static final double WIND_HEIGHT = 7;
	private static final int ARBALIST_KILLS = 5;
	private static final String GIVEN_TAG = "etfuturumGivenByAllay";

	/** Players get the advancement by having the item */
	private final Map<Item, OverworldAdvancement> items = new IdentityHashMap<>();
	/** The wild animal that each player touched or rode last */
	private final Map<EntityPlayer, Entity> wildAnimals = new WeakHashMap<>();
	/** Where the players that are falling began to fall */
	private final Map<EntityPlayer, Double> falls = new WeakHashMap<>();
	/** What each arrow of a crossbow has killed */
	private final Map<Entity, List<Entity>> arrowKills = new WeakHashMap<>();

	private OverworldAdvancementHandler() {
	}

	/**
	 * Has to be called after all blocks and items are registered.
	 */
	public void init() {
		addItem(Item.getItemFromBlock(Blocks.crafting_table), STORY_ROOT);
		addItem(Item.getItemFromBlock(Blocks.cobblestone), MINE_STONE);
		if (ModBlocks.COBBLED_DEEPSLATE.isEnabled()) {
			addItem(ModBlocks.COBBLED_DEEPSLATE.getItem(), MINE_STONE);
		}
		if (ModBlocks.BLACKSTONE.isEnabled()) {
			addItem(ModBlocks.BLACKSTONE.getItem(), MINE_STONE);
		}
		addItem(Items.stone_pickaxe, UPGRADE_TOOLS);
		addItem(Items.iron_ingot, SMELT_IRON);
		addItem(Items.iron_helmet, OBTAIN_ARMOR);
		addItem(Items.iron_chestplate, OBTAIN_ARMOR);
		addItem(Items.iron_leggings, OBTAIN_ARMOR);
		addItem(Items.iron_boots, OBTAIN_ARMOR);
		addItem(Items.lava_bucket, LAVA_BUCKET);
		addItem(Items.iron_pickaxe, IRON_TOOLS);
		addItem(Item.getItemFromBlock(Blocks.obsidian), FORM_OBSIDIAN);
		addItem(Items.diamond, MINE_DIAMOND);
		addItem(Items.diamond_helmet, SHINY_GEAR);
		addItem(Items.diamond_chestplate, SHINY_GEAR);
		addItem(Items.diamond_leggings, SHINY_GEAR);
		addItem(Items.diamond_boots, SHINY_GEAR);
		if (ModItems.NETHERITE_HOE.isEnabled()) {
			addItem(ModItems.NETHERITE_HOE.get(), OBTAIN_NETHERITE_HOE);
		}
		if (ModBlocks.SNIFFER_EGG.isEnabled()) {
			addItem(ModBlocks.SNIFFER_EGG.getItem(), OBTAIN_SNIFFER_EGG);
		}
	}

	private void addItem(Item item, OverworldAdvancement advancement) {
		items.put(item, advancement);
	}

	/** getItemInUse doesn't exist on dedicated servers. */
	private static boolean isLookingThroughSpyglass(EntityPlayer player) {
		return player.isUsingItem() && ItemSpyglass.isSpyglass(OffhandAPI.isUsingOffhand(player) ? OffhandAPI.getOffhandItem(player) : player.getHeldItem());
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.side != Side.SERVER || event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP player) || !player.isEntityAlive()) {
			return;
		}
		checkFall(player);
		checkTaming(player);
		if (player.isPlayerSleeping()) {
			SLEEP_IN_BED.award(player);
		}
		int time = player.ticksExisted + player.getEntityId();
		if (time % LOOK_INTERVAL == 0 && isLookingThroughSpyglass(player)) {
			checkSpyglass(player);
		}
		if (time % CHECK_INTERVAL == 0) {
			checkInventory(player);
			checkSurroundings(player);
		}
		if (time % STRONGHOLD_INTERVAL == 0 && player.dimension == 0 && FOLLOW_ENDER_EYE.isMissing(player) && isInStronghold(player)) {
			FOLLOW_ENDER_EYE.award(player);
		}
	}

	/**
	 * Tells the client how much there is to do.
	 */
	@SubscribeEvent
	public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.player instanceof EntityPlayerMP player) {
			OverworldAdvancement.updateSteps(player);
		}
	}

	private void checkFall(EntityPlayerMP player) {
		Double start = falls.get(player);
		if (player.fallDistance > 0 && !player.capabilities.isFlying) {
			if (start == null) {
				falls.put(player, player.posY);
				EtFuturumPlayer data = EtFuturumPlayer.get(player);
				if (data.hasFallImpulse() && player.posY - data.getImpulseHeight() >= WIND_HEIGHT) {
					WHO_NEEDS_ROCKETS.award(player);
				}
			}
		} else if (start != null) {
			falls.remove(player);
			if (start >= WORLD_TOP && player.posY <= WORLD_BOTTOM && !player.capabilities.isFlying) {
				FALL_FROM_WORLD_HEIGHT.award(player);
			}
		}
	}

	/* Animals */

	private static boolean isTame(Entity animal) {
		return animal instanceof EntityTameable tameable ? tameable.isTamed() : animal instanceof EntityHorse horse ? horse.isTame() : animal instanceof EntityLlama llama && llama.isTamed();
	}

	private static boolean canBeTamed(Entity animal) {
		return animal instanceof EntityTameable || animal instanceof EntityHorse || animal instanceof EntityLlama;
	}

	private void checkTaming(EntityPlayerMP player) {
		Entity mount = player.ridingEntity;
		if (mount != null && canBeTamed(mount) && !isTame(mount)) {
			wildAnimals.put(player, mount);
		}
		Entity animal = wildAnimals.get(player);
		if (animal == null) {
			return;
		}
		if (isTame(animal)) {
			wildAnimals.remove(player);
			TAME_AN_ANIMAL.award(player);
			if (animal instanceof EntityWolf) {
				AnimalVariant variant = AnimalVariant.get(animal);
				WHOLE_PACK.advance(player, variant == null ? null : variant.getName());
			} else if (animal instanceof EntityCat cat) {
				COMPLETE_CATALOGUE.advance(player, cat.getVariant().getName());
			}
		} else if (animal.isDead) {
			wildAnimals.remove(player);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onInteract(EntityInteractEvent event) {
		if (!event.entityPlayer.worldObj.isRemote && canBeTamed(event.target) && !isTame(event.target)) {
			wildAnimals.put(event.entityPlayer, event.target);
		}
	}

	/**
	 * @param child Null for animals that lay eggs
	 */
	public static void onBred(EntityPlayer player, EntityAgeable parent, Entity child) {
		if (player != null) {
			BREED_AN_ANIMAL.award(player);
			BRED_ALL_ANIMALS.advance(player, AdvancementMobs.getName(child == null ? parent : child));
		}
	}

	/* Things around and in the hands of the player */

	private void checkInventory(EntityPlayerMP player) {
		int froglights = 0;
		for (int slot = 0; slot < player.inventory.getSizeInventory(); slot++) {
			ItemStack stack = player.inventory.getStackInSlot(slot);
			if (stack == null) {
				continue;
			}
			OverworldAdvancement advancement = items.get(stack.getItem());
			if (advancement != null) {
				advancement.award(player);
			} else if (ModBlocks.FROGLIGHT.isEnabled() && stack.getItem() == ModBlocks.FROGLIGHT.getItem()) {
				froglights |= 1 << stack.getItemDamage();
			}
		}
		if (froglights == 0b111) {
			FROGLIGHTS.award(player);
		}
	}

	private static void checkSurroundings(EntityPlayerMP player) {
		World world = player.worldObj;
		int x = MathHelper.floor_double(player.posX);
		int y = MathHelper.floor_double(player.boundingBox.minY + 0.001D);
		int z = MathHelper.floor_double(player.posZ);
		if (player.dimension == 0 && ADVENTURING_TIME.isMissing(player)) {
			ADVENTURING_TIME.advance(player, OverworldAPI.getName(world.getBiomeGenForCoords(x, z)));
		}
		ItemStack boots = player.getCurrentArmor(0);
		if (boots != null && boots.getItem() == Items.leather_boots && player.onGround && world.getBlock(x, y - 1, z) == ModBlocks.POWDER_SNOW.get() && ModBlocks.POWDER_SNOW.isEnabled()) {
			WALK_ON_POWDER_SNOW_WITH_LEATHER_BOOTS.award(player);
		}
		if (RIDE_A_BOAT_WITH_A_GOAT.isMissing(player) && isInBoatWithGoat(player)) {
			RIDE_A_BOAT_WITH_A_GOAT.award(player);
		}
		if (LEASH_ALL_FROG_VARIANTS.isMissing(player)) {
			for (EntityFrog frog : world.getEntitiesWithinAABB(EntityFrog.class, player.boundingBox.expand(FROG_RANGE, FROG_RANGE, FROG_RANGE))) {
				if (frog.getLeashed() && frog.getLeashedToEntity() == player) {
					LEASH_ALL_FROG_VARIANTS.advance(player, frog.getVariant().name().toLowerCase(Locale.ROOT));
				}
			}
		}
	}

	private static boolean isInBoatWithGoat(EntityPlayer player) {
		EntityNewBoat boat = player.ridingEntity instanceof EntityNewBoat own ? own : player.ridingEntity instanceof EntityNewBoatSeat seat ? seat.getBoat() : null;
		if (boat != null) {
			for (EntityLivingBase passenger : boat.getPassengers()) {
				if (passenger instanceof EntityGoat) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Other generators can use {@link ganymedes01.etfuturum.api.AdvancementAPI}, without that it is enough to find the portal.
	 */
	private static boolean isInStronghold(EntityPlayerMP player) {
		World world = player.worldObj;
		int x = MathHelper.floor_double(player.posX);
		int y = MathHelper.floor_double(player.posY);
		int z = MathHelper.floor_double(player.posZ);
		if (world instanceof WorldServer server && server.theChunkProviderServer != null && server.theChunkProviderServer.currentChunkProvider instanceof ChunkProviderGenerate generator
				&& StructureHelper.hasStructureAt(generator.strongholdGenerator, x, y, z)) {
			return true;
		}
		for (int blockX = x - PORTAL_RANGE; blockX <= x + PORTAL_RANGE; blockX++) {
			for (int blockZ = z - PORTAL_RANGE; blockZ <= z + PORTAL_RANGE; blockZ++) {
				if (!world.blockExists(blockX, y, blockZ)) {
					continue;
				}
				for (int blockY = y - PORTAL_RANGE; blockY <= y + PORTAL_RANGE; blockY++) {
					if (world.getBlock(blockX, blockY, blockZ) == Blocks.end_portal_frame) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private static void checkSpyglass(EntityPlayerMP player) {
		if (SPYGLASS_AT_PARROT.isMissing(player) && isLookingAt(player, EntityParrot.class)) {
			SPYGLASS_AT_PARROT.award(player);
		}
		if (SPYGLASS_AT_GHAST.isMissing(player) && isLookingAt(player, EntityGhast.class)) {
			SPYGLASS_AT_GHAST.award(player);
		}
		if (SPYGLASS_AT_DRAGON.isMissing(player) && isLookingAt(player, EntityDragon.class)) {
			SPYGLASS_AT_DRAGON.award(player);
		}
	}

	private static boolean isLookingAt(EntityPlayerMP player, Class<? extends EntityLivingBase> type) {
		Vec3 look = player.getLookVec();
		Vec3 eyes = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
		Vec3 end = eyes.addVector(look.xCoord * LOOK_DISTANCE, look.yCoord * LOOK_DISTANCE, look.zCoord * LOOK_DISTANCE);
		AxisAlignedBB line = AxisAlignedBB.getBoundingBox(Math.min(eyes.xCoord, end.xCoord), Math.min(eyes.yCoord, end.yCoord), Math.min(eyes.zCoord, end.zCoord),
				Math.max(eyes.xCoord, end.xCoord), Math.max(eyes.yCoord, end.yCoord), Math.max(eyes.zCoord, end.zCoord));
		for (EntityLivingBase mob : player.worldObj.getEntitiesWithinAABB(type, line)) {
			if (mob.isEntityAlive() && mob.boundingBox.calculateIntercept(eyes, end) != null && player.canEntityBeSeen(mob)) {
				return true;
			}
		}
		return false;
	}

	/* Fights */

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onHurt(LivingHurtEvent event) {
		if (event.entityLiving.worldObj.isRemote || event.ammount <= 0 || !(event.source.getEntity() instanceof EntityPlayer player) || !event.source.isProjectile()) {
			return;
		}
		Entity projectile = event.source.getSourceOfDamage();
		if (projectile instanceof EntityThrownTrident) {
			THROW_TRIDENT.award(player);
		} else if (projectile instanceof EntityArrow) {
			SHOOT_ARROW.award(player);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeath(LivingDeathEvent event) {
		EntityLivingBase dead = event.entityLiving;
		if (dead.worldObj.isRemote) {
			return;
		}
		if (dead instanceof EntityPlayer player) {
			if (event.source.getEntity() != null) {
				ADVENTURE_ROOT.award(player);
			}
			return;
		}
		Entity killer = event.source.getEntity() instanceof EntityPlayer ? event.source.getEntity() : dead.func_94060_bK/*getKillCredit*/();
		if (killer instanceof EntityPlayer player) {
			onKill(player, dead, event.source);
		}
	}

	private void onKill(EntityPlayer player, EntityLivingBase dead, DamageSource source) {
		ADVENTURE_ROOT.award(player);
		String name = AdvancementMobs.getName(dead);
		if (dead instanceof IMob || name != null && AdvancementSteps.MONSTERS.get().contains(name)) {
			KILL_A_MOB.award(player);
		}
		KILL_ALL_MOBS.advance(player, name);
		if (dead instanceof EntityRaider && OminousBanner.isOminous(dead.getEquipmentInSlot(4))) {
			VOLUNTARY_EXILE.award(player);
		}

		Entity projectile = source.getSourceOfDamage();
		if ("skeleton".equals(name) && dead instanceof EntitySkeleton && source.isProjectile() && isFartherThan(player, dead, SNIPER_DISTANCE)) {
			SNIPER_DUEL.award(player);
		}
		if (dead instanceof EntityFrostbite && projectile instanceof EntityIceBall) {
			WHAT_GOES_AROUND_COMES_AROUND.award(player);
		}
		if ("breeze".equals(name) && projectile instanceof EntityBreezeWindCharge) {
			BLOWBACK.award(player);
		}
		if (projectile instanceof EntityCrossbowArrow) {
			onCrossbowKill(player, dead, projectile);
		}
	}

	private static boolean isFartherThan(Entity entity, Entity other, double distance) {
		double x = entity.posX - other.posX;
		double z = entity.posZ - other.posZ;
		return x * x + z * z >= distance * distance;
	}

	private void onCrossbowKill(EntityPlayer player, EntityLivingBase dead, Entity arrow) {
		if (dead instanceof EntityPillager) {
			WHOS_THE_PILLAGER_NOW.award(player);
		}
		List<Entity> kills = arrowKills.computeIfAbsent(arrow, key -> new ArrayList<>());
		kills.add(dead);
		if (kills.stream().filter(EntityPhantom.class::isInstance).count() >= 2) {
			TWO_BIRDS_ONE_ARROW.award(player);
		}
		if (kills.stream().map(Object::getClass).distinct().count() >= ARBALIST_KILLS) {
			ARBALISTIC.award(player);
		}
	}

	/* Items and blocks */

	@SubscribeEvent
	public void onFinishUsing(PlayerUseItemEvent.Finish event) {
		EnumAction action = event.item.getItemUseAction();
		if (!event.entityPlayer.worldObj.isRemote && (action == EnumAction.eat || action == EnumAction.drink)) {
			HUSBANDRY_ROOT.award(event.entityPlayer);
			BALANCED_DIET.advance(event.entityPlayer, AdvancementSteps.getFoodName(event.item));
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onPlace(BlockEvent.PlaceEvent event) {
		World world = event.world;
		if (world.isRemote) {
			return;
		}
		Block block = event.placedBlock;
		boolean isSnifferSeed = ModBlocks.TORCHFLOWER_CROP.isEnabled() && block == ModBlocks.TORCHFLOWER_CROP.get() || ModBlocks.PITCHER_CROP.isEnabled() && block == ModBlocks.PITCHER_CROP.get();
		if (isSnifferSeed) {
			PLANT_ANY_SNIFFER_SEED.award(event.player);
		}
		if (isSnifferSeed || block == Blocks.wheat || block == Blocks.pumpkin_stem || block == Blocks.melon_stem || block == Blocks.nether_wart
				|| ModBlocks.BEETROOTS.isEnabled() && block == ModBlocks.BEETROOTS.get()) {
			PLANT_SEED.award(event.player);
		}
		if (block instanceof BlockCreakingHeart || BlockCreakingHeart.isLog(world, event.x, event.y, event.z)) {
			if (BlockCreakingHeart.isNextToRootedHeart(world, event.x, event.y, event.z)) {
				HEART_TRANSPLANTER.award(event.player);
			}
		}
		if (ModBlocks.CHISELED_BOOKSHELF.isEnabled() && isComparatorReadingBooks(world, event.x, event.y, event.z, block)) {
			READ_POWER_OF_CHISELED_BOOKSHELF.award(event.player);
		}
	}

	private static boolean isComparatorReadingBooks(World world, int x, int y, int z, Block placed) {
		if (placed instanceof BlockRedstoneComparator) {
			int direction = BlockDirectional.getDirection(world.getBlockMetadata(x, y, z));
			return world.getBlock(x + Direction.offsetX[direction], y, z + Direction.offsetZ[direction]) == ModBlocks.CHISELED_BOOKSHELF.get();
		}
		if (placed != ModBlocks.CHISELED_BOOKSHELF.get()) {
			return false;
		}
		for (int direction = 0; direction < 4; direction++) {
			int comparatorX = x - Direction.offsetX[direction];
			int comparatorZ = z - Direction.offsetZ[direction];
			if (world.getBlock(comparatorX, y, comparatorZ) instanceof BlockRedstoneComparator
					&& BlockDirectional.getDirection(world.getBlockMetadata(comparatorX, y, comparatorZ)) == direction) {
				return true;
			}
		}
		return false;
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onUseBlock(PlayerInteractEvent event) {
		if (event.world.isRemote || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || event.useBlock == cpw.mods.fml.common.eventhandler.Event.Result.DENY) {
			return;
		}
		ItemStack held = event.entityPlayer.getHeldItem();
		if (held != null && held.getItem() instanceof ItemRecord && event.world.getBlock(event.x, event.y, event.z) == Blocks.jukebox && event.world.getBlockMetadata(event.x, event.y, event.z) == 0
				&& "meadow".equals(OverworldAPI.getName(event.world.getBiomeGenForCoords(event.x, event.z)))) {
			PLAY_JUKEBOX_IN_MEADOWS.award(event.entityPlayer);
		}
	}

	@SubscribeEvent
	public void onCrafted(PlayerEvent.ItemCraftedEvent event) {
		if (event.player.worldObj.isRemote || !ModBlocks.DECORATED_POT.isEnabled() || event.crafting.getItem() != ModBlocks.DECORATED_POT.getItem()) {
			return;
		}
		int sherds = 0;
		IInventory grid = event.craftMatrix;
		for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
			ItemStack stack = grid.getStackInSlot(slot);
			if (stack != null && stack.getItem() == ModItems.POTTERY_SHERD.get()) {
				sherds++;
			}
		}
		if (sherds == 4) {
			CRAFT_DECORATED_POT_USING_ONLY_SHERDS.award(event.player);
		}
	}

	/**
	 * @param stack What the player took out of a smithing table
	 */
	public static void onSmithed(EntityPlayer player, ItemStack stack) {
		ArmorTrim trim = ArmorTrim.get(stack);
		if (trim != null) {
			TRIM_WITH_ANY_ARMOR_PATTERN.award(player);
			TRIM_WITH_ALL_EXCLUSIVE_ARMOR_PATTERNS.advance(player, trim.pattern.name);
		}
	}

	/**
	 * @param result What a crafter has made
	 */
	public static void onCrafterUsed(World world, int x, int y, int z, ItemStack result) {
		if (result.getItem() == ModBlocks.CRAFTER.getItem()) {
			awardAround(CRAFTERS_CRAFTING_CRAFTERS, world, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1), CRAFTER_RANGE);
		}
	}

	private static void awardAround(OverworldAdvancement advancement, World world, AxisAlignedBB box, double range) {
		for (EntityPlayer player : world.getEntitiesWithinAABB(EntityPlayer.class, box.expand(range, range, range))) {
			advancement.award(player);
		}
	}

	/* World */

	@SubscribeEvent
	public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.toDim == -1) {
			ENTER_THE_NETHER.award(event.player);
		} else if (event.toDim == 1) {
			ENTER_THE_END.award(event.player);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onJoinWorld(EntityJoinWorldEvent event) {
		//One that was loaded is already in its chunk
		if (!event.world.isRemote && event.entity instanceof EntityIronGolem golem && !golem.addedToChunk && golem.ticksExisted == 0 && golem.isPlayerCreated()) {
			awardAround(SUMMON_IRON_GOLEM, event.world, golem.boundingBox, GOLEM_RANGE);
		}
	}

	/**
	 * @param x Of the lightning rod, as the others
	 */
	public static void onLightningRodStruck(World world, int x, int y, int z) {
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
		for (EntityLiving villager : world.getEntitiesWithinAABB(EntityVillager.class, box.expand(BYSTANDER_RANGE, BYSTANDER_RANGE, BYSTANDER_RANGE))) {
			if (villager.isEntityAlive()) {
				awardAround(LIGHTNING_ROD_WITH_VILLAGER_NO_FIRE, world, box, LIGHTNING_RANGE);
				return;
			}
		}
	}

	/* Allays */

	/**
	 * @param noteBlockPlayer Who the allay likes, if it brings the item to a note block. Otherwise null.
	 */
	public static void onAllayGives(Entity item, ItemStack stack, EntityPlayer noteBlockPlayer) {
		item.getEntityData().setBoolean(GIVEN_TAG, true);
		if (noteBlockPlayer != null && stack.getItem() == Items.cake) {
			ALLAY_DELIVER_CAKE_TO_NOTE_BLOCK.award(noteBlockPlayer);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onPickup(EntityItemPickupEvent event) {
		NBTTagCompound data = event.item.getEntityData();
		if (!event.item.worldObj.isRemote && data.getBoolean(GIVEN_TAG)) {
			ALLAY_DELIVER_ITEM_TO_PLAYER.award(event.entityPlayer);
		}
	}
}
