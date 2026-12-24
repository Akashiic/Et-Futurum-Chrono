package ganymedes01.etfuturum.core.utils.helpers;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;

import javax.annotation.Nullable;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public final class SyncedItem {

	/** The size is sent as a short, clients lose the connection if it doesn't fit. */
	private static final int MAX_TAG_SIZE = 30000;

	private SyncedItem() {
	}

	/**
	 * @return A copy to send to clients, without its data if there is too much of it
	 */
	@Nullable
	public static ItemStack forClients(@Nullable ItemStack stack) {
		if (stack == null) {
			return null;
		}
		ItemStack copy = stack.copy();
		if (copy.hasTagCompound() && !fits(copy)) {
			copy.setTagCompound(null);
		}
		return copy;
	}

	private static boolean fits(ItemStack stack) {
		SizeLimit limit = new SizeLimit();
		try {
			CompressedStreamTools.write(stack.getTagCompound(), new DataOutputStream(limit));
			return true;
		} catch (IOException e) {
			return false;
		}
	}

	private static class SizeLimit extends OutputStream {

		private int size;

		@Override
		public void write(int value) throws IOException {
			if (++size > MAX_TAG_SIZE) {
				throw new IOException("Too much data");
			}
		}
	}
}
