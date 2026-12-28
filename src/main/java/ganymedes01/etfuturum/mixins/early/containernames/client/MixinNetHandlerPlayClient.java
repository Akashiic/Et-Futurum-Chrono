package ganymedes01.etfuturum.mixins.early.containernames.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.entities.EntityNewBoatWithChest;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.resources.I18n;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.tileentity.TileEntityHopper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NetHandlerPlayClient.class)
public class MixinNetHandlerPlayClient {

	@ModifyExpressionValue(method = "handleOpenWindow", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/play/server/S2DPacketOpenWindow;func_148902_e()Ljava/lang/String;"))
	private String getChestBoatName(String name) {
		return EntityNewBoatWithChest.getTranslationKey(name);
	}

	/** The game only uses the name if a player gave it, so the screen of the minecart had the name of the block. */
	@WrapOperation(method = "handleOpenWindow", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;func_146093_a(Lnet/minecraft/tileentity/TileEntityHopper;)V"))
	private void nameHopperMinecart(EntityClientPlayerMP player, TileEntityHopper hopper, Operation<Void> original, @Local(argsOnly = true) S2DPacketOpenWindow packet) {
		if (!hopper.hasCustomInventoryName() && packet.func_148902_e().equals("item.minecartHopper.name")) {
			hopper.func_145886_a/*setCustomName*/(I18n.format(packet.func_148902_e()));
		}
		original.call(player, hopper);
	}
}
