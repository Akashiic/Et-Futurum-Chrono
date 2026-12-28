package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.blocks.BlockCopperChest;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.EntityCopperGolem;
import ganymedes01.etfuturum.entities.PanicCauses;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.common.util.ForgeDirection;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Takes items from the nearest copper chest and puts them into a chest that is empty or has the same item.
 */
public class EntityAITransportItems extends EntityAIBase {

	private static final int HORIZONTAL_RANGE = 32;
	private static final int VERTICAL_RANGE = 8;
	private static final int MIN_START_COOLDOWN = 60;
	private static final int MAX_START_COOLDOWN = 100;
	private static final int COOLDOWN = 140;
	private static final int LONG_COOLDOWN = 1200;
	private static final int MANY_UNREACHABLE = 8;
	private static final int MEMORY_TICKS = 6000;
	private static final int MAX_VISITED = 10;
	private static final int MAX_UNREACHABLE = 50;
	private static final int MAX_STACK = 16;

	private static final int PATH_INTERVAL = 5;
	private static final int MAX_PATHS = 4;
	private static final double WALK_REACH = 0.5D;
	private static final double PATH_END_REACH = 1;
	private static final double VERTICAL_REACH = 0.5D;
	private static final double QUEUE_DISTANCE = 3;
	private static final double MAX_MOVEMENT = 2;

	private static final int SOUND_TICK = 9;
	private static final int INTERACTION_TICKS = 60;

	private static final int UP = ForgeDirection.UP.ordinal();

	private final EntityCopperGolem golem;
	private final Set<BlockPos> visited = new HashSet<>();
	private final Set<BlockPos> unreachable = new HashSet<>();
	private int forgetTick;
	private int nextSearch;

	private Target target;
	private int nextPath;
	private int paths;

	/** The chests that it has opened, one or both halves. */
	private final List<TileEntity> opened = new ArrayList<>();
	private int interactionTicks;
	private double startX, startY, startZ;

	public EntityAITransportItems(EntityCopperGolem golem) {
		this.golem = golem;
		nextSearch = MathHelper.getRandomIntegerInRange(golem.getRNG(), MIN_START_COOLDOWN, MAX_START_COOLDOWN);
		setMutexBits(3);
	}

	private World getWorld() {
		return golem.worldObj;
	}

	@Override
	public boolean shouldExecute() {
		return canWork() && golem.ticksExisted >= nextSearch && findTarget();
	}

	@Override
	public boolean continueExecuting() {
		return canWork() && (target != null || findTarget());
	}

	private boolean canWork() {
		return !golem.getLeashed() && golem.getAITarget() == null && !PanicCauses.isAlarmed(golem);
	}

	@Override
	public void resetTask() {
		stopInteraction();
		target = null;
		golem.getNavigator().clearPathEntity();
	}

	@Override
	public void updateTask() {
		if (interactionTicks > 0) {
			interact();
		} else if (!target.isValid()) {
			target = null;
		} else {
			travel();
		}
	}

	/* Finding chests */

	private void forget() {
		visited.clear();
		unreachable.clear();
	}

	private void remember(Set<BlockPos> memory) {
		if (visited.isEmpty() && unreachable.isEmpty()) {
			forgetTick = golem.ticksExisted + MEMORY_TICKS;
		}
		memory.add(target.position);
		if (target.other != null) {
			memory.add(target.other);
		}
		target = null;
	}

	private boolean findTarget() {
		if (golem.ticksExisted > forgetTick) {
			forget();
		}
		target = visited.size() > MAX_VISITED || unreachable.size() > MAX_UNREACHABLE ? null : findNearest();
		paths = 0;
		if (target == null) {
			//Paths to chests that it can't get to are expensive
			nextSearch = golem.ticksExisted + (unreachable.size() > MANY_UNREACHABLE ? LONG_COOLDOWN : COOLDOWN);
			forget();
		}
		return target != null;
	}

