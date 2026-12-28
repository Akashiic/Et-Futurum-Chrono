package ganymedes01.etfuturum.entities.villager;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.advancement.OverworldAdvancement;
import ganymedes01.etfuturum.entities.EntityWanderingTrader;
import ganymedes01.etfuturum.network.MerchantOffersMessage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryMerchant;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotMerchantResult;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

/**
 * Shows all trades at once. Has the same slots as the one of this version, at other places, so mods that know that one can use it.
 */
public class ContainerModernMerchant extends ContainerMerchant {

	private static final int PAYMENT_SLOTS = 2;
	private static final int RESULT_SLOT = 2;
	private static final int INVENTORY_START = 3;
	private static final int INVENTORY_END = 39;
	private static final int[][] TRADE_SLOT_POSITIONS = {{136, 37}, {162, 37}, {220, 37}};
	/** How much further right everything is than in the one of this version. */
	private static final int INVENTORY_OFFSET = 100;
	private static final double STAR_TRADER_HEIGHT = 255;

	private final IMerchant merchant;
	private final EntityPlayer player;
	private final Inventory trades;

	public ContainerModernMerchant(InventoryPlayer inventory, IMerchant merchant) {
		super(inventory, merchant, inventory.player.worldObj);
		this.merchant = merchant;
		player = inventory.player;
		for (int i = INVENTORY_START; i < INVENTORY_END; i++) {
			getSlot(i).xDisplayPosition += INVENTORY_OFFSET;
		}
		trades = new Inventory(player, merchant);
		for (int i = 0; i < TRADE_SLOT_POSITIONS.length; i++) {
			Slot slot = i == RESULT_SLOT ? new ResultSlot(player, merchant, trades) : new Slot(trades, i, 0, 0);
			slot.slotNumber = i;
			slot.xDisplayPosition = TRADE_SLOT_POSITIONS[i][0];
			slot.yDisplayPosition = TRADE_SLOT_POSITIONS[i][1];
			inventorySlots.set(i, slot);
		}
	}

	/**
	 * Does what the player class does for the screen of this version.
	 *
	 * @param title The name of the merchant, or null
	 * @return false if the merchant has nothing to trade
	 */
	public static boolean open(EntityPlayerMP player, IMerchant merchant, String title) {
		VillagerData data = merchant instanceof Entity entity ? VillagerData.get(entity) : null;
		if (data != null && !data.prepareTrades(player)) {
			data.refuse();
			merchant.setCustomer(null);
			return false;
		}
		if ((title == null || title.isEmpty()) && merchant instanceof EntityWanderingTrader) {
			title = "entity.etfuturum.wandering_trader.name";
		}
		player.getNextWindowId();
		ContainerModernMerchant container = new ContainerModernMerchant(player.inventory, merchant);
		container.windowId = player.currentWindowId;
		player.openContainer = container;
		EtFuturum.networkWrapper.sendTo(container.createMessage(title == null ? "" : title), player);
		container.addCraftingToCrafters(player);
		return true;
	}

	/**
	 * Tells the client that something changed while the screen is open.
	 */
	static void sendOffers(EntityPlayerMP player) {
		if (player.openContainer instanceof ContainerModernMerchant container) {
			EtFuturum.networkWrapper.sendTo(container.createMessage(null), player);
			container.getMerchantInventory().resetRecipeAndSlots();
		}
	}

	private MerchantOffersMessage createMessage(String title) {
		VillagerData data = merchant instanceof Entity entity ? VillagerData.get(entity) : null;
		return new MerchantOffersMessage(windowId, title, merchant instanceof EntityLiving, data, merchant.getRecipes(player));
	}

	@Override
	public InventoryMerchant getMerchantInventory() {
		return trades;
	}

	@Override
	public void onCraftMatrixChanged(IInventory inventory) {
		trades.resetRecipeAndSlots();
		detectAndSendChanges();
	}

	/**
	 * Comes from the client when it chooses a trade. The server puts what the trade needs into the slots.
	 */
	@Override
	public void setCurrentRecipeIndex(int index) {
		trades.setCurrentRecipeIndex(index);
		MerchantRecipeList offers = merchant.getRecipes(player);
		if (player.worldObj.isRemote || offers == null || index < 0 || index >= offers.size()) {
			return;
		}
		for (int i = 0; i < PAYMENT_SLOTS; i++) {
			Slot slot = getSlot(i);
			ItemStack stack = slot.getStack();
			if (stack != null) {
				if (!mergeItemStack(stack, INVENTORY_START, INVENTORY_END, true) || stack.stackSize > 0) {
					slot.putStack(stack.stackSize > 0 ? stack : null);
					return;
				}
				slot.putStack(null);
			}
		}
		MerchantRecipe offer = (MerchantRecipe) offers.get(index);
		pay(0, offer.getItemToBuy(), offer);
		if (offer.hasSecondItemToBuy()) {
			pay(1, offer.getSecondItemToBuy(), offer);
		}
		detectAndSendChanges();
	}

	private void pay(int slot, ItemStack wanted, MerchantRecipe offer) {
		for (int i = INVENTORY_START; i < INVENTORY_END; i++) {
			ItemStack stack = getSlot(i).getStack();
			ItemStack paid = getSlot(slot).getStack();
			if (stack == null || !matches(stack, wanted, offer) || paid != null && !(paid.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(paid, stack))) {
				continue;
			}
			int count = Math.min(stack.stackSize, stack.getMaxStackSize() - (paid == null ? 0 : paid.stackSize));
			if (count > 0) {
				ItemStack moved = stack.copy();
				moved.stackSize = count + (paid == null ? 0 : paid.stackSize);
				getSlot(i).decrStackSize(count);
				getSlot(slot).putStack(moved);
			}
		}
	}

