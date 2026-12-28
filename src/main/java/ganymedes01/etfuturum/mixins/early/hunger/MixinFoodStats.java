package ganymedes01.etfuturum.mixins.early.hunger;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.FoodStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Who isn't hungry at all heals fast as long as there is saturation.
 */
@Mixin(FoodStats.class)
public abstract class MixinFoodStats {

	@Unique
	private static final int ETFUTURUM$FULL = 20;
	@Unique
	private static final int ETFUTURUM$FAST_HEAL_TIME = 10;
	@Unique
	private static final float ETFUTURUM$HEAL_COST = 6;

	@Shadow
	private int foodLevel;
	@Shadow
	private float foodSaturationLevel;
	@Shadow
	private int foodTimer;

	@Shadow
	public abstract void addExhaustion(float amount);

	@Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getGameRules()Lnet/minecraft/world/GameRules;"), cancellable = true)
	private void etfuturum$healFast(EntityPlayer player, CallbackInfo ci) {
		if (foodSaturationLevel <= 0 || foodLevel < ETFUTURUM$FULL || !player.shouldHeal() || !player.worldObj.getGameRules().getGameRuleBooleanValue("naturalRegeneration")) {
			return;
		}
		if (++foodTimer >= ETFUTURUM$FAST_HEAL_TIME) {
			float cost = Math.min(foodSaturationLevel, ETFUTURUM$HEAL_COST);
			player.heal(cost / ETFUTURUM$HEAL_COST);
			addExhaustion(cost);
			foodTimer = 0;
		}
		ci.cancel();
	}

	@ModifyArg(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FoodStats;addExhaustion(F)V"))
	private float etfuturum$makeHealingCostMore(float amount) {
		return ETFUTURUM$HEAL_COST;
	}
}
