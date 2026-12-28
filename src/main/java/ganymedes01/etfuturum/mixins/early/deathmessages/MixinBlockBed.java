package ganymedes01.etfuturum.mixins.early.deathmessages;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import ganymedes01.etfuturum.combat.BadRespawnPoint;
import net.minecraft.block.BlockBed;
import net.minecraft.entity.Entity;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBed.class)
public class MixinBlockBed {

	@WrapOperation(method = "onBlockActivated", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;newExplosion(Lnet/minecraft/entity/Entity;DDDFZZ)Lnet/minecraft/world/Explosion;"))
	private Explosion etfuturum$explodeByIntention(World world, Entity entity, double x, double y, double z, float strength, boolean isFlaming, boolean isSmoking,
			Operation<Explosion> original, @Share("explosion") LocalRef<Explosion> explosion) {
		BadRespawnPoint.explode(() -> explosion.set(original.call(world, entity, x, y, z, strength, isFlaming, isSmoking)));
		return explosion.get();
	}
}
