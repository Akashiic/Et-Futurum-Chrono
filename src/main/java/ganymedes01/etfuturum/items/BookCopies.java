package ganymedes01.etfuturum.items;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemCraftedEvent;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

/**
 * Copies of written books know how far they are from the original, and copies of copies can not be copied. The recipe gives only the
 * copies, and the book that was copied stays on the crafting grid.
 */
public final class BookCopies {

	public static final BookCopies INSTANCE = new BookCopies();

	private static final String GENERATION = "generation";
	private static final int LAST_COPIED_GENERATION = 1;

	private BookCopies() {
	}

	public static boolean canCopy(ItemStack book) {
		return book.hasTagCompound() && book.getTagCompound().getInteger(GENERATION) <= LAST_COPIED_GENERATION;
	}

	/**
	 * @return The book on the grid if everything else there is something to write in
	 */
	public static ItemStack findBook(IInventory grid) {
		ItemStack book = null;
		boolean hasBlankBook = false;
		for (int slot = 0; slot < grid.getSizeInventory(); slot++) {
			ItemStack stack = grid.getStackInSlot(slot);
			if (stack == null) {
				continue;
			}
			if (stack.getItem() == Items.written_book && book == null) {
				book = stack;
			} else if (stack.getItem() == Items.writable_book) {
				hasBlankBook = true;
			} else {
				return null;
			}
		}
		return hasBlankBook ? book : null;
	}

	/**
	 * @param copies What the recipe of 1.7.10 gives, with the copied book among them
	 */
	public static void prepareCopies(ItemStack copies, ItemStack book) {
		copies.stackSize--;
		copies.getTagCompound().setInteger(GENERATION, book.getTagCompound().getInteger(GENERATION) + 1);
	}

	/**
	 * The game takes one of every item from the grid after this, so the book gets one more.
	 */
	@SubscribeEvent
	public void onCrafted(ItemCraftedEvent event) {
		if (event.crafting != null && event.crafting.getItem() == Items.written_book && event.craftMatrix != null) {
			ItemStack book = findBook(event.craftMatrix);
			if (book != null && canCopy(book)) {
				book.stackSize++;
			}
		}
	}
}
