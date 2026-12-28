package ganymedes01.etfuturum.mixins.early.explosions.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import ganymedes01.etfuturum.client.particle.ExplosionParticles;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Explosion.class)
public class MixinExplosion {

	@Shadow
	public double explosionX;
	@Shadow
	public double explosionY;
	@Shadow
	public double explosionZ;
	@Shadow
	public float explosionSize;
	@Shadow
	public boolean isSmoking;
	@Shadow
	public List<?> affectedBlockPositions;
	@Shadow
	private World worldObj;

	@Inject(method = "doExplosionB", at = @At("HEAD"))
	private void etfuturum$addSmoke(boolean particles, CallbackInfo ci) {
		if (particles && isSmoking && worldObj.isRemote) {
			ExplosionParticles.add(explosionX, explosionY, explosionZ, explosionSize, affectedBlockPositions.size());
		}
	}

	@WrapWithCondition(method = "doExplosionB", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnParticle(Ljava/lang/String;DDDDDD)V"), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/util/MathHelper;sqrt_double(D)F")), require = 0)
	private boolean etfuturum$noSmokeForEachBlock(World world, String name, double x, double y, double z, double motionX, double motionY, double motionZ) {
		return !world.isRemote;
	}
}
