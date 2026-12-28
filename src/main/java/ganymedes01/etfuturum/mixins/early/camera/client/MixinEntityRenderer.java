package ganymedes01.etfuturum.mixins.early.camera.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.camera.CameraZoom;
import ganymedes01.etfuturum.client.camera.SmoothTurn;
import ganymedes01.etfuturum.client.options.ModernOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Some parts don't have to work, as mods that change the camera replace them.
 */
@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {

	/** After a pause, the cinematic camera doesn't go on with the last movement. */
	@Unique
	private static final double etfuturum$MAX_PAUSE = 0.5D;

	@Shadow
	private Minecraft mc;

	@Unique
	private final SmoothTurn etfuturum$smoothYaw = new SmoothTurn();
	@Unique
	private final SmoothTurn etfuturum$smoothPitch = new SmoothTurn();
	@Unique
	private long etfuturum$lastTurn;

	/**
	 * The camera is in the eyes and not a bit behind them.
	 */
	@ModifyExpressionValue(method = "orientCamera", at = @At(value = "CONSTANT", args = "floatValue=-0.1F"), require = 0)
	private float putInEyes(float distance) {
		return 0;
	}

	/**
	 * It doesn't look up and down when the player jumps or falls.
	 */
	@ModifyArg(method = "setupViewBobbing", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V", ordinal = 2, remap = false), index = 0, require = 0)
	private float dontNod(float pitch) {
		return 0;
	}

	@WrapOperation(method = "orientCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;rayTraceBlocks(Lnet/minecraft/util/Vec3;Lnet/minecraft/util/Vec3;)Lnet/minecraft/util/MovingObjectPosition;"), require = 0)
	private MovingObjectPosition findBlocksLater(WorldClient world, Vec3 start, Vec3 end, Operation<MovingObjectPosition> original) {
		return null;
	}

	@WrapOperation(method = "orientCamera", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", ordinal = 2, remap = false), require = 0)
	private void stopAtBlocks(float x, float y, float z, Operation<Void> original, float partialTicks) {
		original.call(x, y, -CameraZoom.getDistance(mc.renderViewEntity, -z, partialTicks));
	}

	@WrapOperation(method = "updateCameraAndRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;setAngles(FF)V", ordinal = 0), require = 0)
	private void turnSmoothly(EntityClientPlayerMP player, float yaw, float pitch, Operation<Void> original) {
		long now = System.nanoTime();
		double seconds = (now - etfuturum$lastTurn) / 1.0E9D;
		etfuturum$lastTurn = now;
		if (seconds > etfuturum$MAX_PAUSE) {
			etfuturum$smoothYaw.reset();
			etfuturum$smoothPitch.reset();
			seconds = 0;
		}
		double sensitivity = mc.gameSettings.mouseSensitivity * 0.6D + 0.2D;
		double speed = sensitivity * sensitivity * sensitivity * 8;
		double share = Math.min(1, seconds * speed);
		double turnedYaw = etfuturum$smoothYaw.next(mc.mouseHelper.deltaX * speed * (ModernOption.INVERT_MOUSE_X.isOn() ? -1 : 1), share);
		double turnedPitch = etfuturum$smoothPitch.next(mc.mouseHelper.deltaY * speed * (mc.gameSettings.invertMouse ? -1 : 1), share);
		original.call(player, (float) turnedYaw, (float) turnedPitch);
	}
}
