package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.renderer.entity.RenderArrow;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The game makes the normals smaller, although their size is fixed by OpenGL, so arrows are always dark. The two sides of the back are lit from
 * the wrong direction as well.
 */
@Mixin(RenderArrow.class)
public class MixinRenderArrow {

	@Redirect(method = "doRender(Lnet/minecraft/entity/projectile/EntityArrow;DDDFF)V", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glNormal3f(FFF)V", remap = false))
	private void etfuturum$setNormal(float x, float y, float z) {
		GL11.glNormal3f(-Math.signum(x), Math.signum(y), Math.signum(z));
	}
}
