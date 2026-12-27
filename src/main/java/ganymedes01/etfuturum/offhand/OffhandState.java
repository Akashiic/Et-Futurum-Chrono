package ganymedes01.etfuturum.offhand;

import net.minecraft.item.ItemStack;

/**
 * What a player does with the off hand.
 */
public final class OffhandState {

	/** If the item in use is in the off hand. */
	private boolean using;
	/** If the last swing was one of the off hand. */
	private boolean swinging;
	/** If the server says that the item in use of another player is in the off hand. */
	private boolean usingOnServer;
	/** The last stack that other players were told about. */
	private ItemStack sentStack;
	private boolean sentUsing;
	private final OffhandServer.PendingSlots pendingSlots = new OffhandServer.PendingSlots();
	private final HandResults results = new HandResults();

	public boolean isUsing() {
		return using;
	}

	public void setUsing(boolean using) {
		this.using = using;
	}

	public boolean isSwinging() {
		return swinging;
	}

	public void setSwinging(boolean swinging) {
		this.swinging = swinging;
	}

	public boolean isUsingOnServer() {
		return usingOnServer;
	}

	public void setUsingOnServer(boolean usingOnServer) {
		this.usingOnServer = usingOnServer;
	}

	ItemStack getSentStack() {
		return sentStack;
	}

	void setSentStack(ItemStack sentStack) {
		this.sentStack = sentStack;
	}

	boolean hasSentUsing() {
		return sentUsing;
	}

	void setSentUsing(boolean sentUsing) {
		this.sentUsing = sentUsing;
	}

	OffhandServer.PendingSlots getPendingSlots() {
		return pendingSlots;
	}

	public HandResults getResults() {
		return results;
	}
}
