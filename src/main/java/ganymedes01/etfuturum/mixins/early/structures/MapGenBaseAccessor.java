package ganymedes01.etfuturum.mixins.early.structures;

import net.minecraft.world.World;
import net.minecraft.world.gen.MapGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MapGenBase.class)
public interface MapGenBaseAccessor {

	@Accessor("worldObj")
	World etfuturum$getWorld();
}
