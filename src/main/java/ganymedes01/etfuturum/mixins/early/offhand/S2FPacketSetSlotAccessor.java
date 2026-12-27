package ganymedes01.etfuturum.mixins.early.offhand;

import net.minecraft.network.play.server.S2FPacketSetSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(S2FPacketSetSlot.class)
public interface S2FPacketSetSlotAccessor {

	@Accessor("field_149179_a")
	int etfuturum$getWindow();

	@Accessor("field_149177_b")
	int etfuturum$getSlot();
}
