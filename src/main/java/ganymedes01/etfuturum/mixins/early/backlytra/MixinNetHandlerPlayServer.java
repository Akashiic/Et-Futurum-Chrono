package ganymedes01.etfuturum.mixins.early.backlytra;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.elytra.IElytraPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NetHandlerPlayServer.class)
public class MixinNetHandlerPlayServer {
	@Shadow
	public EntityPlayerMP playerEntity;

	/**
	 * The limits and not the distance, because servers with Bukkit have other variables here.
	 */
	@ModifyExpressionValue(method = "processPlayer", at = {@At(value = "CONSTANT", args = "doubleValue=100.0D", ordinal = 0), @At(value = "CONSTANT", args = "doubleValue=0.0625D", ordinal = 0)})
	private double flyFaster(double limit) {
		if (this.playerEntity instanceof IElytraPlayer && ((IElytraPlayer) this.playerEntity).etfu$isElytraFlying()) {
			if (playerEntity.worldObj.getGameRules().getGameRuleBooleanValue("disableElytraMovementCheck")) {
				return Double.MAX_VALUE;
			}
			return limit * 3;
		}
		return limit;
	}
}
