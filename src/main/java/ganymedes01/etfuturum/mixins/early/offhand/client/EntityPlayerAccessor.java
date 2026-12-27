package ganymedes01.etfuturum.mixins.early.offhand.client;

import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityPlayer.class)
public interface EntityPlayerAccessor {

	@Accessor("itemInUseCount")
	int etfuturum$getItemInUseCount();

	@Accessor("itemInUseCount")
	void etfuturum$setItemInUseCount(int count);
}
