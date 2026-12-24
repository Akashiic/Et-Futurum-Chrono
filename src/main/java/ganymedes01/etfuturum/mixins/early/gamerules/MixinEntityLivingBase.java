package ganymedes01.etfuturum.mixins.early.gamerules;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.gamerule.EntityCramming;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(EntityLivingBase.class)
public class MixinEntityLivingBase {

	@ModifyExpressionValue(method = "collideWithNearbyEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"), require = 0)
	private List<?> hurtInCrowd(List<?> entities) {
		if (entities != null && !entities.isEmpty()) {
			EntityCramming.check((EntityLivingBase) (Object) this, entities);
		}
		return entities;
	}
}
