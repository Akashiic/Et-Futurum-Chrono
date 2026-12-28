package ganymedes01.etfuturum.mixins.early.explosions;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntitySmallFireball.class)
public abstract class MixinEntitySmallFireball extends EntityFireball {

	private MixinEntitySmallFireball(World world) {
		super(world);
	}

	/** Those of dispensers still set fire without the game rule. */
	@ModifyExpressionValue(method = "onImpact", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isAirBlock(III)Z"))
	private boolean etfuturum$onlySetFireWithGriefing(boolean isAir) {
		return isAir && (!(shootingEntity instanceof EntityLiving) || worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing"));
	}
}
