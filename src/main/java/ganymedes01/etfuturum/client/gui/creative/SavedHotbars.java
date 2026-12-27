package ganymedes01.etfuturum.client.gui.creative;

import cpw.mods.fml.common.registry.GameData;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.Constants;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * The hotbars that players save in creative mode. They are kept in the folder of the game, for every world and server.
 */
public final class SavedHotbars {

	private static final int SIZE = InventoryPlayer.getHotbarSize();
	/** Of the first slot of the hotbar in the inventory of the player */
	private static final int FIRST_SLOT = 36;
	private static final String FILE = "hotbar.nbt";
	/** Marks the paper of an empty row, which can't be taken */
	private static final String LOCKED = "EFRCreativeSlotLock";

	/** After the size, which it needs */
	public static final SavedHotbars INSTANCE = new SavedHotbars();

	private final ItemStack[][] hotbars = new ItemStack[SIZE][SIZE];
	private boolean isLoaded;

	private SavedHotbars() {
	}

	private static File getFile() {
		return new File(Minecraft.getMinecraft().mcDataDir, FILE);
	}

	public ItemStack[] get(int index) {
		if (!isLoaded) {
			isLoaded = true;
			load();
		}
		return hotbars[index];
	}

	/**
	 * Fills the creative tab, with one hotbar in each row.
	 */
	public void addItems(List<ItemStack> items) {
		for (int index = 0; index < SIZE; index++) {
			ItemStack[] hotbar = get(index);
			boolean isEmpty = Arrays.stream(hotbar).allMatch(stack -> stack == null);
			for (int slot = 0; slot < SIZE; slot++) {
				items.add(isEmpty && slot == index ? getInfo(index) : ItemStack.copyItemStack(hotbar[slot]));
			}
		}
	}

	private static ItemStack getInfo(int index) {
		ItemStack paper = new ItemStack(Items.paper);
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setBoolean(LOCKED, true);
		paper.setTagCompound(nbt);
		paper.setStackDisplayName(EnumChatFormatting.RESET + I18n.format("inventory.etfuturum.hotbarInfo", SavedHotbarKeys.INSTANCE.getSaveName(), getHotbarKeyName(index)));
		return paper;
	}

	public static boolean isLocked(ItemStack stack) {
		return stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey(LOCKED);
	}

	private static String getHotbarKeyName(int index) {
		return GameSettings.getKeyDisplayString(Minecraft.getMinecraft().gameSettings.keyBindsHotbar[index].getKeyCode());
	}

	public void save(Minecraft mc, int index) {
		ItemStack[] hotbar = get(index);
		for (int slot = 0; slot < SIZE; slot++) {
			hotbar[slot] = ItemStack.copyItemStack(mc.thePlayer.inventory.mainInventory[slot]);
		}
		mc.ingameGUI.func_110326_a/*setRecordPlaying*/(I18n.format("inventory.etfuturum.hotbarSaved", SavedHotbarKeys.INSTANCE.getLoadName(), getHotbarKeyName(index)), false);
		write();
	}

	public void restore(Minecraft mc, int index) {
		ItemStack[] hotbar = get(index);
		for (int slot = 0; slot < SIZE; slot++) {
			ItemStack stack = ItemStack.copyItemStack(hotbar[slot]);
			mc.thePlayer.inventory.setInventorySlotContents(slot, stack);
			mc.playerController.sendSlotPacket(stack, FIRST_SLOT + slot);
		}
		mc.thePlayer.inventoryContainer.detectAndSendChanges();
	}

	private void load() {
		File file = getFile();
		if (!file.exists()) {
			return;
		}
		try {
			NBTTagCompound nbt = CompressedStreamTools.read(file);
			for (int index = 0; index < SIZE; index++) {
				NBTTagList list = nbt.getTagList(String.valueOf(index), Constants.NBT.TAG_COMPOUND);
				for (int slot = 0; slot < Math.min(SIZE, list.tagCount()); slot++) {
					hotbars[index][slot] = readStack(list.getCompoundTagAt(slot));
				}
			}
		} catch (IOException | RuntimeException e) {
			Logger.error("Can't read the saved hotbars in " + file + ": " + e);
		}
	}

	private void write() {
		NBTTagCompound nbt = new NBTTagCompound();
		for (int index = 0; index < SIZE; index++) {
			NBTTagList list = new NBTTagList();
			for (ItemStack stack : hotbars[index]) {
				list.appendTag(writeStack(stack));
			}
			nbt.setTag(String.valueOf(index), list);
		}
		File file = getFile();
		try {
			CompressedStreamTools.safeWrite(nbt, file);
		} catch (IOException e) {
			Logger.error("Can't write the saved hotbars to " + file + ": " + e);
		}
	}

	/**
	 * With the name, because the number of an item is not the same in every world.
	 */
	private static NBTTagCompound writeStack(ItemStack stack) {
		NBTTagCompound nbt = new NBTTagCompound();
		String name = stack == null ? null : GameData.getItemRegistry().getNameForObject(stack.getItem());
		if (name != null) {
			stack.writeToNBT(nbt);
			nbt.setString("id", name);
		}
		return nbt;
	}

	/**
	 * @return null if the slot is empty or the item doesn't exist anymore
	 */
	private static ItemStack readStack(NBTTagCompound nbt) {
		Item item = GameData.getItemRegistry().getObject(nbt.getString("id"));
		if (item == null) {
			return null;
		}
		NBTTagCompound withNumber = (NBTTagCompound) nbt.copy();
		withNumber.setShort("id", (short) Item.getIdFromItem(item));
		return ItemStack.loadItemStackFromNBT(withNumber);
	}
}
