package ganymedes01.etfuturum.mixins.early.blockuse;

import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Item.class)
public class MixinItem {

	/**
	 * Buckets and similar items hit what the player sees. In this version they pass through plants, torches and all others without a collision box.
	 */
	@ModifyArg(method = "getMovingObjectPositionFromPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_147447_a(Lnet/minecraft/util/Vec3;Lnet/minecraft/util/Vec3;ZZZ)Lnet/minecraft/util/MovingObjectPosition;"), index = 3)
	private boolean hitBlocksWithoutCollision(boolean ignore) {
		return false;
	}
}
