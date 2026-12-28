package ganymedes01.etfuturum.mixins.early.glint.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.ModernGlint;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Draws the glint of newer versions, once.
 */
@Mixin(ItemRenderer.class)
public abstract class MixinItemRenderer {

	@Unique
	private static final String etfuturum$METHOD = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V";
	@Unique
	private static final String etfuturum$GLINT = "Lnet/minecraft/client/renderer/ItemRenderer;RES_ITEM_GLINT:Lnet/minecraft/util/ResourceLocation;";
	@Unique
	private static final String etfuturum$DEPTH_FUNC = "Lorg/lwjgl/opengl/GL11;glDepthFunc(I)V";

	@Unique
	private int etfuturum$glintLayer;

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;hasEffect(I)Z", remap = false), remap = false)
	private boolean etfuturum$drawGlintLast(ItemStack stack, int pass, Operation<Boolean> original) {
		return ModernGlint.hasEffect(stack, pass, original.call(stack, pass));
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0, remap = false),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT, remap = true), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)), remap = false)
	private void etfuturum$bindGlint(float red, float green, float blue, float alpha, Operation<Void> original) {
		if (!ModernGlint.isEnabled()) {
			original.call(red, green, blue, alpha);
			return;
		}
		etfuturum$glintLayer = 0;
		ModernGlint.startFog();
		ModernGlint.ITEM.bind();
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glScalef(FFF)V", remap = false),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT, remap = true), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)), remap = false)
	private void etfuturum$moveGlint(float x, float y, float z, Operation<Void> original) {
		if (ModernGlint.isEnabled()) {
			ModernGlint.ITEM.move();
		} else {
			original.call(x, y, z);
		}
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", remap = false),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT, remap = true), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)), remap = false)
	private void etfuturum$dontTranslateGlint(float x, float y, float z, Operation<Void> original) {
		if (!ModernGlint.isEnabled()) {
			original.call(x, y, z);
		}
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V", remap = false),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT, remap = true), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)), remap = false)
	private void etfuturum$dontRotateGlint(float angle, float x, float y, float z, Operation<Void> original) {
		if (!ModernGlint.isEnabled()) {
			original.call(angle, x, y, z);
		}
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItemIn2D(Lnet/minecraft/client/renderer/Tessellator;FFFFIIF)V", remap = true),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT, remap = true), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)), remap = false)
	private void etfuturum$drawGlintOnce(Tessellator tessellator, float minU, float minV, float maxU, float maxV, int width, int height, float thickness, Operation<Void> original) {
		if (!ModernGlint.isEnabled()) {
			original.call(tessellator, minU, minV, maxU, maxV, width, height, thickness);
		} else if (etfuturum$glintLayer++ == 0) {
			//The glint of 1.7.10 is mirrored
			original.call(tessellator, maxU, minV, minU, maxV, width, height, thickness);
		}
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false), remap = false)
	private void etfuturum$endGlint(int function, Operation<Void> original) {
		original.call(function);
		ModernGlint.endFog();
	}
}
