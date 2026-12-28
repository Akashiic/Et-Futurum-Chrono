package ganymedes01.etfuturum.mixins.early.targeting;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityIronGolem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityLiving.class)
public class MixinEntityLiving {

	/**
	 * Only iron golems spare creepers. Wolves do too, but have their own check for it.
	 */
	@ModifyReturnValue(method = "canAttackClass", at = @At("RETURN"))
	private boolean attackCreepers(boolean canAttack, Class<?> type) {
		EntityLiving mob = (EntityLiving) (Object) this;
		return canAttack || type == EntityCreeper.class && !(mob instanceof EntityIronGolem) && ModernMobs.isKnown(mob);
	}
}
