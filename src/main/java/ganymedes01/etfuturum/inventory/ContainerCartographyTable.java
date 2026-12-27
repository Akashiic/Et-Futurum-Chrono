package ganymedes01.etfuturum.inventory;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.ducks.IExplorationMap;
import ganymedes01.etfuturum.ducks.ILockableMap;
import ganymedes01.etfuturum.world.map.ExplorationMaps;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

/**
 * Paper zooms a map out, an empty map copies it and a glass pane locks it. Only the server knows enough about the map to do it.
 */
public class ContainerCartographyTable extends ContainerTable {

	/** For the tooltip, because the client doesn't get the data of the map. */
	public static final String LOCKED = "etfuturum:locked";
	private static final String SCALING = "map_is_scaling";
	private static final String LOCKING = "etfuturum:locking";
	private static final int MAX_SCALE = 4;

	private boolean invalid;
	private boolean sentInvalid;

	public ContainerCartographyTable(InventoryPlayer inventory, World world, int x, int y, int z) {
		super(world, x, y, z, ModBlocks.CARTOGRAPHY_TABLE.get(), 2, "ui.cartography_table.take_result");
		addSlotToContainer(new Slot(input, 0, 15, 15) {
			@Override
			public boolean isItemValid(ItemStack stack) {
				return isMap(stack);
			}
		});
		addSlotToContainer(new Slot(input, 1, 15, 52) {
			@Override
			public boolean isItemValid(ItemStack stack) {
				return Action.get(stack) != null;
			}
		});
		addResultAndPlayerSlots(inventory, 145, 39);
	}

	private static boolean isMap(ItemStack stack) {
		return stack.getItem() == Items.filled_map;
	}

	public static boolean isLocked(ItemStack map) {
		return map.hasTagCompound() && map.getTagCompound().getBoolean(LOCKED);
	}

	/**
	 * @return If the item can't be used on this map
	 */
	public boolean isInvalid() {
		return invalid;
	}

	@Override
	public void onCraftMatrixChanged(IInventory inventory) {
		if (!world.isRemote) {
			ItemStack map = getInput(0);
			Action action = Action.get(getInput(1));
			ItemStack stack = map == null || action == null ? null : getResult(map, action);
			invalid = map != null && action != null && stack == null;
			result.setInventorySlotContents(0, stack);
		}
		super.onCraftMatrixChanged(inventory);
	}

	private ItemStack getResult(ItemStack map, Action action) {
		MapData data = Items.filled_map.getMapData(map, world);
		ItemStack stack = map.copy();
		stack.stackSize = 1;
		if (action == Action.COPY) {
			stack.stackSize = 2;
			return stack;
		}
		if (((ILockableMap) data).etfuturum$isLocked() || action == Action.SCALE && (data.scale >= MAX_SCALE || ExplorationMaps.getMap(map) != null)) {
			return null;
		}
		NBTTagCompound nbt = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
		nbt.setBoolean(action == Action.SCALE ? SCALING : LOCKING, true);
		stack.setTagCompound(nbt);
		return stack;
	}

	@Override
	protected void finishResult(EntityPlayer player, ItemStack stack) {
		NBTTagCompound nbt = stack.getTagCompound();
		if (nbt == null) {
			return;
		}
		if (nbt.getBoolean(SCALING)) {
			stack.getItem().onCreated(stack, world, player);
			nbt.removeTag(SCALING);
		} else if (nbt.getBoolean(LOCKING)) {
			lock(stack);
			nbt.removeTag(LOCKING);
			nbt.setBoolean(LOCKED, true);
		}
		if (nbt.hasNoTags()) {
			stack.setTagCompound(null);
		}
	}

	private void lock(ItemStack stack) {
		MapData old = Items.filled_map.getMapData(stack, world);
		stack.setItemDamage(world.getUniqueDataId("map"));
		String name = "map_" + stack.getItemDamage();
		MapData data = new MapData(name);
		data.xCenter = old.xCenter;
		data.zCenter = old.zCenter;
		data.dimension = old.dimension;
		data.scale = old.scale;
		data.colors = old.colors.clone();
		((ILockableMap) data).etfuturum$setLocked(true);
		if (ConfigBlocksItems.enableExplorationMaps) {
			((IExplorationMap) data).etfuturum$copyTargets(old);
		}
		data.markDirty();
		world.setItemData(name, data);
	}

	@Override
	protected void onResultTaken() {
		input.decrStackSize(0, 1);
		input.decrStackSize(1, 1);
	}

	@Override
	protected int getInputSlotFor(ItemStack stack) {
		return isMap(stack) ? 0 : Action.get(stack) != null ? 1 : -1;
	}

	/**
	 * The client can't foresee the result, and the game only sends what the client got wrong after a click.
	 */
	@Override
	public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player) {
		ItemStack stack = super.slotClick(slot, button, mode, player);
		if (player instanceof EntityPlayerMP) {
			((EntityPlayerMP) player).sendContainerToPlayer(this);
		}
		return stack;
	}

	@Override
	public void addCraftingToCrafters(ICrafting player) {
		super.addCraftingToCrafters(player);
		player.sendProgressBarUpdate(this, 0, invalid ? 1 : 0);
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		if (sentInvalid != invalid) {
			for (Object player : crafters) {
				((ICrafting) player).sendProgressBarUpdate(this, 0, invalid ? 1 : 0);
			}
			sentInvalid = invalid;
		}
	}

	@Override
	public void updateProgressBar(int id, int value) {
		if (id == 0) {
			invalid = value != 0;
		}
	}

	public enum Action {
		SCALE,
		COPY,
		LOCK;

		public static Action get(ItemStack stack) {
			if (stack == null) {
				return null;
			}
			Item item = stack.getItem();
			return item == Items.paper ? SCALE : item == Items.map ? COPY : item == Item.getItemFromBlock(Blocks.glass_pane) ? LOCK : null;
		}
	}
}
