package ganymedes01.etfuturum.mixins.early.hand.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.hand.HandTransform;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.pose.PlayerPoses;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.entity.RenderFish;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RenderFish.class, priority = 1100) // After Angelica, which replaces this method for random mob textures
public class MixinRenderFish {

	/**
	 * The tip of the rod is somewhere else. The game only uses this for the first person view.
	 */
	@WrapOperation(method = "doRender(Lnet/minecraft/entity/projectile/EntityFishHook;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Vec3;createVectorHelper(DDD)Lnet/minecraft/util/Vec3;", ordinal = 0))
	private Vec3 startAtRod(double x, double y, double z, Operation<Vec3> original) {
		Minecraft mc = Minecraft.getMinecraft();
		double[] start = HandTransform.getLineStart(mc.gameSettings.fovSetting, (double) mc.displayWidth / Math.max(1, mc.displayHeight));
		return original.call(x > 0 ? -start[0] : start[0], start[1], start[2]);
	}

	/**
	 * After the last turn, it is seen from the eyes, which can be lower.
	 */
	@WrapOperation(method = "doRender(Lnet/minecraft/entity/projectile/EntityFishHook;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Vec3;rotateAroundX(F)V", ordinal = 1))
	private void startAtEyes(Vec3 start, float angle, Operation<Void> original, EntityFishHook hook, double x, double y, double z, float yaw, float partialTicks) {
		original.call(start, angle);
		EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
		start.yCoord += player.eyeHeight - player.getDefaultEyeHeight();
		if (ConfigFunctions.arePlayerPosesEnabled()) {
			start.yCoord -= PlayerPoses.getState(player).getCameraDrop(partialTicks);
		}
	}
}
