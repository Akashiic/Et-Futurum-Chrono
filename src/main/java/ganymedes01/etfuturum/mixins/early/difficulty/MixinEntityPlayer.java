package ganymedes01.etfuturum.mixins.early.difficulty;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The easy difficulty never makes weak hits stronger.
 */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer extends EntityLivingBase {

	private MixinEntityPlayer(World world) {
		super(world);
	}

	@Inject(method = "attackEntityFrom", at = @At("HEAD"))
	private void rememberDamage(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir, @Share("damage") LocalFloatRef original) {
		original.set(damage);
	}

	@ModifyArg(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"), index = 1)
	private float limitEasyDamage(float damage, @Share("damage") LocalFloatRef original) {
		return worldObj.difficultySetting == EnumDifficulty.EASY ? Math.min(damage, original.get()) : damage;
	}
}
