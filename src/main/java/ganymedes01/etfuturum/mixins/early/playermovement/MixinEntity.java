package ganymedes01.etfuturum.mixins.early.playermovement;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.pose.PlayerMovement;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class MixinEntity {

	//The first one is asked when players sneak at edges
	@ModifyExpressionValue(method = "moveEntity", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;onGround:Z", ordinal = 0))
	private boolean stayAtEdges(boolean onGround, double x, double y, double z) {
		return onGround || (Object) this instanceof EntityPlayer player && player.isSneaking() && PlayerMovement.isAboveGround(player, y);
	}

	@ModifyExpressionValue(method = "moveEntity", at = @At(value = "CONSTANT", args = "doubleValue=-1.0D"))
	private double sneakDownSteps(double depth) {
		return (Object) this instanceof EntityPlayer player ? -PlayerMovement.getStepHeight(player) : depth;
	}
}
