package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import ganymedes01.etfuturum.items.BundleContents;
import ganymedes01.etfuturum.items.ItemBundle;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Messages arrive on another thread. They wait for the next click, for which they matter, or for the end of the tick.
 */
public class BundleSelectHandler implements IMessageHandler<BundleSelectMessage, IMessage> {

	public static final BundleSelectHandler EVENTS = new BundleSelectHandler();
	private static final Queue<Runnable> PENDING = new ConcurrentLinkedQueue<>();

	@Override
	public IMessage onMessage(BundleSelectMessage message, MessageContext ctx) {
		EntityPlayerMP player = ctx.getServerHandler().playerEntity;
		PENDING.add(() -> select(player, message));
		return null;
	}

	/**
	 * Only on the server thread.
	 */
	public static void applyPending() {
		Runnable action;
		while ((action = PENDING.poll()) != null) {
			action.run();
		}
	}

	@SubscribeEvent
	public void onTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			applyPending();
		}
	}

	private static void select(EntityPlayerMP player, BundleSelectMessage message) {
		Container container = player.openContainer;
		if (container == null || container.windowId != message.windowID || message.slot < 0 || message.slot >= container.inventorySlots.size()) {
			return;
		}
		ItemStack stack = container.getSlot(message.slot).getStack();
		if (!ItemBundle.isBundle(stack)) {
			return;
		}
		select(stack, message.index);
		//The client has already done it
		ItemStack known = message.slot < container.inventoryItemStacks.size() ? container.inventoryItemStacks.get(message.slot) : null;
		if (ItemBundle.isBundle(known)) {
			select(known, message.index);
		}
	}

	public static void select(ItemStack bundle, int index) {
		BundleContents contents = new BundleContents(bundle);
		contents.select(index);
		contents.save();
	}
}
