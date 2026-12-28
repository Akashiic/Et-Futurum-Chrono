package ganymedes01.etfuturum.mixins.early.explosions;

import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EntityLargeFireball.class)
public abstract class MixinEntityLargeFireball extends EntityFireball {

	private MixinEntityLargeFireball(World world) {
		super(world);
	}

	/** The game rule that keeps mobs from breaking blocks keeps them from setting fire too. */
	@ModifyArg(method = "onImpact", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;newExplosion(Lnet/minecraft/entity/Entity;DDDFZZ)Lnet/minecraft/world/Explosion;"), index = 5, require = 0)
	private boolean etfuturum$onlySetFireWithGriefing(boolean fire) {
		return fire && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
	}
}
