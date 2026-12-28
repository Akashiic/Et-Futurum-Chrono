package ganymedes01.etfuturum.mixins.early.stats;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.core.handlers.StatsHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityItem.class)
public class MixinEntityItem {

	@WrapOperation(method = "onCollideWithPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;onItemPickup(Lnet/minecraft/entity/Entity;I)V"), require = 0)
	private void countPickedUp(EntityPlayer player, Entity item, int count, Operation<Void> original) {
		original.call(player, item, count);
		StatsHandler.INSTANCE.onPickUp(player, ((EntityItem) item).getEntityItem(), count);
	}
}