	/**
	 * @return If the item is what is wanted, no matter how many there are
	 */
	private static boolean matches(ItemStack stack, ItemStack wanted, MerchantRecipe offer) {
		return stack != null && stack.getItem() == wanted.getItem()
				&& (!((VillagerOffer) offer).etfuturum$isExact() || !stack.getHasSubtypes() || stack.getItemDamage() == wanted.getItemDamage());
	}

	private static boolean isPaid(MerchantRecipe offer, ItemStack first, ItemStack second) {
		if (!matches(first, offer.getItemToBuy(), offer) || first.stackSize < offer.getItemToBuy().stackSize) {
			return false;
		}
		return offer.hasSecondItemToBuy() ? matches(second, offer.getSecondItemToBuy(), offer) && second.stackSize >= offer.getSecondItemToBuy().stackSize : second == null;
	}

	@Override
	public void onContainerClosed(EntityPlayer player) {
		super.onContainerClosed(player);
		if (player.worldObj.isRemote) {
			return;
		}
		for (int i = 0; i < PAYMENT_SLOTS; i++) {
			ItemStack left = trades.getStackInSlotOnClosing(i);
			if (left != null) {
				player.dropPlayerItemWithRandomChoice(left, false);
			}
		}
		VillagerData data = merchant instanceof Entity entity ? VillagerData.get(entity) : null;
		if (data != null) {
			data.endTrades();
		}
	}

	/**
	 * Lets the player who trades take the items of a trade that also cares about metadata.
	 */
	private static final class Inventory extends InventoryMerchant {

		private final IMerchant merchant;
		private final EntityPlayer player;
		private MerchantRecipe offer;
		private int index;

		private Inventory(EntityPlayer player, IMerchant merchant) {
			super(player, merchant);
			this.merchant = merchant;
			this.player = player;
		}

		@Override
		public void resetRecipeAndSlots() {
			ItemStack first = getStackInSlot(0);
			ItemStack second = getStackInSlot(1);
			offer = find(first == null ? second : first, first == null ? null : second);
			if (offer == null && first != null && second != null) {
				offer = find(second, first);
			}
			setInventorySlotContents(RESULT_SLOT, offer == null ? null : offer.getItemToSell().copy());
			if (first != null || second != null) {
				merchant.func_110297_a_/*verifySellingItem*/(getStackInSlot(RESULT_SLOT));
			}
		}

		private MerchantRecipe find(ItemStack first, ItemStack second) {
			MerchantRecipeList offers = first == null ? null : merchant.getRecipes(player);
			if (offers == null) {
				return null;
			}
			if (index > 0 && index < offers.size()) {
				MerchantRecipe chosen = (MerchantRecipe) offers.get(index);
				return isPaid(chosen, first, second) && !chosen.isRecipeDisabled() ? chosen : null;
			}
			for (Object offer : offers) {
				if (isPaid((MerchantRecipe) offer, first, second)) {
					return ((MerchantRecipe) offer).isRecipeDisabled() ? null : (MerchantRecipe) offer;
				}
			}
			return null;
		}

		@Override
		public MerchantRecipe getCurrentRecipe() {
			return offer;
		}

		@Override
		public void setCurrentRecipeIndex(int newIndex) {
			index = newIndex;
			resetRecipeAndSlots();
		}

		private void pay(MerchantRecipe used) {
			boolean isSwapped = !isPaid(used, getStackInSlot(0), getStackInSlot(1));
			if (isSwapped && !(getStackInSlot(0) == null ? isPaid(used, getStackInSlot(1), null) : isPaid(used, getStackInSlot(1), getStackInSlot(0)))) {
				return;
			}
			ItemStack[] left = {getStackInSlot(0), getStackInSlot(1)};
			left[isSwapped ? 1 : 0].stackSize -= used.getItemToBuy().stackSize;
			if (used.hasSecondItemToBuy()) {
				left[isSwapped ? 0 : 1].stackSize -= used.getSecondItemToBuy().stackSize;
			}
			merchant.useRecipe(used);
			OverworldAdvancement.TRADE.award(player);
			if (player.posY >= STAR_TRADER_HEIGHT) {
				OverworldAdvancement.TRADE_AT_WORLD_HEIGHT.award(player);
			}
			for (int i = 0; i < PAYMENT_SLOTS; i++) {
				setInventorySlotContents(i, left[i] == null || left[i].stackSize <= 0 ? null : left[i]);
			}
			if (player instanceof EntityPlayerMP customer) {
				sendOffers(customer);
			} else {
				used.incrementToolUses();
				resetRecipeAndSlots();
			}
		}
	}

	private static final class ResultSlot extends SlotMerchantResult {

		private final Inventory trades;

		private ResultSlot(EntityPlayer player, IMerchant merchant, Inventory trades) {
			super(player, merchant, trades, RESULT_SLOT, 0, 0);
			this.trades = trades;
		}

		@Override
		public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
			onCrafting(stack);
			MerchantRecipe used = trades.getCurrentRecipe();
			if (used != null) {
				trades.pay(used);
			}
		}
	}
}
