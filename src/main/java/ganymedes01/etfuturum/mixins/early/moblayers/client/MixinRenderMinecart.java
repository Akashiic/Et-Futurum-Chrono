package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.entity.RenderMinecart;
import net.minecraft.entity.item.EntityMinecart;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The chest in a minecart shows its other side in newer versions.
 */
@Mixin(RenderMinecart.class)
public class MixinRenderMinecart {

	@Unique
	private static final int etfuturum$CHEST_RENDER_TYPE = 22;

	@Inject(method = "func_147910_a", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glPushMatrix()V", shift = At.Shift.AFTER, remap = false))
	private void etfuturum$turnChest(EntityMinecart cart, float partialTicks, Block block, int meta, CallbackInfo ci) {
		if (block.getRenderType() == etfuturum$CHEST_RENDER_TYPE) {
			GL11.glRotatef(180, 0, 1, 0);
		}
	}
}
