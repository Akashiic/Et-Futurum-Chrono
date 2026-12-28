package ganymedes01.etfuturum.mixins.early.explosions;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * TNT explodes at its bottom instead of its middle, so it digs deeper.
 */
@Mixin(EntityTNTPrimed.class)
public abstract class MixinTntHeight extends Entity {

	/** How far up the explosion is, as a part of the height. */
	@Unique
	private static final double ETFUTURUM$EXPLOSION_HEIGHT = 0.0625D;

	private MixinTntHeight(World world) {
		super(world);
	}

	@ModifyArg(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;createExplosion(Lnet/minecraft/entity/Entity;DDDFZ)Lnet/minecraft/world/Explosion;"), index = 2, require = 0)
	private double etfuturum$explodeAtBottom(double y) {
		return y - yOffset + height * ETFUTURUM$EXPLOSION_HEIGHT;
	}

	@Dynamic("Servers with Bukkit let plugins decide if it burns")
	@ModifyArg(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;newExplosion(Lnet/minecraft/entity/Entity;DDDFZZ)Lnet/minecraft/world/Explosion;"), index = 2, require = 0, expect = 0)
	private double etfuturum$explodeAtBottomWithBukkit(double y) {
		return etfuturum$explodeAtBottom(y);
	}
}
