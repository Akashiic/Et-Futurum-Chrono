package ganymedes01.etfuturum.mixins.early.interactions;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.EntityInteraction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer {

	/**
	 * The middle of a large interaction can be out of reach while its side is not. Without this they only work near the middle.
	 */
	@WrapOperation(method = "processUseEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayerMP;getDistanceSqToEntity(Lnet/minecraft/entity/Entity;)D"), require = 0)
	private double getDistanceToBox(EntityPlayerMP player, Entity entity, Operation<Double> original) {
		return entity instanceof EntityInteraction interaction ? interaction.getBoxDistanceSq(player) : original.call(player, entity);
	}
}
