package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import ganymedes01.etfuturum.core.utils.helpers.OperatorBlocks;
import ganymedes01.etfuturum.tileentities.IEditableTile;
import net.minecraft.entity.player.EntityPlayerMP;

public class BlockEditorUpdateHandler implements IMessageHandler<BlockEditorUpdateMessage, IMessage> {

	private static final double MAX_DISTANCE = 64;

	@Override
	public IMessage onMessage(BlockEditorUpdateMessage message, MessageContext ctx) {
		EntityPlayerMP player = ctx.getServerHandler().playerEntity;
		if (message.data != null && OperatorBlocks.checkCanUse(player) && player.getDistanceSq(message.x + 0.5D, message.y + 0.5D, message.z + 0.5D) <= MAX_DISTANCE * MAX_DISTANCE
				&& player.worldObj.blockExists(message.x, message.y, message.z) && player.worldObj.getTileEntity(message.x, message.y, message.z) instanceof IEditableTile tile) {
			tile.applyEditorData(player, message.action, message.data);
		}
		return null;
	}
}
