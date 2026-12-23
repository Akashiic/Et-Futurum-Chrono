package ganymedes01.etfuturum.tileentities;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.Constants;

public class TileEntityLectern extends TileEntitySynced {

	private static final int MAX_SIGNAL = 14;

	private ItemStack book;
	private int page;

	public static boolean isBook(ItemStack stack) {
		return stack != null && (stack.getItem() == Items.written_book || stack.getItem() == Items.writable_book);
	}

	public ItemStack getBook() {
		return book;
	}

	public void setBook(ItemStack book) {
		this.book = book;
		page = 0;
		markForSync();
	}

	public int getPage() {
		return page;
	}

	/**
	 * @return If it is another page than before
	 */
	public boolean setPage(int page) {
		int newPage = MathHelper.clamp_int(page, 0, Math.max(getPageCount() - 1, 0));
		if (newPage == this.page) {
			return false;
		}
		this.page = newPage;
		markForSync();
		return true;
	}

	private int getPageCount() {
		return book == null || !book.hasTagCompound() ? 0 : book.getTagCompound().getTagList("pages", Constants.NBT.TAG_STRING).tagCount();
	}

	public int getComparatorSignal() {
		if (book == null) {
			return 0;
		}
		int pages = getPageCount();
		return MathHelper.floor_float((pages > 1 ? page / (pages - 1.0F) : 1) * MAX_SIGNAL) + 1;
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		if (book != null) {
			nbt.setTag("Book", book.writeToNBT(new NBTTagCompound()));
			nbt.setInteger("Page", page);
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		book = nbt.hasKey("Book") ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Book")) : null;
		page = nbt.getInteger("Page");
	}
}
