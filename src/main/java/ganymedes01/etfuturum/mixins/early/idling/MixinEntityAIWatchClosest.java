package ganymedes01.etfuturum.mixins.early.idling;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The chance was made for every second tick, but tasks are asked in every third one.
 */
@Mixin(EntityAIWatchClosest.class)
public class MixinEntityAIWatchClosest {

	@Shadow
	private EntityLiving theWatcher;

	@ModifyExpressionValue(method = "shouldExecute", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/ai/EntityAIWatchClosest;field_75331_e:F", opcode = Opcodes.GETFIELD))
	private float lookMoreOften(float chance) {
		return ModernMobs.isKnown(theWatcher) ? chance * 1.5F : chance;
	}
}
