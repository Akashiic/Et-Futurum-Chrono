package ganymedes01.etfuturum.core.utils.helpers;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentTranslation;

/**
 * For blocks that only operators in creative mode can place, break and change, like command blocks.
 */
public final class OperatorBlocks {

	private OperatorBlocks() {
	}

	/**
	 * Has to be called on the server, the client doesn't know who is an operator.
	 */
	public static boolean canUse(EntityPlayer player) {
		return player.capabilities.isCreativeMode && BlockEntityData.isOperator(player);
	}

	/**
	 * The same, but tells the player why it isn't possible.
	 */
	public static boolean checkCanUse(EntityPlayer player) {
		if (canUse(player)) {
			return true;
		}
		//Not addChatMessage, that crashes for the fake players of other mods
		player.addChatComponentMessage(new ChatComponentTranslation("advMode.notAllowed"));
		return false;
	}
}
