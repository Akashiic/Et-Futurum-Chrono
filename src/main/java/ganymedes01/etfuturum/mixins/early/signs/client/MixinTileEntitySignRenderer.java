package ganymedes01.etfuturum.mixins.early.signs.client;

import ganymedes01.etfuturum.client.renderer.tileentity.SignTextRenderer;
import ganymedes01.etfuturum.ducks.IModernSign;
import net.minecraft.client.renderer.tileentity.TileEntitySignRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntitySign;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntitySignRenderer.class)
public abstract class MixinTileEntitySignRenderer extends TileEntitySpecialRenderer {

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
