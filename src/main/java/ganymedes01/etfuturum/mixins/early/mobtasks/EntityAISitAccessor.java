package ganymedes01.etfuturum.mixins.early.mobtasks;

import net.minecraft.entity.ai.EntityAISit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityAISit.class)
public interface EntityAISitAccessor {

	@Accessor("isSitting")
	boolean etfuturum$isToldToSit();
}
