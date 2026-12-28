package ganymedes01.etfuturum.vibration;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.api.elytra.IElytraPlayer;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import ganymedes01.etfuturum.entities.EntityCushion;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.block.BlockRedstoneOre;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.PlaySoundAtEntityEvent;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.event.world.NoteBlockEvent;
import net.minecraftforge.event.world.WorldEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Emits the vibrations that can be found out with events. The rest comes from {@link VibrationWorldAccess} and the mixins in the vibrations package.
 */
public class VibrationEventHandler {
	public static final VibrationEventHandler INSTANCE = new VibrationEventHandler();

	private static final int MIN_CONTAINER_SIZE = 27;
	private static final int ELYTRA_INTERVAL = 10;

	private final Map<EntityPlayer, PlayerState> playerStates = new WeakHashMap<>();

	/**
	 * The last block that was right-clicked, the effects of blocks do not tell who caused them.
	 */
	private Interaction interaction;

	private VibrationEventHandler() {
	}

	/**
	 * @return The player that right-clicked the block or the one next to it in this tick, or null
	 */
	Entity getActor(World world, int x, int y, int z) {
		return interaction != null && interaction.isRecent(world) && interaction.isNear(x, y, z) ? interaction.player : null;
	}

	void onVibration(World world, double x, double y, double z) {
		if (interaction != null && interaction.world == world && interaction.x == MathHelper.floor_double(x)
				&& interaction.y == MathHelper.floor_double(y) && interaction.z == MathHelper.floor_double(z)) {
			interaction.vibrated = true;
		}
	}

	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event) {
		if (!event.world.isRemote) {
			event.world.addWorldAccess(new VibrationWorldAccess(event.world));
		}
	}

	@SubscribeEvent
	public void onWorldUnload(WorldEvent.Unload event) {
		VibrationManager.removeWorld(event.world);
		if (interaction != null && interaction.world == event.world) {
			interaction = null;
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onInteract(PlayerInteractEvent event) {
		if (!event.world.isRemote && event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
			interaction = new Interaction(event.entityPlayer, event.world, event.x, event.y, event.z);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onPlace(BlockEvent.PlaceEvent event) {
		boolean tilled = event.itemInHand != null && event.itemInHand.getItem() instanceof ItemHoe;
		VibrationManager.emit(event.world, tilled ? VibrationEvent.BLOCK_CHANGE : VibrationEvent.BLOCK_PLACE, event.x, event.y, event.z, event.player, event.placedBlock);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onHurt(LivingHurtEvent event) {
		VibrationManager.emit(VibrationEvent.ENTITY_DAMAGE, event.entity);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeath(LivingDeathEvent event) {
		VibrationManager.emit(VibrationEvent.ENTITY_DIE, event.entity);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onExplosion(ExplosionEvent.Detonate event) {
		VibrationManager.emit(event.world, VibrationEvent.EXPLODE, event.explosion.explosionX, event.explosion.explosionY, event.explosion.explosionZ, event.explosion.exploder, null);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onNote(NoteBlockEvent.Play event) {
		VibrationManager.emit(event.world, VibrationEvent.NOTE_BLOCK_PLAY, event.x, event.y, event.z, getActor(event.world, event.x, event.y, event.z), null);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onUseItem(PlayerUseItemEvent.Finish event) {
		EnumAction action = event.item.getItemUseAction();
		if (action == EnumAction.eat || action == EnumAction.drink) {
			VibrationManager.emit(action == EnumAction.eat ? VibrationEvent.EAT : VibrationEvent.DRINK, event.entity);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onEntityJoin(EntityJoinWorldEvent event) {
		Entity entity = event.entity;
		if (event.world.isRemote || entity.addedToChunk) { //Entities that are loaded together with a chunk were already added to it
			return;
		}
		if (entity instanceof IProjectile || entity instanceof EntityFireball || entity instanceof EntityFireworkRocket || entity instanceof EntityEnderEye) {
			Entity shooter = getShooter(entity);
			emitAt(VibrationEvent.PROJECTILE_SHOOT, entity, shooter == null ? entity : shooter);
		} else if (entity instanceof EntityTNTPrimed) {
			emitAt(VibrationEvent.PRIME_FUSE, entity, ((EntityTNTPrimed) entity).getTntPlacedBy());
		} else if (entity instanceof EntityLeashKnot) {
			emitAt(VibrationEvent.BLOCK_ATTACH, entity, getActorNear(entity));
		} else if (entity instanceof EntityBoat || entity instanceof EntityNewBoat || entity instanceof EntityMinecart || entity instanceof EntityHanging
				|| entity instanceof EntityArmourStand || entity instanceof EntityEnderCrystal || entity instanceof EntityCushion) {
			emitAt(VibrationEvent.ENTITY_PLACE, entity, getActorNear(entity));
		} else if (entity instanceof EntityLiving) {
			Entity actor = getActorNear(entity);
			ItemStack held = actor == null ? null : ((EntityPlayer) actor).getHeldItem();
			if (held != null && held.getItem() instanceof ItemMonsterPlacer) {
				emitAt(VibrationEvent.ENTITY_PLACE, entity, actor);
			}
		}
	}

	/**
	 * The bounding box of an entity that is about to spawn is not always up to date
	 */
	private static void emitAt(VibrationEvent event, Entity entity, Entity source) {
		VibrationManager.emit(entity.worldObj, event, entity.posX, entity.posY, entity.posZ, source, null);
	}

	private Entity getActorNear(Entity entity) {
		return getActor(entity.worldObj, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posY), MathHelper.floor_double(entity.posZ));
	}

	/**
	 * @return The entity that shot a projectile, or null
	 */
	public static Entity getShooter(Entity projectile) {
		if (projectile instanceof EntityArrow) {
			return ((EntityArrow) projectile).shootingEntity;
		}
		if (projectile instanceof EntityThrowable) {
			return ((EntityThrowable) projectile).getThrower();
		}
		return projectile instanceof EntityFireball ? ((EntityFireball) projectile).shootingEntity : null;
	}

	/**
	 * It has to see the names of the game, before other sounds replace them.
	 */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onEntitySound(PlaySoundAtEntityEvent event) {
		if (event.entity == null || event.entity.worldObj.isRemote || event.name == null) {
			return;
		}
		if (event.entity instanceof EntityArrow && (event.name.equals("random.bowhit") || event.name.endsWith(":item.crossbow.hit") || event.name.contains(":item.trident.hit"))) {
			VibrationManager.emit(VibrationEvent.PROJECTILE_LAND, event.entity);
		} else if (event.entity instanceof EntityCreeper && event.name.equals("creeper.primed")) {
			VibrationManager.emit(VibrationEvent.PRIME_FUSE, event.entity);
		} else if (event.entity instanceof EntityChicken && event.name.equals("mob.chicken.plop")) {
			VibrationManager.emit(VibrationEvent.ENTITY_PLACE, event.entity);
		} else if (event.entity instanceof EntityWolf && event.name.equals("mob.wolf.shake")) {
			VibrationManager.emit(VibrationEvent.ENTITY_ACTION, event.entity);
		} else if (event.entity instanceof EntityEnderman && event.name.equals("mob.endermen.portal")) {
			Entity entity = event.entity;
			VibrationManager.emit(entity.worldObj, VibrationEvent.TELEPORT, entity.prevPosX, entity.prevPosY, entity.prevPosZ, entity, null);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onTeleport(EnderTeleportEvent event) {
		if (event.entity instanceof EntityPlayer) { //This event does not mean that an enderman really teleports
			VibrationManager.emit(VibrationEvent.TELEPORT, event.entity);
		}
	}

	@SubscribeEvent
	public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		playerStates.remove(event.player);
		if (interaction != null && interaction.player == event.player) {
			interaction = null;
		}
	}

	/**
	 * Players only tick when a packet of their client arrives, that is too late for the last interaction if the client is slow.
	 */
	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		for (EntityPlayerMP player : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
			updatePlayer(player);
		}
		if (interaction != null) {
			interaction.emitChange();
		}
	}

	private void updatePlayer(EntityPlayer player) {
		PlayerState state = playerStates.get(player);
		if (state == null) {
			state = new PlayerState();
			playerStates.put(player, state);
			updateArmor(player, state, false);
		} else {
			updateArmor(player, state, true);
		}
		updateContainer(player, state);
		if (player.worldObj.getTotalWorldTime() % ELYTRA_INTERVAL == 0 && player instanceof IElytraPlayer && ((IElytraPlayer) player).etfu$isElytraFlying()) {
			VibrationManager.emit(VibrationEvent.ELYTRA_GLIDE, player);
		}
	}

	private void updateArmor(EntityPlayer player, PlayerState state, boolean emit) {
		for (int i = 0; i < state.armor.length; i++) {
			ItemStack stack = player.getCurrentArmor(i);
			Item item = stack == null ? null : stack.getItem();
			if (item != state.armor[i]) {
				state.armor[i] = item;
				if (emit) {
					VibrationManager.emit(item == null ? VibrationEvent.UNEQUIP : VibrationEvent.EQUIP, player);
				}
			}
		}
	}

	private void updateContainer(EntityPlayer player, PlayerState state) {
		int windowId = player.openContainer == null || player.openContainer == player.inventoryContainer ? 0 : player.openContainer.windowId;
		if (windowId == state.windowId) {
			return;
		}
		state.windowId = windowId;
		if (state.container != null) {
			VibrationManager.emit(player.worldObj, VibrationEvent.CONTAINER_CLOSE, state.container.xCoord, state.container.yCoord, state.container.zCoord, player, null);
			state.container = null;
		}
		if (windowId != 0) {
			state.container = findContainer(player, player.openContainer);
			if (state.container != null) {
				VibrationManager.emit(player.worldObj, VibrationEvent.CONTAINER_OPEN, state.container.xCoord, state.container.yCoord, state.container.zCoord, player, null);
			}
		}
	}

	/**
	 * Only blocks and entities that are meant to store items make a vibration, not machines.
	 *
	 * @return Where the inventory of the container is, or null
	 */
	private Vec3 findContainer(EntityPlayer player, Container container) {
		for (Object object : container.inventorySlots) {
			IInventory inventory = ((Slot) object).inventory;
			if (inventory == null || inventory == player.inventory) {
				continue;
			}
			if (inventory instanceof Entity) {
				Entity entity = (Entity) inventory;
				return Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
			}
			if (inventory.getSizeInventory() < MIN_CONTAINER_SIZE) {
				return null;
			}
			if (inventory instanceof TileEntity && ((TileEntity) inventory).getWorldObj() == player.worldObj) {
				TileEntity tile = (TileEntity) inventory;
				return Vec3.createVectorHelper(tile.xCoord + 0.5D, tile.yCoord + 0.5D, tile.zCoord + 0.5D);
			}
			//Large chests and ender chests
			return interaction != null && interaction.player == player && interaction.isRecent(player.worldObj)
					? Vec3.createVectorHelper(interaction.x + 0.5D, interaction.y + 0.5D, interaction.z + 0.5D) : null;
		}
		return null;
	}

	private static class PlayerState {
		private final Item[] armor = new Item[4];
		private int windowId;
		private Vec3 container;
	}

	private static class Interaction {
		private final EntityPlayer player;
		private final World world;
		private final int x;
		private final int y;
		private final int z;
		private final long time;
		private final Block block;
		private final int meta;
		/**
		 * If anything else already told what happened to the block
		 */
		private boolean vibrated;

		private Interaction(EntityPlayer player, World world, int x, int y, int z) {
			this.player = player;
			this.world = world;
			this.x = x;
			this.y = y;
			this.z = z;
			this.time = world.getTotalWorldTime();
			this.block = world.getBlock(x, y, z);
			this.meta = world.getBlockMetadata(x, y, z);
		}

		private boolean isRecent(World world) {
			return this.world == world && world.getTotalWorldTime() - time <= 1;
		}

		private boolean isNear(int x, int y, int z) {
			return Math.abs(this.x - x) <= 1 && Math.abs(this.y - y) <= 1 && Math.abs(this.z - z) <= 1;
		}

		/**
		 * Emits a vibration if the click changed the block, for example filled a cauldron or stripped a log.
		 */
		private void emitChange() {
			if (vibrated) {
				return;
			}
			vibrated = true;
			Block newBlock = world.getBlock(x, y, z);
			if ((newBlock != block || world.getBlockMetadata(x, y, z) != meta)
					&& !(block instanceof BlockRedstoneDiode || block instanceof BlockRedstoneOre || block instanceof BlockBed)) {
				VibrationManager.emit(world, VibrationEvent.BLOCK_CHANGE, x, y, z, player, null);
			}
		}
	}
}
