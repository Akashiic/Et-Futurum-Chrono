package ganymedes01.etfuturum.mixins.early.pose;

import ganymedes01.etfuturum.pose.PlayerPoses;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Entity.class)
public class MixinEntity {

	//Without this nothing is left of the box of a player that lies
	@ModifyArg(method = {"handleWaterMovement", "handleLavaMovement"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/AxisAlignedBB;expand(DDD)Lnet/minecraft/util/AxisAlignedBB;"), index = 1)
	private double keepBoxOfLyingPlayer(double y) {
		return (Object) this instanceof EntityPlayer player && PlayerPoses.isLying(player) ? -player.height / 3 : y;
	}
}
