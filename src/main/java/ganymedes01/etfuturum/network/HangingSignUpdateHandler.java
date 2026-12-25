package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import ganymedes01.etfuturum.ducks.IModernSign;
import ganymedes01.etfuturum.tileentities.SignContents;
import ganymedes01.etfuturum.tileentities.TileEntityHangingSign;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;

public class HangingSignUpdateHandler implements IMessageHandler<HangingSignUpdateMessage, IMessage> {

	@Override
	public IMessage onMessage(HangingSignUpdateMessage message, MessageContext ctx) {
		EntityPlayerMP player = ctx.getServerHandler().playerEntity;
		if (!player.worldObj.blockExists(message.x, message.y, message.z)) {
			return null;
		}
		TileEntity tile = player.worldObj.getTileEntity(message.x, message.y, message.z);
		SignContents sign = tile instanceof TileEntityHangingSign hangingSign ? hangingSign.getContents() : tile instanceof IModernSign modernSign ? modernSign.etfuturum$getContents() : null;
		if (sign != null) {
			sign.setText(player, message.side == SignContents.BACK ? SignContents.BACK : SignContents.FRONT, message.lines);
		}
		return null;
	}
}
