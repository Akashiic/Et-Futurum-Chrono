package ganymedes01.etfuturum.mixins.early.glint.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.ModernGlint;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws the glint of newer versions, once.
 */
@Mixin(RenderItem.class)
public abstract class MixinRenderItem {

	@Unique
	private static final String etfuturum$METHOD = "renderDroppedItem(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V";
	@Unique
	private static final String etfuturum$GUI_METHOD = "renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V";
	@Unique
	private static final String etfuturum$GLINT = "Lnet/minecraft/client/renderer/entity/RenderItem;RES_ITEM_GLINT:Lnet/minecraft/util/ResourceLocation;";
	@Unique
	private static final String etfuturum$DEPTH_FUNC = "Lorg/lwjgl/opengl/GL11;glDepthFunc(I)V";
	@Unique
	private static final double etfuturum$ICON_SIZE = 16;

	@Shadow
	public float zLevel;

	@Unique
	private int etfuturum$glintLayer;

	@WrapOperation(method = {etfuturum$METHOD, etfuturum$GUI_METHOD}, at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;hasEffect(I)Z", remap = false), remap = false)
	private boolean etfuturum$drawGlintLast(ItemStack stack, int pass, Operation<Boolean> original) {
		return ModernGlint.hasEffect(stack, pass, original.call(stack, pass));
	}

	/**
	 * It is not visible, but the glint would be drawn on it and not only on the icon.
	 */
	@WrapOperation(method = etfuturum$GUI_METHOD, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;draw()I", ordinal = 0, remap = true), remap = false)
	private int etfuturum$keepDepthBehindIcon(Tessellator tessellator, Operation<Integer> original) {
		if (!ModernGlint.isEnabled()) {
			return original.call(tessellator);
		}
		GL11.glDepthMask(false);
		int size = original.call(tessellator);
		GL11.glDepthMask(true);
		return size;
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

	@Inject(method = "renderGlint", at = @At("HEAD"), cancellable = true)
	private void etfuturum$drawModernGlint(int seed, int x, int y, int width, int height, CallbackInfo ci) {
		if (!ModernGlint.isEnabled()) {
			return;
		}
		ci.cancel();
		ModernGlint.ITEM.bind();
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE);
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPushMatrix();
		ModernGlint.ITEM.move();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		//The icon is in the middle
		double minU = (etfuturum$ICON_SIZE - width) / 2 / etfuturum$ICON_SIZE;
		double minV = (etfuturum$ICON_SIZE - height) / 2 / etfuturum$ICON_SIZE;
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.addVertexWithUV(x, y + height, zLevel, minU, 1 - minV);
		tessellator.addVertexWithUV(x + width, y + height, zLevel, 1 - minU, 1 - minV);
		tessellator.addVertexWithUV(x + width, y, zLevel, 1 - minU, minV);
		tessellator.addVertexWithUV(x, y, zLevel, minU, minV);
		tessellator.draw();
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
	}
}
