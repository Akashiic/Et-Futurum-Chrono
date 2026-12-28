package ganymedes01.etfuturum.mixins.early.font.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.ModernFont;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(FontRenderer.class)
public abstract class MixinFontRenderer {

	@Shadow
	@Final
	protected ResourceLocation locationFontTexture;
	@Shadow
	protected int[] charWidth;
	@Shadow
	protected byte[] glyphWidth;
	@Shadow
	public Random fontRandom;
	@Shadow
	protected float posX;
	@Shadow
	protected float posY;
	@Shadow
	private boolean unicodeFlag;
	@Shadow
	private boolean randomStyle;

	@Unique
	private boolean etfuturum$usesModernGlyphs;
	/** What obfuscated text shows in place of the character that is being drawn, or 0. */
	@Unique
	private char etfuturum$replacement;
	@Unique
	private int etfuturum$replacementIndex;
	/** The character is drawn from the Unicode pages, which have twice as many pixels. */
	@Unique
	private boolean etfuturum$hasSmallPixels;

	/** Makes the shadow of obfuscated text have the same characters as the text. */
	@Unique
	private final Random etfuturum$obfuscation = new Random();
	@Unique
	private long etfuturum$obfuscationSeed;

	@Shadow
	protected abstract void resetStyles();

	@Shadow
	protected abstract float renderDefaultChar(int index, boolean italic);

	@Shadow
	protected abstract float renderUnicodeChar(char character, boolean italic);

	@Shadow(remap = false)
	protected abstract void bindTexture(ResourceLocation location);

	@Unique
	private boolean etfuturum$isModern() {
		return etfuturum$usesModernGlyphs && !unicodeFlag && ModernFont.isLoaded();
	}

	@Inject(method = "onResourceManagerReload", at = @At("TAIL"))
	private void loadModernGlyphs(IResourceManager resources, CallbackInfo ci) {
		//The one of the loading screen has no resource manager, and can only use its own texture
		etfuturum$usesModernGlyphs = resources != null && locationFontTexture.getResourcePath().equals("textures/font/ascii.png");
		if (etfuturum$usesModernGlyphs) {
			ModernFont.load(resources);
		}
	}

	/** The sign of the format codes has no width, although it is in one of the newer textures. */
	@Inject(method = "getCharWidth", at = @At("HEAD"), cancellable = true)
	private void getModernWidth(char character, CallbackInfoReturnable<Integer> cir) {
		if (character != ' ' && character != '\u00a7' && etfuturum$isModern()) {
			ModernFont.Glyph glyph = ModernFont.get(character);
			if (glyph != null) {
				cir.setReturnValue(glyph.advance);
			}
		}
	}

	/**
	 * The game takes the characters that use the right half as if they filled all of the space, but doesn't draw them like that, so text with
	 * them was not in the middle of buttons and signs.
	 */
	@ModifyReturnValue(method = "getCharWidth", at = @At(value = "RETURN", ordinal = 3))
	private int getUnicodeWidth(int width, char character) {
		return etfuturum$usesModernGlyphs ? ModernFont.getUnicodeWidth(glyphWidth[character]) : width;
	}

	@Inject(method = "drawString(Ljava/lang/String;IIIZ)I", at = @At("HEAD"), remap = false)
	private void chooseObfuscation(String text, int x, int y, int color, boolean hasShadow, CallbackInfoReturnable<Integer> cir) {
		etfuturum$obfuscationSeed = fontRandom.nextLong();
	}

	/**
	 * The text is drawn after its shadow, and started with the style that the shadow ended with.
	 */
	@Inject(method = "renderStringAtPos", at = @At("HEAD"))
	private void startText(String text, boolean isShadow, CallbackInfo ci) {
		resetStyles();
		etfuturum$obfuscation.setSeed(etfuturum$obfuscationSeed);
	}

