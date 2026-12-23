package ganymedes01.etfuturum.client;

import cpw.mods.fml.client.FMLClientHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;

/**
 * If {@link net.minecraft.item.Item#onItemUseFirst} returns true on the client, the server isn't told about the click. An item that does
 * something there has to do that itself.
 */
public final class BlockPlacementPacket {

	private BlockPlacementPacket() {
	}

	public static void send(ItemStack stack, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		FMLClientHandler.instance().getClient().getNetHandler().addToSendQueue(new C08PacketPlayerBlockPlacement(x, y, z, side, stack, hitX, hitY, hitZ));
	}
}
