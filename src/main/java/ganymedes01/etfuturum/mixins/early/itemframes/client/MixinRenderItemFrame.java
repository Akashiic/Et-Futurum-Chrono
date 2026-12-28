package ganymedes01.etfuturum.mixins.early.itemframes.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.entities.ItemFrames;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.util.Direction;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderItemFrame.class)
public abstract class MixinRenderItemFrame extends Render {

	/** The one that is drawn as if it was on a wall. Its rotation yaw is 0. */
	@Unique
	private static final int ETFUTURUM$WALL = 2;
	/** Height of the middle of the item. */
	@Unique
	private static final float ETFUTURUM$ITEM_HEIGHT = -0.02F;

	@Shadow
	protected abstract void func_147914_a(EntityItemFrame frame, double x, double y, double z);

	/**
	 * Frames on floors and ceilings are drawn like those on a wall to the south, but turned around the block they are in. Other mods that draw the item don't
	 * need to know about it.
	 */
	@WrapMethod(method = "doRender(Lnet/minecraft/entity/item/EntityItemFrame;DDDFF)V")
	private void renderOnFloorOrCeiling(EntityItemFrame frame, double x, double y, double z, float yaw, float partialTicks, Operation<Void> original) {
		if (!ItemFrames.isVertical(frame)) {
			original.call(frame, x, y, z, yaw, partialTicks);
			return;
		}
		int direction = frame.hangingDirection;
		int offsetY = ItemFrames.getOffsetY(frame);
		GL11.glPushMatrix();
		GL11.glTranslated(x - frame.posX + frame.field_146063_b + 0.5D, y - frame.posY + frame.field_146064_c + 0.5D + offsetY, z - frame.posZ + frame.field_146062_d + 0.5D);
		GL11.glRotatef(-90 * offsetY, 1, 0, 0);
		GL11.glRotatef(180, 0, 1, 0);
		frame.hangingDirection = ETFUTURUM$WALL;
		((ItemFrames.Rendered) frame).etfuturum$setRendered(-1, direction);
		try {
			original.call(frame, frame.posX - frame.field_146063_b - 0.5D, frame.posY - frame.field_146064_c - 0.5D, frame.posZ - frame.field_146062_d + 0.5D, yaw, partialTicks);
		} finally {
			frame.hangingDirection = direction;
			((ItemFrames.Rendered) frame).etfuturum$setRendered(-1, -1);
		}
		GL11.glPopMatrix();
		func_147914_a(frame, x, y - 0.25D, z);
	}

	@Inject(method = "func_147914_a", at = @At("HEAD"), cancellable = true)
	private void renderNameLater(EntityItemFrame frame, double x, double y, double z, CallbackInfo ci) {
		if (((ItemFrames.Rendered) frame).etfuturum$getRenderedDirection() >= 0) {
			ci.cancel();
		}
	}

	/**
	 * The item is turned around its middle before it is drawn as one that isn't, because the game and other mods only know quarters.
	 */
	@WrapMethod(method = "func_82402_b")
	private void renderTurned(EntityItemFrame frame, Operation<Void> original) {
		ItemFrames.Rendered rendered = (ItemFrames.Rendered) frame;
		int direction = rendered.etfuturum$getRenderedDirection();
		int rotation = ItemFrames.getRotation(frame);
		boolean isMap = ItemFrames.isMap(frame.getDisplayedItem());
		rendered.etfuturum$setRendered(isMap ? rotation % 4 : 0, direction);
		GL11.glPushMatrix();
		if (!isMap && rotation > 0) {
			GL11.glTranslatef(0, ETFUTURUM$ITEM_HEIGHT, 0);
			GL11.glRotatef(-45 * rotation, Direction.offsetX[frame.hangingDirection], 0, Direction.offsetZ[frame.hangingDirection]);
			GL11.glTranslatef(0, -ETFUTURUM$ITEM_HEIGHT, 0);
		}
		try {
			original.call(frame);
		} finally {
			rendered.etfuturum$setRendered(-1, direction);
		}
		GL11.glPopMatrix();
	}

	@ModifyArg(method = "func_82402_b", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureCompass;updateCompass(Lnet/minecraft/world/World;DDDZZ)V"), index = 3, require = 0)
	private double turnCompass(double angle, @Local(argsOnly = true) EntityItemFrame frame) {
		return MathHelper.wrapAngleTo180_float(ItemFrames.getVisualRotation(frame));
	}
}