	/**
	 * The game moves the shadow of the characters it doesn't have in its main texture, so the new ones can't be seen as one of them.
	 */
	@WrapOperation(method = "renderStringAtPos", at = @At(value = "INVOKE", target = "Ljava/lang/String;indexOf(I)I", ordinal = 1))
	private int findModernGlyph(String oldCharacters, int character, Operation<Integer> original) {
		int index = original.call(oldCharacters, character);
		etfuturum$replacement = 0;
		etfuturum$hasSmallPixels = false;
		if (character == ' ' || !etfuturum$isModern()) {
			return index;
		}
		char drawn = (char) character;
		if (randomStyle) {
			drawn = ModernFont.getRandom(etfuturum$obfuscation, drawn, oldCharacters, charWidth, glyphWidth);
			etfuturum$replacement = drawn;
			index = etfuturum$replacementIndex = original.call(oldCharacters, (int) drawn);
		}
		if (ModernFont.get(drawn) != null) {
			return 0;
		}
		etfuturum$hasSmallPixels = index == -1;
		//The game would choose another random character
		return randomStyle && index != -1 ? 0 : index;
	}

	/**
	 * How far the shadow and the second copy of bold letters are. 1.7.10 only made it smaller if all of the text used the Unicode pages, so the
	 * shadow of a single character was hidden behind it.
	 */
	@ModifyExpressionValue(method = "renderStringAtPos", at = @At(value = "CONSTANT", args = "floatValue=1.0F", ordinal = 0))
	private float getShadowOffset(float offset) {
		return etfuturum$hasSmallPixels ? 0.5F : offset;
	}

	@Inject(method = "renderCharAtPos", at = @At("HEAD"), cancellable = true)
	private void renderModernGlyph(int index, char character, boolean italic, CallbackInfoReturnable<Float> cir) {
		if (character == ' ' || !etfuturum$isModern()) {
			return;
		}
		boolean isReplaced = randomStyle && etfuturum$replacement != 0;
		ModernFont.Glyph glyph = ModernFont.get(isReplaced ? etfuturum$replacement : character);
		if (glyph != null) {
			cir.setReturnValue(etfuturum$render(glyph, italic));
		} else if (isReplaced) {
			cir.setReturnValue(etfuturum$replacementIndex == -1 ? renderUnicodeChar(etfuturum$replacement, italic) : renderDefaultChar(etfuturum$replacementIndex, italic));
		}
	}

	/**
	 * The byte has a sign, so the first column of the characters that are only in the right half was read as a huge number, and all of the text
	 * after them was drawn outside of the screen.
	 */
	@Inject(method = "renderUnicodeChar", at = @At("HEAD"), cancellable = true)
	private void fixFirstColumn(char character, boolean italic, CallbackInfoReturnable<Float> cir) {
		if (etfuturum$usesModernGlyphs && glyphWidth[character] < 0) {
			cir.setReturnValue(etfuturum$render(ModernFont.getUnicode(character, glyphWidth[character]), italic));
		}
	}

	@Unique
	private float etfuturum$render(ModernFont.Glyph glyph, boolean italic) {
		bindTexture(glyph.texture);
		float top = posY + glyph.top;
		float bottom = top + glyph.height;
		float slantTop = italic ? 1F - 0.25F * glyph.top : 0F;
		float slantBottom = italic ? 1F - 0.25F * (glyph.top + glyph.height) : 0F;
		GL11.glBegin(GL11.GL_TRIANGLE_STRIP);
		GL11.glTexCoord2f(glyph.u, glyph.v);
		GL11.glVertex3f(posX + slantTop, top, 0F);
		GL11.glTexCoord2f(glyph.u, glyph.v + glyph.vSize);
		GL11.glVertex3f(posX + slantBottom, bottom, 0F);
		GL11.glTexCoord2f(glyph.u + glyph.uSize, glyph.v);
		GL11.glVertex3f(posX + glyph.width + slantTop, top, 0F);
		GL11.glTexCoord2f(glyph.u + glyph.uSize, glyph.v + glyph.vSize);
		GL11.glVertex3f(posX + glyph.width + slantBottom, bottom, 0F);
		GL11.glEnd();
		return glyph.advance;
	}
}
