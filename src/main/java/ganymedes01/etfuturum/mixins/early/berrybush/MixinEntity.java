package ganymedes01.etfuturum.mixins.early.berrybush;

import ganymedes01.etfuturum.ducks.IMovedEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Servers with Bukkit tell blocks who touches them before the entity moves, when its position is still the same as in the tick before.
 */
@Mixin(Entity.class)
public class MixinEntity implements IMovedEntity {

	@Shadow
	public double posX;
	@Shadow
	public double posZ;

	@Unique
	private double etfuturum$moveStartX = Double.NaN;
	@Unique
	private double etfuturum$moveStartZ;
	@Unique
	private double etfuturum$lastMovement;

	@Inject(method = "moveEntity", at = @At("HEAD"))
	private void rememberMovement(double x, double y, double z, CallbackInfo ci) {
		etfuturum$lastMovement = Math.max(Math.abs(posX - etfuturum$moveStartX), Math.abs(posZ - etfuturum$moveStartZ));
		etfuturum$moveStartX = posX;
		etfuturum$moveStartZ = posZ;
	}

	@Override
	public double etfuturum$getLastMovement() {
		return etfuturum$lastMovement;
	}
}
