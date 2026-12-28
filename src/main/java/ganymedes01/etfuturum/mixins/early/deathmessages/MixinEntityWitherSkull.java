package ganymedes01.etfuturum.mixins.early.deathmessages;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Its damage is the one of a projectile, and not as if the wither had hit someone itself.
 */
@Mixin(EntityWitherSkull.class)
public abstract class MixinEntityWitherSkull extends EntityFireball {

	private MixinEntityWitherSkull(World world) {
		super(world);
	}

	@WrapOperation(method = "onImpact", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/DamageSource;causeMobDamage(Lnet/minecraft/entity/EntityLivingBase;)Lnet/minecraft/util/DamageSource;"))
	private DamageSource etfuturum$hurtAsSkull(EntityLivingBase shooter, Operation<DamageSource> original) {
		return new EntityDamageSourceIndirect("witherSkull", this, shooter).setProjectile();
	}
}
