package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.gui.modern.IPlayerMessage;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * The chat is higher and further from the side of the screen, with a line next to what was not written by a player.
 */
@Mixin(GuiNewChat.class)
public abstract class MixinGuiNewChat extends Gui {

	private static final String DRAW_RECT = "Lnet/minecraft/client/gui/GuiNewChat;drawRect(IIIII)V";
	private static final String TRANSLATE = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V";

	@Unique
	private static final int TEXT_X = 4;
	/** From where 1.7.10 has the bottom of the chat */
	@Unique
	private static final int RAISED = 12;
	@Unique
	private static final int LINE_HEIGHT = 9;
	@Unique
	private static final int SYSTEM_COLOR = 0xD0D0D0;

	/** All of them, already split */
	@Shadow
	private List<ChatLine> field_146253_i;
	/** How many lines it was scrolled */
	@Shadow
	private int field_146250_j;
	/** Whether something was written after it was scrolled */
	@Shadow
	private boolean field_146251_k;

	/** Width */
	@Shadow
	public abstract int func_146228_f();

	/** Scale */
	@Shadow
	public abstract float func_146244_h();

	/** How many lines fit */
	@Shadow
	public abstract int func_146232_i();

	@Unique
	private int etfuturum$getWidth() {
		return MathHelper.ceiling_float_int(func_146228_f() / func_146244_h());
	}

	@WrapOperation(method = "drawChat", at = @At(value = "INVOKE", target = TRANSLATE, ordinal = 0, remap = false))
	private void moveChat(float x, float y, float z, Operation<Void> original) {
		if (ModernGuis.areActive()) {
			original.call(TEXT_X * func_146244_h(), y - RAISED, z);
		} else {
			original.call(x, y, z);
		}
	}

	@WrapOperation(method = "drawChat", at = @At(value = "INVOKE", target = DRAW_RECT, ordinal = 0))
	private void drawLineBackground(int left, int top, int right, int bottom, int color, Operation<Void> original, @Local ChatLine line) {
		if (!ModernGuis.areActive()) {
			original.call(left, top, right, bottom, color);
			return;
		}
		original.call(left - TEXT_X, top, right + TEXT_X, bottom, color);
		if (!((IPlayerMessage) line).etfuturum$isFromPlayer()) {
			int alpha = Math.min((color >>> 24) * 2 + 1, 255);
			drawRect(left - TEXT_X, top, left - TEXT_X + 2, bottom, alpha << 24 | SYSTEM_COLOR);
		}
	}

	@WrapOperation(method = "drawChat", at = @At(value = "INVOKE", target = TRANSLATE, ordinal = 1, remap = false))
	private void moveScrollbar(float x, float y, float z, Operation<Void> original) {
		original.call(ModernGuis.areActive() ? etfuturum$getWidth() + TEXT_X : x, y, z);
	}

	/**
	 * It is only there when there are more lines than what fits, like the one of 1.7.10.
	 */
	@WrapOperation(method = "drawChat", at = @At(value = "INVOKE", target = DRAW_RECT, ordinal = 1))
	private void drawScrollbar(int left, int top, int right, int bottom, int color, Operation<Void> original) {
		if (!ModernGuis.areActive()) {
			original.call(left, top, right, bottom, color);
			return;
		}
		int height = Math.min(func_146232_i(), field_146253_i.size() - field_146250_j) * LINE_HEIGHT;
		int y = -field_146250_j * height / field_146253_i.size();
		int scrollerHeight = height * height / (field_146253_i.size() * LINE_HEIGHT);
		original.call(0, y, 2, y - scrollerHeight, 0x60000000 | (field_146251_k ? 0xCC3333 : 0x3333AA));
		original.call(2, y, 1, y - scrollerHeight, 0x60CCCCCC);
	}

	@WrapOperation(method = "drawChat", at = @At(value = "INVOKE", target = DRAW_RECT, ordinal = 2))
	private void skipScrollbarShadow(int left, int top, int right, int bottom, int color, Operation<Void> original) {
		if (!ModernGuis.areActive()) {
			original.call(left, top, right, bottom, color);
		}
	}

	/**
	 * Finding what is below the mouse.
	 */
	@ModifyExpressionValue(method = "func_146236_a", at = @At(value = "CONSTANT", args = "intValue=3"))
	private int moveMouseX(int margin) {
		return ModernGuis.areActive() ? Math.round(TEXT_X * func_146244_h()) : margin;
	}

	@ModifyExpressionValue(method = "func_146236_a", at = @At(value = "CONSTANT", args = "intValue=27"))
	private int moveMouseY(int margin) {
		return ModernGuis.areActive() ? margin + RAISED : margin;
	}

	@ModifyExpressionValue(method = "func_146237_a", at = @At(value = "NEW", target = "(ILnet/minecraft/util/IChatComponent;I)Lnet/minecraft/client/gui/ChatLine;"))
	private ChatLine findWriter(ChatLine line, @Local(argsOnly = true) IChatComponent message) {
		((IPlayerMessage) line).etfuturum$setFromPlayer(IPlayerMessage.isFromPlayer(message));
		return line;
	}
}
