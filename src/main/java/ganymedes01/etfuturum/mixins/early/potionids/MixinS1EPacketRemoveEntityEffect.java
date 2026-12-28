package ganymedes01.etfuturum.mixins.early.potionids;

import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The packet has a byte for the ID, so effects with a higher one would stay on the client. Only those get the whole ID at the end of it.
 */
@Mixin(S1EPacketRemoveEntityEffect.class)
public class MixinS1EPacketRemoveEntityEffect {

	private static final int MAX_BYTE = 255;

	@Shadow
	private int field_149078_b;

	@Inject(method = "writePacketData", at = @At("RETURN"))
	private void writeHighId(PacketBuffer data, CallbackInfo ci) {
		if (field_149078_b > MAX_BYTE) {
			data.writeInt(field_149078_b);
		}
	}

	@Inject(method = "readPacketData", at = @At("RETURN"))
	private void readHighId(PacketBuffer data, CallbackInfo ci) {
		if (data.readableBytes() >= Integer.BYTES) {
			field_149078_b = data.readInt();
		}
	}
}
