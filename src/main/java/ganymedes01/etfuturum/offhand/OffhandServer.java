package ganymedes01.etfuturum.offhand;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.OffhandActionMessage;
import ganymedes01.etfuturum.network.OffhandPacketMessage;
import ganymedes01.etfuturum.network.OffhandRulesMessage;
import ganymedes01.etfuturum.network.OffhandStackMessage;
import ganymedes01.etfuturum.mixins.early.offhand.S2FPacketSetSlotAccessor;
import ganymedes01.etfuturum.mixins.early.offhand.S30PacketWindowItemsAccessor;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemMapBase;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Uses the off hand when a client asks for it, and tells the clients what is in it.
 */
public final class OffhandServer {

	public static final OffhandServer INSTANCE = new OffhandServer();

	private OffhandServer() {
	}

	@SubscribeEvent
	public void onLogin(PlayerLoggedInEvent event) {
		if (event.player instanceof EntityPlayerMP player && !(player instanceof FakePlayer)) {
			EtFuturum.networkWrapper.sendTo(new OffhandRulesMessage(), player);
		}
	}

	@SubscribeEvent
	public void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.target instanceof EntityPlayerMP target && event.entityPlayer instanceof EntityPlayerMP viewer) {
			EtFuturum.networkWrapper.sendTo(new OffhandStackMessage(target.getEntityId(), Offhand.get(target)), viewer);
			if (Offhand.isUsing(target)) {
				EtFuturum.networkWrapper.sendTo(new OffhandActionMessage(target.getEntityId(), OffhandActionMessage.Action.USE), viewer);
			}
		}
	}

	@SubscribeEvent
	public void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP player) || player instanceof FakePlayer || player.playerNetServerHandler == null) {
			return;
		}
		ItemStack stack = Offhand.get(player);
		OffhandState state = Offhand.getState(player);
		if (!ItemStack.areItemStacksEqual(stack, state.getSentStack())) {
			state.setSentStack(ItemStack.copyItemStack(stack));
			sendToTracking(player, new OffhandStackMessage(player.getEntityId(), stack));
			if (player.openContainer != player.inventoryContainer) {
				//The other container has no slot for it
				sendStack(player);
			}
		}
		if (stack != null && stack.getItem().isMap()) {
			Packet packet = ((ItemMapBase) stack.getItem()).func_150911_c/*createMapDataPacket*/(stack, player.worldObj, player);
			if (packet != null) {
				player.playerNetServerHandler.sendPacket(packet);
			}
		}
	}

	private static void sendToTracking(EntityPlayer player, IMessage message) {
		if (player.worldObj instanceof WorldServer world) {
			world.getEntityTracker().func_151247_a/*sendToAllTrackingEntity*/(player, EtFuturum.networkWrapper.getPacketFrom(message));
		}
	}

	/**
	 * Others have to see the other arm.
	 */
	public static void sendSwing(EntityPlayer player) {
		sendToTracking(player, new OffhandActionMessage(player.getEntityId(), OffhandActionMessage.Action.SWING));
	}

	/**
	 * To be called when the player starts to use an item.
	 */
	public static void sendUse(EntityPlayer player) {
		OffhandState state = Offhand.getState(player);
		if (state.isUsing() != state.hasSentUsing()) {
			state.setSentUsing(state.isUsing());
			sendToTracking(player, new OffhandActionMessage(player.getEntityId(), state.isUsing() ? OffhandActionMessage.Action.USE : OffhandActionMessage.Action.USE_MAIN_HAND));
		}
	}

	private static void sendStack(EntityPlayerMP player) {
		EtFuturum.networkWrapper.sendTo(new OffhandStackMessage(player.getEntityId(), Offhand.get(player)), player);
	}

	/**
	 * What the client believes about slots while the hands are swapped would be wrong afterwards.
	 *
	 * @return If the packet is about slots and will be sent later
	 */
	public static boolean postpone(EntityPlayerMP player, Packet packet) {
		if (!Offhand.isSwapped(player)) {
			return false;
		}
		PendingSlots pending = Offhand.getState(player).getPendingSlots();
		if (packet instanceof S2FPacketSetSlot) {
			S2FPacketSetSlotAccessor accessor = (S2FPacketSetSlotAccessor) packet;
			if (accessor.etfuturum$getWindow() < 0) {
				return false;
			}
			pending.slots.add(accessor.etfuturum$getWindow() << 16 | accessor.etfuturum$getSlot() & 0xFFFF);
			return true;
		}
		if (packet instanceof S30PacketWindowItems) {
			pending.windows.add(((S30PacketWindowItemsAccessor) packet).etfuturum$getWindow());
			return true;
		}
		return false;
	}

	/**
	 * To be called when the hands are no longer swapped.
	 */
	static void sendPendingSlots(EntityPlayerMP player) {
		PendingSlots pending = Offhand.getState(player).getPendingSlots();
		if (pending.slots.isEmpty() && pending.windows.isEmpty()) {
			return;
		}
		List<Integer> slots = new ArrayList<>(pending.slots);
		List<Integer> windows = new ArrayList<>(pending.windows);
		pending.slots.clear();
		pending.windows.clear();
		if (player.playerNetServerHandler == null) {
			return;
		}
		for (int window : windows) {
			Container container = getContainer(player, window);
			if (container != null) {
				player.playerNetServerHandler.sendPacket(new S30PacketWindowItems(window, container.getInventory()));
			}
		}
		for (int entry : slots) {
			int window = entry >> 16;
			int slot = entry & 0xFFFF;
			Container container = getContainer(player, window);
			if (container != null && slot < container.inventorySlots.size() && !windows.contains(window)) {
				player.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(window, slot, container.getSlot(slot).getStack()));
			}
		}
		sendStack(player);
	}

	private static Container getContainer(EntityPlayerMP player, int window) {
		return window == player.inventoryContainer.windowId ? player.inventoryContainer : window == player.openContainer.windowId ? player.openContainer : null;
	}

	/**
	 * Processes a packet with which the player uses a hand.
	 */
	public static void recordUse(EntityPlayerMP player, Runnable use) {
		Offhand.getState(player).getResults().record(player, use);
	}

	/**
	 * To be called when the hand that is used has done something for sure.
	 */
	public static void onHandActed(EntityPlayer player) {
		if (player instanceof EntityPlayerMP) {
			Offhand.getState(player).getResults().setActed();
		}
	}

	/**
	 * The player has pressed the key that swaps the hands.
	 */
	public static void swapHands(EntityPlayerMP player) {
		if (player.isEntityAlive() && !SpectatorMode.isSpectator(player)) {
			Offhand.swapHands(player);
			player.inventoryContainer.detectAndSendChanges();
		}
	}

	/**
	 * A client has used a hand and says which one.
	 */
	public static void process(EntityPlayerMP player, OffhandPacketMessage message) {
		Packet packet = message.getPacket(player);
		if (packet == null || !Offhand.isAvailable(player) || Offhand.isSwapped(player)) {
			return;
		}
		if (message.firstCount > 0 && !Offhand.getState(player).getResults().canUseSecondHand(message.click, message.firstCount)) {
			if (packet instanceof C08PacketPlayerBlockPlacement placement) {
				undoOnClient(player, placement);
			}
			return;
		}
		if (message.offhand && packet instanceof C08PacketPlayerBlockPlacement && player.isUsingItem() && !Offhand.isUsing(player)) {
			//The client no longer uses the main hand, or it wouldn't have clicked. Items that check isUsingItem would do nothing.
			player.clearItemInUse();
		}
		Runnable action = () -> packet.processPacket(player.playerNetServerHandler);
		if (message.offhand) {
			Offhand.run(player, action);
		} else {
			action.run();
		}
	}

	/**
	 * The client has already placed the block or used up the item.
	 */
	private static void undoOnClient(EntityPlayerMP player, C08PacketPlayerBlockPlacement packet) {
		int side = packet.func_149568_f/*getPlacedBlockDirection*/();
		if (side != 255) {
			World world = player.worldObj;
			int x = packet.func_149576_c/*getPlacedBlockX*/();
			int y = packet.func_149571_d/*getPlacedBlockY*/();
			int z = packet.func_149570_e/*getPlacedBlockZ*/();
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			if (world.blockExists(x, y, z) && player.getDistanceSq(x, y, z) < 1024) {
				player.playerNetServerHandler.sendPacket(new S23PacketBlockChange(x, y, z, world));
				player.playerNetServerHandler.sendPacket(new S23PacketBlockChange(x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ, world));
			}
		}
		player.sendContainerToPlayer(player.openContainer);
		sendStack(player);
		if (!player.isUsingItem()) {
			EtFuturum.networkWrapper.sendTo(new OffhandActionMessage(player.getEntityId(), OffhandActionMessage.Action.CANCEL), player);
		}
	}

	static final class PendingSlots {

		private final Set<Integer> slots = new LinkedHashSet<>();
		private final Set<Integer> windows = new LinkedHashSet<>();
	}
}
