package ganymedes01.etfuturum.mixins.early.mobtasks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIRestrictSun;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityAIRestrictSun.class)
public class MixinEntityAIRestrictSun {

	@Unique
	private static final int etfuturum$HEAD = 4;

	@Shadow
	private EntityCreature theEntity;

	/**
	 * Only avoids the sun if nothing protects its head.
	 */
	@ModifyReturnValue(method = "shouldExecute", at = @At("RETURN"))
	private boolean trustHelmet(boolean executes) {
		return executes && !(ModernMobs.isKnown(theEntity) && theEntity.getEquipmentInSlot(etfuturum$HEAD) != null);
	}
}
