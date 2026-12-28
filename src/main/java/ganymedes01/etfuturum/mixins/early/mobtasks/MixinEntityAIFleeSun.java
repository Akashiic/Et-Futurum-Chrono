package ganymedes01.etfuturum.mixins.early.mobtasks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIFleeSun;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityAIFleeSun.class)
public class MixinEntityAIFleeSun {

	@Unique
	private static final int etfuturum$HEAD = 4;

	@Shadow
	private EntityCreature theCreature;

	/**
	 * Goes on fighting in the sun, and only flees if nothing protects its head.
	 */
	@ModifyReturnValue(method = "shouldExecute", at = @At("RETURN"))
	private boolean fightFirst(boolean executes) {
		return executes && !(ModernMobs.isKnown(theCreature) && (theCreature.getAttackTarget() != null || theCreature.getEquipmentInSlot(etfuturum$HEAD) != null));
	}
}
