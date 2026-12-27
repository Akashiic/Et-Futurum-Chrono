package ganymedes01.etfuturum.mixins.early.moderngui;

import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer {

	/**
	 * Lets names given in anvils be as long as in newer versions.
	 */
	@ModifyConstant(method = "processVanilla250Packet", constant = @Constant(intValue = 30), require = 0)
	private int allowLongerNames(int length) {
		return 50;
	}
}
