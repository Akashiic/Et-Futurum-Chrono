package ganymedes01.etfuturum.mixins.early.hand.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.boundingbox.BlockOutlineRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderFish;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RenderFish.class, priority = 1100) // After Angelica, which replaces this method for random mob textures
public class MixinRenderFish_Line {

	private static final String DO_RENDER = "doRender(Lnet/minecraft/entity/projectile/EntityFishHook;DDDFF)V";

	/**
	 * The rods of others, and the one of this player from outside, are held closer to the body.
	 */
	@ModifyExpressionValue(method = DO_RENDER, at = @At(value = "CONSTANT", args = "doubleValue=0.85D"))
	private double startCloser(double forward) {
		return 0.8D;
	}

	@ModifyExpressionValue(method = DO_RENDER, at = @At(value = "CONSTANT", args = "doubleValue=0.45D"))
	private double startLowerWhenSneaking(double down, EntityFishHook hook) {
		EntityPlayer owner = hook.field_146042_b;
		return owner != null && owner.isSneaking() ? down + 0.1875D : down;
	}

	@WrapOperation(method = DO_RENDER, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;draw()I", ordinal = 1))
	private int drawWider(Tessellator tessellator, Operation<Integer> original) {
		GL11.glLineWidth(BlockOutlineRenderer.getLineWidth());
		int result = original.call(tessellator);
		GL11.glLineWidth(1);
		return result;
	}
}
