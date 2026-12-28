package ganymedes01.etfuturum.mixins.early.reach;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.EntityReach;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer {

	/**
	 * Vanilla measures to the feet, and halves the range when the eyes of the entity are hidden. Hits on a part that can be seen got lost.
	 */
	@WrapOperation(method = "processUseEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayerMP;getDistanceSqToEntity(Lnet/minecraft/entity/Entity;)D"), require = 0)
	private double etfuturum$measureToBox(EntityPlayerMP player, Entity entity, Operation<Double> original) {
		return EntityReach.canServerReach(player, entity) ? 0 : original.call(player, entity);
	}
}
