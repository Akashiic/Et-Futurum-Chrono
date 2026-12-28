package ganymedes01.etfuturum.mixins.early.moderngui.client;

import io.netty.channel.ChannelFuture;
import net.minecraft.network.NetworkSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(NetworkSystem.class)
public interface NetworkSystemAccessor {

	@Accessor
	List<ChannelFuture> getEndpoints();
}
