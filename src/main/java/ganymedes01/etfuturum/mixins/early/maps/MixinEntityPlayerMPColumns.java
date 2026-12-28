package ganymedes01.etfuturum.mixins.early.maps;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.ducks.IMapColumns;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemMapBase;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S34PacketMaps;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 1.7.10 sends one column of a map in each tick. Newer versions send all that has changed every 5 ticks.
 */
@Mixin(EntityPlayerMP.class)
public class MixinEntityPlayerMPColumns {

	/** A whole map takes 5 ticks */
	@Unique
	private static final int ETFUTURUM$COLUMNS = 26;

	@Shadow
	public NetHandlerPlayServer playerNetServerHandler;

	@WrapOperation(method = {"onUpdateEntity", "localOnUpdateEntity"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemMapBase;func_150911_c(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/network/Packet;"))
	private Packet sendColumns(ItemMapBase item, ItemStack stack, World world, EntityPlayer player, Operation<Packet> original) {
		Packet packet = original.call(item, stack, world, player);
		if (item instanceof ItemMap) {
			MapData data = ((ItemMap) item).getMapData(stack, world);
			IMapColumns columns = (IMapColumns) data.func_82568_a(player);
			byte[] column;
			for (int i = 0; i < ETFUTURUM$COLUMNS && (column = columns.etfuturum$getNextColumn(data.colors)) != null; i++) {
				playerNetServerHandler.sendPacket(new S34PacketMaps(stack.getItemDamage(), column));
			}
		}
		return packet;
	}
}
