package ganymedes01.etfuturum.mixins.early.wither.client;

import net.minecraft.client.renderer.entity.RenderWither;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.EntityWither;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Its bar fills up while it charges.
 */
@Mixin(RenderWither.class)
public class MixinRenderWither {

	@Unique
	private static final float CHARGE_TIME = 220;

	@Inject(method = "doRender(Lnet/minecraft/entity/boss/EntityWither;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/boss/BossStatus;setBossStatus(Lnet/minecraft/entity/boss/IBossDisplayData;Z)V", shift = At.Shift.AFTER))
	private void showCharge(EntityWither wither, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
		int charge = wither.func_82212_n/*getInvulnerableTicks*/();
		if (charge > 0) {
			BossStatus.healthScale = Math.max(1 - charge / CHARGE_TIME, 0);
		}
	}
}