	private Target findNearest() {
		World world = getWorld();
		boolean isSource = golem.getHeldItem() == null;
		int x = MathHelper.floor_double(golem.posX);
		int y = MathHelper.floor_double(golem.posY);
		int z = MathHelper.floor_double(golem.posZ);
		Target nearest = null;
		double nearestDistance = Double.MAX_VALUE;
		for (int chunkX = x - HORIZONTAL_RANGE >> 4; chunkX <= x + HORIZONTAL_RANGE >> 4; chunkX++) {
			for (int chunkZ = z - HORIZONTAL_RANGE >> 4; chunkZ <= z + HORIZONTAL_RANGE >> 4; chunkZ++) {
				if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
					continue;
				}
				for (Object tile : new ArrayList<>(world.getChunkFromChunkCoords(chunkX, chunkZ).chunkTileEntityMap.values())) {
					if (!(tile instanceof IInventory) || !(tile instanceof TileEntity chest) || chest.isInvalid() || Math.abs(chest.xCoord - x) > HORIZONTAL_RANGE
							|| Math.abs(chest.yCoord - y) > VERTICAL_RANGE || Math.abs(chest.zCoord - z) > HORIZONTAL_RANGE) {
						continue;
					}
					double distance = golem.getDistanceSq(chest.xCoord + 0.5D, chest.yCoord + 0.5D, chest.zCoord + 0.5D);
					if (distance >= nearestDistance) {
						continue;
					}
					BlockPos position = new BlockPos(chest.xCoord, chest.yCoord, chest.zCoord);
					if (visited.contains(position) || unreachable.contains(position)) {
						continue;
					}
					Target found = new Target(position, isSource);
					if (found.isValid() && found.getInventory() != null) {
						nearest = found;
						nearestDistance = distance;
					}
				}
			}
		}
		return nearest;
	}

	private static boolean isDestination(Block block) {
		return block instanceof BlockChest && !(block instanceof BlockCopperChest) || ConfigEntities.copperGolemChests.contains(Block.blockRegistry.getNameForObject(block));
	}

	/* Walking to them */

	private void travel() {
		boolean isStanding = golem.getNavigator().noPath();
		boolean isInUse = target.isInUse();
		if (canReach(isStanding ? PATH_END_REACH : WALK_REACH)) {
			golem.getNavigator().clearPathEntity();
			lookAtTarget();
			if (!isInUse) {
				startInteraction();
			}
		} else if (isInUse && golem.getDistanceSq(target.getX(), target.getY(), target.getZ()) < QUEUE_DISTANCE * QUEUE_DISTANCE) {
			golem.getNavigator().clearPathEntity();
			lookAtTarget();
		} else if (isStanding && golem.ticksExisted >= nextPath && golem.onGround) {
			nextPath = golem.ticksExisted + PATH_INTERVAL;
			PathEntity path = ++paths > MAX_PATHS ? null : golem.getNavigator().getPathToXYZ(target.position.getX(), target.position.getY(), target.position.getZ());
			if (path == null || !endsNearTarget(path) || !golem.getNavigator().setPath(path, 1)) {
				remember(unreachable);
			}
		}
	}

	private void lookAtTarget() {
		golem.getLookHelper().setLookPosition(target.getX(), target.getY(), target.getZ(), 30, 30);
	}

	private boolean endsNearTarget(PathEntity path) {
		PathPoint end = path.getFinalPathPoint();
		if (end == null) {
			return false;
		}
		double halfWidth = golem.width / 2;
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(end.xCoord + 0.5D - halfWidth, end.yCoord, end.zCoord + 0.5D - halfWidth,
				end.xCoord + 0.5D + halfWidth, end.yCoord + golem.height, end.zCoord + 0.5D + halfWidth);
		return target.isNear(box, PATH_END_REACH);
	}

	private boolean canReach(double distance) {
		return target.isNear(golem.boundingBox, distance) && canSeeTarget();
	}

	private boolean canSeeTarget() {
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			Vec3 eyes = Vec3.createVectorHelper(golem.posX, golem.posY + golem.getEyeHeight(), golem.posZ);
			Vec3 center = Vec3.createVectorHelper(target.getX() + side.offsetX * 0.5D, target.getY() + side.offsetY * 0.5D, target.getZ() + side.offsetZ * 0.5D);
			MovingObjectPosition hit = getWorld().func_147447_a/*rayTraceBlocks*/(eyes, center, false, true, false);
			if (hit == null || target.isPart(hit.blockX, hit.blockY, hit.blockZ)) {
				return true;
			}
		}
		return false;
	}

	/* Taking and placing items */

	private void startInteraction() {
		interactionTicks = 1;
		startX = golem.posX;
		startY = golem.posY;
		startZ = golem.posZ;
		IInventory inventory = target.getInventory();
		if (inventory == null) {
			interactionTicks = 0;
			remember(visited);
			return;
		}
		if (golem.getHeldItem() == null) {
			golem.setState(isEmpty(inventory) ? EntityCopperGolem.GETTING_NO_ITEM : EntityCopperGolem.GETTING_ITEM);
		} else {
			golem.setState(accepts(inventory, golem.getHeldItem()) ? EntityCopperGolem.DROPPING_ITEM : EntityCopperGolem.DROPPING_NO_ITEM);
		}
		openChest();
	}

	private void interact() {
		boolean isSource = golem.getHeldItem() == null;
		IInventory inventory = isSource == target.isSource && target.isValid() ? target.getInventory() : null;
		if (inventory == null || golem.getDistanceSq(startX, startY, startZ) > MAX_MOVEMENT * MAX_MOVEMENT) {
			// Somebody took its item, moved it away or blocked the chest
			stopInteraction();
			target = inventory == null ? null : target;
			return;
		}
		interactionTicks++;
		lookAtTarget();
		keepOpen();
		if (interactionTicks == SOUND_TICK) {
			golem.playInteractionSound();
		} else if (interactionTicks >= INTERACTION_TICKS) {
			stopInteraction();
			if (isSource ? takeItems(inventory) : placeItems(inventory)) {
				target = null;
				forget();
			} else {
				remember(visited);
			}
		}
	}

	private void stopInteraction() {
		closeChest();
		interactionTicks = 0;
		golem.setState(EntityCopperGolem.IDLE);
	}

	private boolean takeItems(IInventory inventory) {
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (stack != null && stack.stackSize > 0) {
				golem.setCurrentItemOrArmor(0, inventory.decrStackSize(slot, Math.min(stack.stackSize, MAX_STACK)));
				inventory.markDirty();
				return true;
			}
		}
		return false;
	}

	/**
	 * @return If nothing is left, the rest stays in its hand
	 */
	private boolean placeItems(IInventory inventory) {
		ItemStack held = golem.getHeldItem().copy();
		if (!accepts(inventory, held)) {
			return false;
		}
		int limit = Math.min(held.getMaxStackSize(), inventory.getInventoryStackLimit());
		for (int slot : getSlots(inventory)) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (!canInsert(inventory, slot, held) || stack != null && (!stack.isItemEqual(held) || !ItemStack.areItemStackTagsEqual(stack, held))) {
				continue;
			}
			int count = Math.min(held.stackSize, limit - (stack == null ? 0 : stack.stackSize));
			if (count <= 0) {
				continue;
			}
			ItemStack placed = held.splitStack(count);
			placed.stackSize += stack == null ? 0 : stack.stackSize;
			inventory.setInventorySlotContents(slot, placed);
			if (held.stackSize <= 0) {
				break;
			}
		}
		inventory.markDirty();
		golem.setCurrentItemOrArmor(0, held.stackSize <= 0 ? null : held);
		return held.stackSize <= 0;
	}

	private static int[] getSlots(IInventory inventory) {
		if (inventory instanceof ISidedInventory sided) {
			return sided.getAccessibleSlotsFromSide(UP);
		}
		int[] slots = new int[inventory.getSizeInventory()];
		for (int slot = 0; slot < slots.length; slot++) {
			slots[slot] = slot;
		}
		return slots;
	}

	private static boolean canInsert(IInventory inventory, int slot, ItemStack stack) {
		return inventory.isItemValidForSlot(slot, stack) && (!(inventory instanceof ISidedInventory sided) || sided.canInsertItem(slot, stack, UP));
	}

	private static boolean isEmpty(IInventory inventory) {
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			if (inventory.getStackInSlot(slot) != null) {
				return false;
			}
		}
		return true;
	}

	private static boolean accepts(IInventory inventory, ItemStack item) {
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			ItemStack stack = inventory.getStackInSlot(slot);
			if (stack != null && stack.getItem() == item.getItem() && (!item.getHasSubtypes() || stack.getItemDamage() == item.getItemDamage())) {
				return true;
			}
		}
		return isEmpty(inventory);
	}

	/* The lids */

	public boolean isUsing(TileEntity chest) {
		return opened.contains(chest);
	}

	private void openChest() {
		for (BlockPos position : new BlockPos[]{target.position, target.other}) {
			TileEntity tile = position == null ? null : getWorld().getTileEntity(position.getX(), position.getY(), position.getZ());
			if (tile instanceof IInventory inventory) {
				opened.add(tile);
				inventory.openInventory();
			}
		}
		emit(VibrationEvent.CONTAINER_OPEN);
	}

	/**
	 * Now and then a chest counts the players who look into it, and would close.
	 */
	private void keepOpen() {
		for (TileEntity tile : opened) {
			if (tile instanceof TileEntityChest chest && chest.numPlayersUsing <= 0 && !chest.isInvalid()) {
				chest.openInventory();
			}
		}
	}

	public void closeChest() {
		if (opened.isEmpty()) {
			return;
		}
		for (TileEntity tile : opened) {
			if (!tile.isInvalid() && tile.hasWorldObj() && (!(tile instanceof TileEntityChest chest) || chest.numPlayersUsing > 0)) {
				((IInventory) tile).closeInventory();
			}
		}
		emit(VibrationEvent.CONTAINER_CLOSE);
		opened.clear();
	}

	private void emit(VibrationEvent event) {
		TileEntity tile = opened.isEmpty() ? null : opened.get(0);
		if (tile != null) {
			VibrationManager.emit(getWorld(), event, tile.xCoord, tile.yCoord, tile.zCoord, golem, null);
		}
	}

	private class Target {

		private final BlockPos position;
		private final boolean isSource;
		private final Block block;
		/** The other half of a double chest, or null. */
		@Nullable
		private final BlockPos other;

		private Target(BlockPos position, boolean isSource) {
			this.position = position;
			this.isSource = isSource;
			block = getWorld().getBlock(position.getX(), position.getY(), position.getZ());
			other = findOther();
		}

		private double getX() {
			return position.getX() + 0.5D;
		}

		private double getY() {
			return position.getY() + 0.5D;
		}

		private double getZ() {
			return position.getZ() + 0.5D;
		}

		private BlockPos findOther() {
			if (block instanceof BlockCopperChest) {
				ForgeDirection side = BlockCopperChest.getConnection(getWorld(), position.getX(), position.getY(), position.getZ());
				return side == ForgeDirection.UNKNOWN ? null : position.offset(side);
			}
			if (block instanceof BlockChest) {
				for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
					BlockPos neighbor = position.offset(side);
					if (side.offsetY == 0 && getWorld().getBlock(neighbor.getX(), neighbor.getY(), neighbor.getZ()) == block) {
						return neighbor;
					}
				}
			}
			return null;
		}

		/**
		 * Its copper chest may oxidize on the way.
		 */
		private boolean isValid() {
			Block current = getWorld().getBlock(position.getX(), position.getY(), position.getZ());
			return isSource == (golem.getHeldItem() == null) && (isSource ? current instanceof BlockCopperChest : current == block && isDestination(current));
		}

		private boolean isPart(int x, int y, int z) {
			return isAt(position, x, y, z) || other != null && isAt(other, x, y, z);
		}

		private boolean isAt(BlockPos pos, int x, int y, int z) {
			return pos.getX() == x && pos.getY() == y && pos.getZ() == z;
		}

		private boolean isNear(AxisAlignedBB box, double distance) {
			int x = position.getX();
			int y = position.getY();
			int z = position.getZ();
			return box.expand(distance, VERTICAL_REACH, distance).intersectsWith(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
		}

		private boolean isInUse() {
			for (BlockPos pos : new BlockPos[]{position, other}) {
				if (pos != null && getWorld().getTileEntity(pos.getX(), pos.getY(), pos.getZ()) instanceof TileEntityChest chest && chest.numPlayersUsing > 0) {
					return true;
				}
			}
			return false;
		}

		/**
		 * @return null if it can't be opened
		 */
		private IInventory getInventory() {
			int x = position.getX();
			int y = position.getY();
			int z = position.getZ();
			TileEntity tile = getWorld().getTileEntity(x, y, z);
			if (!(tile instanceof IInventory inventory) || !isAllowed(tile, inventory)) {
				return null;
			}
			return tile instanceof TileEntityChest && block instanceof BlockChest chest ? chest.func_149951_m/*getInventory*/(getWorld(), x, y, z) : inventory;
		}

		/**
		 * Chests of other mods can belong to someone, or have a lock.
		 */
		private boolean isAllowed(TileEntity tile, IInventory inventory) {
			if (isSource || tile.getClass() == TileEntityChest.class || !(getWorld() instanceof WorldServer world)) {
				return true;
			}
			EntityPlayer player = FakePlayerFactory.getMinecraft(world);
			player.setPosition(getX(), getY(), getZ());
			return inventory.isUseableByPlayer(player);
		}
	}
}
