package ganymedes01.etfuturum.mixins.early.sounds;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityWitch.class)
public class MixinEntityWitch extends EntityMob {

	public MixinEntityWitch(World p_i1738_1_) {
		super(p_i1738_1_);
	}

	@Inject(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityWitch;setAggressive(Z)V", ordinal = 1))
	public void playDrinkSound(CallbackInfo ci) {
		this.playSound(Reference.MCAssetVer + ":entity.witch.drink", 1.0F, 0.8F + this.rand.nextFloat() * 0.4F);
	}

	@Inject(method = "attackEntityWithRangedAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
	private void playThrowSound(EntityLivingBase target, float distance, CallbackInfo ci) {
		this.playSound(Reference.MCAssetVer + ":entity.witch.throw", 1.0F, 0.8F + this.rand.nextFloat() * 0.4F);
	}

	@Inject(method = "getHurtSound", at = @At(value = "HEAD"), cancellable = true)
	protected void getNewHurtSound(CallbackInfoReturnable<String> cir) {
		cir.setReturnValue(Reference.MCAssetVer + ":entity.witch.hurt");
	}

	@Inject(method = "getDeathSound", at = @At(value = "HEAD"), cancellable = true)
	protected void getNewDeathSound(CallbackInfoReturnable<String> cir) {
		cir.setReturnValue(Reference.MCAssetVer + ":entity.witch.death");
	}

	@Inject(method = "getLivingSound", at = @At(value = "HEAD"), cancellable = true)
	protected void getNewLivingSound(CallbackInfoReturnable<String> cir) {
		cir.setReturnValue(Reference.MCAssetVer + ":entity.witch.ambient");
	}

}
