package ganymedes01.etfuturum.mixins.early.dragon;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.world.end.fight.EndDragonFight;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.util.DamageSource;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityEnderCrystal.class)
public abstract class MixinEntityEnderCrystal extends Entity {

	@Unique
	private boolean etfuturum$isDestroyed;

	private MixinEntityEnderCrystal(World world) {
		super(world);
	}

	@Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
	private void resistDragon(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (source.getEntity() instanceof EntityDragon) {
			cir.setReturnValue(false);
		}
	}

	/** One explosion doesn't start the next one. */
	@WrapOperation(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;createExplosion(Lnet/minecraft/entity/Entity;DDDFZ)Lnet/minecraft/world/Explosion;"), require = 0)
	private Explosion explodeOnce(World world, Entity exploder, double x, double y, double z, float strength, boolean isSmoking, Operation<Explosion> original, @Local(argsOnly = true) DamageSource source) {
		return source.isExplosion() ? null : original.call(world, exploder, x, y, z, strength, isSmoking);
	}

	@Inject(method = "attackEntityFrom", at = @At("RETURN"))
	private void tellFight(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if (isDead && !worldObj.isRemote && !etfuturum$isDestroyed) {
			etfuturum$isDestroyed = true;
			EndDragonFight fight = EndDragonFight.get(worldObj);
			if (fight != null) {
				fight.onCrystalDestroyed((EntityEnderCrystal) (Object) this, source);
			}
		}
	}
}
