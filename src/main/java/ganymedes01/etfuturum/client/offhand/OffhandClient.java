package ganymedes01.etfuturum.client.offhand;

import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.items.ItemShield;
import ganymedes01.etfuturum.network.OffhandActionMessage;
import ganymedes01.etfuturum.network.OffhandPacketMessage;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

/**
 * Uses both hands with one click, the second one only if the first one has done nothing.
 */
@SideOnly(Side.CLIENT)
public final class OffhandClient {

	private static final Minecraft MC = Minecraft.getMinecraft();

	private static boolean isClicking;
	private static boolean isSecondHand;
	private static boolean hasActed;
	/** Tells the server which packets belong to the same click. */
	private static byte click;
	private static int firstCount;
	private static boolean isSending;

	private OffhandClient() {
	}

	/**
	 * @param useHand What the game does for a click with the right mouse button
	 */
	public static void rightClick(Runnable useHand) {
		EntityClientPlayerMP player = MC.thePlayer;
		if (isClicking || player == null || MC.objectMouseOver == null || !Offhand.isAvailable(player) || Offhand.get(player) == null || Offhand.isSwapped(player)) {
			useHand.run();
			return;
		}
		ItemStack held = player.getHeldItem();
		GuiScreen screen = MC.currentScreen;
		Container container = player.openContainer;
		//Swords would never let the other hand do anything, and in newer versions they don't block
		boolean isSword = held != null && held.getItemUseAction() == EnumAction.block && !ItemShield.isShield(held);
		boolean offhandFirst = (isSword || Offhand.isUsedFirst(held, Offhand.get(player))) && !isOffhandDisabled(held);
		//Who sneaks with something in one of the hands doesn't open chests
		boolean skipFirst = held == null && player.isSneaking() && MC.objectMouseOver.typeOfHit == MovingObjectType.BLOCK;
		click = (byte) (click == Byte.MAX_VALUE ? 1 : click + 1);
		firstCount = 0;
		hasActed = false;
		isClicking = true;
		try {
			if (!skipFirst) {
				useHand(player, useHand, offhandFirst);
			}
			if (!hasActed && MC.thePlayer == player && !player.isUsingItem() && MC.currentScreen == screen && player.openContainer == container
					&& (offhandFirst || !isOffhandDisabled(player.getHeldItem()))) {
				isSecondHand = true;
				useHand(player, useHand, !offhandFirst);
			}
		} finally {
			isClicking = false;
			isSecondHand = false;
		}
	}

	private static void useHand(EntityPlayer player, Runnable useHand, boolean offhand) {
		if (offhand) {
			Offhand.run(player, useHand);
		} else {
			useHand.run();
		}
	}

	private static boolean isOffhandDisabled(ItemStack held) {
		return held != null && !ConfigMechanics.offhandDisabledWith.isEmpty() && ConfigMechanics.offhandDisabledWith.contains(GameData.getItemRegistry().getNameForObject(held.getItem()));
	}

	/**
	 * To be called while a hand is used.
	 */
	public static void setActed(boolean acted) {
		hasActed |= acted;
	}

	/**
	 * Tells the server which hand a packet is about.
	 *
	 * @return If the packet has been sent in another one
	 */
	public static boolean send(NetworkManager manager, Packet packet) {
		EntityClientPlayerMP player = MC.thePlayer;
		if (isSending || player == null || !MC.func_152345_ab()/*isCallingFromMinecraftThread*/ || player.sendQueue == null || player.sendQueue.getNetworkManager() != manager) {
			return false;
		}
		boolean offhand = Offhand.isSwapped(player);
		if (isClicking && !isSecondHand && (packet instanceof C08PacketPlayerBlockPlacement || packet instanceof C02PacketUseEntity)) {
			firstCount++;
		}
		if (!offhand && !isSecondHand) {
			return false;
		}
		OffhandPacketMessage message = OffhandPacketMessage.wrap(packet, offhand, isSecondHand ? click : 0, isSecondHand ? firstCount : 0);
		if (message == null) {
			return false;
		}
		isSending = true;
		try {
			EtFuturum.networkWrapper.sendToServer(message);
		} finally {
			isSending = false;
		}
		return true;
	}

	/**
	 * The server says what is in the off hand of a player.
	 */
	public static void setStack(int entityId, ItemStack stack) {
		EntityPlayer player = getPlayer(entityId);
		if (player == null) {
			return;
		}
		ItemStack old = Offhand.get(player);
		if (stack != null && player == MC.thePlayer && (old == null || old.stackSize < stack.stackSize)) {
			stack.animationsToGo = 5;
		}
		Offhand.set(player, stack);
	}

	private static EntityPlayer getPlayer(int entityId) {
		return MC.theWorld != null && MC.theWorld.getEntityByID(entityId) instanceof EntityPlayer player ? player : null;
	}

	/**
	 * The server says what a player does with the off hand.
	 */
	public static void act(int entityId, OffhandActionMessage.Action action) {
		EntityPlayer player = getPlayer(entityId);
		if (player == null) {
			return;
		}
		switch (action) {
			case SWING -> {
				if (player != MC.thePlayer) {
					Offhand.run(player, player::swingItem);
				}
			}
			case USE -> Offhand.getState(player).setUsingOnServer(true);
			case USE_MAIN_HAND -> Offhand.getState(player).setUsingOnServer(false);
			case CANCEL -> {
				if (Offhand.isUsing(player)) {
					player.clearItemInUse();
				}
			}
		}
	}
}
