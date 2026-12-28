package ganymedes01.etfuturum.mixins.early.reach.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.EntityReach;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {

	@Shadow
	private Minecraft mc;

	@ModifyExpressionValue(method = "getMouseOver", at = @At(value = "CONSTANT", args = "doubleValue=6.0"), require = 0)
	private double etfuturum$creativeReach(double reach) {
		return EntityReach.CREATIVE;
	}

	/**
	 * When no block is in reach, vanilla returns where the ray entered the last block it went through, and ignored entities behind that.
	 */
	@ModifyExpressionValue(method = "getMouseOver", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Vec3;distanceTo(Lnet/minecraft/util/Vec3;)D", ordinal = 0), require = 0)
	private double etfuturum$ignoreMiss(double distance) {
		return mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.MISS ? Math.max(distance, EntityReach.CREATIVE) : distance;
	}

	@ModifyExpressionValue(method = "getMouseOver", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getCollisionBorderSize()F"), require = 0)
	private float etfuturum$noBorder(float border) {
		return EntityReach.getBorder(border);
	}
}
