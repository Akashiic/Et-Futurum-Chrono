package ganymedes01.etfuturum.mixins.early.explosions;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EntityMinecartTNT.class)
public abstract class MixinTntMinecartHeight extends Entity {

	private MixinTntMinecartHeight(World world) {
		super(world);
	}

	@ModifyArg(method = "explodeCart", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;createExplosion(Lnet/minecraft/entity/Entity;DDDFZ)Lnet/minecraft/world/Explosion;"), index = 2, require = 0)
	private double etfuturum$explodeAtBottom(double y) {
		return y - yOffset;
	}
}
