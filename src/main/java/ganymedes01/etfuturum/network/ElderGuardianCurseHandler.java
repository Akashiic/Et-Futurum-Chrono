package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.particle.ElderGuardianFX;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

public class ElderGuardianCurseHandler implements IMessageHandler<ElderGuardianCurseMessage, IMessage> {

	@Override
	public IMessage onMessage(ElderGuardianCurseMessage message, MessageContext ctx) {
		showGhost();
		return null;
	}

	@SideOnly(Side.CLIENT)
	private void showGhost() {
		Minecraft minecraft = Minecraft.getMinecraft();
		EntityPlayer player = minecraft.thePlayer;
		if (player != null) {
			minecraft.effectRenderer.addEffect(new ElderGuardianFX(player.worldObj, player.posX, player.posY, player.posZ));
			player.worldObj.playSound(player.posX, player.posY, player.posZ, Reference.MCAssetVer + ":entity.elder_guardian.curse", 1, 1, false);
		}
	}
}
