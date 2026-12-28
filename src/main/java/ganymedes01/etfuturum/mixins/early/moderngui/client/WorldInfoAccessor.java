package ganymedes01.etfuturum.mixins.early.moderngui.client;

import net.minecraft.world.storage.WorldInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldInfo.class)
public interface WorldInfoAccessor {

	@Accessor
	void setAllowCommands(boolean allowCommands);
}
