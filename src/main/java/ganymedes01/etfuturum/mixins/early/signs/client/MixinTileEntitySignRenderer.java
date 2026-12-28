package ganymedes01.etfuturum.mixins.early.signs.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.renderer.tileentity.SignShape;
import ganymedes01.etfuturum.client.renderer.tileentity.SignTextRenderer;
import ganymedes01.etfuturum.ducks.IModernSign;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.renderer.tileentity.TileEntitySignRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntitySign;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntitySignRenderer.class)
public abstract class MixinTileEntitySignRenderer extends TileEntitySpecialRenderer {

	@WrapOperation(method = "renderTileEntityAt(Lnet/minecraft/tileentity/TileEntitySign;DDDF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelSign;renderSign()V"))
	private void renderWithBlockLight(ModelSign model, Operation<Void> original, @Local(argsOnly = true) TileEntitySign sign) {
		SignShape.render(sign.getBlockType() == Blocks.standing_sign, sign.getBlockMetadata());
	}

	/**
	 * While the text is written for the first time the game draws it with a mark.
	 */
	@Inject(method = "renderTileEntityAt(Lnet/minecraft/tileentity/TileEntitySign;DDDF)V", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glDepthMask(Z)V", ordinal = 0, remap = false), cancellable = true)
	private void drawBothSides(TileEntitySign sign, double x, double y, double z, float partialTicks, CallbackInfo ci) {
		if (sign.lineBeingEdited < 0) {
			SignTextRenderer.drawBothSides(func_147498_b()/*getFontRenderer*/, ((IModernSign) sign).etfuturum$getContents());
			GL11.glPopMatrix();
			ci.cancel();
		}
	}
}
