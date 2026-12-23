package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import ganymedes01.etfuturum.tileentities.TileEntityHangingSign;
import net.minecraft.entity.player.EntityPlayerMP;

public class HangingSignUpdateHandler implements IMessageHandler<HangingSignUpdateMessage, IMessage> {

	@Override
	public IMessage onMessage(HangingSignUpdateMessage message, MessageContext ctx) {
		EntityPlayerMP player = ctx.getServerHandler().playerEntity;
		if (player.worldObj.blockExists(message.x, message.y, message.z) && player.worldObj.getTileEntity(message.x, message.y, message.z) instanceof TileEntityHangingSign sign) {
			sign.setText(player, message.side == TileEntityHangingSign.BACK ? TileEntityHangingSign.BACK : TileEntityHangingSign.FRONT, message.lines);
		}
		return null;
	}
}
