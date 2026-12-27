package ganymedes01.etfuturum.mixins.early.offhand;

import net.minecraft.network.play.server.S30PacketWindowItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(S30PacketWindowItems.class)
public interface S30PacketWindowItemsAccessor {

	@Accessor("field_148914_a")
	int etfuturum$getWindow();
}
